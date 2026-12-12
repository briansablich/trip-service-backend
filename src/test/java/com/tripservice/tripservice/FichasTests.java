package com.tripservice.tripservice;

import com.tripservice.tripservice.Config.UsuarioAutenticado;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Personas y domicilios de las fichas (A3) y datos personales en los viajes (S5),
 * Fase 2, paso 5. Datos: db/04-datos-prueba.sql (agencia 1) más datos/agencia2.sql
 * (persona 9 con DNI 40111222 es la chofer 4 de la agencia 2).
 */
@Sql(scripts = {
        "classpath:datos/limpiar.sql",
        "file:db/04-datos-prueba.sql",
        "classpath:datos/agencia2.sql",
        "classpath:datos/restaurar-hora.sql"
}, config = @SqlConfig(encoding = "UTF-8"))
class FichasTests extends PruebaApi {

    private static final String CLIENTE = """
            {"persona": {"nombres": "%s", "apellidos": "Prueba", "dni": %s},
             "domicilio": {"direccion": "Calle Compartida 1", "localidad": "CABA", "provincia": {"id": 1}},
             "estado": true}""";

    private static List<String> claves(JSONObject objeto) {
        List<String> claves = new ArrayList<>();
        objeto.keys().forEachRemaining(clave -> claves.add((String) clave));
        return claves;
    }

    private int personas() {
        return contar("SELECT COUNT(*) FROM PERSONAS");
    }

    private int domicilios() {
        return contar("SELECT COUNT(*) FROM DOMICILIOS");
    }

    private Integer personaDelCliente(String nombres) {
        return jdbc.queryForObject("""
                SELECT C.PERSONA FROM CLIENTES C JOIN PERSONAS P ON P.IDPERSONA = C.PERSONA
                WHERE P.NOMBRES = ?""", Integer.class, nombres);
    }

    @Nested
    class Personas {

        @Test
        void conElDniDeUnChoferDeLaAgenciaSeReusaSuPersona() {
            Respuesta r = post("/cliente/guardar", CLIENTE.formatted("Juan", "\"30111222\""));

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(personas()).isEqualTo(10);
            assertThat(contar("""
                    SELECT COUNT(*) FROM CLIENTES C JOIN PERSONAS P ON P.IDPERSONA = C.PERSONA
                    WHERE P.DNI = '30111222'""")).isEqualTo(1);
        }

        @Test
        void conElDniDeUnaPersonaDeOtraAgenciaSeCreaOtra() {
            Respuesta r = post("/cliente/guardar", CLIENTE.formatted("Ana Otra", "\"40111222\""));

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(personas()).isEqualTo(11);
            assertThat(personaDelCliente("Ana Otra")).isNotEqualTo(9);
            assertThat(contar("SELECT COUNT(*) FROM PERSONAS WHERE IDPERSONA = 9 AND NOMBRES = 'Ana'")).isEqualTo(1);
        }

        @Test
        void sinDniSiempreSeCreaUnaNueva() {
            post("/cliente/guardar", CLIENTE.formatted("SinDni Uno", "null"));
            Respuesta r = post("/cliente/guardar", CLIENTE.formatted("SinDni Dos", "null"));

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(personas()).isEqualTo(12);
            assertThat(personaDelCliente("SinDni Uno")).isNotEqualTo(personaDelCliente("SinDni Dos"));
        }

        @Test
        void editarLaFichaActualizaSuPersona() throws JSONException {
            JSONObject chofer = new JSONObject(get("/chofer/getporid/3").cuerpo());
            chofer.getJSONObject("persona").put("nombres", "Carlos Alberto");

            Respuesta r = post("/chofer/guardar", chofer.toString());

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(personas()).isEqualTo(10);
            assertThat(jdbc.queryForObject("SELECT NOMBRES FROM PERSONAS WHERE IDPERSONA = 3", String.class))
                    .isEqualTo("Carlos Alberto");
            assertThat(contar("SELECT PERSONA FROM CHOFERES WHERE IDCHOFER = 3")).isEqualTo(3);
        }

        /** Fase 3, paso 2: la persona es de la agencia del token (D30), nunca del cuerpo. */
        @Test
        void laPersonaNuevaQuedaEnLaAgenciaDelToken() {
            token = tokenDe(DUENIO_2);

            Respuesta r = post("/cliente/guardar", CLIENTE.formatted("De La Dos", "\"90000201\""));

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(contar("SELECT IDSISTEMA FROM PERSONAS WHERE NOMBRES = 'De La Dos'")).isEqualTo(2);
        }

        @Test
        void conElDniDeOtraAgenciaLaNuevaEsDeLaAgenciaDelToken() {
            post("/cliente/guardar", CLIENTE.formatted("Ana Otra", "\"40111222\""));

            assertThat(contar("SELECT IDSISTEMA FROM PERSONAS WHERE NOMBRES = 'Ana Otra'")).isEqualTo(1);
            assertThat(contar("SELECT COUNT(*) FROM PERSONAS WHERE DNI = '40111222'")).isEqualTo(2);
        }

        /** D30: el DNI es único por agencia; editar una ficha con el DNI de otra persona responde 409. */
        @Test
        void editarConElDniDeOtraPersonaDeLaAgenciaResponde409() throws JSONException {
            JSONObject chofer = new JSONObject(get("/chofer/getporid/3").cuerpo());
            chofer.getJSONObject("persona").put("dni", "30111222");

            Respuesta r = post("/chofer/guardar", chofer.toString());

            assertThat(r.estado()).isEqualTo(409);
            assertThat(jdbc.queryForObject("SELECT DNI FROM PERSONAS WHERE IDPERSONA = 3", String.class))
                    .isEqualTo("30333444");
        }

        @Test
        void editarElClienteConElDniDeOtraPersonaDeLaAgenciaResponde409() throws JSONException {
            JSONObject cliente = new JSONObject(get("/cliente/getporid/5").cuerpo());
            cliente.getJSONObject("persona").put("dni", "30111222");

            Respuesta r = post("/cliente/guardar", cliente.toString());

            assertThat(r.estado()).isEqualTo(409);
            assertThat(jdbc.queryForObject("SELECT DNI FROM PERSONAS WHERE IDPERSONA = 5", String.class))
                    .isEqualTo("30555666");
        }

        @Test
        void editarConElDniDeUnaPersonaDeOtraAgenciaSePuede() throws JSONException {
            JSONObject chofer = new JSONObject(get("/chofer/getporid/3").cuerpo());
            chofer.getJSONObject("persona").put("dni", "40111222");

            Respuesta r = post("/chofer/guardar", chofer.toString());

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(jdbc.queryForObject("SELECT DNI FROM PERSONAS WHERE IDPERSONA = 3", String.class))
                    .isEqualTo("40111222");
        }

        @Test
        void unDniEnBlancoCuentaComoSinDni() {
            post("/cliente/guardar", CLIENTE.formatted("Blanco Uno", "\"  \""));
            Respuesta r = post("/cliente/guardar", CLIENTE.formatted("Blanco Dos", "\"\""));

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(contar("""
                    SELECT COUNT(*) FROM PERSONAS
                    WHERE NOMBRES IN ('Blanco Uno', 'Blanco Dos') AND DNI IS NULL""")).isEqualTo(2);
        }
    }

    @Nested
    class Domicilios {

        @Test
        void dosAltasConLaMismaDireccionTienenDomiciliosDistintos() {
            post("/cliente/guardar", CLIENTE.formatted("Primero", "\"90000101\""));
            post("/cliente/guardar", CLIENTE.formatted("Segundo", "\"90000102\""));

            assertThat(domicilios()).isEqualTo(9);
            assertThat(contar("""
                    SELECT COUNT(DISTINCT C.DOMICILIO) FROM CLIENTES C JOIN PERSONAS P ON P.IDPERSONA = C.PERSONA
                    WHERE P.NOMBRES IN ('Primero', 'Segundo')""")).isEqualTo(2);
        }

        @Test
        void editarSinCambiarLaDireccionMantieneElDomicilio() {
            Respuesta r = delete("/chofer/deleteporid/3");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(domicilios()).isEqualTo(7);
            assertThat(contar("SELECT DOMICILIO FROM CHOFERES WHERE IDCHOFER = 3")).isEqualTo(3);
        }

        @Test
        void editarLaDireccionCreaOtroDomicilioYNoTocaElAnterior() throws JSONException {
            String direccionAnterior = jdbc.queryForObject(
                    "SELECT DIRECCION FROM DOMICILIOS WHERE IDDOMICILIO = 3", String.class);
            JSONObject chofer = new JSONObject(get("/chofer/getporid/3").cuerpo());
            chofer.getJSONObject("domicilio").put("direccion", "Calle Nueva 123");

            Respuesta r = post("/chofer/guardar", chofer.toString());

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(domicilios()).isEqualTo(8);
            assertThat(contar("SELECT DOMICILIO FROM CHOFERES WHERE IDCHOFER = 3")).isNotEqualTo(3);
            assertThat(jdbc.queryForObject("SELECT DIRECCION FROM DOMICILIOS WHERE IDDOMICILIO = 3", String.class))
                    .isEqualTo(direccionAnterior);
        }

        @Test
        void empresaEditadaSinCambiarLaDireccionMantieneElDomicilio() {
            Integer antes = contar("SELECT DOMICILIO FROM EMPRESAS WHERE IDEMPRESA = 1");

            Respuesta r = delete("/empresa/deleteporid/1");

            assertThat(r).isEqualTo(new Respuesta(200, "true"));
            assertThat(domicilios()).isEqualTo(7);
            assertThat(contar("SELECT DOMICILIO FROM EMPRESAS WHERE IDEMPRESA = 1")).isEqualTo(antes);
        }
    }

    /** S5: un viaje muestra solo nombre y apellido del chofer y del cliente, y el nombre de la empresa. */
    @Nested
    class DatosPersonalesEnViajes {

        @Test
        void unViajeNoMuestraTelefonoDniNiEmail() throws JSONException {
            for (UsuarioAutenticado usuario : List.of(DUENIO_1, ADMIN_1, CHOFER_1)) {
                token = tokenDe(usuario);
                JSONObject viaje = new JSONObject(get("/viaje/getporid/1").cuerpo());

                JSONObject chofer = viaje.getJSONArray("tramos").getJSONObject(0).getJSONObject("chofer");
                JSONObject cliente = viaje.getJSONObject("cliente");
                assertThat(claves(chofer)).containsExactlyInAnyOrder("id", "nombres", "apellidos");
                assertThat(claves(cliente)).containsExactlyInAnyOrder("id", "nombres", "apellidos", "empresa");
                if (!cliente.isNull("empresa")) {
                    assertThat(claves(cliente.getJSONObject("empresa"))).containsExactlyInAnyOrder("id", "nombre");
                }
                assertThat(viaje.toString()).doesNotContain("telefono", "dni", "email", "cuit");
            }
        }
    }
}

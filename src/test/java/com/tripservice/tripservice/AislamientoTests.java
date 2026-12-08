package com.tripservice.tripservice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Aislamiento entre agencias (D1; A1, A2, A4, A5, A6; Fase 2, paso 3). Datos: los de
 * db/04-datos-prueba.sql (agencia 1) más datos/agencia2.sql: vehículo 6 (patente DEF456,
 * repetida), domicilio 7, chofer 4, empresa 3, cliente 6, viajes 18 y 19 y rendición 2
 * con el viaje 18.
 */
@Sql(scripts = {
        "classpath:datos/limpiar.sql",
        "file:db/04-datos-prueba.sql",
        "classpath:datos/agencia2.sql",
        "classpath:datos/restaurar-hora.sql"
}, config = @SqlConfig(encoding = "UTF-8"))
class AislamientoTests extends PruebaApi {

    private static List<Long> ids(JSONArray lista) throws JSONException {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < lista.length(); i++) {
            ids.add(lista.getJSONObject(i).getLong("id"));
        }
        return ids;
    }

    private List<Long> idsDeLista(String ruta) throws JSONException {
        Respuesta r = get(ruta);
        assertThat(r.estado()).as(ruta).isEqualTo(200);
        return ids(new JSONArray(r.cuerpo()));
    }

    private List<Long> idsDePagina(String ruta) throws JSONException {
        Respuesta r = get(ruta);
        assertThat(r.estado()).as(ruta).isEqualTo(200);
        return ids(new JSONObject(r.cuerpo()).getJSONArray("content"));
    }

    private void noEncontrado(String ruta) {
        assertThat(get(ruta).estado()).as(ruta).isEqualTo(404);
    }

    /** Lo que ve el dueño de la agencia 2. Lo de la agencia 1 lo cubre ConsultasGetConOtraAgenciaTests. */
    @Nested
    class LecturasDeLaAgencia2 {

        @BeforeEach
        void comoDuenio2() {
            token = tokenDe(DUENIO_2);
        }

        @Test
        void viajes() throws JSONException {
            assertThat(idsDeLista("/viaje/findall")).containsExactlyInAnyOrder(18L, 19L);
            assertThat(idsDePagina("/viaje/findpage")).containsExactly(19L, 18L);
            assertThat(idsDePagina("/viaje/getentrefecha/2000-01-01/2100-01-01?size=50"))
                    .containsExactlyInAnyOrder(18L, 19L);
            assertThat(get("/viaje/getporid/18").estado()).isEqualTo(200);
            assertThat(idsDePagina("/viaje/getpageporchofer/4")).containsExactlyInAnyOrder(18L, 19L);
            assertThat(idsDePagina("/viaje/getpageporidcliente/6")).containsExactlyInAnyOrder(18L, 19L);
            assertThat(idsDePagina("/viaje/getpageporidempresa/3")).containsExactlyInAnyOrder(18L, 19L);
            noEncontrado("/viaje/getporid/1");
            noEncontrado("/viaje/getpageporchofer/1");
            noEncontrado("/viaje/getpageporidcliente/1");
            noEncontrado("/viaje/getpageporidempresa/1");
        }

        @Test
        void viajesRendidosYSinRendir() throws JSONException {
            assertThat(idsDeLista("/viaje/getallrendicionporchofer/4/true")).containsExactly(18L);
            assertThat(idsDeLista("/viaje/getallrendicionporchofer/4/false")).containsExactly(19L);
            noEncontrado("/viaje/getallrendicionporchofer/1/true");
        }

        @Test
        void choferesClientesYEmpresas() throws JSONException {
            assertThat(idsDeLista("/chofer/getall")).containsExactly(4L);
            assertThat(idsDePagina("/chofer/getpage")).containsExactly(4L);
            assertThat(idsDeLista("/empresa/getall")).containsExactly(3L);
            assertThat(idsDeLista("/cliente/getporempresa/3")).containsExactly(6L);
            assertThat(get("/cliente/getporid/6").estado()).isEqualTo(200);
            noEncontrado("/chofer/getporid/1");
            noEncontrado("/cliente/getporid/1");
            noEncontrado("/cliente/getporempresa/1");
            noEncontrado("/empresa/getporid/1");
        }

        @Test
        void vehiculos() throws JSONException {
            assertThat(idsDeLista("/vehiculo/getall")).containsExactly(6L);
            assertThat(idsDeLista("/vehiculo/getportipo?tipo=2")).containsExactly(6L);
            // Misma patente que el vehículo 2 de la agencia 1 (A4): cada agencia ve el suyo.
            assertThat(new JSONObject(get("/vehiculo/getporpatente/DEF456").cuerpo()).getLong("id")).isEqualTo(6L);
            noEncontrado("/vehiculo/getporid/2");
        }

        @Test
        void rendiciones() throws JSONException {
            assertThat(idsDeLista("/rendicionxchofer/getall")).containsExactly(2L);
            assertThat(idsDePagina("/rendicionxchofer/findpage")).containsExactly(2L);
            assertThat(idsDePagina("/rendicionxchofer/getpagexchofer/4")).containsExactly(2L);
            noEncontrado("/rendicionxchofer/getporid/1");
            noEncontrado("/rendicionxchofer/getpagexchofer/1");
        }
    }

    /** El dueño de la agencia 1 intenta usar o tocar datos de la agencia 2. */
    @Nested
    class EscriturasContraLaOtraAgencia {

        private static final String VIAJE = """
                {%s "chofer": {"id": %d}, "cliente": {"id": %d}, "tipoviaje": "Normal", "importe": 1000,
                 "comision": 100, "estado": "ASIGNADO", "fechahoraviaje": "2030-01-15T15:00:00Z",
                 "pagado": false, "factura": 9100, "mediodepago": "Efectivo", "idsistema": {"id": 2},
                 "domiciliosxviajes": %s}""";

        private void datoInvalido(Respuesta r, String detalle) throws JSONException {
            assertThat(r.estado()).isEqualTo(400);
            assertThat(new JSONObject(r.cuerpo()).getString("detail")).isEqualTo(detalle);
        }

        private int viajesConFactura9100() {
            return contar("SELECT COUNT(*) FROM VIAJES WHERE FACTURA = 9100");
        }

        @Test
        void viajeConChoferDeOtraAgencia() throws JSONException {
            datoInvalido(post("/viaje/guardar", VIAJE.formatted("", 4, 1, "[]")), "No existe el chofer 4 en esta agencia.");
            assertThat(viajesConFactura9100()).isZero();
        }

        @Test
        void viajeConClienteDeOtraAgencia() throws JSONException {
            datoInvalido(post("/viaje/guardar", VIAJE.formatted("", 1, 6, "[]")), "No existe el cliente 6 en esta agencia.");
            assertThat(viajesConFactura9100()).isZero();
        }

        @Test
        void viajeConDomicilioDeOtraAgencia() throws JSONException {
            datoInvalido(post("/viaje/guardar", VIAJE.formatted("", 1, 1, "[{\"domicilio\": {\"id\": 7}}]")),
                    "No existe el domicilio 7 en esta agencia.");
            assertThat(viajesConFactura9100()).isZero();
        }

        @Test
        void editarViajeDeOtraAgencia() {
            assertThat(post("/viaje/guardar", VIAJE.formatted("\"id\": 18,", 1, 1, "[]")).estado()).isEqualTo(404);
            assertThat(contar("SELECT FACTURA FROM VIAJES WHERE IDVIAJE = 18")).isEqualTo(2001);
        }

        @Test
        void borrarViajeDeOtraAgencia() {
            assertThat(delete("/viaje/deleteporid/19").estado()).isEqualTo(404);
            assertThat(contar("SELECT COUNT(*) FROM VIAJES WHERE IDVIAJE = 19")).isEqualTo(1);
        }

        @Test
        void choferConVehiculoDeOtraAgencia() throws JSONException {
            datoInvalido(post("/chofer/guardar", """
                    {"persona": {"nombres": "Prueba", "apellidos": "Chofer", "dni": "90000011"},
                     "vehiculo": {"id": 6},
                     "domicilio": {"direccion": "Calle Prueba 1", "localidad": "CABA", "provincia": {"id": 1}},
                     "saldo": 0, "estado": true}"""), "No existe el vehículo 6 en esta agencia.");
            assertThat(contar("SELECT COUNT(*) FROM CHOFERES")).isEqualTo(4);
        }

        @Test
        void editarOCambiarEstadoDeChoferDeOtraAgencia() {
            assertThat(post("/chofer/guardar", """
                    {"id": 4, "persona": {"nombres": "X", "apellidos": "X", "dni": "40111222"},
                     "vehiculo": {"id": 1}, "saldo": 0, "estado": false}""").estado()).isEqualTo(404);
            assertThat(delete("/chofer/deleteporid/4").estado()).isEqualTo(404);
            assertThat(contar("SELECT COUNT(*) FROM CHOFERES WHERE IDCHOFER = 4 AND ESTADO = TRUE")).isEqualTo(1);
        }

        @Test
        void clienteConEmpresaDeOtraAgencia() throws JSONException {
            datoInvalido(post("/cliente/guardar", """
                    {"persona": {"nombres": "Prueba", "apellidos": "Cliente", "dni": "90000013"},
                     "empresa": {"id": 3},
                     "domicilio": {"direccion": "Calle Cliente 100", "localidad": "CABA", "provincia": {"id": 1}},
                     "estado": true}"""), "No existe la empresa 3 en esta agencia.");
            assertThat(contar("SELECT COUNT(*) FROM CLIENTES")).isEqualTo(6);
        }

        @Test
        void editarClienteYEmpresaDeOtraAgencia() {
            assertThat(post("/cliente/guardar", """
                    {"id": 6, "persona": {"nombres": "X", "apellidos": "X", "dni": "40222333"}, "estado": false}""")
                    .estado()).isEqualTo(404);
            assertThat(post("/empresa/guardar", """
                    {"id": 3, "nombre": "Pisada", "estado": false,
                     "domicilio": {"direccion": "X", "localidad": "X", "provincia": {"id": 1}}}""").estado())
                    .isEqualTo(404);
            assertThat(delete("/cliente/deleteporid/6").estado()).isEqualTo(404);
            assertThat(delete("/empresa/deleteporid/3").estado()).isEqualTo(404);
            assertThat(contar("SELECT COUNT(*) FROM EMPRESAS WHERE IDEMPRESA = 3 AND NOMBRE = 'Empresa Agencia Dos' AND ESTADO = TRUE"))
                    .isEqualTo(1);
            assertThat(contar("SELECT COUNT(*) FROM CLIENTES WHERE IDCLIENTE = 6 AND ESTADO = TRUE")).isEqualTo(1);
        }

        @Test
        void editarVehiculoDeOtraAgencia() {
            assertThat(post("/vehiculo/guardar", """
                    {"id": 6, "tipo": {"id": 1}, "modelo": 2024, "nombremodelo": "PISADO", "marca": "PISADO",
                     "patente": "PIS001", "taxi": false, "estado": true}""").estado()).isEqualTo(404);
            // Borrado de vehículos: hoy responde 200 false si no lo encuentra (B3, paso 5).
            assertThat(delete("/vehiculo/delete/6")).isEqualTo(new Respuesta(200, "false"));
            assertThat(contar("SELECT COUNT(*) FROM VEHICULOS WHERE IDVEHICULO = 6 AND MARCA = 'TOYOTA' AND ESTADO = TRUE"))
                    .isEqualTo(1);
        }

        @Test
        void rendicionConChoferOViajesDeOtraAgencia() throws JSONException {
            String rendicion = """
                    {"chofer": {"id": %d}, "totalrendido": 100, "observaciones": "x", "viajesIds": %s}""";
            datoInvalido(post("/rendicionxchofer/guardar", rendicion.formatted(4, "[]")),
                    "No existe el chofer 4 en esta agencia.");
            datoInvalido(post("/rendicionxchofer/guardar", rendicion.formatted(1, "[18]")),
                    "No existe el viaje 18 en esta agencia.");
            assertThat(contar("SELECT COUNT(*) FROM RENDICIONESXCHOFER")).isEqualTo(2);
        }
    }

    /** La agencia de lo que se guarda sale del token; la del cuerpo no cuenta (A2). */
    @Nested
    class AgenciaDelToken {

        @Test
        void seIgnoraLaAgenciaDelCuerpo() {
            post("/vehiculo/guardar", """
                    {"tipo": {"id": 1}, "modelo": 2024, "nombremodelo": "CRONOS", "marca": "FIAT",
                     "patente": "NUE001", "taxi": false, "estado": true, "idsistema": {"id": 2}}""");

            assertThat(contar("SELECT IDSISTEMA FROM VEHICULOS WHERE PATENTE = 'NUE001'")).isEqualTo(1);
        }

        @Test
        void laAgencia2GuardaEnLaSuya() {
            token = tokenDe(DUENIO_2);
            Respuesta r = post("/viaje/guardar", """
                    {"chofer": {"id": 4}, "cliente": {"id": 6}, "tipoviaje": "Normal", "importe": 1000,
                     "comision": 100, "estado": "ASIGNADO", "fechahoraviaje": "2030-01-15T15:00:00Z",
                     "pagado": false, "factura": 9200, "mediodepago": "Efectivo", "idsistema": {"id": 1},
                     "domiciliosxviajes": []}""");

            assertThat(r.estado()).isEqualTo(201);
            assertThat(contar("SELECT IDSISTEMA FROM VIAJES WHERE FACTURA = 9200")).isEqualTo(2);
        }

        /** El domicilio con la misma dirección en la otra agencia no se reutiliza (A3, en parte). */
        @Test
        void noReutilizaDomiciliosDeOtraAgencia() {
            post("/empresa/guardar", """
                    {"nombre": "Empresa Nueva", "cuit": "30-22222222-2", "email": "nueva@empresa.test", "estado": true,
                     "domicilio": {"direccion": "Calle Falsa 100", "localidad": "Córdoba", "provincia": {"id": 5}}}""");

            assertThat(jdbc.queryForList("SELECT IDSISTEMA FROM DOMICILIOS WHERE DIRECCION = 'Calle Falsa 100' ORDER BY IDSISTEMA",
                    Integer.class)).containsExactly(1, 2);
            assertThat(contar("SELECT D.IDSISTEMA FROM EMPRESAS E JOIN DOMICILIOS D ON D.IDDOMICILIO = E.DOMICILIO "
                    + "WHERE E.NOMBRE = 'Empresa Nueva'")).isEqualTo(1);
        }
    }
}

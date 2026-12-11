package com.tripservice.tripservice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cuenta global y membresía por agencia (D2, D15, D28; Fase 3, paso 1). Datos: los de
 * db/04-datos-prueba.sql más datos/agencia2.sql, donde la cuenta chofer@agencia1.test
 * (usuario 3) es miembro de las dos agencias: membresía 3 (ficha 1, agencia 1) y
 * membresía 5 (ficha 4, agencia 2).
 */
@Sql(scripts = {
        "classpath:datos/limpiar.sql",
        "file:db/04-datos-prueba.sql",
        "classpath:datos/agencia2.sql",
        "classpath:datos/restaurar-hora.sql"
}, config = @SqlConfig(encoding = "UTF-8"))
class MembresiasTests extends PruebaApi {

    private static final String CHOFER_DOS_AGENCIAS = "chofer@agencia1.test";
    private static final String SESION_INVALIDA = "La sesión no es válida o venció. Hay que volver a iniciar sesión.";

    private static String login(String email, String agencia) {
        return """
                {"email": "%s", "contrasenia": "%s"%s}""".formatted(email, CLAVE_DE_PRUEBA,
                agencia == null ? "" : ", \"agencia\": " + agencia);
    }

    private static String renovacion(String tokenRenovacion) {
        return """
                {"tokenRenovacion": "%s"}""".formatted(tokenRenovacion);
    }

    private static String cambio(int agencia, String tokenRenovacion) {
        return """
                {"agencia": %d, "tokenRenovacion": "%s"}""".formatted(agencia, tokenRenovacion);
    }

    private static void problema(Respuesta r, int estado, String titulo, String detalle, String ruta)
            throws JSONException {
        assertThat(r.estado()).isEqualTo(estado);
        JSONAssert.assertEquals("""
                {"title": "%s", "status": %d, "detail": "%s", "instance": "%s"}"""
                .formatted(titulo, estado, detalle, ruta), r.cuerpo(), JSONCompareMode.STRICT);
    }

    /** Login sin token de acceso; devuelve los tokens. */
    private JSONObject entrar(String email, String agencia) throws JSONException {
        String anterior = token;
        token = null;
        Respuesta r = post("/usuario/loguear", login(email, agencia));
        token = anterior;
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
        return new JSONObject(r.cuerpo());
    }

    private static List<Integer> idsDeAgencias(JSONObject tokens) throws JSONException {
        JSONArray agencias = tokens.getJSONArray("agencias");
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < agencias.length(); i++) {
            ids.add(agencias.getJSONObject(i).getInt("id"));
        }
        return ids;
    }

    private int sesionesActivasDeLaMembresia(int membresia) {
        return contar("SELECT COUNT(*) FROM SESIONES WHERE MEMBRESIA = ? AND FECHAHORAANULACION IS NULL", membresia);
    }

    @Nested
    class Login {

        @Test
        void unaSolaAgencia() throws JSONException {
            JSONObject tokens = entrar("duenio@agencia1.test", null);

            assertThat(tokens.getInt("agencia")).isEqualTo(1);
            JSONAssert.assertEquals("""
                    [{"id": 1, "nombre": "AGENCIA 1", "rol": "OWNER"}]""",
                    tokens.getJSONArray("agencias"), JSONCompareMode.STRICT);
        }

        @Test
        void dosAgenciasSinElegirEntraALaDeIdMasBajo() throws JSONException {
            JSONObject tokens = entrar(CHOFER_DOS_AGENCIAS, null);

            assertThat(tokens.getInt("agencia")).isEqualTo(1);
            assertThat(idsDeAgencias(tokens)).containsExactly(1, 2);
            token = tokens.getString("tokenAcceso");
            assertThat(get("/chofer/getporid/1").estado()).isEqualTo(200);
            assertThat(get("/chofer/getporid/4").estado()).isNotEqualTo(200);
        }

        @Test
        void eligiendoLaAgencia2VeSuFichaDeAhi() throws JSONException {
            JSONObject tokens = entrar(CHOFER_DOS_AGENCIAS, "2");

            assertThat(tokens.getInt("agencia")).isEqualTo(2);
            token = tokens.getString("tokenAcceso");
            assertThat(get("/chofer/getporid/4").estado()).isEqualTo(200);
            assertThat(get("/viaje/getpageporchofer/4").estado()).isEqualTo(200);
            assertThat(get("/chofer/getporid/1").estado()).isNotEqualTo(200);
        }

        @Test
        void agenciaALaQueNoPertenece() throws JSONException {
            token = null;
            problema(post("/usuario/loguear", login(CHOFER_DOS_AGENCIAS, "3")), 401, "No autenticado",
                    "No tiene acceso a la agencia 3.", "/usuario/loguear");
        }

        @Test
        void unaMembresiaDadaDeBajaNoAparece() throws JSONException {
            jdbc.update("UPDATE MEMBRESIAS SET ACTIVA = FALSE WHERE IDMEMBRESIA = 3");

            JSONObject tokens = entrar(CHOFER_DOS_AGENCIAS, null);

            assertThat(tokens.getInt("agencia")).isEqualTo(2);
            assertThat(idsDeAgencias(tokens)).containsExactly(2);
        }

        @Test
        void sinAgenciasActivas() throws JSONException {
            jdbc.update("UPDATE MEMBRESIAS SET ACTIVA = FALSE WHERE IDMEMBRESIA = 2");
            token = null;

            problema(post("/usuario/loguear", login("admin@agencia1.test", null)), 401, "No autenticado",
                    "La cuenta no tiene acceso a ninguna agencia.", "/usuario/loguear");
        }

        @Test
        void cuentaBloqueadaRespondeComoClaveIncorrecta() throws JSONException {
            jdbc.update("UPDATE USUARIOS SET ACTIVO = FALSE WHERE IDUSUARIO = 2");
            token = null;

            problema(post("/usuario/loguear", login("admin@agencia1.test", null)), 401, "No autenticado",
                    "Email o contraseña incorrectos.", "/usuario/loguear");
        }
    }

    @Nested
    class CambioDeAgencia {

        @Test
        void pasaALaOtraAgenciaSinExtenderLaSesion() throws JSONException {
            JSONObject primero = entrar(CHOFER_DOS_AGENCIAS, null);
            token = primero.getString("tokenAcceso");

            Respuesta r = put("/sesiones/agencia", cambio(2, primero.getString("tokenRenovacion")));

            assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
            JSONObject segundo = new JSONObject(r.cuerpo());
            assertThat(segundo.getInt("agencia")).isEqualTo(2);
            assertThat(segundo.getString("venceSesion")).isEqualTo(primero.getString("venceSesion"));
            assertThat(sesionesActivasDeLaMembresia(3)).isZero();
            assertThat(sesionesActivasDeLaMembresia(5)).isEqualTo(1);
            token = segundo.getString("tokenAcceso");
            assertThat(get("/chofer/getporid/4").estado()).isEqualTo(200);
            // Al renovar sigue en la agencia 2.
            Respuesta renovada = post("/usuario/renovar", renovacion(segundo.getString("tokenRenovacion")));
            assertThat(new JSONObject(renovada.cuerpo()).getInt("agencia")).isEqualTo(2);
        }

        @Test
        void elTokenDeRenovacionUsadoQuedaAnulado() throws JSONException {
            JSONObject primero = entrar(CHOFER_DOS_AGENCIAS, null);
            token = primero.getString("tokenAcceso");
            put("/sesiones/agencia", cambio(2, primero.getString("tokenRenovacion")));

            problema(post("/usuario/renovar", renovacion(primero.getString("tokenRenovacion"))), 401,
                    "No autenticado", SESION_INVALIDA, "/usuario/renovar");
        }

        @Test
        void aUnaAgenciaALaQueNoPertenece() throws JSONException {
            JSONObject tokens = entrar(CHOFER_DOS_AGENCIAS, null);
            token = tokens.getString("tokenAcceso");

            problema(put("/sesiones/agencia", cambio(3, tokens.getString("tokenRenovacion"))), 400,
                    "Pedido inválido", "No tiene acceso a la agencia 3.", "/sesiones/agencia");
            assertThat(sesionesActivasDeLaMembresia(3)).isEqualTo(1);
        }

        @Test
        void conLaSesionDeOtraCuenta() throws JSONException {
            JSONObject ajena = entrar("duenio@agencia1.test", null);
            token = entrar(CHOFER_DOS_AGENCIAS, null).getString("tokenAcceso");

            problema(put("/sesiones/agencia", cambio(2, ajena.getString("tokenRenovacion"))), 401,
                    "No autenticado", SESION_INVALIDA, "/sesiones/agencia");
        }

        @Test
        void sinTokenDeAcceso() throws JSONException {
            JSONObject tokens = entrar(CHOFER_DOS_AGENCIAS, null);
            token = null;

            assertThat(put("/sesiones/agencia", cambio(2, tokens.getString("tokenRenovacion"))).estado())
                    .isEqualTo(401);
        }
    }

    @Nested
    class Miembros {

        @Test
        void cadaDuenioVeSoloLosDeSuAgencia() throws JSONException {
            Respuesta r = get("/miembros");

            assertThat(r.estado()).isEqualTo(200);
            JSONAssert.assertEquals("""
                    [{"id": 1, "email": "duenio@agencia1.test", "rol": "OWNER", "idChofer": null, "activa": true},
                     {"id": 2, "email": "admin@agencia1.test", "rol": "ADMIN", "idChofer": null, "activa": true},
                     {"id": 3, "email": "chofer@agencia1.test", "rol": "CHOFER", "idChofer": 1, "activa": true}]""",
                    r.cuerpo(), JSONCompareMode.STRICT);

            token = tokenDe(DUENIO_2);
            JSONAssert.assertEquals("""
                    [{"id": 4, "email": "duenio@agencia2.test", "rol": "OWNER", "idChofer": null, "activa": true},
                     {"id": 5, "email": "chofer@agencia1.test", "rol": "CHOFER", "idChofer": 4, "activa": true}]""",
                    get("/miembros").cuerpo(), JSONCompareMode.STRICT);
        }

        /** D15: el chofer pasa a admin y conserva su ficha; el cambio se aplica al renovar (D28). */
        @Test
        void darAdminAUnChoferSeAplicaAlRenovar() throws JSONException {
            JSONObject chofer = entrar(CHOFER_DOS_AGENCIAS, null);

            Respuesta r = put("/miembros/3/rol", """
                    {"rol": "admin"}""");

            JSONAssert.assertEquals("""
                    {"id": 3, "email": "chofer@agencia1.test", "rol": "ADMIN", "idChofer": 1, "activa": true}""",
                    r.cuerpo(), JSONCompareMode.STRICT);
            token = chofer.getString("tokenAcceso");
            assertThat(get("/empresa/getpage").estado()).isEqualTo(403);

            JSONObject renovado = new JSONObject(post("/usuario/renovar",
                    renovacion(chofer.getString("tokenRenovacion"))).cuerpo());
            token = renovado.getString("tokenAcceso");
            assertThat(get("/empresa/getpage").estado()).isEqualTo(200);
            assertThat(get("/chofer/getporid/2").estado()).isEqualTo(200);
            assertThat(get("/viaje/getpageporchofer/1").estado()).isEqualTo(200);
            // En la agencia 2 sigue siendo chofer.
            assertThat(renovado.getJSONArray("agencias").getJSONObject(1).getString("rol")).isEqualTo("CHOFER");
        }

        @Test
        void quitarElAdminAUnChoferLoDejaComoChofer() throws JSONException {
            put("/miembros/3/rol", """
                    {"rol": "ADMIN"}""");

            Respuesta r = put("/miembros/3/rol", """
                    {"rol": "CHOFER"}""");

            assertThat(r.estado()).isEqualTo(200);
            assertThat(new JSONObject(r.cuerpo()).getString("rol")).isEqualTo("CHOFER");
        }

        @Test
        void noSeLeQuitaElAdminAQuienNoTieneFicha() throws JSONException {
            problema(put("/miembros/2/rol", """
                    {"rol": "CHOFER"}"""), 400, "Pedido inválido",
                    "El miembro no tiene ficha de chofer: para quitarle el rol de admin, darlo de baja.",
                    "/miembros/2/rol");
            assertThat(contar("SELECT ROL FROM MEMBRESIAS WHERE IDMEMBRESIA = 2")).isEqualTo(2);
        }

        @Test
        void elRolDelDuenioNoSeCambia() throws JSONException {
            problema(put("/miembros/1/rol", """
                    {"rol": "ADMIN"}"""), 400, "Pedido inválido", "El rol del dueño no se cambia.", "/miembros/1/rol");
        }

        @Test
        void rolInvalido() throws JSONException {
            problema(put("/miembros/3/rol", """
                    {"rol": "OWNER"}"""), 400, "Pedido inválido", "El rol tiene que ser ADMIN o CHOFER.",
                    "/miembros/3/rol");
        }

        @Test
        void unMiembroDeOtraAgenciaNoExiste() throws JSONException {
            problema(put("/miembros/5/rol", """
                    {"rol": "ADMIN"}"""), 404, "No encontrado", "No existe el miembro con el id: 5",
                    "/miembros/5/rol");
            problema(put("/miembros/5/estado", """
                    {"activa": false}"""), 404, "No encontrado", "No existe el miembro con el id: 5",
                    "/miembros/5/estado");
            assertThat(contar("SELECT COUNT(*) FROM MEMBRESIAS WHERE IDMEMBRESIA = 5 AND ACTIVA AND ROL = 3"))
                    .isEqualTo(1);
        }

        @Test
        void laBajaCierraSusSesionesYNoDejaRenovar() throws JSONException {
            JSONObject chofer = entrar(CHOFER_DOS_AGENCIAS, null);
            JSONObject enLaOtra = entrar(CHOFER_DOS_AGENCIAS, "2");

            Respuesta r = put("/miembros/3/estado", """
                    {"activa": false}""");

            assertThat(r.estado()).isEqualTo(200);
            assertThat(new JSONObject(r.cuerpo()).getBoolean("activa")).isFalse();
            assertThat(sesionesActivasDeLaMembresia(3)).isZero();
            assertThat(post("/usuario/renovar", renovacion(chofer.getString("tokenRenovacion"))).estado())
                    .isEqualTo(401);
            // La sesión en la agencia 2 sigue.
            assertThat(post("/usuario/renovar", renovacion(enLaOtra.getString("tokenRenovacion"))).estado())
                    .isEqualTo(200);
        }

        @Test
        void reactivarDevuelveElAcceso() throws JSONException {
            put("/miembros/3/estado", """
                    {"activa": false}""");

            Respuesta r = put("/miembros/3/estado", """
                    {"activa": true}""");

            assertThat(new JSONObject(r.cuerpo()).getBoolean("activa")).isTrue();
            assertThat(idsDeAgencias(entrar(CHOFER_DOS_AGENCIAS, null))).containsExactly(1, 2);
        }

        @Test
        void elDuenioNoSeDaDeBaja() throws JSONException {
            problema(put("/miembros/1/estado", """
                    {"activa": false}"""), 400, "Pedido inválido", "El dueño no se da de baja.", "/miembros/1/estado");
        }

        @Test
        void faltaElEstado() throws JSONException {
            problema(put("/miembros/3/estado", "{}"), 400, "Pedido inválido",
                    "Falta indicar si la membresía queda activa.", "/miembros/3/estado");
        }
    }
}

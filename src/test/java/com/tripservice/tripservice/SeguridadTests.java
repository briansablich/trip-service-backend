package com.tripservice.tripservice;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Login con JWT, renovación, cierre de sesión y registro de usuarios
 * (Fase 2, paso 2: S1, S2, S3, U2; D22, D23, D25).
 */
class SeguridadTests extends PruebaApi {

    private static final String RUTA_PROTEGIDA = "/empresa/getpage";

    private static String login(String email, String clave) {
        return """
                {"email": "%s", "contrasenia": "%s"}""".formatted(email, clave);
    }

    private static String renovacion(String tokenRenovacion) {
        return """
                {"tokenRenovacion": "%s"}""".formatted(tokenRenovacion);
    }

    private static void problema(Respuesta r, int estado, String titulo, String detalle, String ruta)
            throws JSONException {
        assertThat(r.estado()).isEqualTo(estado);
        JSONAssert.assertEquals("""
                {"title": "%s", "status": %d, "detail": "%s", "instance": "%s"}"""
                .formatted(titulo, estado, detalle, ruta), r.cuerpo(), JSONCompareMode.STRICT);
    }

    /** Hace login y devuelve la respuesta como JSON. */
    private JSONObject entrar(String email) throws JSONException {
        Respuesta r = post("/usuario/loguear", login(email, CLAVE_DE_PRUEBA));
        assertThat(r.estado()).isEqualTo(200);
        return new JSONObject(r.cuerpo());
    }

    private int sesionesActivas() {
        return contar("SELECT COUNT(*) FROM SESIONES WHERE FECHAHORAANULACION IS NULL");
    }

    @Nested
    class Login {

        @Test
        void correcto() throws JSONException {
            token = null;
            JSONObject tokens = entrar("duenio@agencia1.test");

            token = tokens.getString("tokenAcceso");
            assertThat(get(RUTA_PROTEGIDA).estado()).isEqualTo(200);

            Instant venceAcceso = Instant.parse(tokens.getString("venceAcceso"));
            Instant venceSesion = Instant.parse(tokens.getString("venceSesion"));
            assertThat(Duration.between(Instant.now(), venceAcceso)).isBetween(Duration.ofMinutes(29), Duration.ofMinutes(30));
            assertThat(Duration.between(Instant.now(), venceSesion)).isBetween(Duration.ofDays(89), Duration.ofDays(90));
            // Se guarda el hash del token de renovación, nunca el token.
            String tokenRenovacion = tokens.getString("tokenRenovacion");
            assertThat(contar("SELECT COUNT(*) FROM SESIONES WHERE HASHTOKEN = ?", tokenRenovacion)).isZero();
            assertThat(sesionesActivas()).isEqualTo(1);
        }

        @Test
        void emailConMayusculasYEspacios() throws JSONException {
            token = null;
            entrar("  Duenio@Agencia1.TEST ");
        }

        @Test
        void claveIncorrectaYEmailInexistenteRespondenIgual() throws JSONException {
            token = null;
            problema(post("/usuario/loguear", login("duenio@agencia1.test", "otra-clave")),
                    401, "No autenticado", "Email o contraseña incorrectos.", "/usuario/loguear");
            problema(post("/usuario/loguear", login("nadie@agencia1.test", CLAVE_DE_PRUEBA)),
                    401, "No autenticado", "Email o contraseña incorrectos.", "/usuario/loguear");
            assertThat(contar("SELECT COUNT(*) FROM SESIONES")).isZero();
        }

        @Test
        void sinDatos() throws JSONException {
            token = null;
            problema(post("/usuario/loguear", "{}"),
                    401, "No autenticado", "Email o contraseña incorrectos.", "/usuario/loguear");
        }
    }

    @Nested
    class TokenDeAcceso {

        private final SecretKey claveDeLosTests = Keys.hmacShaKeyFor(Decoders.BASE64.decode(CLAVE_JWT));

        private void rechazado(String detalle) throws JSONException {
            problema(get(RUTA_PROTEGIDA), 401, "No autenticado", detalle, RUTA_PROTEGIDA);
        }

        @Test
        void sinToken() throws JSONException {
            token = null;
            rechazado("Falta el token de acceso.");
        }

        @Test
        void tokenManipulado() throws JSONException {
            // Cambia el rol en el contenido sin volver a firmar.
            String[] partes = tokenDe(CHOFER_1).split("\\.");
            String contenido = new String(java.util.Base64.getUrlDecoder().decode(partes[1]))
                    .replace("CHOFER", "OWNER");
            token = partes[0] + "." + java.util.Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(contenido.getBytes()) + "." + partes[2];
            rechazado("El token de acceso no es válido o venció.");
        }

        @Test
        void firmadoConOtraClave() throws JSONException {
            SecretKey otra = Keys.hmacShaKeyFor(new byte[47]);
            token = Jwts.builder().subject("1").claim("sistema", 1).claim("rol", "OWNER")
                    .expiration(Date.from(Instant.now().plusSeconds(600))).signWith(otra).compact();
            rechazado("El token de acceso no es válido o venció.");
        }

        @Test
        void vencido() throws JSONException {
            token = Jwts.builder().subject("1").claim("sistema", 1).claim("rol", "OWNER")
                    .expiration(Date.from(Instant.now().minusSeconds(60))).signWith(claveDeLosTests).compact();
            rechazado("El token de acceso no es válido o venció.");
        }

        @Test
        void sinFirma() throws JSONException {
            token = Jwts.builder().subject("1").claim("sistema", 1).claim("rol", "OWNER")
                    .expiration(Date.from(Instant.now().plusSeconds(600))).compact();
            rechazado("El token de acceso no es válido o venció.");
        }

        @Test
        void basura() throws JSONException {
            token = "no-es-un-token";
            rechazado("El token de acceso no es válido o venció.");
        }

        /** Las rutas públicas funcionan aunque llegue un token inválido. */
        @Test
        void loginConTokenInvalido() throws JSONException {
            token = "no-es-un-token";
            entrar("duenio@agencia1.test");
        }
    }

    @Nested
    class Renovacion {

        @Test
        void renuevaRotaYConservaElVencimiento() throws JSONException {
            token = null;
            JSONObject primero = entrar("chofer@agencia1.test");

            Respuesta r = post("/usuario/renovar", renovacion(primero.getString("tokenRenovacion")));

            assertThat(r.estado()).isEqualTo(200);
            JSONObject segundo = new JSONObject(r.cuerpo());
            assertThat(segundo.getString("tokenRenovacion")).isNotEqualTo(primero.getString("tokenRenovacion"));
            assertThat(segundo.getString("venceSesion")).isEqualTo(primero.getString("venceSesion"));
            assertThat(sesionesActivas()).isEqualTo(1);
            token = segundo.getString("tokenAcceso");
            // Es un chofer: prueba el token nuevo con su propia ficha.
            assertThat(get("/chofer/getporid/1").estado()).isEqualTo(200);
        }

        @Test
        void reusarUnTokenYaUsadoCierraTodasLasSesiones() throws JSONException {
            token = null;
            JSONObject primero = entrar("admin@agencia1.test");
            JSONObject otraSesion = entrar("admin@agencia1.test");
            Respuesta renovada = post("/usuario/renovar", renovacion(primero.getString("tokenRenovacion")));
            String vigente = new JSONObject(renovada.cuerpo()).getString("tokenRenovacion");

            Respuesta reuso = post("/usuario/renovar", renovacion(primero.getString("tokenRenovacion")));

            problema(reuso, 401, "No autenticado",
                    "La sesión no es válida o venció. Hay que volver a iniciar sesión.", "/usuario/renovar");
            assertThat(sesionesActivas()).isZero();
            assertThat(post("/usuario/renovar", renovacion(vigente)).estado()).isEqualTo(401);
            assertThat(post("/usuario/renovar", renovacion(otraSesion.getString("tokenRenovacion"))).estado())
                    .isEqualTo(401);
        }

        @Test
        void sesionVencida() throws JSONException {
            token = null;
            JSONObject tokens = entrar("duenio@agencia1.test");
            jdbc.update("UPDATE SESIONES SET FECHAHORAVENCIMIENTO = '2000-01-01 00:00:00'");

            assertThat(post("/usuario/renovar", renovacion(tokens.getString("tokenRenovacion"))).estado())
                    .isEqualTo(401);
        }

        @Test
        void tokenDesconocido() throws JSONException {
            token = null;
            problema(post("/usuario/renovar", renovacion("inventado")), 401, "No autenticado",
                    "La sesión no es válida o venció. Hay que volver a iniciar sesión.", "/usuario/renovar");
        }
    }

    @Nested
    class Salir {

        @Test
        void cierraLaSesion() throws JSONException {
            token = null;
            JSONObject tokens = entrar("duenio@agencia1.test");
            token = tokens.getString("tokenAcceso");

            Respuesta r = post("/usuario/salir", renovacion(tokens.getString("tokenRenovacion")));

            assertThat(r).isEqualTo(new Respuesta(204, ""));
            assertThat(post("/usuario/renovar", renovacion(tokens.getString("tokenRenovacion"))).estado())
                    .isEqualTo(401);
        }

        @Test
        void noCierraLaSesionDeOtroUsuario() throws JSONException {
            token = null;
            JSONObject delAdmin = entrar("admin@agencia1.test");
            token = tokenDe(DUENIO_1);

            assertThat(post("/usuario/salir", renovacion(delAdmin.getString("tokenRenovacion"))).estado())
                    .isEqualTo(204);
            assertThat(sesionesActivas()).isEqualTo(1);
        }

        @Test
        void sinToken() {
            token = null;
            assertThat(post("/usuario/salir", renovacion("x")).estado()).isEqualTo(401);
        }
    }

    @Nested
    class Registro {

        private static String usuario(String email, String clave, String rol, Integer idChofer) {
            return """
                    {"email": "%s", "contrasenia": "%s", "rol": "%s", "idChofer": %s}"""
                    .formatted(email, clave, rol, idChofer);
        }

        private Respuesta registrar(String json) {
            return post("/usuario/registrar", json);
        }

        @Test
        void elDuenioCreaUnAdminEnSuAgencia() throws JSONException {
            // El idsistema del cuerpo se ignora: la agencia sale del token.
            Respuesta r = registrar("""
                    {"email": "Nuevo.Admin@Agencia1.test", "contrasenia": "Clave123", "rol": "admin",
                     "idsistema": {"id": 2}}""");

            assertThat(r).isEqualTo(new Respuesta(201, ""));
            assertThat(jdbc.queryForMap("SELECT M.ROL, M.IDSISTEMA, M.CHOFER FROM USUARIOS U JOIN MEMBRESIAS M ON M.USUARIO = U.IDUSUARIO WHERE U.EMAIL = 'nuevo.admin@agencia1.test'"))
                    .containsEntry("ROL", 2).containsEntry("IDSISTEMA", 1).containsEntry("CHOFER", null);
            token = null;
            assertThat(post("/usuario/loguear", login("nuevo.admin@agencia1.test", "Clave123")).estado())
                    .isEqualTo(200);
        }

        @Test
        void elDuenioCreaUnChoferConSuFicha() {
            Respuesta r = registrar(usuario("maria@agencia1.test", "Clave123", "CHOFER", 2));

            assertThat(r.estado()).isEqualTo(201);
            assertThat(contar("SELECT M.CHOFER FROM USUARIOS U JOIN MEMBRESIAS M ON M.USUARIO = U.IDUSUARIO WHERE U.EMAIL = 'maria@agencia1.test'")).isEqualTo(2);
        }

        @Test
        void unAdminNoPuedeRegistrar() throws JSONException {
            token = tokenDe(ADMIN_1);
            problema(registrar(usuario("x@agencia1.test", "Clave123", "ADMIN", null)),
                    403, "Acceso denegado", "No tiene permiso para esta operación.", "/usuario/registrar");
        }

        @Test
        void unChoferNoPuedeRegistrar() {
            token = tokenDe(CHOFER_1);
            assertThat(registrar(usuario("x@agencia1.test", "Clave123", "ADMIN", null)).estado()).isEqualTo(403);
        }

        @Test
        void sinTokenNoSePuedeRegistrar() {
            token = null;
            assertThat(registrar(usuario("x@agencia1.test", "Clave123", "OWNER", null)).estado()).isEqualTo(401);
            assertThat(contar("SELECT COUNT(*) FROM USUARIOS")).isEqualTo(4);
        }

        @Test
        void noSeCreaOtroDuenio() throws JSONException {
            problema(registrar(usuario("x@agencia1.test", "Clave123", "OWNER", null)), 400, "Pedido inválido",
                    "Cada agencia tiene un solo dueño: solo se crean usuarios ADMIN o CHOFER.", "/usuario/registrar");
        }

        @Test
        void rolInvalido() {
            assertThat(registrar(usuario("x@agencia1.test", "Clave123", "JEFE", null)).estado()).isEqualTo(400);
        }

        @Test
        void choferSinFicha() {
            assertThat(registrar(usuario("x@agencia1.test", "Clave123", "CHOFER", null)).estado()).isEqualTo(400);
        }

        @Test
        void fichaDeOtraAgencia() throws JSONException {
            jdbc.update("UPDATE CHOFERES SET IDSISTEMA = 2 WHERE IDCHOFER = 3");

            problema(registrar(usuario("x@agencia1.test", "Clave123", "CHOFER", 3)), 400, "Pedido inválido",
                    "No existe el chofer 3 en esta agencia.", "/usuario/registrar");
        }

        @Test
        void fichaQueYaTieneUsuario() {
            assertThat(registrar(usuario("x@agencia1.test", "Clave123", "CHOFER", 1)).estado()).isEqualTo(409);
        }

        @Test
        void emailDeOtraAgencia() throws JSONException {
            problema(registrar(usuario("duenio@agencia2.test", "Clave123", "ADMIN", null)), 409, "Conflicto",
                    "Ya existe un usuario con ese email.", "/usuario/registrar");
        }

        @Test
        void claveCorta() throws JSONException {
            problema(registrar(usuario("x@agencia1.test", "Corta12", "ADMIN", null)), 400, "Pedido inválido",
                    "La contraseña tiene que tener al menos 8 caracteres.", "/usuario/registrar");
        }

        @Test
        void emailInvalido() {
            assertThat(registrar(usuario("sin-arroba", "Clave123", "ADMIN", null)).estado()).isEqualTo(400);
            assertThat(contar("SELECT COUNT(*) FROM USUARIOS")).isEqualTo(4);
        }
    }
}

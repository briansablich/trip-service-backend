package com.tripservice.tripservice;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fase 3, paso 3a: datos del viaje, pagador y alta rápida (D32), y todo en horario de
 * Argentina (D31). Datos: db/04-datos-prueba.sql más datos/agencia2.sql (empresa 3 y
 * cliente 6 son de la agencia 2).
 */
@Sql(scripts = {
        "classpath:datos/limpiar.sql",
        "file:db/04-datos-prueba.sql",
        "classpath:datos/agencia2.sql",
        "classpath:datos/restaurar-hora.sql"
}, config = @SqlConfig(encoding = "UTF-8"))
class ViajeDatosTests extends PruebaApi {

    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");

    /** Lo mínimo del alta rápida; {@code %s} agrega o reemplaza campos. */
    private static final String MINIMO = """
            {"cliente": {"id": 3}, "clientePagador": {"id": 3}, "fecha": "2030-01-15",
             "horaBusqueda": "22:30", "zonaOrigen": "Morón", "zonaDestino": "Centro"%s}""";

    private Map<String, Object> ultimoViaje() {
        return jdbc.queryForMap("SELECT * FROM VIAJES ORDER BY IDVIAJE DESC LIMIT 1");
    }

    private void datoInvalido(Respuesta r, String detalle) throws JSONException {
        assertThat(r.estado()).isEqualTo(400);
        assertThat(new JSONObject(r.cuerpo()).getString("detail")).isEqualTo(detalle);
    }

    @Nested
    class AltaRapida {

        /** Sin importe, comisión, medio de pago, chofer ni domicilios (V16). */
        @Test
        void conLoMinimoSeCreaSinAsignar() {
            Respuesta r = post("/viaje/guardar", MINIMO.formatted(""));

            assertThat(r).isEqualTo(new Respuesta(201, "true"));
            Map<String, Object> viaje = ultimoViaje();
            assertThat(viaje.get("ESTADO")).isEqualTo("SIN_ASIGNAR");
            assertThat(viaje.get("CLIENTEPAGADOR")).isEqualTo(3L);
            assertThat(viaje.get("EMPRESAPAGADORA")).isNull();
            assertThat(viaje.get("IMPORTE")).isNull();
            assertThat(viaje.get("COMISION")).isNull();
            assertThat(viaje.get("MEDIODEPAGO")).isNull();
            assertThat(viaje.get("CHOFER")).isNull();
            assertThat(viaje.get("HORALLEGADA")).isNull();
            assertThat(viaje.get("FECHA").toString()).isEqualTo("2030-01-15");
            assertThat(viaje.get("HORABUSQUEDA").toString()).startsWith("22:30");
        }

        @Test
        void sinDatosMinimosResponde400ConLoQueFalta() throws JSONException {
            Respuesta r = post("/viaje/guardar", "{\"zonaOrigen\": \" \"}");

            datoInvalido(r, "Faltan datos del viaje: cliente, fecha, horaBusqueda, zonaOrigen o dirección de origen, "
                    + "zonaDestino o dirección de destino, empresaPagadora o clientePagador.");
            assertThat(contar("SELECT COUNT(*) FROM VIAJES")).isEqualTo(19);
        }

        /** Con las direcciones no hacen falta las zonas: orden 1 es el origen, el último el destino. */
        @Test
        void conDireccionesEnVezDeZonasSeCreaYGuardaLasDirecciones() {
            Respuesta r = post("/viaje/guardar", """
                    {"cliente": {"id": 3}, "clientePagador": {"id": 3}, "fecha": "2030-01-15",
                     "horaBusqueda": "22:30", "domiciliosxviajes": [
                        {"id": {"orden": 1}, "domicilio": {"id": 6}},
                        {"id": {"orden": 2}, "domicilio": {"id": 4}}]}""");

            assertThat(r).isEqualTo(new Respuesta(201, "true"));
            Long id = ((Number) ultimoViaje().get("IDVIAJE")).longValue();
            assertThat(jdbc.queryForList(
                    "SELECT CONCAT(ORDEN, '-', DOMICILIO) FROM DOMICILIOSXVIAJE WHERE VIAJE = ? ORDER BY ORDEN",
                    String.class, id)).containsExactly("1-6", "2-4");
        }

        @Test
        void unaZonaYUnaDireccionAlcanzan() {
            Respuesta r = post("/viaje/guardar", """
                    {"cliente": {"id": 3}, "clientePagador": {"id": 3}, "fecha": "2030-01-15",
                     "horaBusqueda": "22:30", "zonaOrigen": "Morón", "domiciliosxviajes": [
                        {"id": {"orden": 2}, "domicilio": {"id": 4}}]}""");

            assertThat(r).isEqualTo(new Respuesta(201, "true"));
        }

        /** Una sola dirección (orden 1) es el origen: el destino sigue faltando. */
        @Test
        void conUnaSolaDireccionFaltaElDestino() throws JSONException {
            Respuesta r = post("/viaje/guardar", """
                    {"cliente": {"id": 3}, "clientePagador": {"id": 3}, "fecha": "2030-01-15",
                     "horaBusqueda": "22:30", "domiciliosxviajes": [
                        {"id": {"orden": 1}, "domicilio": {"id": 6}}]}""");

            datoInvalido(r, "Faltan datos del viaje: zonaDestino o dirección de destino.");
        }

        @Test
        void unaDireccionSinOrdenResponde400() throws JSONException {
            Respuesta r = post("/viaje/guardar", MINIMO.formatted(
                    ", \"domiciliosxviajes\": [{\"domicilio\": {\"id\": 6}}]"));

            datoInvalido(r, "Cada dirección del viaje lleva su orden: 1 es el origen.");
        }

        @Test
        void conDosPagadoresResponde400() throws JSONException {
            Respuesta r = post("/viaje/guardar", MINIMO.formatted(", \"empresaPagadora\": {\"id\": 1}"));

            datoInvalido(r, "El viaje lo paga una empresa o un cliente, no los dos.");
        }

        @Test
        void conUnaEmpresaPagadoraDeOtraAgenciaResponde400() throws JSONException {
            Respuesta r = post("/viaje/guardar", """
                    {"cliente": {"id": 3}, "empresaPagadora": {"id": 3}, "fecha": "2030-01-15",
                     "horaBusqueda": "22:30", "zonaOrigen": "Morón", "zonaDestino": "Centro"}""");

            datoInvalido(r, "No existe la empresa 3 en esta agencia.");
        }

        @Test
        void conUnClientePagadorDeOtraAgenciaResponde400() throws JSONException {
            Respuesta r = post("/viaje/guardar", """
                    {"cliente": {"id": 3}, "clientePagador": {"id": 6}, "fecha": "2030-01-15",
                     "horaBusqueda": "22:30", "zonaOrigen": "Morón", "zonaDestino": "Centro"}""");

            datoInvalido(r, "No existe el cliente 6 en esta agencia.");
        }

        @Test
        void unTipoOMedioDePagoQueNoExisteResponde400() {
            Respuesta r = post("/viaje/guardar", MINIMO.formatted(", \"mediodepago\": \"CHEQUE\""));

            assertThat(r.estado()).isEqualTo(400);
        }
    }

    @Nested
    class Edicion {

        @Test
        void seCompletanLosDatosDespues() throws JSONException {
            post("/viaje/guardar", MINIMO.formatted(""));
            long id = ((Number) ultimoViaje().get("IDVIAJE")).longValue();
            JSONObject viaje = new JSONObject(get("/viaje/getporid/" + id).cuerpo());
            viaje.put("domiciliosxviajes", new org.json.JSONArray("""
                    [{"id": {"orden": 1}, "domicilio": {"id": 6}}, {"id": {"orden": 2}, "domicilio": {"id": 4}}]"""));
            viaje.put("horaLlegada", "23:15").put("importe", 151000).put("comision", 30200)
                    .put("mediodepago", "CUENTA_CORRIENTE").put("tipoviaje", "RESERVA")
                    .put("observaciones", "Parada previa en el laboratorio")
                    .put("zonaDestino", "Palermo").put("horaBusqueda", "21:00");

            Respuesta r = post("/viaje/guardar", viaje.toString());

            assertThat(r.estado()).isEqualTo(201);
            JSONObject guardado = new JSONObject(get("/viaje/getporid/" + id).cuerpo());
            assertThat(guardado.getString("horaBusqueda")).isEqualTo("21:00:00");
            assertThat(guardado.getString("horaLlegada")).isEqualTo("23:15:00");
            assertThat(guardado.getString("zonaDestino")).isEqualTo("Palermo");
            assertThat(guardado.getString("mediodepago")).isEqualTo("CUENTA_CORRIENTE");
            assertThat(guardado.getString("observaciones")).isEqualTo("Parada previa en el laboratorio");
            assertThat(guardado.getJSONObject("clientePagador").getInt("id")).isEqualTo(3);
            assertThat(guardado.isNull("empresaPagadora")).isTrue();
            assertThat(contar("SELECT COUNT(*) FROM DOMICILIOSXVIAJE WHERE VIAJE = ?", id)).isEqualTo(2);

            // Al editar otra vez, las direcciones se reemplazan.
            guardado.put("domiciliosxviajes", new org.json.JSONArray("""
                    [{"id": {"orden": 1}, "domicilio": {"id": 5}}]"""));
            assertThat(post("/viaje/guardar", guardado.toString()).estado()).isEqualTo(201);
            assertThat(jdbc.queryForList("SELECT DOMICILIO FROM DOMICILIOSXVIAJE WHERE VIAJE = ?", Long.class, id))
                    .containsExactly(5L);
        }
    }

    @Nested
    class Consultas {

        /** V13: un viaje de las 22:30 de Argentina es de ese día, no del siguiente. */
        @Test
        void elFiltroPorDiaUsaElDiaDeArgentina() throws JSONException {
            post("/viaje/guardar", MINIMO.formatted(""));

            assertThat(new JSONObject(get("/viaje/getenfecha/2030-01-15").cuerpo()).getInt("totalElements"))
                    .isEqualTo(1);
            assertThat(new JSONObject(get("/viaje/getenfecha/2030-01-16").cuerpo()).getInt("totalElements"))
                    .isZero();
            assertThat(new JSONObject(get("/viaje/getentrefecha/2030-01-14/2030-01-15").cuerpo())
                    .getInt("totalElements")).isEqualTo(1);
        }

        /** V9: los viajes de una empresa son los que paga ella, no los de sus pasajeros. */
        @Test
        void losViajesDeUnaEmpresaSonLosQuePaga() throws JSONException {
            int antes = new JSONObject(get("/viaje/getpageporidempresa/1").cuerpo()).getInt("totalElements");
            // El cliente 1 es de la empresa 1, pero este viaje lo paga él.
            post("/viaje/guardar", """
                    {"cliente": {"id": 1}, "clientePagador": {"id": 1}, "fecha": "2030-01-15",
                     "horaBusqueda": "10:00", "zonaOrigen": "Morón", "zonaDestino": "Centro"}""");

            assertThat(new JSONObject(get("/viaje/getpageporidempresa/1").cuerpo()).getInt("totalElements"))
                    .isEqualTo(antes);
        }
    }

    /** D31: la base, lo que guarda la aplicación y las respuestas, en horario de Argentina. */
    @Nested
    class HorarioDeArgentina {

        private LocalDateTime ahoraEnArgentina() {
            return LocalDateTime.now(ARGENTINA);
        }

        private void cercaDeAhora(Object guardado) {
            LocalDateTime valor = guardado instanceof java.sql.Timestamp t ? t.toLocalDateTime() : (LocalDateTime) guardado;
            assertThat(Duration.between(valor, ahoraEnArgentina()).abs()).isLessThan(Duration.ofMinutes(2));
        }

        @Test
        void now_DeLaBaseEsLaHoraArgentina() {
            cercaDeAhora(jdbc.queryForObject("SELECT NOW()", java.sql.Timestamp.class));
        }

        @Test
        void laFechaDeCreacionDeUnViajeEsLaHoraArgentina() {
            post("/viaje/guardar", MINIMO.formatted(""));

            cercaDeAhora(ultimoViaje().get("FECHAHORACREACION"));
        }

        @Test
        void lasSesionesSeGuardanEnHoraArgentinaYLosVencimientosSalenConSuHuso() throws JSONException {
            token = null;
            JSONObject tokens = new JSONObject(post("/usuario/loguear", """
                    {"email": "duenio@agencia1.test", "contrasenia": "%s"}""".formatted(CLAVE_DE_PRUEBA)).cuerpo());

            assertThat(tokens.getString("venceAcceso")).endsWith("-03:00");
            assertThat(tokens.getString("venceSesion")).endsWith("-03:00");
            OffsetDateTime venceAcceso = OffsetDateTime.parse(tokens.getString("venceAcceso"));
            assertThat(Duration.between(OffsetDateTime.now(), venceAcceso)).isBetween(
                    Duration.ofMinutes(29), Duration.ofMinutes(30));
            cercaDeAhora(jdbc.queryForObject(
                    "SELECT FECHAHORACREACION FROM SESIONES ORDER BY IDSESION DESC LIMIT 1", java.sql.Timestamp.class));
        }
    }
}

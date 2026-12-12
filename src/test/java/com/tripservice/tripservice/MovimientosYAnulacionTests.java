package com.tripservice.tripservice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fase 3, paso 4b: movimientos manuales y anulación de rendiciones (D38). Datos:
 * db/04-datos-prueba.sql. Saldo del chofer 1: -735 (viajes 10, 13 y 15; el 5, incompleto).
 * La rendición 1 es del chofer 1 con los viajes 1, 2 y 4: anulada, vuelven el 2 (-300,05)
 * y el 4 (-150); el 1 está ASIGNADO y no entra en el saldo.
 */
class MovimientosYAnulacionTests extends PruebaApi {

    private Respuesta movimiento(int chofer, String json) {
        return post("/choferes/" + chofer + "/movimientos", json);
    }

    private long nuevoMovimiento(int chofer, String tipo, String importe, String motivo) throws JSONException {
        Respuesta r = movimiento(chofer, """
                {"tipo": "%s", "importe": %s, "motivo": "%s"}""".formatted(tipo, importe, motivo));
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
        return new JSONObject(r.cuerpo()).getLong("id");
    }

    private JSONObject saldo(int chofer) throws JSONException {
        Respuesta r = get("/choferes/" + chofer + "/saldo");
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
        return new JSONObject(r.cuerpo());
    }

    private static BigDecimal decimal(JSONObject objeto, String clave) throws JSONException {
        return new BigDecimal(objeto.get(clave).toString());
    }

    private static List<Long> ids(JSONArray lista, String clave) throws JSONException {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < lista.length(); i++) ids.add(lista.getJSONObject(i).getLong(clave));
        return ids;
    }

    private Respuesta anular(long rendicion, String motivo) {
        return put("/rendiciones/" + rendicion + "/estado", """
                {"estado": "ANULADA", "motivo": "%s"}""".formatted(motivo));
    }

    private void datoInvalido(Respuesta r, String detalle) throws JSONException {
        assertThat(r.estado()).isEqualTo(400);
        assertThat(new JSONObject(r.cuerpo()).getString("detail")).isEqualTo(detalle);
    }

    @Nested
    class Movimientos {

        /** Q12: el saldo del cuaderno se carga como un movimiento. */
        @Test
        void unSaldoInicialSumaAlSaldo() throws JSONException {
            Respuesta r = movimiento(1, """
                    {"tipo": "SALDO_INICIAL", "importe": 5000, "motivo": "Saldo del cuaderno"}""");

            assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
            JSONObject creado = new JSONObject(r.cuerpo());
            assertThat(creado.isNull("fecha")).isFalse();
            assertThat(creado.getJSONObject("autor").getInt("id")).isEqualTo(1);

            JSONObject saldo = saldo(1);
            assertThat(decimal(saldo, "saldo")).isEqualByComparingTo("4265");
            assertThat(ids(saldo.getJSONArray("movimientos"), "id")).containsExactly(creado.getLong("id"));
        }

        /** La agencia le adelanta 1.000 al chofer: le debe 1.000 menos. */
        @Test
        void unPagoACuentaDeLaAgenciaResta() throws JSONException {
            nuevoMovimiento(2, "PAGO_A_CUENTA", "-1000", "Adelanto");

            assertThat(decimal(saldo(2), "saldo")).isEqualByComparingTo("1139.95");
        }

        @Test
        void unAjustePuedeReferirseAUnViajeDelChofer() throws JSONException {
            Respuesta r = movimiento(1, """
                    {"tipo": "AJUSTE", "importe": 100, "motivo": "Peaje", "viaje": 13, "fecha": "2026-06-10"}""");

            assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
            Map<String, Object> guardado = jdbc.queryForMap("SELECT * FROM MOVIMIENTOS");
            assertThat(((Number) guardado.get("VIAJE")).longValue()).isEqualTo(13L);
            assertThat(guardado.get("FECHA").toString()).isEqualTo("2026-06-10");
            assertThat(guardado.get("TIPO")).isEqualTo("AJUSTE");
        }

        @Test
        void loQueFaltaResponde400() throws JSONException {
            datoInvalido(movimiento(1, "{\"importe\": 100, \"motivo\": \"x\"}"), "Falta el tipo de movimiento.");
            datoInvalido(movimiento(1, "{\"tipo\": \"AJUSTE\", \"motivo\": \"x\"}"), "Falta el importe del movimiento.");
            datoInvalido(movimiento(1, "{\"tipo\": \"AJUSTE\", \"importe\": 0, \"motivo\": \"x\"}"),
                    "El importe del movimiento no puede ser 0.");
            datoInvalido(movimiento(1, "{\"tipo\": \"AJUSTE\", \"importe\": 10, \"motivo\": \" \"}"),
                    "Falta el motivo del movimiento.");
            assertThat(contar("SELECT COUNT(*) FROM MOVIMIENTOS")).isZero();
        }

        @Test
        void unViajeSinTramosDelChoferResponde400() throws JSONException {
            datoInvalido(movimiento(1, "{\"tipo\": \"AJUSTE\", \"importe\": 10, \"motivo\": \"x\", \"viaje\": 6}"),
                    "El viaje 6 no tiene tramos del chofer 1.");
        }

        @Test
        void unChoferQueNoExisteResponde404() {
            assertThat(movimiento(9999, "{\"tipo\": \"AJUSTE\", \"importe\": 10, \"motivo\": \"x\"}").estado())
                    .isEqualTo(404);
        }

        /** Como las rendiciones, solo el dueño (D38). */
        @Test
        void soloElDuenio() {
            String json = "{\"tipo\": \"AJUSTE\", \"importe\": 10, \"motivo\": \"x\"}";
            token = tokenDe(ADMIN_1);
            assertThat(movimiento(1, json).estado()).isEqualTo(403);
            token = tokenDe(CHOFER_1);
            assertThat(movimiento(1, json).estado()).isEqualTo(403);
        }

        @Test
        void elChoferVeSusMovimientosEnElSaldo() throws JSONException {
            nuevoMovimiento(1, "AJUSTE", "50", "Peaje");
            token = tokenDe(CHOFER_1);

            assertThat(saldo(1).getJSONArray("movimientos").length()).isEqualTo(1);
        }
    }

    @Nested
    class RendicionConMovimientos {

        @Test
        void elTotalSumaViajesYMovimientos() throws JSONException {
            long id = nuevoMovimiento(1, "SALDO_INICIAL", "5000", "Saldo del cuaderno");

            Respuesta r = post("/rendiciones", """
                    {"chofer": {"id": 1}, "viajes": [10], "movimientos": [%d]}""".formatted(id));

            assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
            JSONObject rendicion = new JSONObject(r.cuerpo());
            assertThat(decimal(rendicion, "totalrendido")).isEqualByComparingTo("4905");
            assertThat(rendicion.getJSONArray("movimientosIds").getLong(0)).isEqualTo(id);
            assertThat(saldo(1).getJSONArray("movimientos").length()).isZero();
        }

        /** Una rendición sin viajes, solo con un pago a cuenta, para compensar (Q15). */
        @Test
        void soloConMovimientos() throws JSONException {
            long id = nuevoMovimiento(2, "PAGO_A_CUENTA", "-1000", "Adelanto");

            Respuesta r = post("/rendiciones", """
                    {"chofer": {"id": 2}, "movimientos": [%d]}""".formatted(id));

            assertThat(decimal(new JSONObject(r.cuerpo()), "totalrendido")).isEqualByComparingTo("-1000");
        }

        @Test
        void unMovimientoDeOtroChoferResponde400() throws JSONException {
            long id = nuevoMovimiento(2, "AJUSTE", "10", "x");

            datoInvalido(post("/rendiciones", "{\"chofer\": {\"id\": 1}, \"movimientos\": [%d]}".formatted(id)),
                    "El movimiento " + id + " es de otro chofer.");
        }

        @Test
        void unMovimientoYaRendidoResponde400() throws JSONException {
            long id = nuevoMovimiento(1, "AJUSTE", "10", "x");
            post("/rendiciones", "{\"chofer\": {\"id\": 1}, \"movimientos\": [%d]}".formatted(id));

            datoInvalido(post("/rendiciones", "{\"chofer\": {\"id\": 1}, \"movimientos\": [%d]}".formatted(id)),
                    "El movimiento " + id + " ya está rendido.");
        }

        @Test
        void unMovimientoQueNoExisteResponde400() throws JSONException {
            datoInvalido(post("/rendiciones", "{\"chofer\": {\"id\": 1}, \"movimientos\": [9999]}"),
                    "No existe el movimiento 9999 en esta agencia.");
        }
    }

    /** Q14: una rendición no se edita; se anula y lo rendido vuelve a quedar pendiente. */
    @Nested
    class Anulacion {

        @Test
        void susViajesVuelvenAlSaldo() throws JSONException {
            Respuesta r = anular(1, "Se cargó mal");

            assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
            JSONObject rendicion = new JSONObject(r.cuerpo());
            assertThat(rendicion.getString("estado")).isEqualTo("ANULADA");
            assertThat(rendicion.getString("motivoAnulacion")).isEqualTo("Se cargó mal");
            assertThat(rendicion.getJSONObject("autorAnulacion").getInt("id")).isEqualTo(1);
            assertThat(rendicion.isNull("fechaAnulacion")).isFalse();
            assertThat(rendicion.getJSONArray("viajesIds").length()).isEqualTo(3);

            JSONObject saldo = saldo(1);
            assertThat(decimal(saldo, "saldo")).isEqualByComparingTo("-1185.05");
            assertThat(ids(saldo.getJSONArray("pendientes"), "viaje")).contains(2L, 4L);
        }

        @Test
        void loAnuladoSePuedeVolverARendir() throws JSONException {
            anular(1, "Se cargó mal");

            assertThat(new JSONObject(get("/viaje/getporid/2").cuerpo()).getBoolean("rendido")).isFalse();
            assertThat(post("/rendiciones", "{\"chofer\": {\"id\": 1}, \"viajes\": [2, 4]}").estado()).isEqualTo(201);
            assertThat(new JSONObject(get("/viaje/getporid/2").cuerpo()).getBoolean("rendido")).isTrue();
            assertThat(contar("SELECT COUNT(*) FROM RENDICIONXVIAJES WHERE VIAJE = 2")).isEqualTo(2);
        }

        @Test
        void susMovimientosVuelvenAlSaldo() throws JSONException {
            long id = nuevoMovimiento(1, "AJUSTE", "10", "x");
            JSONObject rendicion = new JSONObject(post("/rendiciones",
                    "{\"chofer\": {\"id\": 1}, \"movimientos\": [%d]}".formatted(id)).cuerpo());

            anular(rendicion.getLong("id"), "error");

            assertThat(ids(saldo(1).getJSONArray("movimientos"), "id")).containsExactly(id);
        }

        @Test
        void nadaSeBorra() throws JSONException {
            anular(1, "Se cargó mal");

            assertThat(contar("SELECT COUNT(*) FROM RENDICIONESXCHOFER")).isEqualTo(1);
            assertThat(contar("SELECT COUNT(*) FROM RENDICIONXVIAJES WHERE IDRENDICION = 1")).isEqualTo(3);
            assertThat(new JSONObject(get("/rendicionxchofer/getporid/1").cuerpo()).getString("estado"))
                    .isEqualTo("ANULADA");
        }

        @Test
        void dosVecesResponde400() throws JSONException {
            anular(1, "Se cargó mal");

            datoInvalido(anular(1, "otra vez"), "La rendición 1 ya está anulada.");
        }

        @Test
        void sinMotivoResponde400() throws JSONException {
            datoInvalido(anular(1, ""), "Falta el motivo de la anulación.");
        }

        @Test
        void soloSePuedeAnular() throws JSONException {
            datoInvalido(put("/rendiciones/1/estado", "{\"estado\": \"VIGENTE\", \"motivo\": \"x\"}"),
                    "Una rendición solo se puede anular: estado ANULADA.");
        }

        @Test
        void unaQueNoExisteResponde404() {
            assertThat(anular(9999, "x").estado()).isEqualTo(404);
        }

        /** Una rendición de otra agencia, como si no existiera. */
        @Test
        void unaDeOtraAgenciaResponde404() {
            token = tokenDe(DUENIO_2);

            assertThat(anular(1, "x").estado()).isEqualTo(404);
        }

        @Test
        void soloElDuenio() {
            token = tokenDe(ADMIN_1);

            assertThat(anular(1, "x").estado()).isEqualTo(403);
        }
    }
}

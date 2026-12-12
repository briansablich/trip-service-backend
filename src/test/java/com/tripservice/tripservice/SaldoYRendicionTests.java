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
 * Fase 3, paso 4a: saldo calculado y rendición por viaje y chofer (D35, D36). Datos:
 * db/04-datos-prueba.sql. Viajes que entran en el saldo (FINALIZADO o CANCELADO_CON_COSTO,
 * sin rendir para ese chofer):
 * <ul>
 *   <li>Chofer 1: 5 (sin factura ni quién cobra: incompleto), 10 (cobra él: -95), 13
 *       (factura él: -420), 15 (cobra él: -220). Saldo -735.</li>
 *   <li>Chofer 2: 6 (cobra él: -300,05), 11 (factura él: -350), 17 (cobra la agencia:
 *       3100 - 310 = 2790). Saldo 2139,95.</li>
 *   <li>Chofer 3: 12 (cobra él: -175). Saldo -175.</li>
 * </ul>
 */
class SaldoYRendicionTests extends PruebaApi {

    /** Un viaje finalizado que paga la empresa 1; {@code %s} agrega campos. */
    private static final String VIAJE = """
            {"cliente": {"id": 1}, "empresaPagadora": {"id": 1}, "fecha": "2030-01-15",
             "horaBusqueda": "10:00", "zonaOrigen": "Morón", "zonaDestino": "Centro", "estado": "FINALIZADO"%s}""";

    /** Ejemplo 1 de dominio.md: Berazategui–Centro, 151.000 con 30.200; factura el chofer 3. */
    private static final String BERAZATEGUI = """
            , "importe": 151000, "comision": 30200,
            "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
            "tramos": [{"orden": 1, "chofer": {"id": 3}}]""";

    /**
     * Ejemplo 2 de dominio.md: Morón–Centro ida y vuelta, 146.000 con 29.200. La ida la hace
     * el chofer 3 (A), que factura; la vuelta, el chofer 2 (B). {@code %s} agrega campos.
     */
    private static final String MORON_CENTRO = """
            , "importe": 146000, "comision": 29200,
            "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
            "tramos": [
              {"orden": 1, "chofer": {"id": 3}, "importe": 73000%s},
              {"orden": 2, "chofer": {"id": 2}, "importe": 73000%s}
            ]%s""";

    private long crearViaje(String campos) {
        Respuesta r = post("/viaje/guardar", VIAJE.formatted(campos));
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
        return jdbc.queryForObject("SELECT MAX(IDVIAJE) FROM VIAJES", Long.class);
    }

    private static String moronCentro(String comisionA, String comisionB, String mas) {
        return MORON_CENTRO.formatted(comisionA, comisionB, mas);
    }

    private JSONObject saldo(int chofer) throws JSONException {
        Respuesta r = get("/choferes/" + chofer + "/saldo");
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
        return new JSONObject(r.cuerpo());
    }

    private static BigDecimal decimal(JSONObject objeto, String clave) throws JSONException {
        return new BigDecimal(objeto.get(clave).toString());
    }

    /** El movimiento del viaje en el saldo del chofer, o null si no está pendiente. */
    private JSONObject movimiento(int chofer, long viaje) throws JSONException {
        JSONArray pendientes = saldo(chofer).getJSONArray("pendientes");
        for (int i = 0; i < pendientes.length(); i++) {
            if (pendientes.getJSONObject(i).getLong("viaje") == viaje) return pendientes.getJSONObject(i);
        }
        return null;
    }

    private static List<Long> viajes(JSONObject saldo) throws JSONException {
        JSONArray pendientes = saldo.getJSONArray("pendientes");
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < pendientes.length(); i++) ids.add(pendientes.getJSONObject(i).getLong("viaje"));
        return ids;
    }

    private Respuesta rendir(int chofer, String viajes) {
        return post("/rendiciones", """
                {"chofer": {"id": %d}, "viajes": %s, "formaDePago": "EFECTIVO", "observaciones": "prueba"}"""
                .formatted(chofer, viajes));
    }

    private int rendiciones() {
        return contar("SELECT COUNT(*) FROM RENDICIONESXCHOFER");
    }

    private void datoInvalido(Respuesta r, String detalle) throws JSONException {
        assertThat(r.estado()).isEqualTo(400);
        assertThat(new JSONObject(r.cuerpo()).getString("detail")).isEqualTo(detalle);
        assertThat(rendiciones()).isEqualTo(1);
    }

    @Nested
    class Saldo {

        @Test
        void losDatosDePrueba() throws JSONException {
            JSONObject chofer1 = saldo(1);
            assertThat(decimal(chofer1, "saldo")).isEqualByComparingTo("-735");
            assertThat(viajes(chofer1)).containsExactly(5L, 10L, 13L, 15L);
            assertThat(decimal(saldo(2), "saldo")).isEqualByComparingTo("2139.95");
            assertThat(decimal(saldo(3), "saldo")).isEqualByComparingTo("-175");
        }

        /** Si no se indica quién cobra, cobra el que factura (D35). */
        @Test
        void ejemplo1_elChoferQueFacturaDebeLaComision() throws JSONException {
            long viaje = crearViaje(BERAZATEGUI);

            JSONObject movimiento = movimiento(3, viaje);
            assertThat(movimiento.getString("cobra")).isEqualTo("EL_CHOFER");
            assertThat(decimal(movimiento, "importe")).isEqualByComparingTo("-30200");
            assertThat(decimal(saldo(3), "saldo")).isEqualByComparingTo("-30375");
        }

        /** Cobrado o no por el pagador da igual: el movimiento es el mismo (Q13). */
        @Test
        void ejemplo1_yaCobradoEsElMismoMovimiento() throws JSONException {
            long viaje = crearViaje(BERAZATEGUI + """
                    , "cobrado": true, "fechaCobro": "2030-01-20\"""");

            assertThat(decimal(movimiento(3, viaje), "importe")).isEqualByComparingTo("-30200");
        }

        /** A cobra y debe toda la comisión; con la agencia, B no tiene movimiento (D6). */
        @Test
        void ejemplo2_compartidoCobraElQueFactura() throws JSONException {
            long viaje = crearViaje(moronCentro("", "", ""));

            assertThat(decimal(movimiento(3, viaje), "importe")).isEqualByComparingTo("-29200");
            JSONObject deB = movimiento(2, viaje);
            assertThat(deB.getString("cobra")).isEqualTo("OTRO_CHOFER");
            assertThat(decimal(deB, "importe")).isEqualByComparingTo("0");
        }

        /** Aunque la comisión esté repartida, el que cobra le debe toda a la agencia. */
        @Test
        void ejemplo2_conLaComisionRepartidaElQueCobraDebeToda() throws JSONException {
            long viaje = crearViaje(moronCentro(", \"comision\": 14600", ", \"comision\": 14600", ""));

            assertThat(decimal(movimiento(3, viaje), "importe")).isEqualByComparingTo("-29200");
            assertThat(decimal(movimiento(2, viaje), "importe")).isEqualByComparingTo("0");
        }

        /** Ejemplo 3: la empresa le paga a la agencia; el chofer anota 23.500 a su favor. */
        @Test
        void ejemplo3_cobraLaAgencia() throws JSONException {
            long viaje = crearViaje("""
                    , "zonaOrigen": "Paternal", "importe": 29375, "comision": 5875,
                    "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
                    "cobrador": "AGENCIA", "tramos": [{"orden": 1, "chofer": {"id": 3}}]""");

            JSONObject movimiento = movimiento(3, viaje);
            assertThat(movimiento.getString("cobra")).isEqualTo("AGENCIA");
            assertThat(decimal(movimiento, "importe")).isEqualByComparingTo("23500");
        }

        /** Si cobra la agencia, a cada chofer le debe su parte menos su comisión. */
        @Test
        void compartidoCobraLaAgencia() throws JSONException {
            long viaje = crearViaje(moronCentro("", "", ", \"cobrador\": \"AGENCIA\""));

            assertThat(decimal(movimiento(3, viaje), "importe")).isEqualByComparingTo("43800");
            assertThat(decimal(movimiento(2, viaje), "importe")).isEqualByComparingTo("73000");
        }

        @Test
        void soloEntranFinalizadosYCanceladosConCosto() throws JSONException {
            long asignado = crearViaje(BERAZATEGUI + ", \"estado\": \"ASIGNADO\"");
            long cancelado = crearViaje(BERAZATEGUI + ", \"estado\": \"CANCELADO\"");
            long conCosto = crearViaje(BERAZATEGUI + ", \"estado\": \"CANCELADO_CON_COSTO\"");

            assertThat(viajes(saldo(3))).contains(conCosto).doesNotContain(asignado, cancelado);
        }

        /** Un viaje al que le falta un dato figura, pero no suma al saldo. */
        @Test
        void unViajeIncompletoFiguraSinImporte() throws JSONException {
            JSONObject viaje5 = movimiento(1, 5);

            assertThat(viaje5.getString("falta")).isEqualTo("quién cobra el viaje");
            assertThat(viaje5.isNull("importe")).isTrue();
            assertThat(viaje5.isNull("cobra")).isTrue();
        }

        /** Factura y cobra la agencia sin repartir la comisión: falta la de cada tramo. */
        @Test
        void sinRepartirLaComisionFaltaLaDelTramo() throws JSONException {
            long viaje = crearViaje(moronCentro("", "", "")
                    .replace("\"emisorFactura\": \"CHOFER\", \"choferFactura\": {\"id\": 3}", "\"emisorFactura\": \"AGENCIA\""));

            assertThat(movimiento(3, viaje).getString("falta")).isEqualTo("la comisión de su tramo");
            assertThat(decimal(saldo(3), "saldo")).isEqualByComparingTo("-175");
        }

        @Test
        void elChoferVeSoloSuSaldo() throws JSONException {
            token = tokenDe(CHOFER_1);

            assertThat(decimal(saldo(1), "saldo")).isEqualByComparingTo("-735");
            assertThat(get("/choferes/2/saldo").estado()).isEqualTo(403);
        }

        @Test
        void unChoferQueNoExisteResponde404() {
            assertThat(get("/choferes/9999/saldo").estado()).isEqualTo(404);
        }
    }

    @Nested
    class Rendicion {

        /** El total lo calcula el sistema; el del pedido no cuenta (P2). */
        @Test
        void elTotalLoCalculaElSistema() throws JSONException {
            Respuesta r = post("/rendiciones", """
                    {"chofer": {"id": 1}, "viajes": [10, 13, 15], "totalrendido": 1,
                     "formaDePago": "TRANSFERENCIA", "observaciones": "semana"}""");

            assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
            JSONObject rendicion = new JSONObject(r.cuerpo());
            assertThat(decimal(rendicion, "totalrendido")).isEqualByComparingTo("-735");
            assertThat(rendicion.getString("formaDePago")).isEqualTo("TRANSFERENCIA");
            assertThat(rendicion.getJSONObject("autor").getInt("id")).isEqualTo(1);
            assertThat(rendicion.isNull("fecha")).isFalse();
            assertThat(rendicion.getJSONArray("viajesIds").length()).isEqualTo(3);

            Map<String, Object> guardada = jdbc.queryForMap(
                    "SELECT * FROM RENDICIONESXCHOFER WHERE IDRENDICION = ?", rendicion.getLong("id"));
            assertThat((BigDecimal) guardada.get("TOTALRENDIDO")).isEqualByComparingTo("-735");
            assertThat(guardada.get("AUTOR")).isEqualTo(1L);
            assertThat(guardada.get("FORMADEPAGO")).isEqualTo("TRANSFERENCIA");
            assertThat(jdbc.queryForObject("SELECT IMPORTE FROM RENDICIONXVIAJES WHERE VIAJE = 13 AND CHOFER = 1",
                    BigDecimal.class)).isEqualByComparingTo("-420");
        }

        /** Rendido, el viaje sale del saldo; queda solo el incompleto. */
        @Test
        void loRendidoSaleDelSaldo() throws JSONException {
            assertThat(rendir(1, "[10, 13, 15]").estado()).isEqualTo(201);

            JSONObject chofer1 = saldo(1);
            assertThat(decimal(chofer1, "saldo")).isEqualByComparingTo("0");
            assertThat(viajes(chofer1)).containsExactly(5L);
        }

        /** Una rendición sin viajes puede servir para compensar (Q15). */
        @Test
        void sinViajesSePuede() throws JSONException {
            Respuesta r = rendir(1, "[]");

            assertThat(r.estado()).isEqualTo(201);
            assertThat(decimal(new JSONObject(r.cuerpo()), "totalrendido")).isEqualByComparingTo("0");
        }

        /** Cada chofer rinde su parte de un viaje compartido (P5). */
        @Test
        void cadaChoferRindeSuParteDeUnViajeCompartido() throws JSONException {
            long viaje = crearViaje(moronCentro("", "", ", \"cobrador\": \"AGENCIA\""));

            assertThat(rendir(3, "[" + viaje + "]").estado()).isEqualTo(201);
            assertThat(new JSONObject(get("/viaje/getporid/" + viaje).cuerpo()).getBoolean("rendido")).isFalse();
            assertThat(movimiento(2, viaje)).isNotNull();

            Respuesta deB = rendir(2, "[" + viaje + "]");
            assertThat(decimal(new JSONObject(deB.cuerpo()), "totalrendido")).isEqualByComparingTo("73000");
            assertThat(new JSONObject(get("/viaje/getporid/" + viaje).cuerpo()).getBoolean("rendido")).isTrue();
        }

        /** El chofer ve rendido lo suyo aunque el otro chofer no haya rendido. */
        @Test
        void elChoferVeRendidaSuParte() throws JSONException {
            long viaje = crearViaje(moronCentro("", "", "").replace("{\"id\": 2}", "{\"id\": 1}"));
            rendir(1, "[" + viaje + "]");
            token = tokenDe(CHOFER_1);

            assertThat(new JSONObject(get("/viaje/getporid/" + viaje).cuerpo()).getBoolean("rendido")).isTrue();
        }

        @Test
        void unViajeSinTramosDelChoferResponde400() throws JSONException {
            datoInvalido(rendir(1, "[10, 6]"), "El viaje 6 no tiene tramos del chofer 1.");
            assertThat(contar("SELECT COUNT(*) FROM RENDICIONXVIAJES WHERE VIAJE = 10")).isZero();
        }

        @Test
        void unViajeYaRendidoResponde400() throws JSONException {
            datoInvalido(rendir(1, "[2]"), "El viaje 2 ya está rendido para el chofer 1.");
        }

        /** Solo FINALIZADO y CANCELADO_CON_COSTO (Q13, P3). */
        @Test
        void unViajeQueNoTerminoResponde400() throws JSONException {
            datoInvalido(rendir(3, "[16]"), "El viaje 16 no se puede rendir: está ASIGNADO.");
            datoInvalido(rendir(3, "[3]"), "El viaje 3 no se puede rendir: está CANCELADO.");
        }

        @Test
        void unViajeIncompletoResponde400() throws JSONException {
            datoInvalido(rendir(1, "[5]"), "El viaje 5 no se puede rendir: falta quién cobra el viaje.");
        }

        @Test
        void unViajeRepetidoResponde400() throws JSONException {
            datoInvalido(rendir(1, "[10, 10]"), "El viaje 10 está repetido en la rendición.");
        }

        @Test
        void sinChoferResponde400() throws JSONException {
            datoInvalido(post("/rendiciones", "{\"viajes\": [10]}"), "Falta el chofer de la rendición.");
        }

        /** Solo el dueño hace rendiciones (Q4). */
        @Test
        void elAdminNoPuede() {
            token = tokenDe(ADMIN_1);

            assertThat(rendir(1, "[10]").estado()).isEqualTo(403);
            assertThat(rendiciones()).isEqualTo(1);
        }
    }
}

package com.tripservice.tripservice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fase 3, paso 3c: tramos del viaje (D34). Datos: db/04-datos-prueba.sql (17 viajes de un
 * tramo; el chofer 1 tiene los viajes 1, 2, 4, 5, 10, 13 y 15).
 */
class ViajeTramosTests extends PruebaApi {

    /** Un viaje que paga la empresa 1; {@code %s} agrega campos. */
    private static final String VIAJE = """
            {"cliente": {"id": 1}, "empresaPagadora": {"id": 1}, "fecha": "2030-01-15",
             "horaBusqueda": "10:00", "zonaOrigen": "Morón", "zonaDestino": "Centro"%s}""";

    /**
     * Ejemplo 2 de dominio.md: Morón–Centro ida y vuelta, 146.000 con 29.200 de comisión. La
     * ida la hace el chofer {@code %1$d}, que factura; la vuelta, el chofer {@code %2$d}.
     */
    private static final String MORON_CENTRO = """
            , "importe": 146000, "comision": 29200,
            "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": %1$d},
            "tramos": [
              {"orden": 1, "chofer": {"id": %1$d}, "zonaOrigen": "Morón", "zonaDestino": "Centro", "importe": 73000},
              {"orden": 2, "chofer": {"id": %2$d}, "zonaOrigen": "Centro", "zonaDestino": "Morón", "importe": 73000}
            ]""";

    private Respuesta guardar(String campos) {
        return post("/viaje/guardar", VIAJE.formatted(campos));
    }

    private long ultimoViaje() {
        return jdbc.queryForObject("SELECT MAX(IDVIAJE) FROM VIAJES", Long.class);
    }

    private List<Map<String, Object>> tramos(long viaje) {
        return jdbc.queryForList("SELECT * FROM TRAMOS WHERE VIAJE = ? ORDER BY ORDEN", viaje);
    }

    private static BigDecimal decimal(JSONObject objeto, String clave) throws JSONException {
        return new BigDecimal(objeto.get(clave).toString());
    }

    private void datoInvalido(Respuesta r, String detalle) throws JSONException {
        assertThat(r.estado()).isEqualTo(400);
        assertThat(new JSONObject(r.cuerpo()).getString("detail")).isEqualTo(detalle);
        assertThat(contar("SELECT COUNT(*) FROM VIAJES")).isEqualTo(17);
    }

    @Nested
    class UnSoloTramo {

        /** Alta rápida: el viaje queda con un tramo sin chofer. */
        @Test
        void sinTramosQuedaUnoSinChofer() {
            assertThat(guardar("").estado()).isEqualTo(201);

            List<Map<String, Object>> tramos = tramos(ultimoViaje());
            assertThat(tramos).hasSize(1);
            assertThat(tramos.getFirst().get("ORDEN")).isEqualTo(1);
            assertThat(tramos.getFirst().get("CHOFER")).isNull();
            assertThat(tramos.getFirst().get("PAGADO")).isEqualTo(false);
        }

        /** Ejemplo 1 de dominio.md: el único tramo lleva todo el importe y toda la comisión. */
        @Test
        void llevaTodoElImporteYLaComision() {
            assertThat(guardar("""
                    , "importe": 151000, "comision": 30200,
                    "tramos": [{"orden": 1, "chofer": {"id": 1}}]""").estado()).isEqualTo(201);

            Map<String, Object> tramo = tramos(ultimoViaje()).getFirst();
            assertThat(tramo.get("CHOFER")).isEqualTo(1L);
            assertThat((BigDecimal) tramo.get("IMPORTE")).isEqualByComparingTo("151000");
            assertThat((BigDecimal) tramo.get("COMISION")).isEqualByComparingTo("30200");
        }

        /** V9 pasó cada viaje a un tramo con su chofer, su importe y su comisión. */
        @Test
        void losViajesExistentesTienenUnTramo() {
            assertThat(contar("SELECT COUNT(*) FROM TRAMOS")).isEqualTo(17);
            assertThat(contar("SELECT COUNT(*) FROM TRAMOS t JOIN VIAJES v ON v.IDVIAJE = t.VIAJE "
                    + "WHERE t.IMPORTE = v.IMPORTE AND t.COMISION = v.COMISION")).isEqualTo(17);
        }
    }

    @Nested
    class Compartido {

        /** Ejemplo 2: sin repartirla a mano, la comisión la asume el chofer que factura. */
        @Test
        void laComisionLaAsumeElQueFactura() {
            assertThat(guardar(MORON_CENTRO.formatted(1, 2)).estado()).isEqualTo(201);

            List<Map<String, Object>> tramos = tramos(ultimoViaje());
            assertThat(tramos).extracting(t -> t.get("CHOFER")).containsExactly(1L, 2L);
            assertThat((BigDecimal) tramos.get(0).get("COMISION")).isEqualByComparingTo("29200");
            assertThat((BigDecimal) tramos.get(1).get("COMISION")).isEqualByComparingTo("0");
            assertThat(tramos.get(1).get("ZONAORIGEN")).isEqualTo("Centro");
        }

        /** La comisión se puede repartir a mano entre los choferes. */
        @Test
        void laComisionSePuedeRepartirAMano() {
            String repartida = MORON_CENTRO.formatted(1, 2)
                    .replace("\"importe\": 73000}", "\"importe\": 73000, \"comision\": 14600}");

            assertThat(guardar(repartida).estado()).isEqualTo(201);

            assertThat(tramos(ultimoViaje())).extracting(t -> ((BigDecimal) t.get("COMISION")).intValue())
                    .containsExactly(14600, 14600);
        }

        /** Repartida a mano, un tramo sin comisión lleva 0. */
        @Test
        void unTramoSinComisionEnElRepartoLlevaCero() {
            String repartida = MORON_CENTRO.formatted(1, 2)
                    .replaceFirst("\"importe\": 73000}", "\"importe\": 73000, \"comision\": 29200}");

            assertThat(guardar(repartida).estado()).isEqualTo(201);

            assertThat(tramos(ultimoViaje())).extracting(t -> ((BigDecimal) t.get("COMISION")).intValue())
                    .containsExactly(29200, 0);
        }

        @Test
        void lasComisionesQueNoSumanResponden400() throws JSONException {
            String repartida = MORON_CENTRO.formatted(1, 2)
                    .replace("\"importe\": 73000}", "\"importe\": 73000, \"comision\": 10000}");

            datoInvalido(guardar(repartida),
                    "Las comisiones de los tramos suman 20000 y la comisión del viaje es 29200.");
        }

        @Test
        void repartirSinComisionDelViajeResponde400() throws JSONException {
            datoInvalido(guardar("""
                    , "tramos": [{"orden": 1, "comision": 100}, {"orden": 2}]"""),
                    "Falta la comisión del viaje para repartirla entre los tramos.");
        }

        @Test
        void lasPartesQueNoSumanResponden400() throws JSONException {
            datoInvalido(guardar(MORON_CENTRO.formatted(1, 2).replaceFirst("73000", "70000")),
                    "Las partes de los tramos suman 143000 y el importe del viaje es 146000.");
        }

        /** Mientras falte alguna parte, no se compara con el total. */
        @Test
        void conPartesSinCargarNoSeCompara() {
            assertThat(guardar("""
                    , "importe": 146000,
                    "tramos": [{"orden": 1, "importe": 50000}, {"orden": 2}]""").estado()).isEqualTo(201);
        }

        @Test
        void losTramosVanNumeradosDesde1() throws JSONException {
            datoInvalido(guardar(", \"tramos\": [{\"orden\": 1}, {\"orden\": 3}]"),
                    "Los tramos van numerados desde 1, sin saltos ni repetidos.");
            datoInvalido(guardar(", \"tramos\": [{\"orden\": 1}, {\"orden\": 1}]"),
                    "Los tramos van numerados desde 1, sin saltos ni repetidos.");
        }

        @Test
        void unTramoNoTieneImporteNegativo() throws JSONException {
            datoInvalido(guardar(", \"tramos\": [{\"orden\": 1, \"importe\": -1}, {\"orden\": 2}]"),
                    "El importe de un tramo no puede ser negativo.");
        }

        /** El chofer que factura o cobra puede ser el de cualquier tramo. */
        @Test
        void cobraElChoferDeOtroTramo() {
            assertThat(guardar(MORON_CENTRO.formatted(1, 2)
                    + ", \"cobrado\": true, \"cobrador\": \"CHOFER\", \"choferCobro\": {\"id\": 2}").estado())
                    .isEqualTo(201);
        }
    }

    /** El chofer del tramo ya recibió su parte de quien cobró (D34). */
    @Nested
    class Pagado {

        private String cobradoPor(String cobro, boolean pagado1, boolean pagado2) {
            return MORON_CENTRO.formatted(1, 2)
                    .replaceFirst("\"importe\": 73000}", "\"importe\": 73000, \"pagado\": " + pagado1 + "}")
                    .replaceFirst("\"importe\": 73000}", "\"importe\": 73000, \"pagado\": " + pagado2 + "}")
                    + ", \"cobrado\": true, " + cobro;
        }

        @Test
        void elTramoDelOtroChoferSeMarcaPagado() {
            assertThat(guardar(cobradoPor("\"cobrador\": \"CHOFER\", \"choferCobro\": {\"id\": 1}", false, true))
                    .estado()).isEqualTo(201);

            assertThat(tramos(ultimoViaje())).extracting(t -> t.get("PAGADO")).containsExactly(false, true);
        }

        @Test
        void elTramoDelQueCobroNoSeMarca() throws JSONException {
            datoInvalido(guardar(cobradoPor("\"cobrador\": \"CHOFER\", \"choferCobro\": {\"id\": 1}", true, false)),
                    "Un tramo se marca pagado solo si el viaje lo cobra otro chofer.");
        }

        /** Si cobró la agencia, a cada chofer se le paga en la rendición. */
        @Test
        void siCobroLaAgenciaNoSeMarca() throws JSONException {
            datoInvalido(guardar(cobradoPor("\"cobrador\": \"AGENCIA\"", false, true)),
                    "Un tramo se marca pagado solo si el viaje lo cobra otro chofer.");
        }
    }

    @Nested
    class Edicion {

        private static final String VIAJE_8 = """
                {"id": 8, "cliente": {"id": 1}, "empresaPagadora": {"id": 1}, "fecha": "2030-01-15",
                 "horaBusqueda": "10:00", "zonaOrigen": "Morón", "zonaDestino": "Centro"%s}""";

        @Test
        void agregarUnTramoYDespuesQuitarlo() {
            assertThat(post("/viaje/guardar", VIAJE_8.formatted(MORON_CENTRO.formatted(2, 1))).estado())
                    .isEqualTo(201);
            assertThat(tramos(8)).extracting(t -> t.get("CHOFER")).containsExactly(2L, 1L);

            assertThat(post("/viaje/guardar", VIAJE_8.formatted("""
                    , "importe": 2800, "tramos": [{"orden": 1, "chofer": {"id": 2}}]""")).estado())
                    .isEqualTo(201);
            List<Map<String, Object>> tramos = tramos(8);
            assertThat(tramos).hasSize(1);
            assertThat((BigDecimal) tramos.getFirst().get("IMPORTE")).isEqualByComparingTo("2800");
        }
    }

    /** Decisión B a): el chofer ve su parte y su comisión, y de los demás solo el nombre. */
    @Nested
    class LoQueVeElChofer {

        private JSONObject comoChofer1(long viaje) throws JSONException {
            token = tokenDe(CHOFER_1);
            Respuesta r = get("/viaje/getporid/" + viaje);
            assertThat(r.estado()).isEqualTo(200);
            return new JSONObject(r.cuerpo());
        }

        /** D37: si cobra la agencia, ve lo que le corresponde y la comisión en 0, como en el cuaderno. */
        @Test
        void siCobraLaAgenciaVeSuParteNetaYComisionCero() throws JSONException {
            guardar(MORON_CENTRO.formatted(1, 2) + ", \"cobrador\": \"AGENCIA\"");

            JSONObject viaje = comoChofer1(ultimoViaje());

            assertThat(decimal(viaje, "comision")).isEqualByComparingTo("0");
            JSONObject suyo = viaje.getJSONArray("tramos").getJSONObject(0);
            assertThat(decimal(suyo, "importe")).isEqualByComparingTo("43800");
            assertThat(decimal(suyo, "comision")).isEqualByComparingTo("0");
            assertThat(viaje.isNull("importe")).isTrue();
        }

        @Test
        void siFacturaVeSuParteYTodaLaComision() throws JSONException {
            guardar(MORON_CENTRO.formatted(1, 2));

            JSONObject viaje = comoChofer1(ultimoViaje());

            assertThat(viaje.isNull("importe")).isTrue();
            assertThat(decimal(viaje, "comision")).isEqualByComparingTo("29200");
            JSONArray tramos = viaje.getJSONArray("tramos");
            assertThat(decimal(tramos.getJSONObject(0), "importe")).isEqualByComparingTo("73000");
            JSONObject otro = tramos.getJSONObject(1);
            assertThat(otro.getJSONObject("chofer").getString("nombres")).isNotBlank();
            assertThat(otro.isNull("importe")).isTrue();
            assertThat(otro.isNull("comision")).isTrue();
            assertThat(otro.isNull("pagado")).isTrue();
        }

        @Test
        void siNoLeTocaComisionVeCero() throws JSONException {
            guardar(MORON_CENTRO.formatted(2, 1));

            JSONObject viaje = comoChofer1(ultimoViaje());

            assertThat(decimal(viaje, "comision")).isEqualByComparingTo("0");
            assertThat(decimal(viaje.getJSONArray("tramos").getJSONObject(1), "importe"))
                    .isEqualByComparingTo("73000");
        }

        /** Un viaje en que tiene la vuelta figura entre los suyos. */
        @Test
        void elViajeFiguraEntreLosSuyos() throws JSONException {
            guardar(MORON_CENTRO.formatted(2, 1));
            long id = ultimoViaje();
            token = tokenDe(CHOFER_1);

            JSONArray suyos = new JSONObject(get("/viaje/getpageporchofer/1?size=50").cuerpo()).getJSONArray("content");

            boolean figura = false;
            for (int i = 0; i < suyos.length(); i++) {
                figura |= suyos.getJSONObject(i).getLong("id") == id;
            }
            assertThat(figura).isTrue();
            assertThat(suyos.length()).isEqualTo(8);
        }

        /** El dueño ve todo. */
        @Test
        void elDuenioVeElImporteYTodosLosTramos() throws JSONException {
            guardar(MORON_CENTRO.formatted(2, 1));

            JSONObject viaje = new JSONObject(get("/viaje/getporid/" + ultimoViaje()).cuerpo());

            assertThat(decimal(viaje, "importe")).isEqualByComparingTo("146000");
            assertThat(decimal(viaje, "comision")).isEqualByComparingTo("29200");
            assertThat(decimal(viaje.getJSONArray("tramos").getJSONObject(0), "importe"))
                    .isEqualByComparingTo("73000");
        }
    }

    /** La rendición acepta un viaje en que el chofer tiene un tramo (D36). */
    @Test
    void laRendicionAceptaUnViajeEnQueElChoferTieneUnTramo() {
        guardar(MORON_CENTRO.formatted(1, 2) + ", \"estado\": \"FINALIZADO\"");
        long id = ultimoViaje();

        Respuesta r = post("/rendiciones", """
                {"chofer": {"id": 2}, "observaciones": "vuelta", "viajes": [%d]}"""
                .formatted(id));

        assertThat(r.estado()).isEqualTo(201);
        assertThat(contar("SELECT COUNT(*) FROM RENDICIONXVIAJES WHERE VIAJE = ?", id)).isEqualTo(1);
    }
}

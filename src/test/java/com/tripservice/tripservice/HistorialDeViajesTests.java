package com.tripservice.tripservice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fase 3, paso 5c: historial de cambios de los viajes (D40). Datos: db/04-datos-prueba.sql
 * (17 viajes, sin historial). Usuarios: 1 dueño, 2 admin, 3 chofer con la ficha 1.
 */
class HistorialDeViajesTests extends PruebaApi {

    /** Un viaje que paga la empresa 1; {@code %s} agrega campos. */
    private static final String VIAJE = """
            {"cliente": {"id": 1}, "empresaPagadora": {"id": 1}, "fecha": "2030-01-15",
             "horaBusqueda": "10:00", "zonaOrigen": "Morón", "zonaDestino": "Centro"%s}""";

    /**
     * Ejemplo 2 de dominio.md: ida y vuelta de 146.000 con 29.200. La ida la hace el chofer 1,
     * que factura y cobra; la vuelta, el chofer 2. {@code %1$s} es el importe del viaje,
     * {@code %2$s} y {@code %3$s} los de los tramos, {@code %4$s} agrega campos.
     */
    private static final String COMPARTIDO = """
            , "estado": "FINALIZADO", "importe": %1$s, "comision": 29200,
            "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 1},
            "tramos": [
              {"orden": 1, "chofer": {"id": 1}, "importe": %2$s},
              {"orden": 2, "chofer": {"id": 2}, "importe": %3$s}
            ]%4$s""";

    private static String compartido(String mas) {
        return VIAJE.formatted(COMPARTIDO.formatted("146000", "73000", "73000", mas));
    }

    private long crear(String cuerpo) throws JSONException {
        Respuesta r = post("/viajes", cuerpo);
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
        return new JSONObject(r.cuerpo()).getLong("id");
    }

    private void editar(long id, String cuerpo) {
        Respuesta r = put("/viajes/" + id, cuerpo);
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
    }

    private JSONArray cambios(long id) throws JSONException {
        Respuesta r = get("/viajes/" + id + "/cambios");
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
        return new JSONObject(r.cuerpo()).getJSONArray("content");
    }

    /** Campo → [antes, después], del cambio más nuevo al más viejo; sin el alta. */
    private static Map<String, List<String>> porCampo(JSONArray cambios) throws JSONException {
        Map<String, List<String>> campos = new LinkedHashMap<>();
        for (int i = 0; i < cambios.length(); i++) {
            JSONObject c = cambios.getJSONObject(i);
            if (c.getString("campo").equals("alta")) continue;
            campos.put(c.getString("campo"), List.of(
                    c.isNull("antes") ? "null" : c.getString("antes"),
                    c.isNull("despues") ? "null" : c.getString("despues")));
        }
        return campos;
    }

    private static List<String> campos(JSONArray cambios) throws JSONException {
        List<String> campos = new ArrayList<>();
        for (int i = 0; i < cambios.length(); i++) campos.add(cambios.getJSONObject(i).getString("campo"));
        return campos;
    }

    @Nested
    class LoQueGuarda {

        @Test
        void elAltaConFechaYAutor() throws JSONException {
            long id = crear(compartido(""));
            JSONArray cambios = cambios(id);
            assertThat(cambios.length()).isEqualTo(1);
            JSONObject alta = cambios.getJSONObject(0);
            assertThat(alta.getString("campo")).isEqualTo("alta");
            assertThat(alta.getString("fecha")).isNotBlank();
            assertThat(alta.getJSONObject("autor").getInt("id")).isEqualTo(1);
        }

        @Test
        void unaFilaPorCampoQueCambio() throws JSONException {
            long id = crear(compartido(""));
            editar(id, compartido(", \"fecha\": \"2030-01-16\", \"observaciones\": \"llamar antes\"")
                    .replace("{\"orden\": 2, \"chofer\": {\"id\": 2}", "{\"orden\": 2, \"chofer\": {\"id\": 3}"));
            JSONArray cambios = cambios(id);
            assertThat(porCampo(cambios)).containsOnly(
                    Map.entry("fecha", List.of("2030-01-15", "2030-01-16")),
                    Map.entry("observaciones", List.of("null", "llamar antes")),
                    Map.entry("tramo 2: chofer", List.of("2", "3")));
            // Del más nuevo al más viejo: el alta queda última.
            assertThat(campos(cambios).getLast()).isEqualTo("alta");
        }

        @Test
        void sinCambiosNoGuardaNada() throws JSONException {
            long id = crear(compartido(""));
            editar(id, compartido(""));
            assertThat(campos(cambios(id))).containsExactly("alta");
        }

        /** Los importes, sin ceros de más; los tramos, campo por campo. */
        @Test
        void importes() throws JSONException {
            long id = crear(compartido(""));
            editar(id, VIAJE.formatted(COMPARTIDO.formatted("150000.50", "75000.50", "75000", "")));
            assertThat(porCampo(cambios(id))).containsOnly(
                    Map.entry("importe", List.of("146000", "150000.5")),
                    Map.entry("tramo 1: importe", List.of("73000", "75000.5")),
                    Map.entry("tramo 2: importe", List.of("73000", "75000")));
        }

        @Test
        void elAutorEsQuienEdita() throws JSONException {
            long id = crear(compartido(""));
            token = tokenDe(ADMIN_1);
            editar(id, compartido(", \"horaBusqueda\": \"11:00\""));
            JSONObject cambio = cambios(id).getJSONObject(0);
            assertThat(cambio.getString("campo")).isEqualTo("horaBusqueda");
            assertThat(cambio.getJSONObject("autor").getInt("id")).isEqualTo(2);
        }

        /** Un tramo que se agrega o se quita deja sus datos de antes o de después. */
        @Test
        void tramoQueSeQuita() throws JSONException {
            long id = crear(compartido(""));
            editar(id, VIAJE.formatted("""
                    , "estado": "FINALIZADO", "importe": 146000, "comision": 29200,
                    "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 1},
                    "tramos": [{"orden": 1, "chofer": {"id": 1}}]"""));
            Map<String, List<String>> campos = porCampo(cambios(id));
            assertThat(campos).containsEntry("tramo 1: importe", List.of("73000", "146000"))
                    .containsEntry("tramo 2: chofer", List.of("2", "null"))
                    .containsEntry("tramo 2: importe", List.of("73000", "null"));
        }

        @Test
        void laRutaViejaTambienGuarda() throws JSONException {
            long id = crear(compartido(""));
            Respuesta r = post("/viaje/guardar", compartido(", \"id\": %d, \"zonaDestino\": \"Haedo\"".formatted(id)));
            assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
            assertThat(porCampo(cambios(id))).containsOnly(Map.entry("zonaDestino", List.of("Centro", "Haedo")));
        }

        @Test
        void unCambioRechazadoNoGuardaNada() throws JSONException {
            long id = crear(compartido(""));
            assertThat(put("/viajes/" + id, compartido("").replace("FINALIZADO", "SIN_ASIGNAR")).estado())
                    .isEqualTo(400);
            assertThat(campos(cambios(id))).containsExactly("alta");
        }

        @Test
        void unViajeSinHistorial() throws JSONException {
            assertThat(cambios(1).length()).isZero();
        }
    }

    /** El chofer ve el historial de sus viajes, solo de lo que ve en el viaje (D34, D37). */
    @Nested
    class LoQueVeElChofer {

        @Test
        void sinElImporteDelViajeNiElTramoDelOtro() throws JSONException {
            long id = crear(compartido(""));
            editar(id, VIAJE.formatted(COMPARTIDO.formatted("150000", "75000", "75000",
                    ", \"fecha\": \"2030-01-16\"")));
            token = tokenDe(CHOFER_1);
            assertThat(porCampo(cambios(id))).containsOnly(
                    Map.entry("fecha", List.of("2030-01-15", "2030-01-16")),
                    Map.entry("tramo 1: importe", List.of("73000", "75000")));
        }

        /** Si cobra la agencia ve lo suyo neto y la comisión en 0 (D37): no ve los importes. */
        @Test
        void siCobraLaAgenciaNoVeImportes() throws JSONException {
            String agencia = compartido("").replace("\"emisorFactura\": \"CHOFER\", \"choferFactura\": {\"id\": 1}",
                    "\"emisorFactura\": \"AGENCIA\"");
            long id = crear(agencia);
            editar(id, agencia.replace("\"importe\": 73000}", "\"importe\": 70000}")
                    .replace("\"importe\": 146000", "\"importe\": 140000")
                    .replace("\"zonaOrigen\": \"Morón\"", "\"zonaOrigen\": \"Haedo\""));
            token = tokenDe(CHOFER_1);
            assertThat(porCampo(cambios(id))).containsOnly(Map.entry("zonaOrigen", List.of("Morón", "Haedo")));
        }

        @Test
        void noVeElDeUnViajeAjeno() throws JSONException {
            long id = crear(VIAJE.formatted(", \"tramos\": [{\"orden\": 1, \"chofer\": {\"id\": 2}}]"));
            token = tokenDe(CHOFER_1);
            assertThat(get("/viajes/" + id + "/cambios").estado()).isEqualTo(404);
        }
    }

    @Test
    void unViajeQueNoExisteDa404() {
        assertThat(get("/viajes/999/cambios").estado()).isEqualTo(404);
    }

    @Test
    void unViajeDeOtraAgenciaDa404() throws JSONException {
        long id = crear(compartido(""));
        token = tokenDe(DUENIO_2);
        assertThat(get("/viajes/" + id + "/cambios").estado()).isEqualTo(404);
    }
}

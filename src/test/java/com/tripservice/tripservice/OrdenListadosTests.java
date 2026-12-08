package com.tripservice.tripservice;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Orden estable de los listados (V15, P7): ante fechas iguales, desempata el id.
 */
class OrdenListadosTests extends PruebaApi {

    /** En los datos de prueba hay varios viajes con la misma fecha; se repite para detectar variaciones. */
    @RepeatedTest(5)
    void findpageOrdenaPorFechaDescendenteYDespuesPorIdDescendente() throws Exception {
        JSONArray viajes = new JSONObject(get("/viaje/findpage?size=50").cuerpo()).getJSONArray("content");

        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < viajes.length(); i++) {
            ids.add(viajes.getJSONObject(i).getLong("id"));
        }
        assertThat(ids).hasSize(17);
        for (int i = 1; i < viajes.length(); i++) {
            JSONObject anterior = viajes.getJSONObject(i - 1);
            JSONObject actual = viajes.getJSONObject(i);
            Instant fechaAnterior = Instant.parse(anterior.getString("fechahoraviaje"));
            Instant fechaActual = Instant.parse(actual.getString("fechahoraviaje"));

            assertThat(fechaAnterior).isAfterOrEqualTo(fechaActual);
            if (fechaAnterior.equals(fechaActual)) {
                assertThat(anterior.getLong("id")).isGreaterThan(actual.getLong("id"));
            }
        }
    }

    /** El viaje 13 pasa a ser anterior al 10: el orden por fecha difiere del orden por id. */
    @Test
    void viajesIdsDeUnaRendicionVanPorFechaDelViaje() throws Exception {
        jdbc.update("UPDATE VIAJES SET FECHAHORAVIAJE = '2026-06-12 12:00:00' WHERE IDVIAJE = 13");
        post("/rendicionxchofer/guardar", """
                {"chofer": {"id": 1}, "totalrendido": 1, "observaciones": "orden",
                 "viajesIds": [10, 13], "idsistema": {"id": 1}}""");

        JSONArray viajesIds = new JSONObject(get("/rendicionxchofer/getporid/2").cuerpo()).getJSONArray("viajesIds");

        assertThat(viajesIds.toString()).isEqualTo("[13,10]");
    }

    @Test
    void rendicionesMasRecientesPrimeroConDesempatePorId() throws Exception {
        String rendicion = """
                {"chofer": {"id": 1}, "totalrendido": 1, "observaciones": "orden",
                 "viajesIds": [%d], "idsistema": {"id": 1}}""";
        post("/rendicionxchofer/guardar", rendicion.formatted(10));
        post("/rendicionxchofer/guardar", rendicion.formatted(13));
        // Misma fecha para las tres: decide el id.
        jdbc.update("UPDATE RENDICIONESXCHOFER SET FECHAHORAACTUALIZACION = '2026-06-15 12:00:00'");

        assertThat(ids(new JSONArray(get("/rendicionxchofer/getall").cuerpo()))).containsExactly(3L, 2L, 1L);
        assertThat(ids(new JSONObject(get("/rendicionxchofer/findpage").cuerpo()).getJSONArray("content")))
                .containsExactly(3L, 2L, 1L);
        assertThat(ids(new JSONObject(get("/rendicionxchofer/getpagexchofer/1").cuerpo()).getJSONArray("content")))
                .containsExactly(3L, 2L, 1L);
    }

    private static List<Long> ids(JSONArray lista) throws Exception {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < lista.length(); i++) {
            ids.add(lista.getJSONObject(i).getLong("id"));
        }
        return ids;
    }
}

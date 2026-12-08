package com.tripservice.tripservice;

import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Formato de los errores de la API (E2): {@code ProblemDetail} con título y detalle en
 * español, y el código HTTP que corresponde.
 */
class ErroresTests extends PruebaApi {

    private static void problema(Respuesta r, int estado, String titulo, String detalle, String ruta)
            throws JSONException {
        assertThat(r.estado()).isEqualTo(estado);
        JSONAssert.assertEquals("""
                {"title": "%s", "status": %d, "detail": "%s", "instance": "%s"}"""
                .formatted(titulo, estado, detalle, ruta), r.cuerpo(), JSONCompareMode.STRICT);
    }

    @Test
    void recursoInexistente() throws JSONException {
        problema(get("/viaje/getporid/9999"), 404, "No encontrado",
                "No existe el viaje con el id: 9999", "/viaje/getporid/9999");
    }

    @Test
    void rutaInexistente() throws JSONException {
        problema(get("/no/existe"), 404, "No encontrado", "No existe la ruta pedida.", "/no/existe");
    }

    @Test
    void parametroDeTipoInvalido() throws JSONException {
        problema(get("/viaje/getporid/abc"), 400, "Pedido inválido",
                "El parámetro 'id' tiene un valor inválido.", "/viaje/getporid/abc");
    }

    @Test
    void cuerpoQueNoEsJson() throws JSONException {
        problema(post("/viaje/guardar", "{esto no es json"), 400, "Pedido inválido",
                "El cuerpo del pedido no es válido.", "/viaje/guardar");
    }

    @Test
    void metodoNoPermitido() throws JSONException {
        problema(delete("/viaje/getporid/1"), 405, "Método no permitido",
                "El método DELETE no está permitido en esta ruta.", "/viaje/getporid/1");
    }

    /** Un error no previsto (aquí, la clave foránea al borrar un viaje rendido) no muestra detalles internos. */
    @Test
    void errorInternoSinDetalles() throws JSONException {
        problema(delete("/viaje/deleteporid/2"), 500, "Error interno", "Ocurrió un error interno.",
                "/viaje/deleteporid/2");
    }
}

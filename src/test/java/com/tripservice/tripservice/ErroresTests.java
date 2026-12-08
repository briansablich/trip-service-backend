package com.tripservice.tripservice;

import com.tripservice.tripservice.Exception.ManejadorDeErrores;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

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

    /**
     * Un error no previsto no muestra detalles internos. Ya no queda en la API un caso que lo
     * provoque a propósito (el borrado de viajes se quitó en la Fase 2, paso 5), así que se
     * llama al manejador directamente.
     */
    @Test
    void errorInternoSinDetalles() throws JSONException {
        MockHttpServletRequest pedido = new MockHttpServletRequest("GET", "/viaje/getporid/1");
        ResponseEntity<ProblemDetail> r = new ManejadorDeErrores()
                .errorNoPrevisto(new IllegalStateException("detalle interno que no debe salir"), pedido);

        assertThat(r.getStatusCode().value()).isEqualTo(500);
        assertThat(r.getBody().getTitle()).isEqualTo("Error interno");
        assertThat(r.getBody().getDetail()).isEqualTo("Ocurrió un error interno.");
        assertThat(r.getBody().getInstance()).hasToString("/viaje/getporid/1");
        assertThat(r.getBody().getProperties()).isNullOrEmpty();
    }
}

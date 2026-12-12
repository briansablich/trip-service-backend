package com.tripservice.tripservice;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Fase 3, paso 5b: un tramo puede llevar el nombre de un chofer que no está dado de alta en
 * el sistema (D39). Solo un chofer del sistema factura, cobra, tiene saldo y rinde.
 * Datos: db/04-datos-prueba.sql (17 viajes; saldo del chofer 3: -175).
 */
class ChoferSinAltaTests extends PruebaApi {

    /** Un viaje que paga la empresa 1; {@code %s} agrega campos. */
    private static final String VIAJE = """
            {"cliente": {"id": 1}, "empresaPagadora": {"id": 1}, "fecha": "2030-01-15",
             "horaBusqueda": "10:00", "zonaOrigen": "Morón", "zonaDestino": "Centro"%s}""";

    /**
     * Ejemplo 2 de dominio.md: Morón–Centro ida y vuelta, 146.000 con 29.200. La ida la hace
     * el chofer 3, que factura; la vuelta, un chofer sin alta. {@code %s} agrega campos.
     */
    private static final String MORON_CENTRO = """
            , "estado": "FINALIZADO", "importe": 146000, "comision": 29200,
            "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
            "tramos": [
              {"orden": 1, "chofer": {"id": 3}, "importe": 73000},
              {"orden": 2, "choferSinAlta": "Rubén (remis de Haedo)", "importe": 73000%s}
            ]%s""";

    private Respuesta crear(String campos) {
        return post("/viajes", VIAJE.formatted(campos));
    }

    private long creado(Respuesta r) throws JSONException {
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
        return new JSONObject(r.cuerpo()).getLong("id");
    }

    private static void datoInvalido(Respuesta r, String detalle) throws JSONException {
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(400);
        assertThat(new JSONObject(r.cuerpo()).getString("detail")).isEqualTo(detalle);
    }

    private String sinAlta(long viaje, int orden) {
        return jdbc.queryForObject("SELECT CHOFERSINALTA FROM TRAMOS WHERE VIAJE = ? AND ORDEN = ?",
                String.class, viaje, orden);
    }

    @Test
    void seGuardaElNombre() throws JSONException {
        Respuesta r = crear(", \"tramos\": [{\"orden\": 1, \"choferSinAlta\": \"  Rubén  \"}]");
        long id = creado(r);
        assertThat(sinAlta(id, 1)).isEqualTo("Rubén");
        JSONObject tramo = new JSONObject(r.cuerpo()).getJSONArray("tramos").getJSONObject(0);
        assertThat(tramo.getString("choferSinAlta")).isEqualTo("Rubén");
        assertThat(tramo.isNull("chofer")).isTrue();
    }

    @Test
    void unNombreVacioEsSinChofer() throws JSONException {
        long id = creado(crear(", \"tramos\": [{\"orden\": 1, \"choferSinAlta\": \"   \"}]"));
        assertThat(sinAlta(id, 1)).isNull();
    }

    @Test
    void noLosDos() throws JSONException {
        datoInvalido(crear(", \"tramos\": [{\"orden\": 1, \"chofer\": {\"id\": 2}, \"choferSinAlta\": \"Rubén\"}]"),
                "El tramo 1 lleva un chofer del sistema o el nombre de uno sin alta, no los dos.");
        assertThat(contar("SELECT COUNT(*) FROM VIAJES")).isEqualTo(17);
    }

    @Test
    void nombreDeHasta100Letras() throws JSONException {
        datoInvalido(crear(", \"tramos\": [{\"orden\": 1, \"choferSinAlta\": \"%s\"}]".formatted("a".repeat(101))),
                "El nombre del chofer sin alta va hasta 100 letras.");
    }

    /** Alta rápida: se asigna sin dar de alta al chofer. */
    @Test
    void cuentaParaAsignar() throws JSONException {
        long id = creado(crear(", \"estado\": \"ASIGNADO\", \"tramos\": [{\"orden\": 1, \"choferSinAlta\": \"Rubén\"}]"));
        assertThat(jdbc.queryForObject("SELECT ESTADO FROM VIAJES WHERE IDVIAJE = ?", String.class, id))
                .isEqualTo("ASIGNADO");
    }

    /** Un chofer sin alta no puede cobrar: el que cobra tiene que ser de un tramo, con su ficha. */
    @Test
    void noCobra() throws JSONException {
        datoInvalido(crear("""
                        , "cobrador": "CHOFER", "choferCobro": {"id": 2},
                        "tramos": [{"orden": 1, "choferSinAlta": "Rubén"}]"""),
                "El chofer que cobra tiene que tener un tramo del viaje.");
    }

    /** Si cobra el chofer 3, el tramo del chofer sin alta se puede marcar pagado. */
    @Test
    void suTramoSeMarcaPagado() throws JSONException {
        long id = creado(crear(MORON_CENTRO.formatted(", \"pagado\": true", "")));
        assertThat(jdbc.queryForObject("SELECT PAGADO FROM TRAMOS WHERE VIAJE = ? AND ORDEN = 2", Boolean.class, id))
                .isTrue();
    }

    /** El chofer 3 factura y cobra: debe toda la comisión (D36); el sin alta no tiene saldo. */
    @Test
    void elQueCobraDebeTodaLaComision() throws JSONException {
        creado(crear(MORON_CENTRO.formatted("", "")));
        Respuesta saldo = get("/choferes/3/saldo");
        assertThat(saldo.estado()).as(saldo.cuerpo()).isEqualTo(200);
        assertThat(new BigDecimal(new JSONObject(saldo.cuerpo()).get("saldo").toString()))
                .isEqualByComparingTo("-29375");
    }

    @Test
    void alEditarSePasaAUnChoferDelSistema() throws JSONException {
        long id = creado(crear(MORON_CENTRO.formatted("", "")));
        Respuesta r = put("/viajes/" + id, VIAJE.formatted(MORON_CENTRO.formatted("", "")
                .replace("\"choferSinAlta\": \"Rubén (remis de Haedo)\"", "\"chofer\": {\"id\": 2}")));
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
        assertThat(sinAlta(id, 2)).isNull();
        assertThat(jdbc.queryForObject("SELECT CHOFER FROM TRAMOS WHERE VIAJE = ? AND ORDEN = 2", Integer.class, id))
                .isEqualTo(2);
    }

    /** Rindió el chofer 3, que factura: el nombre del otro tramo tampoco se cambia (D39). */
    @Test
    void conElViajeBloqueadoNoSeCambiaElNombre() throws JSONException {
        long id = creado(crear(MORON_CENTRO.formatted("", "")));
        Respuesta rendicion = post("/rendiciones", """
                {"chofer": {"id": 3}, "viajes": [%d], "formaDePago": "EFECTIVO"}""".formatted(id));
        assertThat(rendicion.estado()).as(rendicion.cuerpo()).isEqualTo(201);
        datoInvalido(put("/viajes/" + id, VIAJE.formatted(MORON_CENTRO.formatted("", "")
                        .replace("Rubén (remis de Haedo)", "Rubén"))),
                "El chofer que factura ya rindió el viaje: solo se pueden cambiar las observaciones "
                        + "(cambió: tramo 2).");
    }

    /** La base tampoco acepta los dos. */
    @Test
    void laBaseNoAceptaLosDos() {
        assertThatThrownBy(() -> jdbc.update(
                "UPDATE TRAMOS SET CHOFERSINALTA = 'Rubén' WHERE VIAJE = 1 AND ORDEN = 1"))
                .isInstanceOf(DataAccessException.class);
    }
}

package com.tripservice.tripservice;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fase 3, paso 3b: factura, cobro y comisión del viaje (D33). Datos: db/04-datos-prueba.sql
 * (el viaje 1 está rendido y no cobrado; el 2, rendido y cobrado por su chofer).
 */
class ViajeFacturaCobroTests extends PruebaApi {

    /** Un viaje del chofer 1 que paga la empresa 1; {@code %s} agrega campos. */
    private static final String VIAJE = """
            {"tramos": [{"orden": 1, "chofer": {"id": 1}}], "cliente": {"id": 1}, "empresaPagadora": {"id": 1}, "fecha": "2030-01-15",
             "horaBusqueda": "10:00", "zonaOrigen": "Berazategui", "zonaDestino": "Centro"%s}""";

    private Respuesta guardar(String campos) {
        return post("/viaje/guardar", VIAJE.formatted(campos));
    }

    private Map<String, Object> ultimoViaje() {
        return jdbc.queryForMap("SELECT * FROM VIAJES ORDER BY IDVIAJE DESC LIMIT 1");
    }

    private void datoInvalido(Respuesta r, String detalle) throws JSONException {
        assertThat(r.estado()).isEqualTo(400);
        assertThat(new JSONObject(r.cuerpo()).getString("detail")).isEqualTo(detalle);
        assertThat(contar("SELECT COUNT(*) FROM VIAJES")).isEqualTo(17);
    }

    /** Q16: entre 0 y el importe. */
    @Nested
    class Comision {

        /** Ejemplo 1 de dominio.md: factura 151.000, comisión 30.200 (20 %). */
        @Test
        void elEjemploDeBerazateguiSeGuarda() {
            Respuesta r = guardar(", \"importe\": 151000, \"comision\": 30200");

            assertThat(r.estado()).isEqualTo(201);
            assertThat((BigDecimal) ultimoViaje().get("COMISION")).isEqualByComparingTo("30200");
        }

        @Test
        void mayorQueElImporteResponde400() throws JSONException {
            datoInvalido(guardar(", \"importe\": 1000, \"comision\": 1000.01"),
                    "La comisión no puede ser mayor que el importe del viaje.");
        }

        @Test
        void negativaResponde400() throws JSONException {
            datoInvalido(guardar(", \"importe\": 1000, \"comision\": -1"), "La comisión no puede ser negativa.");
        }

        @Test
        void igualAlImporteSePuede() {
            assertThat(guardar(", \"importe\": 1000, \"comision\": 1000").estado()).isEqualTo(201);
        }

        /** En los viajes del dueño la comisión no importa (dominio.md). */
        @Test
        void ceroSePuede() {
            assertThat(guardar(", \"importe\": 1000, \"comision\": 0").estado()).isEqualTo(201);
        }

        /** Alta rápida: sin importe todavía no hay contra qué comparar. */
        @Test
        void sinImporteNoSeComparaConElImporte() {
            assertThat(guardar(", \"comision\": 300").estado()).isEqualTo(201);
        }
    }

    @Nested
    class Factura {

        @Test
        void laDelChoferDelViajeSeGuarda() {
            Respuesta r = guardar("""
                    , "llevaFactura": true, "numeroFactura": "151", "facturaHecha": false,
                    "emisorFactura": "CHOFER", "choferFactura": {"id": 1}""");

            assertThat(r.estado()).isEqualTo(201);
            Map<String, Object> viaje = ultimoViaje();
            assertThat(viaje.get("LLEVAFACTURA")).isEqualTo(true);
            assertThat(viaje.get("NUMEROFACTURA")).isEqualTo("151");
            assertThat(viaje.get("FACTURAHECHA")).isEqualTo(false);
            assertThat(viaje.get("EMISORFACTURA")).isEqualTo("CHOFER");
            assertThat(viaje.get("CHOFERFACTURA")).isEqualTo(1L);
        }

        @Test
        void laDeLaAgenciaSeGuarda() {
            assertThat(guardar(", \"llevaFactura\": true, \"emisorFactura\": \"AGENCIA\"").estado()).isEqualTo(201);
        }

        /** El número se puede repetir: cada chofer factura con su CUIT (D33). */
        @Test
        void elNumeroSePuedeRepetir() {
            assertThat(guardar(", \"llevaFactura\": true, \"numeroFactura\": \"1001\"").estado()).isEqualTo(201);
            assertThat(contar("SELECT COUNT(*) FROM VIAJES WHERE NUMEROFACTURA = '1001'")).isEqualTo(2);
        }

        @Test
        void sinFacturaNoLlevaNumero() throws JSONException {
            datoInvalido(guardar(", \"numeroFactura\": \"151\""),
                    "El viaje no lleva factura: sin número, emisor ni factura hecha.");
        }

        @Test
        void elChoferQueFacturaTieneQueTenerUnTramo() throws JSONException {
            datoInvalido(guardar(", \"llevaFactura\": true, \"emisorFactura\": \"CHOFER\", \"choferFactura\": {\"id\": 2}"),
                    "El chofer que emite la factura tiene que tener un tramo del viaje.");
        }

        @Test
        void siFacturaUnChoferFaltaCual() throws JSONException {
            datoInvalido(guardar(", \"llevaFactura\": true, \"emisorFactura\": \"CHOFER\""),
                    "Falta el chofer que emite la factura.");
        }

        @Test
        void siFacturaLaAgenciaNoLlevaChofer() throws JSONException {
            datoInvalido(guardar(", \"llevaFactura\": true, \"emisorFactura\": \"AGENCIA\", \"choferFactura\": {\"id\": 1}"),
                    "Si la agencia emite la factura, no se indica chofer.");
        }
    }

    @Nested
    class Cobro {

        @Test
        void cobradoPorElChoferSeGuarda() {
            Respuesta r = guardar("""
                    , "cobrado": true, "fechaCobro": "2030-01-20", "cobrador": "CHOFER", "choferCobro": {"id": 1}""");

            assertThat(r.estado()).isEqualTo(201);
            Map<String, Object> viaje = ultimoViaje();
            assertThat(viaje.get("COBRADO")).isEqualTo(true);
            assertThat(viaje.get("FECHACOBRO").toString()).isEqualTo("2030-01-20");
            assertThat(viaje.get("COBRADOR")).isEqualTo("CHOFER");
            assertThat(viaje.get("CHOFERCOBRO")).isEqualTo(1L);
        }

        /** Ejemplo 3 de dominio.md: la empresa le paga al dueño. */
        @Test
        void facturaElChoferYCobraLaAgenciaSePuede() {
            Respuesta r = guardar("""
                    , "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 1},
                    "cobrado": true, "cobrador": "AGENCIA\"""");

            assertThat(r.estado()).isEqualTo(201);
        }

        /** D33: esa combinación no existe. */
        @Test
        void siFacturaLaAgenciaNoPuedeCobrarElChofer() throws JSONException {
            datoInvalido(guardar("""
                    , "llevaFactura": true, "emisorFactura": "AGENCIA",
                    "cobrado": true, "cobrador": "CHOFER", "choferCobro": {"id": 1}"""),
                    "Si factura la agencia, no puede cobrar el chofer.");
        }

        @Test
        void cobradoSinQuienCobroResponde400() throws JSONException {
            datoInvalido(guardar(", \"cobrado\": true"), "Falta quién cobra el viaje: la agencia o un chofer.");
        }

        @Test
        void sinCobrarNoLlevaFechaDeCobro() throws JSONException {
            datoInvalido(guardar(", \"fechaCobro\": \"2030-01-20\""),
                    "El viaje no está cobrado: sin fecha de cobro.");
        }

        /** D35: quién cobra se puede indicar antes de que el pagador pague. */
        @Test
        void quienCobraSeIndicaAntesDelCobro() {
            Respuesta r = guardar(", \"cobrador\": \"AGENCIA\"");

            assertThat(r.estado()).isEqualTo(201);
            Map<String, Object> viaje = ultimoViaje();
            assertThat(viaje.get("COBRADO")).isEqualTo(false);
            assertThat(viaje.get("COBRADOR")).isEqualTo("AGENCIA");
        }

        /** D35: sin indicar quién cobra, cobra el que factura. */
        @Test
        void cobradoSinIndicarQuienCobraLoCobraElQueFactura() {
            assertThat(guardar("""
                    , "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 1},
                    "cobrado": true""").estado()).isEqualTo(201);
        }

        @Test
        void elChoferQueCobraTieneQueTenerUnTramo() throws JSONException {
            datoInvalido(guardar(", \"cobrado\": true, \"cobrador\": \"CHOFER\", \"choferCobro\": {\"id\": 3}"),
                    "El chofer que cobra tiene que tener un tramo del viaje.");
        }
    }

    /** D7: cobrado y rendido son independientes; rendido sale de las rendiciones. */
    @Nested
    class CobradoYRendido {

        @Test
        void unViajeRendidoPuedeNoEstarCobrado() throws JSONException {
            JSONObject viaje = new JSONObject(get("/viaje/getporid/1").cuerpo());

            assertThat(viaje.getBoolean("rendido")).isTrue();
            assertThat(viaje.getBoolean("cobrado")).isFalse();
        }

        @Test
        void unViajeSinRendirNoFiguraRendido() throws JSONException {
            assertThat(new JSONObject(get("/viaje/getporid/17").cuerpo()).getBoolean("rendido")).isFalse();
        }

        /** "rendido" solo se muestra: no se puede marcar desde el pedido. */
        @Test
        void rendidoNoSeRecibe() throws JSONException {
            guardar(", \"rendido\": true");
            long id = ((Number) ultimoViaje().get("IDVIAJE")).longValue();

            assertThat(new JSONObject(get("/viaje/getporid/" + id).cuerpo()).getBoolean("rendido")).isFalse();
        }
    }
}

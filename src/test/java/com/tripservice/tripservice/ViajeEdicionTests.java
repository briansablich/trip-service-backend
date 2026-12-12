package com.tripservice.tripservice;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fase 3, paso 5a: cambios de estado y bloqueo de lo rendido (D39), y las rutas nuevas
 * {@code POST /viajes} y {@code PUT /viajes/{id}}. Datos: db/04-datos-prueba.sql (17 viajes).
 */
class ViajeEdicionTests extends PruebaApi {

    /** Un viaje que paga la empresa 1; {@code %s} agrega campos. */
    private static final String VIAJE = """
            {"cliente": {"id": 1}, "empresaPagadora": {"id": 1}, "fecha": "2030-01-15",
             "horaBusqueda": "10:00", "zonaOrigen": "Morón", "zonaDestino": "Centro"%s}""";

    /**
     * Ejemplo 2 de dominio.md: Morón–Centro ida y vuelta, 146.000 con 29.200. La ida la hace
     * el chofer 3, que factura (el principal); la vuelta, el chofer 2. {@code %1$s} es el
     * estado; {@code %2$s} agrega campos.
     */
    private static final String MORON_CENTRO = """
            , "estado": "%1$s", "importe": 146000, "comision": 29200,
            "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
            "tramos": [
              {"orden": 1, "chofer": {"id": 3}, "importe": 73000},
              {"orden": 2, "chofer": {"id": 2}, "importe": 73000}
            ]%2$s""";

    private static String moronCentro(String estado, String mas) {
        return VIAJE.formatted(MORON_CENTRO.formatted(estado, mas));
    }

    private static String moronCentro(String mas) {
        return moronCentro("FINALIZADO", mas);
    }

    private long crear(String cuerpo) throws JSONException {
        Respuesta r = post("/viajes", cuerpo);
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
        return new JSONObject(r.cuerpo()).getLong("id");
    }

    private Respuesta editar(long id, String cuerpo) {
        return put("/viajes/" + id, cuerpo);
    }

    private void editado(Respuesta r) {
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(200);
    }

    private long rendir(int chofer, long viaje) throws JSONException {
        Respuesta r = post("/rendiciones", """
                {"chofer": {"id": %d}, "viajes": [%d], "formaDePago": "EFECTIVO"}""".formatted(chofer, viaje));
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
        return new JSONObject(r.cuerpo()).getLong("id");
    }

    private static void datoInvalido(Respuesta r, String detalle) throws JSONException {
        assertThat(r.estado()).as(r.cuerpo()).isEqualTo(400);
        assertThat(new JSONObject(r.cuerpo()).getString("detail")).isEqualTo(detalle);
    }

    private String estado(long viaje) {
        return jdbc.queryForObject("SELECT ESTADO FROM VIAJES WHERE IDVIAJE = ?", String.class, viaje);
    }

    @Nested
    class Rutas {

        @Test
        void crearDevuelveElViaje() throws JSONException {
            Respuesta r = post("/viajes", moronCentro(""));
            assertThat(r.estado()).as(r.cuerpo()).isEqualTo(201);
            JSONObject viaje = new JSONObject(r.cuerpo());
            assertThat(viaje.getLong("id")).isEqualTo(18);
            assertThat(viaje.getJSONArray("tramos").getJSONObject(1).getJSONObject("chofer").getInt("id")).isEqualTo(2);
            assertThat(viaje.getJSONArray("tramos").getJSONObject(1).getJSONObject("chofer").getString("apellidos"))
                    .isNotBlank();
            assertThat(new BigDecimal(viaje.get("comision").toString())).isEqualByComparingTo("29200");
        }

        @Test
        void editarDevuelveElViajeConElIdDeLaRuta() throws JSONException {
            long id = crear(moronCentro(""));
            Respuesta r = editar(id, moronCentro(", \"id\": 999, \"observaciones\": \"cambiado\""));
            editado(r);
            assertThat(new JSONObject(r.cuerpo()).getLong("id")).isEqualTo(id);
            assertThat(contar("SELECT COUNT(*) FROM VIAJES")).isEqualTo(18);
            assertThat(jdbc.queryForObject("SELECT OBSERVACIONES FROM VIAJES WHERE IDVIAJE = ?", String.class, id))
                    .isEqualTo("cambiado");
        }

        @Test
        void editarUnoQueNoExisteDa404() {
            assertThat(editar(999, moronCentro("")).estado()).isEqualTo(404);
        }

        @Test
        void editarUnoDeOtraAgenciaDa404() {
            token = tokenDe(DUENIO_2);
            assertThat(editar(1, VIAJE.formatted("")).estado()).isEqualTo(404);
        }

        @Test
        void sinEstadoAlCrearQuedaSinAsignar() throws JSONException {
            long id = crear(VIAJE.formatted(""));
            assertThat(estado(id)).isEqualTo("SIN_ASIGNAR");
        }

        @Test
        void sinEstadoAlEditarQuedaElQueTenia() throws JSONException {
            long id = crear(moronCentro(""));
            editado(editar(id, VIAJE.formatted("""
                    , "importe": 146000, "comision": 29200,
                    "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
                    "tramos": [{"orden": 1, "chofer": {"id": 3}, "importe": 73000},
                               {"orden": 2, "chofer": {"id": 2}, "importe": 73000}]""")));
            assertThat(estado(id)).isEqualTo("FINALIZADO");
        }

        /** La ruta vieja sigue andando y también respeta el bloqueo. */
        @Test
        void laRutaViejaTambienBloquea() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(3, id);
            datoInvalido(post("/viaje/guardar", moronCentro(", \"id\": %d, \"fecha\": \"2030-01-16\"".formatted(id))),
                    "El chofer que factura ya rindió el viaje: solo se pueden cambiar las observaciones "
                            + "(cambió: fecha).");
        }
    }

    @Nested
    class Estados {

        @ParameterizedTest
        @CsvSource({
                "SIN_ASIGNAR, ASIGNADO", "SIN_ASIGNAR, CANCELADO",
                "ASIGNADO, SIN_ASIGNAR", "ASIGNADO, FINALIZADO", "ASIGNADO, CANCELADO",
                "ASIGNADO, CANCELADO_CON_COSTO",
                "FINALIZADO, ASIGNADO", "FINALIZADO, CANCELADO_CON_COSTO",
                "CANCELADO_CON_COSTO, FINALIZADO", "CANCELADO_CON_COSTO, CANCELADO",
                "CANCELADO, SIN_ASIGNAR",
                "FINALIZADO, FINALIZADO"})
        void cambiosPermitidos(String antes, String despues) throws JSONException {
            long id = crear(moronCentro(antes, ""));
            editado(editar(id, moronCentro(despues, "")));
            assertThat(estado(id)).isEqualTo(despues);
        }

        @ParameterizedTest
        @CsvSource({
                "SIN_ASIGNAR, FINALIZADO", "SIN_ASIGNAR, CANCELADO_CON_COSTO",
                "FINALIZADO, SIN_ASIGNAR", "FINALIZADO, CANCELADO",
                "CANCELADO_CON_COSTO, ASIGNADO", "CANCELADO_CON_COSTO, SIN_ASIGNAR",
                "CANCELADO, ASIGNADO", "CANCELADO, FINALIZADO", "CANCELADO, CANCELADO_CON_COSTO"})
        void cambiosNoPermitidos(String antes, String despues) throws JSONException {
            long id = crear(moronCentro(antes, ""));
            datoInvalido(editar(id, moronCentro(despues, "")),
                    "Un viaje " + antes + " no puede pasar a " + despues + ".");
            assertThat(estado(id)).isEqualTo(antes);
        }

        /** Al crear se puede indicar cualquier estado: un viaje de momento se carga después. */
        @Test
        void alCrearSePuedeIndicarCualquierEstado() throws JSONException {
            assertThat(estado(crear(moronCentro("CANCELADO_CON_COSTO", "")))).isEqualTo("CANCELADO_CON_COSTO");
        }

        @Test
        void asignadoSinChoferNoSePuedeCrear() throws JSONException {
            datoInvalido(post("/viajes", VIAJE.formatted(", \"estado\": \"ASIGNADO\"")),
                    "Para pasar a ASIGNADO, algún tramo tiene que tener chofer.");
            assertThat(contar("SELECT COUNT(*) FROM VIAJES")).isEqualTo(17);
        }

        @Test
        void asignadoSinChoferNoSePuedeEditar() throws JSONException {
            long id = crear(VIAJE.formatted(""));
            datoInvalido(editar(id, VIAJE.formatted(", \"estado\": \"ASIGNADO\"")),
                    "Para pasar a ASIGNADO, algún tramo tiene que tener chofer.");
        }

        /** Alcanza con que un tramo tenga chofer. */
        @Test
        void asignadoConUnTramoConChofer() throws JSONException {
            long id = crear(VIAJE.formatted(", \"tramos\": [{\"orden\": 1}, {\"orden\": 2}]"));
            editado(editar(id, VIAJE.formatted("""
                    , "estado": "ASIGNADO", "tramos": [{"orden": 1, "chofer": {"id": 2}}, {"orden": 2}]""")));
            assertThat(estado(id)).isEqualTo("ASIGNADO");
        }
    }

    /** Rindió el chofer 2, que no es el principal: se bloquea solo su tramo y lo que toca su cuenta. */
    @Nested
    class RindioOtroChofer {

        @Test
        void suTramoNoSeCambia() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(2, id);
            datoInvalido(editar(id, VIAJE.formatted("""
                    , "estado": "FINALIZADO", "importe": 146000, "comision": 29200,
                    "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
                    "tramos": [{"orden": 1, "chofer": {"id": 3}, "importe": 70000},
                               {"orden": 2, "chofer": {"id": 2}, "importe": 76000}]""")),
                    "El tramo 2 ya está rendido: no se puede cambiar.");
        }

        @Test
        void suTramoNoSeQuita() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(2, id);
            datoInvalido(editar(id, VIAJE.formatted("""
                    , "estado": "FINALIZADO", "importe": 146000, "comision": 29200,
                    "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
                    "tramos": [{"orden": 1, "chofer": {"id": 3}}]""")),
                    "El tramo 2 ya está rendido: no se puede quitar.");
        }

        @Test
        void suTramoNoCambiaDeChofer() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(2, id);
            datoInvalido(editar(id, VIAJE.formatted("""
                    , "estado": "FINALIZADO", "importe": 146000, "comision": 29200,
                    "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
                    "tramos": [{"orden": 1, "chofer": {"id": 3}, "importe": 73000},
                               {"orden": 2, "chofer": {"id": 1}, "importe": 73000}]""")),
                    "El tramo 2 ya está rendido: no se puede cambiar.");
        }

        /** El resto del viaje se puede cambiar: fecha, hora, zonas y el tramo del otro. */
        @Test
        void loDemasSeCambia() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(2, id);
            Respuesta r = editar(id, VIAJE.formatted("""
                    , "fecha": "2030-01-16", "horaBusqueda": "11:30", "estado": "FINALIZADO",
                    "importe": 146000, "comision": 29200,
                    "llevaFactura": true, "emisorFactura": "CHOFER", "choferFactura": {"id": 3},
                    "numeroFactura": "0001-00000123", "facturaHecha": true,
                    "tramos": [{"orden": 1, "chofer": {"id": 3}, "importe": 73000, "zonaOrigen": "Haedo"},
                               {"orden": 2, "chofer": {"id": 2}, "importe": 73000}]"""));
            editado(r);
            assertThat(jdbc.queryForObject("SELECT FECHA FROM VIAJES WHERE IDVIAJE = ?", String.class, id))
                    .isEqualTo("2030-01-16");
            // Cada tramo dice si su chofer ya rindió; el viaje, solo si rindieron todos.
            JSONObject viaje = new JSONObject(r.cuerpo());
            assertThat(viaje.getJSONArray("tramos").getJSONObject(0).getBoolean("rendido")).isFalse();
            assertThat(viaje.getJSONArray("tramos").getJSONObject(1).getBoolean("rendido")).isTrue();
            assertThat(viaje.getBoolean("rendido")).isFalse();
        }

        @Test
        void puedePasarACanceladoConCosto() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(2, id);
            editado(editar(id, moronCentro("CANCELADO_CON_COSTO", "")));
        }

        @Test
        void noSaleDeLosEstadosQueSeRinden() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(2, id);
            datoInvalido(editar(id, moronCentro("ASIGNADO", "")),
                    "El viaje tiene tramos rendidos: solo puede estar FINALIZADO o CANCELADO_CON_COSTO.");
        }

        @Test
        void noCambiaQuienCobra() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(2, id);
            datoInvalido(editar(id, moronCentro(", \"cobrador\": \"AGENCIA\"")),
                    "El viaje tiene tramos rendidos: no se puede cambiar quién cobra.");
        }

        /** Si no cobra el que rindió, la comisión se puede cambiar: la debe el que cobra. */
        @Test
        void laComisionSeCambiaSiNoCobraElQueRindio() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(2, id);
            editado(editar(id, VIAJE.formatted(MORON_CENTRO.formatted("FINALIZADO", "")
                    .replace("\"comision\": 29200", "\"comision\": 30000"))));
        }

        /** Si cobra el chofer 2 y ya rindió, debe toda la comisión (D36): no se cambia. */
        @Test
        void laComisionNoSeCambiaSiCobraElQueRindio() throws JSONException {
            String cobraEl2 = ", \"cobrador\": \"CHOFER\", \"choferCobro\": {\"id\": 2}";
            long id = crear(moronCentro(cobraEl2));
            rendir(2, id);
            datoInvalido(editar(id, VIAJE.formatted(MORON_CENTRO.formatted("FINALIZADO", cobraEl2)
                            .replace("\"comision\": 29200", "\"comision\": 30000"))),
                    "El chofer que cobra ya rindió su parte: no se puede cambiar la comisión.");
        }
    }

    /** Rindió el chofer 3, que factura: el viaje queda fijo salvo las observaciones. */
    @Nested
    class RindioElPrincipal {

        @Test
        void soloSeCambianLasObservaciones() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(3, id);
            editado(editar(id, moronCentro(", \"observaciones\": \"el pasajero llamó\"")));
            assertThat(jdbc.queryForObject("SELECT OBSERVACIONES FROM VIAJES WHERE IDVIAJE = ?", String.class, id))
                    .isEqualTo("el pasajero llamó");
        }

        @Test
        void loDemasNo() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(3, id);
            datoInvalido(editar(id, moronCentro(", \"fecha\": \"2030-01-16\", \"horaBusqueda\": \"11:00\"")),
                    "El chofer que factura ya rindió el viaje: solo se pueden cambiar las observaciones "
                            + "(cambió: fecha, horaBusqueda).");
        }

        @Test
        void tampocoElTramoDelOtro() throws JSONException {
            long id = crear(moronCentro(""));
            rendir(3, id);
            datoInvalido(editar(id, VIAJE.formatted(MORON_CENTRO.formatted("FINALIZADO", "")
                            .replace("{\"orden\": 2, \"chofer\": {\"id\": 2}", "{\"orden\": 2, \"chofer\": {\"id\": 1}"))),
                    "El chofer que factura ya rindió el viaje: solo se pueden cambiar las observaciones "
                            + "(cambió: tramo 2).");
        }

        /** Sin factura, el principal es el que cobra. */
        @Test
        void sinFacturaElPrincipalEsElQueCobra() throws JSONException {
            String cobraEl2 = """
                    , "estado": "FINALIZADO", "importe": 1000, "comision": 200, "cobrador": "CHOFER",
                    "choferCobro": {"id": 2}, "tramos": [{"orden": 1, "chofer": {"id": 2}}]%s""";
            long id = crear(VIAJE.formatted(cobraEl2.formatted("")));
            rendir(2, id);
            datoInvalido(editar(id, VIAJE.formatted(cobraEl2.formatted(", \"zonaDestino\": \"Haedo\""))),
                    "El chofer que factura ya rindió el viaje: solo se pueden cambiar las observaciones "
                            + "(cambió: zonaDestino).");
        }

        /** Si factura la agencia no hay principal: se bloquea solo el tramo del que rindió. */
        @Test
        void siFacturaLaAgenciaSoloSeBloqueaElTramo() throws JSONException {
            String agencia = """
                    , "estado": "FINALIZADO", "importe": 1000, "comision": 200, "llevaFactura": true,
                    "emisorFactura": "AGENCIA", "tramos": [{"orden": 1, "chofer": {"id": 2}}]%s""";
            long id = crear(VIAJE.formatted(agencia.formatted("")));
            rendir(2, id);
            editado(editar(id, VIAJE.formatted(agencia.formatted(", \"zonaDestino\": \"Haedo\""))));
        }

        /** Anulada la rendición, el viaje se vuelve a editar. */
        @Test
        void anuladaLaRendicionSeEdita() throws JSONException {
            long id = crear(moronCentro(""));
            long rendicion = rendir(3, id);
            Respuesta anulada = put("/rendiciones/" + rendicion + "/estado",
                    "{\"estado\": \"ANULADA\", \"motivo\": \"fecha equivocada\"}");
            assertThat(anulada.estado()).as(anulada.cuerpo()).isEqualTo(200);
            editado(editar(id, moronCentro(", \"fecha\": \"2030-01-16\"")));
        }
    }
}

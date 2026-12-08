package com.tripservice.tripservice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Congela las respuestas actuales de los GET (los mismos que cubría
 * scripts/pruebas/capturar.ps1). Cada respuesta se compara con su archivo en
 * src/test/resources/respuestas/.
 *
 * Si una respuesta cambia a propósito, regenerar las referencias con
 * ./mvnw test -Dtest=ConsultasGetTests -Dactualizar.respuestas=true
 * y revisar el diff de esos archivos en el PR.
 */
class ConsultasGetTests extends PruebaApi {

    private static final Path CARPETA = Path.of("src/test/resources/respuestas");
    private static final boolean ACTUALIZAR = Boolean.getBoolean("actualizar.respuestas");

    /** Compara campos exactos y orden de las listas. */
    private static final JSONCompareMode CON_ORDEN = JSONCompareMode.STRICT;
    /**
     * Compara campos exactos sin mirar el orden de las listas. Para las respuestas
     * cuyo orden hoy no es estable (V15, P7); pasan a CON_ORDEN en el paso 6.
     */
    private static final JSONCompareMode SIN_ORDEN = JSONCompareMode.NON_EXTENSIBLE;

    static Stream<Arguments> consultas() {
        return Stream.of(
                arguments("viaje-findall", "/viaje/findall", CON_ORDEN),
                arguments("viaje-findpage", "/viaje/findpage", SIN_ORDEN),
                arguments("viaje-findpage-pagina1", "/viaje/findpage?page=1", SIN_ORDEN),
                arguments("viaje-entre-fechas", "/viaje/getentrefecha/2000-01-01/2100-01-01?size=50", CON_ORDEN),
                arguments("viaje-en-fecha", "/viaje/getenfecha/" + FECHA_DATOS + "?size=50", CON_ORDEN),
                arguments("viaje-por-id", "/viaje/getporid/3", CON_ORDEN),
                arguments("viaje-por-id-inexistente", "/viaje/getporid/9999", CON_ORDEN),
                arguments("viaje-por-chofer", "/viaje/getpageporchofer/1", CON_ORDEN),
                arguments("viaje-por-cliente", "/viaje/getpageporidcliente/1", CON_ORDEN),
                arguments("viaje-por-empresa-1", "/viaje/getpageporidempresa/1", CON_ORDEN),
                arguments("viaje-por-empresa-2", "/viaje/getpageporidempresa/2", CON_ORDEN),
                arguments("viaje-rendidos-chofer1", "/viaje/getallrendicionporchofer/1/true", CON_ORDEN),
                arguments("viaje-sin-rendir-chofer1", "/viaje/getallrendicionporchofer/1/false", CON_ORDEN),
                arguments("viaje-sin-rendir-chofer2", "/viaje/getallrendicionporchofer/2/false", CON_ORDEN),
                arguments("chofer-getall", "/chofer/getall", CON_ORDEN),
                arguments("chofer-getpage", "/chofer/getpage", CON_ORDEN),
                arguments("chofer-por-id", "/chofer/getporid/1", CON_ORDEN),
                arguments("chofer-por-id-inexistente", "/chofer/getporid/9999", CON_ORDEN),
                arguments("cliente-por-id", "/cliente/getporid/1", CON_ORDEN),
                arguments("cliente-sin-empresa", "/cliente/getporid/3", CON_ORDEN),
                arguments("cliente-por-id-inexistente", "/cliente/getporid/9999", CON_ORDEN),
                arguments("cliente-por-empresa", "/cliente/getporempresa/1", CON_ORDEN),
                arguments("cliente-empresa-inexistente", "/cliente/getporempresa/9999", CON_ORDEN),
                arguments("empresa-getall", "/empresa/getall", CON_ORDEN),
                arguments("empresa-por-id", "/empresa/getporid/1", CON_ORDEN),
                arguments("empresa-por-id-inexistente", "/empresa/getporid/9999", CON_ORDEN),
                arguments("vehiculo-getall", "/vehiculo/getall", CON_ORDEN),
                arguments("vehiculo-por-id", "/vehiculo/getporid/2", CON_ORDEN),
                arguments("vehiculo-por-id-inexistente", "/vehiculo/getporid/9999", CON_ORDEN),
                arguments("vehiculo-por-patente", "/vehiculo/getporpatente/GHI789", CON_ORDEN),
                arguments("vehiculo-por-tipo", "/vehiculo/getportipo?tipo=1", CON_ORDEN),
                arguments("rendicion-getall", "/rendicionxchofer/getall", SIN_ORDEN),
                arguments("rendicion-findpage", "/rendicionxchofer/findpage", SIN_ORDEN),
                arguments("rendicion-por-id", "/rendicionxchofer/getporid/1", SIN_ORDEN),
                arguments("rendicion-por-id-inexistente", "/rendicionxchofer/getporid/9999", CON_ORDEN),
                arguments("rendicion-por-chofer", "/rendicionxchofer/getpagexchofer/1", SIN_ORDEN)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("consultas")
    void respondeIgualQueLaReferencia(String nombre, String ruta, JSONCompareMode modo) throws Exception {
        Respuesta respuesta = get(ruta);
        JSONObject actual = new JSONObject()
                .put("ruta", ruta)
                .put("estado", respuesta.estado())
                .put("cuerpo", leerCuerpo(respuesta.cuerpo()));
        Path archivo = CARPETA.resolve(nombre + ".json");

        if (ACTUALIZAR) {
            Files.createDirectories(CARPETA);
            Files.writeString(archivo, actual.toString(2) + "\n", StandardCharsets.UTF_8);
            return;
        }
        if (!Files.exists(archivo)) {
            fail("Falta la referencia " + archivo + ". Generarla con -Dactualizar.respuestas=true");
        }

        JSONObject esperado = new JSONObject(Files.readString(archivo, StandardCharsets.UTF_8));
        assertThat(respuesta.estado()).as("estado HTTP de " + ruta).isEqualTo(esperado.getInt("estado"));
        compararCuerpo(esperado.get("cuerpo"), actual.get("cuerpo"), modo);
    }

    private static void compararCuerpo(Object esperado, Object actual, JSONCompareMode modo) throws JSONException {
        if (esperado instanceof JSONObject || esperado instanceof JSONArray) {
            JSONAssert.assertEquals(esperado.toString(), actual.toString(), modo);
        } else {
            assertThat(actual).isEqualTo(esperado);
        }
    }

    /**
     * Devuelve el cuerpo como JSON si lo es; si no, como texto. En las respuestas de
     * error de Spring la hora del error cambia en cada corrida y no se compara.
     */
    private static Object leerCuerpo(String cuerpo) throws JSONException {
        String texto = cuerpo.trim();
        if (texto.startsWith("{")) {
            JSONObject json = new JSONObject(texto);
            if (json.has("timestamp")) {
                json.put("timestamp", "(no se compara)");
            }
            return json;
        }
        if (texto.startsWith("[")) {
            return new JSONArray(texto);
        }
        return texto;
    }
}

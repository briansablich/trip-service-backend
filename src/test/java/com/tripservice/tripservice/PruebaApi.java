package com.tripservice.tripservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * Base de los tests que llaman a la API por HTTP, como un cliente real.
 * Antes de cada test la base vuelve a tener exactamente los datos de
 * db/04-datos-prueba.sql (D21), con la hora fija de datos/limpiar.sql.
 */
@Sql(scripts = {
        "classpath:datos/limpiar.sql",
        "file:db/04-datos-prueba.sql",
        "classpath:datos/restaurar-hora.sql"
}, config = @SqlConfig(encoding = "UTF-8"))
public abstract class PruebaApi extends PruebaIntegracion {

    /** Fecha de la hora fija con que se cargan los datos de prueba. */
    protected static final String FECHA_DATOS = "2026-06-15";

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @LocalServerPort
    private int puerto;

    @Autowired
    protected JdbcTemplate jdbc;

    protected record Respuesta(int estado, String cuerpo) {
    }

    protected Respuesta get(String ruta) {
        return enviar(pedido(ruta).GET());
    }

    protected Respuesta post(String ruta, String json) {
        return enviar(pedido(ruta)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)));
    }

    protected Respuesta delete(String ruta) {
        return enviar(pedido(ruta).DELETE());
    }

    protected int contar(String sql, Object... parametros) {
        return jdbc.queryForObject(sql, Integer.class, parametros);
    }

    private HttpRequest.Builder pedido(String ruta) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta));
    }

    private Respuesta enviar(HttpRequest.Builder pedido) {
        try {
            HttpResponse<String> r = HTTP.send(pedido.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return new Respuesta(r.statusCode(), r.body());
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo llamar a la API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Llamada a la API interrumpida", e);
        }
    }
}

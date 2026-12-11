package com.tripservice.tripservice;

import com.tripservice.tripservice.Config.UsuarioAutenticado;
import com.tripservice.tripservice.Service.Usuario.TokenService;
import org.junit.jupiter.api.BeforeEach;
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
 * Cada pedido lleva el token de {@link #token}: por defecto, el del dueño de la
 * agencia 1. Un test puede cambiarlo, o dejarlo en null para llamar sin token.
 */
@Sql(scripts = {
        "classpath:datos/limpiar.sql",
        "file:db/04-datos-prueba.sql",
        "classpath:datos/restaurar-hora.sql"
}, config = @SqlConfig(encoding = "UTF-8"))
public abstract class PruebaApi extends PruebaIntegracion {

    /** Fecha de la hora fija con que se cargan los datos de prueba. */
    protected static final String FECHA_DATOS = "2026-06-15";

    /** Clave de todos los usuarios de db/04-datos-prueba.sql. */
    protected static final String CLAVE_DE_PRUEBA = "clave-de-prueba";

    /** Usuarios de db/04-datos-prueba.sql. */
    protected static final UsuarioAutenticado DUENIO_1 = new UsuarioAutenticado(1, (short) 1, "OWNER", null);
    protected static final UsuarioAutenticado ADMIN_1 = new UsuarioAutenticado(2, (short) 1, "ADMIN", null);
    protected static final UsuarioAutenticado CHOFER_1 = new UsuarioAutenticado(3, (short) 1, "CHOFER", 1);
    protected static final UsuarioAutenticado DUENIO_2 = new UsuarioAutenticado(4, (short) 2, "OWNER", null);

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @LocalServerPort
    private int puerto;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    private TokenService tokens;

    /** Token de acceso que se manda en cada pedido; null para no mandar ninguno. */
    protected String token;

    @BeforeEach
    void usarTokenDelDuenio() {
        token = tokenDe(DUENIO_1);
    }

    protected String tokenDe(UsuarioAutenticado usuario) {
        return tokens.crear(usuario).token();
    }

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

    protected Respuesta put(String ruta, String json) {
        return enviar(pedido(ruta)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)));
    }

    protected Respuesta delete(String ruta) {
        return enviar(pedido(ruta).DELETE());
    }

    protected int contar(String sql, Object... parametros) {
        return jdbc.queryForObject(sql, Integer.class, parametros);
    }

    private HttpRequest.Builder pedido(String ruta) {
        HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta));
        if (token != null) {
            pedido.header("Authorization", "Bearer " + token);
        }
        return pedido;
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

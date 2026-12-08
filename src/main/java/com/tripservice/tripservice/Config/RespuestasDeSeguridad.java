package com.tripservice.tripservice.Config;

import com.tripservice.tripservice.Exception.ManejadorDeErrores;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Respuestas 401 y 403 de la capa de seguridad, con el mismo formato que el resto de los errores. */
public class RespuestasDeSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper json;

    public RespuestasDeSeguridad(JsonMapper json) {
        this.json = json;
    }

    @Override
    public void commence(HttpServletRequest pedido, HttpServletResponse respuesta, AuthenticationException ex)
            throws IOException {
        String detalle = pedido.getAttribute(FiltroJwt.TOKEN_INVALIDO) != null
                ? "El token de acceso no es válido o venció."
                : "Falta el token de acceso.";
        escribir(respuesta, ManejadorDeErrores.problema(HttpStatus.UNAUTHORIZED, detalle, pedido.getRequestURI()));
    }

    @Override
    public void handle(HttpServletRequest pedido, HttpServletResponse respuesta, AccessDeniedException ex)
            throws IOException {
        escribir(respuesta, ManejadorDeErrores.problema(HttpStatus.FORBIDDEN,
                "No tiene permiso para esta operación.", pedido.getRequestURI()));
    }

    private void escribir(HttpServletResponse respuesta, ProblemDetail problema) throws IOException {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("title", problema.getTitle());
        cuerpo.put("status", problema.getStatus());
        cuerpo.put("detail", problema.getDetail());
        cuerpo.put("instance", String.valueOf(problema.getInstance()));
        respuesta.setStatus(problema.getStatus());
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        json.writeValue(respuesta.getOutputStream(), cuerpo);
    }
}

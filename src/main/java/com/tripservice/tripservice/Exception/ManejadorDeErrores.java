package com.tripservice.tripservice.Exception;

import org.springframework.security.access.AccessDeniedException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.Map;

/**
 * Convierte los errores de la API en respuestas {@link ProblemDetail} (RFC 9457):
 * {@code title}, {@code status}, {@code detail} e {@code instance} (la ruta pedida).
 * Los títulos y detalles van en español; un error no previsto responde 500 sin
 * mostrar detalles internos.
 */
@Slf4j
@RestControllerAdvice
public class ManejadorDeErrores extends ResponseEntityExceptionHandler {

    private static final Map<Integer, String> TITULOS = Map.of(
            400, "Pedido inválido",
            401, "No autenticado",
            403, "Acceso denegado",
            404, "No encontrado",
            405, "Método no permitido",
            409, "Conflicto",
            415, "Tipo de contenido no soportado",
            500, "Error interno");

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> noEncontrado(ResourceNotFoundException ex, HttpServletRequest pedido) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), pedido);
    }

    @ExceptionHandler(DatoInvalidoException.class)
    public ResponseEntity<ProblemDetail> datoInvalido(DatoInvalidoException ex, HttpServletRequest pedido) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), pedido);
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ProblemDetail> conflicto(ConflictoException ex, HttpServletRequest pedido) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), pedido);
    }

    /** Un {@code @PreAuthorize} rechazó el pedido: el rol no alcanza. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> sinPermiso(AccessDeniedException ex, HttpServletRequest pedido) {
        return responder(HttpStatus.FORBIDDEN, "No tiene permiso para esta operación.", pedido);
    }

    @ExceptionHandler(NoAutenticadoException.class)
    public ResponseEntity<ProblemDetail> noAutenticado(NoAutenticadoException ex, HttpServletRequest pedido) {
        return responder(HttpStatus.UNAUTHORIZED, ex.getMessage(), pedido);
    }

    /**
     * Error no previsto. En nivel ERROR se registra solo el tipo de error y la ruta: el
     * mensaje de algunas excepciones de la base incluye datos (por ejemplo, un DNI
     * repetido). El detalle completo queda en nivel DEBUG, apagado en producción.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> errorNoPrevisto(Exception ex, HttpServletRequest pedido) {
        log.error("Error no controlado en {} {}: {}", pedido.getMethod(), pedido.getRequestURI(),
                ex.getClass().getName());
        log.debug("Detalle del error no controlado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno.", pedido);
    }

    /** Arma el cuerpo de error con el formato de la API; lo usa también la capa de seguridad. */
    public static ProblemDetail problema(HttpStatus estado, String detalle, String ruta) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo(estado));
        problema.setInstance(URI.create(ruta));
        return problema;
    }

    /** Errores que resuelve Spring MVC (ruta inexistente, parámetro inválido, etc.). */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode estado, WebRequest pedido) {
        ProblemDetail problema = body instanceof ProblemDetail p ? p : ProblemDetail.forStatus(estado);
        problema.setTitle(titulo(estado));
        problema.setDetail(detalle(ex));
        if (pedido instanceof ServletWebRequest web) {
            problema.setInstance(URI.create(web.getRequest().getRequestURI()));
        }
        return super.handleExceptionInternal(ex, problema, headers, estado, pedido);
    }

    private static String detalle(Exception ex) {
        return switch (ex) {
            case NoResourceFoundException _ -> "No existe la ruta pedida.";
            case TypeMismatchException e -> "El parámetro '" + e.getPropertyName() + "' tiene un valor inválido.";
            case MissingServletRequestParameterException e -> "Falta el parámetro '" + e.getParameterName() + "'.";
            case HttpMessageNotReadableException _ -> "El cuerpo del pedido no es válido.";
            case HttpRequestMethodNotSupportedException e -> "El método " + e.getMethod() + " no está permitido en esta ruta.";
            // ResponseStatusException y similares: el motivo lo escribe el código propio.
            case ErrorResponseException e -> e.getBody().getDetail();
            default -> null;
        };
    }

    private static ResponseEntity<ProblemDetail> responder(HttpStatus estado, String detalle, HttpServletRequest pedido) {
        return ResponseEntity.status(estado).body(problema(estado, detalle, pedido.getRequestURI()));
    }

    private static String titulo(HttpStatusCode estado) {
        String titulo = TITULOS.get(estado.value());
        if (titulo != null) {
            return titulo;
        }
        HttpStatus conocido = HttpStatus.resolve(estado.value());
        return conocido != null ? conocido.getReasonPhrase() : "Error";
    }
}

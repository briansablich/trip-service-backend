package com.tripservice.tripservice.Config;

import com.tripservice.tripservice.Service.Usuario.TokenService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lee el token de acceso de {@code Authorization: Bearer ...}. Si es válido, el pedido
 * queda autenticado con un {@link UsuarioAutenticado} y la autoridad {@code ROLE_<rol>}.
 * Si no lo es, sigue sin autenticar: las rutas públicas funcionan igual y las demás
 * responden 401. No es un {@code @Component} para que no se registre dos veces.
 */
@Slf4j
public class FiltroJwt extends OncePerRequestFilter {

    /** Marca que el pedido trajo un token inválido, para elegir el mensaje del 401. */
    static final String TOKEN_INVALIDO = FiltroJwt.class.getName() + ".tokenInvalido";

    private static final String PREFIJO = "Bearer ";

    private final TokenService tokens;
    private final SecurityContextHolderStrategy contextos = SecurityContextHolder.getContextHolderStrategy();

    public FiltroJwt(TokenService tokens) {
        this.tokens = tokens;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        String encabezado = pedido.getHeader(HttpHeaders.AUTHORIZATION);
        if (encabezado != null && encabezado.regionMatches(true, 0, PREFIJO, 0, PREFIJO.length())) {
            try {
                UsuarioAutenticado usuario = tokens.leer(encabezado.substring(PREFIJO.length()).trim());
                SecurityContext contexto = contextos.createEmptyContext();
                contexto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                        usuario, null, List.of(new SimpleGrantedAuthority("ROLE_" + usuario.rol()))));
                contextos.setContext(contexto);
            } catch (JwtException | IllegalArgumentException e) {
                pedido.setAttribute(TOKEN_INVALIDO, Boolean.TRUE);
                log.debug("Token de acceso rechazado: {}", e.getClass().getSimpleName());
            }
        }
        cadena.doFilter(pedido, respuesta);
    }
}

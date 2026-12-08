package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Config.PropiedadesJwt;
import com.tripservice.tripservice.Config.UsuarioAutenticado;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/** Crea y valida los tokens de acceso (JWT firmados con JJWT, D22). */
@Service
public class TokenService {

    public record TokenDeAcceso(String token, Instant vence) {
    }

    private final SecretKey clave;
    private final Duration duracionAcceso;

    public TokenService(PropiedadesJwt propiedades) {
        this.clave = Keys.hmacShaKeyFor(decodificar(propiedades.clave()));
        this.duracionAcceso = propiedades.duracionAcceso();
    }

    public TokenDeAcceso crear(UsuarioAutenticado usuario) {
        Instant ahora = Instant.now();
        Instant vence = ahora.plus(duracionAcceso);
        JwtBuilder jwt = Jwts.builder()
                .subject(usuario.idUsuario().toString())
                .claim("sistema", usuario.idSistema())
                .claim("rol", usuario.rol());
        if (usuario.idChofer() != null) {
            jwt.claim("chofer", usuario.idChofer());
        }
        String token = jwt.issuedAt(Date.from(ahora)).expiration(Date.from(vence)).signWith(clave).compact();
        return new TokenDeAcceso(token, vence);
    }

    /**
     * Valida firma y vencimiento y devuelve quién es. Rechaza tokens sin firma.
     *
     * @throws JwtException si el token no es válido o venció
     */
    public UsuarioAutenticado leer(String token) {
        Claims datos = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
        Number sistema = datos.get("sistema", Number.class);
        String rol = datos.get("rol", String.class);
        Number chofer = datos.get("chofer", Number.class);
        if (datos.getSubject() == null || sistema == null || rol == null) {
            throw new MalformedJwtException("Al token le faltan datos");
        }
        return new UsuarioAutenticado(Integer.valueOf(datos.getSubject()), sistema.shortValue(), rol,
                chofer == null ? null : chofer.intValue());
    }

    private static byte[] decodificar(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalStateException(
                    "Falta la clave de firma de los tokens: definir la variable de entorno JWT_CLAVE (ver README).");
        }
        byte[] bytes;
        try {
            bytes = Decoders.BASE64.decode(clave.trim());
        } catch (DecodingException e) {
            throw new IllegalStateException("JWT_CLAVE tiene que estar en Base64 (ver README).");
        }
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_CLAVE tiene que tener al menos 32 bytes (ver README).");
        }
        return bytes;
    }
}

package com.tripservice.tripservice.Config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Permisos por rol (D11, D24; Fase 2, paso 4). Las constantes van en los
 * {@code @PreAuthorize} de los controllers; los métodos los usan esas expresiones
 * ({@code @permisos...}) y los servicios, para lo que solo se sabe al leer el dato
 * (por ejemplo, de qué chofer es un viaje).
 */
@Component("permisos")
public class Permisos {

    public static final String PUBLICO = "permitAll()";
    public static final String AUTENTICADO = "isAuthenticated()";
    public static final String DUENIO = "hasRole('OWNER')";
    public static final String DUENIO_O_ADMIN = "hasAnyRole('OWNER', 'ADMIN')";
    /** Cualquier rol; si es chofer, el servicio lo limita a lo suyo. */
    public static final String CUALQUIER_ROL = "hasAnyRole('OWNER', 'ADMIN', 'CHOFER')";

    private static final String CHOFER = "CHOFER";

    /** Para expresiones: el usuario es chofer y el id es el de su ficha. */
    public boolean esSuFicha(Integer idChofer) {
        UsuarioAutenticado usuario = actual();
        return usuario != null && CHOFER.equals(usuario.rol())
                && usuario.idChofer() != null && usuario.idChofer().equals(idChofer);
    }

    /** El usuario es chofer: solo puede ver lo suyo. */
    public boolean esChofer() {
        UsuarioAutenticado usuario = actual();
        return usuario != null && CHOFER.equals(usuario.rol());
    }

    /**
     * Puede ver un dato del chofer indicado: dueño y admin, todos; el chofer, solo los
     * suyos. Si no puede, el servicio responde como si el dato no existiera.
     */
    public boolean puedeVerDatoDelChofer(Integer idChoferDelDato) {
        return !esChofer() || esSuFicha(idChoferDelDato);
    }

    /** Usuario autenticado, para guardar quién hizo algo; null sin sesión. */
    public Integer idUsuario() {
        UsuarioAutenticado usuario = actual();
        return usuario == null ? null : usuario.idUsuario();
    }

    /** Ficha del chofer autenticado, o null. */
    public Integer fichaDelChofer() {
        UsuarioAutenticado usuario = actual();
        return usuario == null ? null : usuario.idChofer();
    }

    private static UsuarioAutenticado actual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioAutenticado usuario
                ? usuario : null;
    }
}

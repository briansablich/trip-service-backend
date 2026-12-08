package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Exception.DatoInvalidoException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

/** Validaciones de email y contraseña comunes al registro y al alta de agencia. */
public final class ReglasDeUsuario {

    static final int LARGO_MINIMO_CONTRASENIA = 8;
    /** bcrypt solo usa los primeros 72 bytes. */
    static final int BYTES_MAXIMOS_CONTRASENIA = 72;

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int LARGO_MAXIMO_EMAIL = 50;

    private ReglasDeUsuario() {
    }

    /** Email sin espacios alrededor y en minúsculas; null si no vino. */
    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public static String validarEmail(String email) {
        String normalizado = normalizarEmail(email);
        if (normalizado == null || normalizado.length() > LARGO_MAXIMO_EMAIL || !EMAIL.matcher(normalizado).matches()) {
            throw new DatoInvalidoException("El email no es válido.");
        }
        return normalizado;
    }

    public static void validarContrasenia(String contrasenia) {
        if (contrasenia == null || contrasenia.length() < LARGO_MINIMO_CONTRASENIA) {
            throw new DatoInvalidoException("La contraseña tiene que tener al menos "
                    + LARGO_MINIMO_CONTRASENIA + " caracteres.");
        }
        if (esDemasiadoLarga(contrasenia)) {
            throw new DatoInvalidoException("La contraseña no puede superar los "
                    + BYTES_MAXIMOS_CONTRASENIA + " caracteres.");
        }
    }

    static boolean esDemasiadoLarga(String contrasenia) {
        return contrasenia.getBytes(StandardCharsets.UTF_8).length > BYTES_MAXIMOS_CONTRASENIA;
    }
}

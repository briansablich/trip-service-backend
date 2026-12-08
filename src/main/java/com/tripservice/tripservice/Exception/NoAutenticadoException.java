package com.tripservice.tripservice.Exception;

/** 401: credenciales o sesión inválidas. El mensaje se muestra al cliente. */
public class NoAutenticadoException extends RuntimeException {
    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}

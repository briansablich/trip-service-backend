package com.tripservice.tripservice.Exception;

/** 400: el pedido tiene un dato inválido. El mensaje se muestra al cliente. */
public class DatoInvalidoException extends RuntimeException {
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}

package com.tripservice.tripservice.Exception;

/** 409: el pedido choca con un dato existente (por ejemplo, un email repetido). El mensaje se muestra al cliente. */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}

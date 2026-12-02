package com.stylelunaazul.style_luna_azul_spring.excepcion;

/**
 * Se lanza cuando se busca un registro por su id y no existe (HTTP 404).
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

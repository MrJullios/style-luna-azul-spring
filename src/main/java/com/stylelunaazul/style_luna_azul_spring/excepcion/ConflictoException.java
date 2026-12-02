package com.stylelunaazul.style_luna_azul_spring.excepcion;

/**
 * Se lanza cuando la operación choca con datos que ya existen,
 * por ejemplo un documento repetido o una cita duplicada (HTTP 409).
 */
public class ConflictoException extends RuntimeException {

    private final String campo;

    public ConflictoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}

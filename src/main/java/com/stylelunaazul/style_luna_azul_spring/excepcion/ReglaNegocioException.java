package com.stylelunaazul.style_luna_azul_spring.excepcion;

/**
 * Se lanza cuando los datos tienen el formato correcto pero incumplen
 * una regla del negocio, por ejemplo una cita en una fecha pasada (HTTP 400).
 * Guarda el campo afectado para que la interfaz pueda marcarlo.
 */
public class ReglaNegocioException extends RuntimeException {

    private final String campo;

    public ReglaNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}

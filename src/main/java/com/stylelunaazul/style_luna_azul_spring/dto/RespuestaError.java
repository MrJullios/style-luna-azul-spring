package com.stylelunaazul.style_luna_azul_spring.dto;

import java.util.Map;

/**
 * Cuerpo JSON que se devuelve cuando una petición falla.
 *
 * @param exito   siempre false
 * @param mensaje descripción general del error
 * @param errores errores por campo (nombre del campo y mensaje); puede estar vacío
 */
public record RespuestaError(boolean exito, String mensaje, Map<String, String> errores) {

    public static RespuestaError de(String mensaje) {
        return new RespuestaError(false, mensaje, Map.of());
    }

    public static RespuestaError de(String mensaje, Map<String, String> errores) {
        return new RespuestaError(false, mensaje, errores);
    }
}

package com.stylelunaazul.style_luna_azul_spring.dto;

/**
 * Respuesta simple de confirmación, por ejemplo al eliminar un registro.
 */
public record RespuestaMensaje(boolean exito, String mensaje) {
}

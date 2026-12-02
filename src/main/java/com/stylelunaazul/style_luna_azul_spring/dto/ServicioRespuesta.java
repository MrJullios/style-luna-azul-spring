package com.stylelunaazul.style_luna_azul_spring.dto;

import java.math.BigDecimal;

import com.stylelunaazul.style_luna_azul_spring.modelo.ServicioSpa;

/**
 * Elemento del catálogo de servicios que se muestra en el formulario de citas.
 */
public record ServicioRespuesta(String codigo, String nombre, BigDecimal precioBase) {

    public static ServicioRespuesta desde(ServicioSpa servicio) {
        return new ServicioRespuesta(servicio.name(), servicio.getNombre(), servicio.getPrecioBase());
    }
}

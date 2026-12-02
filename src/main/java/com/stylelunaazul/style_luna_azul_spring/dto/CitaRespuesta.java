package com.stylelunaazul.style_luna_azul_spring.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import com.stylelunaazul.style_luna_azul_spring.modelo.Cita;
import com.stylelunaazul.style_luna_azul_spring.modelo.EstadoCita;
import com.stylelunaazul.style_luna_azul_spring.modelo.ServicioSpa;

/**
 * Datos de una cita que se devuelven al cliente web.
 * Evita exponer la entidad JPA completa y agrega el nombre del cliente y del servicio.
 */
public record CitaRespuesta(
        Integer id,
        Integer clienteId,
        String clienteNombre,
        ServicioSpa servicio,
        String servicioNombre,
        BigDecimal precio,
        LocalDate fecha,
        LocalTime hora,
        EstadoCita estado,
        String observaciones
) {

    /** Convierte una entidad Cita en su respuesta para la API. */
    public static CitaRespuesta desde(Cita cita) {
        return new CitaRespuesta(
                cita.getId(),
                cita.getCliente().getId(),
                cita.getCliente().getNombre(),
                cita.getServicio(),
                cita.getServicio().getNombre(),
                cita.getPrecio(),
                cita.getFecha(),
                cita.getHora(),
                cita.getEstado(),
                cita.getObservaciones()
        );
    }
}

package com.stylelunaazul.style_luna_azul_spring.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import com.stylelunaazul.style_luna_azul_spring.modelo.EstadoCita;
import com.stylelunaazul.style_luna_azul_spring.modelo.ServicioSpa;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Datos que envía el formulario para agendar o actualizar una cita.
 * Aquí se validan tipos, rangos y longitudes; las reglas que dependen
 * de la fecha actual o de la base de datos se validan en CitaServicio.
 */
public record CitaSolicitud(

        @NotNull(message = "Debe seleccionar un cliente.")
        @Positive(message = "El cliente seleccionado no es válido.")
        Integer clienteId,

        @NotNull(message = "Debe seleccionar un servicio.")
        ServicioSpa servicio,

        @NotNull(message = "El precio es obligatorio.")
        @DecimalMin(value = "10000", message = "El precio mínimo es $10.000.")
        @DecimalMax(value = "2000000", message = "El precio máximo es $2.000.000.")
        @Digits(integer = 7, fraction = 0, message = "El precio debe ser un valor entero, sin decimales.")
        BigDecimal precio,

        @NotNull(message = "La fecha de la cita es obligatoria.")
        LocalDate fecha,

        @NotNull(message = "La hora de la cita es obligatoria.")
        LocalTime hora,

        /** Si no se envía, la cita queda PENDIENTE. */
        EstadoCita estado,

        @Size(max = 250, message = "Las observaciones no pueden superar 250 caracteres.")
        @Pattern(regexp = "^[^<>{}\\[\\];$`]*$", message = "Las observaciones no admiten los caracteres < > { } [ ] ; $ `")
        String observaciones
) {
}

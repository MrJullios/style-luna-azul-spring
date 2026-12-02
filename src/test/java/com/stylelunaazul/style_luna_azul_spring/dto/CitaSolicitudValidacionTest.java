package com.stylelunaazul.style_luna_azul_spring.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.stylelunaazul.style_luna_azul_spring.modelo.EstadoCita;
import com.stylelunaazul.style_luna_azul_spring.modelo.ServicioSpa;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * Pruebas de las validaciones de los datos de una cita:
 * campos obligatorios, rangos numéricos, decimales, longitud y caracteres especiales.
 */
@DisplayName("Validaciones de CitaSolicitud")
class CitaSolicitudValidacionTest {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void iniciar() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void cerrar() {
        fabrica.close();
    }

    private CitaSolicitud solicitud(BigDecimal precio, String observaciones) {
        return new CitaSolicitud(1, ServicioSpa.CORTE_CABELLO, precio,
                LocalDate.of(2026, 12, 15), LocalTime.of(10, 30), EstadoCita.PENDIENTE, observaciones);
    }

    private Set<String> camposConError(CitaSolicitud solicitud) {
        return validador.validate(solicitud).stream()
                .map(e -> e.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    @DisplayName("PV-10 Cita con datos correctos no tiene errores")
    void citaValida() {
        assertThat(camposConError(solicitud(new BigDecimal("35000"), "Corte en capas"))).isEmpty();
    }

    @Test
    @DisplayName("PV-11 Cliente, servicio, precio, fecha y hora son obligatorios")
    void camposObligatorios() {
        CitaSolicitud vacia = new CitaSolicitud(null, null, null, null, null, null, null);
        assertThat(camposConError(vacia)).contains("clienteId", "servicio", "precio", "fecha", "hora");
    }

    @ParameterizedTest(name = "Precio fuera de rango: {0}")
    @ValueSource(strings = {"-5000", "0", "9999", "2000001"})
    @DisplayName("PV-12 El precio debe estar entre $10.000 y $2.000.000")
    void precioFueraDeRango(String precio) {
        assertThat(camposConError(solicitud(new BigDecimal(precio), null))).containsExactly("precio");
    }

    @Test
    @DisplayName("PV-13 El precio no admite decimales")
    void precioConDecimales() {
        assertThat(camposConError(solicitud(new BigDecimal("35000.50"), null))).containsExactly("precio");
    }

    @Test
    @DisplayName("PV-14 Las observaciones no pueden superar 250 caracteres")
    void observacionesMuyLargas() {
        assertThat(camposConError(solicitud(new BigDecimal("35000"), "a".repeat(251)))).containsExactly("observaciones");
    }

    @ParameterizedTest(name = "Observación no válida: \"{0}\"")
    @ValueSource(strings = {"<script>alert(1)</script>", "Pago {total}", "DROP TABLE citas;", "Costo $50"})
    @DisplayName("PV-15 Las observaciones rechazan caracteres especiales peligrosos")
    void observacionesConCaracteresEspeciales(String texto) {
        assertThat(camposConError(solicitud(new BigDecimal("35000"), texto))).containsExactly("observaciones");
    }
}

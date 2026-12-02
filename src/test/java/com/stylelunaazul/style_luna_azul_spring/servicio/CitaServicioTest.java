package com.stylelunaazul.style_luna_azul_spring.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.stylelunaazul.style_luna_azul_spring.dto.CitaRespuesta;
import com.stylelunaazul.style_luna_azul_spring.dto.CitaSolicitud;
import com.stylelunaazul.style_luna_azul_spring.excepcion.ConflictoException;
import com.stylelunaazul.style_luna_azul_spring.excepcion.RecursoNoEncontradoException;
import com.stylelunaazul.style_luna_azul_spring.excepcion.ReglaNegocioException;
import com.stylelunaazul.style_luna_azul_spring.modelo.Cita;
import com.stylelunaazul.style_luna_azul_spring.modelo.Cliente;
import com.stylelunaazul.style_luna_azul_spring.modelo.EstadoCita;
import com.stylelunaazul.style_luna_azul_spring.modelo.ServicioSpa;
import com.stylelunaazul.style_luna_azul_spring.repositorio.CitaRepositorio;
import com.stylelunaazul.style_luna_azul_spring.repositorio.ClienteRepositorio;

/**
 * Pruebas de las reglas de negocio de las citas.
 * El reloj se fija en el 1 de diciembre de 2026 a las 9:00 a. m. para que el resultado no dependa del día.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Reglas de negocio de CitaServicio")
class CitaServicioTest {

    private static final ZoneId ZONA = ZoneId.of("America/Bogota");
    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    @Mock
    private CitaRepositorio citaRepositorio;

    @Mock
    private ClienteRepositorio clienteRepositorio;

    private CitaServicio servicio;
    private Cliente cliente;

    @BeforeEach
    void preparar() {
        Clock reloj = Clock.fixed(ZonedDateTime.of(HOY, LocalTime.of(9, 0), ZONA).toInstant(), ZONA);
        servicio = new CitaServicio(citaRepositorio, clienteRepositorio, reloj);
        cliente = new Cliente("1098765432", "Laura Gómez Pérez", "laura.gomez@correo.com", "3104567890", LocalDate.of(1995, 4, 12));
        cliente.setId(1);
    }

    private CitaSolicitud solicitud(LocalDate fecha, LocalTime hora) {
        return new CitaSolicitud(1, ServicioSpa.MANICURE, new BigDecimal("25000"), fecha, hora, null, "Esmalte rojo");
    }

    @Test
    @DisplayName("PN-01 Agenda una cita válida y queda PENDIENTE")
    void agendaCitaValida() {
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(cliente));
        when(citaRepositorio.save(any(Cita.class))).thenAnswer(invocacion -> {
            Cita cita = invocacion.getArgument(0);
            cita.setId(10);
            return cita;
        });

        CitaRespuesta respuesta = servicio.crear(solicitud(HOY.plusDays(2), LocalTime.of(10, 30)));

        assertThat(respuesta.id()).isEqualTo(10);
        assertThat(respuesta.estado()).isEqualTo(EstadoCita.PENDIENTE);
        assertThat(respuesta.clienteNombre()).isEqualTo("Laura Gómez Pérez");
    }

    @Test
    @DisplayName("PN-02 Rechaza una fecha anterior a hoy")
    void rechazaFechaPasada() {
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(cliente));
        assertThatThrownBy(() -> servicio.crear(solicitud(HOY.minusDays(1), LocalTime.of(10, 0))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("anterior a hoy");
        verify(citaRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("PN-03 Rechaza una fecha a más de 6 meses")
    void rechazaFechaLejana() {
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(cliente));
        assertThatThrownBy(() -> servicio.crear(solicitud(HOY.plusMonths(7), LocalTime.of(10, 0))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("6 meses");
    }

    @Test
    @DisplayName("PN-04 Rechaza horas fuera del horario de atención")
    void rechazaHoraFueraDeHorario() {
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(cliente));
        assertThatThrownBy(() -> servicio.crear(solicitud(HOY.plusDays(1), LocalTime.of(7, 0))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("horario");
        assertThatThrownBy(() -> servicio.crear(solicitud(HOY.plusDays(1), LocalTime.of(19, 0))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("horario");
    }

    @Test
    @DisplayName("PN-05 Rechaza horas que no son en punto o a la media hora")
    void rechazaMinutosNoValidos() {
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(cliente));
        assertThatThrownBy(() -> servicio.crear(solicitud(HOY.plusDays(1), LocalTime.of(10, 15))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("media hora");
    }

    @Test
    @DisplayName("PN-06 Rechaza una hora que ya pasó el día de hoy")
    void rechazaHoraPasadaHoy() {
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(cliente));
        assertThatThrownBy(() -> servicio.crear(solicitud(HOY, LocalTime.of(8, 30))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ya pasó");
    }

    @Test
    @DisplayName("PN-07 Un cliente inactivo no puede agendar")
    void clienteInactivoNoAgenda() {
        cliente.setActivo(false);
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(cliente));
        assertThatThrownBy(() -> servicio.crear(solicitud(HOY.plusDays(1), LocalTime.of(10, 0))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("inactivo");
    }

    @Test
    @DisplayName("PN-08 Un cliente no puede tener dos citas a la misma hora")
    void rechazaCitaDuplicada() {
        LocalDate fecha = HOY.plusDays(1);
        LocalTime hora = LocalTime.of(10, 0);
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(cliente));
        when(citaRepositorio.existsByClienteIdAndFechaAndHora(1, fecha, hora)).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(solicitud(fecha, hora)))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    @DisplayName("PN-09 Una cita completada no se puede modificar")
    void citaCompletadaNoSeModifica() {
        Cita cita = new Cita();
        cita.setId(5);
        cita.setCliente(cliente);
        cita.setEstado(EstadoCita.COMPLETADA);
        when(citaRepositorio.findById(5)).thenReturn(Optional.of(cita));
        assertThatThrownBy(() -> servicio.actualizar(5, solicitud(HOY.plusDays(1), LocalTime.of(10, 0))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("completada");
    }

    @Test
    @DisplayName("PN-10 Consultar una cita que no existe devuelve 404")
    void citaNoExiste() {
        when(citaRepositorio.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.consultar(99))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}

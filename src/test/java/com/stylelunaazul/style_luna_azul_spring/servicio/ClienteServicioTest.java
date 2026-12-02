package com.stylelunaazul.style_luna_azul_spring.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

import com.stylelunaazul.style_luna_azul_spring.excepcion.ConflictoException;
import com.stylelunaazul.style_luna_azul_spring.excepcion.ReglaNegocioException;
import com.stylelunaazul.style_luna_azul_spring.modelo.Cliente;
import com.stylelunaazul.style_luna_azul_spring.repositorio.CitaRepositorio;
import com.stylelunaazul.style_luna_azul_spring.repositorio.ClienteRepositorio;

/**
 * Pruebas de las reglas de negocio de los clientes.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Reglas de negocio de ClienteServicio")
class ClienteServicioTest {

    private static final ZoneId ZONA = ZoneId.of("America/Bogota");
    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    @Mock
    private ClienteRepositorio clienteRepositorio;

    @Mock
    private CitaRepositorio citaRepositorio;

    private ClienteServicio servicio;

    @BeforeEach
    void preparar() {
        Clock reloj = Clock.fixed(ZonedDateTime.of(HOY, LocalTime.NOON, ZONA).toInstant(), ZONA);
        servicio = new ClienteServicio(clienteRepositorio, citaRepositorio, reloj);
    }

    private Cliente cliente(LocalDate fechaNacimiento) {
        return new Cliente("1098765432", "  Laura   Gómez Pérez ", " Laura.Gomez@Correo.com ", "3104567890", fechaNacimiento);
    }

    @Test
    @DisplayName("PN-11 Registra un cliente y normaliza nombre y correo")
    void registraYNormaliza() {
        when(clienteRepositorio.save(any(Cliente.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Cliente guardado = servicio.crear(cliente(LocalDate.of(1995, 4, 12)));

        assertThat(guardado.getNombre()).isEqualTo("Laura Gómez Pérez");
        assertThat(guardado.getCorreo()).isEqualTo("laura.gomez@correo.com");
        assertThat(guardado.getActivo()).isTrue();
    }

    @Test
    @DisplayName("PN-12 Rechaza clientes menores de 14 años")
    void rechazaMenorDeEdad() {
        assertThatThrownBy(() -> servicio.crear(cliente(HOY.minusYears(13))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("14 años");
        verify(clienteRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("PN-13 Rechaza fechas de nacimiento de más de 100 años")
    void rechazaEdadMayorA100() {
        assertThatThrownBy(() -> servicio.crear(cliente(LocalDate.of(1900, 1, 1))))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("PN-14 Rechaza un documento repetido")
    void rechazaDocumentoDuplicado() {
        when(clienteRepositorio.existsByDocumento("1098765432")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(cliente(LocalDate.of(1995, 4, 12))))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("documento");
    }

    @Test
    @DisplayName("PN-15 Rechaza un correo repetido")
    void rechazaCorreoDuplicado() {
        when(clienteRepositorio.existsByCorreoIgnoreCase("laura.gomez@correo.com")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(cliente(LocalDate.of(1995, 4, 12))))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("correo");
    }

    @Test
    @DisplayName("PN-16 No elimina un cliente que tiene citas")
    void noEliminaClienteConCitas() {
        Cliente existente = cliente(LocalDate.of(1995, 4, 12));
        existente.setId(1);
        when(clienteRepositorio.findById(1)).thenReturn(Optional.of(existente));
        when(citaRepositorio.existsByClienteId(1)).thenReturn(true);

        assertThatThrownBy(() -> servicio.eliminar(1))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("tiene citas");
        verify(clienteRepositorio, never()).delete(any());
    }
}

package com.stylelunaazul.style_luna_azul_spring.repositorio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.stylelunaazul.style_luna_azul_spring.modelo.Cita;

/**
 * Acceso a datos de la tabla citas.
 */
@Repository
public interface CitaRepositorio extends JpaRepository<Cita, Integer> {

    List<Cita> findAllByOrderByFechaAscHoraAsc();

    boolean existsByClienteId(Integer clienteId);

    /** Verifica si el cliente ya tiene una cita en la misma fecha y hora. */
    boolean existsByClienteIdAndFechaAndHora(Integer clienteId, LocalDate fecha, LocalTime hora);

    /** Igual que el anterior, pero excluye la cita que se está editando. */
    boolean existsByClienteIdAndFechaAndHoraAndIdNot(Integer clienteId, LocalDate fecha, LocalTime hora, Integer id);
}

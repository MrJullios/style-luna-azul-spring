package com.stylelunaazul.style_luna_azul_spring.servicio;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylelunaazul.style_luna_azul_spring.dto.CitaRespuesta;
import com.stylelunaazul.style_luna_azul_spring.dto.CitaSolicitud;
import com.stylelunaazul.style_luna_azul_spring.excepcion.ConflictoException;
import com.stylelunaazul.style_luna_azul_spring.excepcion.RecursoNoEncontradoException;
import com.stylelunaazul.style_luna_azul_spring.excepcion.ReglaNegocioException;
import com.stylelunaazul.style_luna_azul_spring.modelo.Cita;
import com.stylelunaazul.style_luna_azul_spring.modelo.Cliente;
import com.stylelunaazul.style_luna_azul_spring.modelo.EstadoCita;
import com.stylelunaazul.style_luna_azul_spring.repositorio.CitaRepositorio;
import com.stylelunaazul.style_luna_azul_spring.repositorio.ClienteRepositorio;

/**
 * Lógica de negocio del módulo de citas: agendar, consultar, reprogramar y eliminar.
 */
@Service
public class CitaServicio {

    /** Hora de apertura del salón. */
    public static final LocalTime HORA_APERTURA = LocalTime.of(8, 0);

    /** Última hora en la que se puede iniciar una cita. */
    public static final LocalTime ULTIMA_HORA = LocalTime.of(18, 30);

    /** Máximo de meses hacia adelante para agendar. */
    public static final int MESES_MAXIMOS = 6;

    private final CitaRepositorio citaRepositorio;
    private final ClienteRepositorio clienteRepositorio;
    private final Clock reloj;

    public CitaServicio(CitaRepositorio citaRepositorio, ClienteRepositorio clienteRepositorio, Clock reloj) {
        this.citaRepositorio = citaRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.reloj = reloj;
    }

    /** Lista las citas ordenadas por fecha y hora, con filtros opcionales. */
    @Transactional(readOnly = true)
    public List<CitaRespuesta> listar(LocalDate fecha, EstadoCita estado, Integer clienteId) {
        return citaRepositorio.findAllByOrderByFechaAscHoraAsc().stream()
                .filter(cita -> fecha == null || cita.getFecha().equals(fecha))
                .filter(cita -> estado == null || cita.getEstado() == estado)
                .filter(cita -> clienteId == null || cita.getCliente().getId().equals(clienteId))
                .map(CitaRespuesta::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public CitaRespuesta consultar(Integer id) {
        return CitaRespuesta.desde(buscarEntidad(id));
    }

    /** Agenda una cita nueva. */
    @Transactional
    public CitaRespuesta crear(CitaSolicitud solicitud) {
        Cliente cliente = buscarClienteActivo(solicitud.clienteId());
        validarFechaHora(solicitud.fecha(), solicitud.hora());
        if (citaRepositorio.existsByClienteIdAndFechaAndHora(cliente.getId(), solicitud.fecha(), solicitud.hora())) {
            throw new ConflictoException("hora", "El cliente ya tiene una cita el " + solicitud.fecha() + " a las " + solicitud.hora() + ".");
        }
        Cita cita = new Cita();
        copiarDatos(solicitud, cita, cliente);
        return CitaRespuesta.desde(citaRepositorio.save(cita));
    }

    /** Actualiza o reprograma una cita existente. */
    @Transactional
    public CitaRespuesta actualizar(Integer id, CitaSolicitud solicitud) {
        Cita cita = buscarEntidad(id);
        if (cita.getEstado() == EstadoCita.COMPLETADA) {
            throw new ReglaNegocioException("estado", "Una cita completada no se puede modificar.");
        }
        Cliente cliente = buscarClienteActivo(solicitud.clienteId());
        // La fecha y la hora solo se revalidan si cambian, para poder actualizar el estado de citas ya pasadas.
        boolean cambiaHorario = !cita.getFecha().equals(solicitud.fecha()) || !cita.getHora().equals(solicitud.hora());
        if (cambiaHorario) {
            validarFechaHora(solicitud.fecha(), solicitud.hora());
        }
        if (citaRepositorio.existsByClienteIdAndFechaAndHoraAndIdNot(cliente.getId(), solicitud.fecha(), solicitud.hora(), id)) {
            throw new ConflictoException("hora", "El cliente ya tiene otra cita el " + solicitud.fecha() + " a las " + solicitud.hora() + ".");
        }
        copiarDatos(solicitud, cita, cliente);
        return CitaRespuesta.desde(citaRepositorio.save(cita));
    }

    @Transactional
    public void eliminar(Integer id) {
        citaRepositorio.delete(buscarEntidad(id));
    }

    private Cita buscarEntidad(Integer id) {
        return citaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una cita con id " + id + "."));
    }

    /** El cliente debe existir y estar activo para agendar. */
    private Cliente buscarClienteActivo(Integer clienteId) {
        Cliente cliente = clienteRepositorio.findById(clienteId)
                .orElseThrow(() -> new ReglaNegocioException("clienteId", "El cliente seleccionado no existe."));
        if (!Boolean.TRUE.equals(cliente.getActivo())) {
            throw new ReglaNegocioException("clienteId", "El cliente " + cliente.getNombre() + " está inactivo y no puede agendar citas.");
        }
        return cliente;
    }

    /**
     * Reglas de fecha y hora:
     * no se agenda en el pasado, ni a más de 6 meses, ni fuera del horario
     * de 8:00 a. m. a 6:30 p. m., y solo en franjas de 30 minutos.
     */
    private void validarFechaHora(LocalDate fecha, LocalTime hora) {
        LocalDate hoy = LocalDate.now(reloj);
        if (fecha.isBefore(hoy)) {
            throw new ReglaNegocioException("fecha", "La fecha de la cita no puede ser anterior a hoy.");
        }
        if (fecha.isAfter(hoy.plusMonths(MESES_MAXIMOS))) {
            throw new ReglaNegocioException("fecha", "Solo se pueden agendar citas hasta " + MESES_MAXIMOS + " meses adelante.");
        }
        if (hora.isBefore(HORA_APERTURA) || hora.isAfter(ULTIMA_HORA)) {
            throw new ReglaNegocioException("hora", "El horario de atención para iniciar citas es de 08:00 a 18:30.");
        }
        if (hora.getMinute() % 30 != 0 || hora.getSecond() != 0) {
            throw new ReglaNegocioException("hora", "Las citas se agendan en punto o a la media hora (ejemplo: 10:00 o 10:30).");
        }
        if (fecha.equals(hoy) && hora.isBefore(LocalTime.now(reloj))) {
            throw new ReglaNegocioException("hora", "La hora de la cita ya pasó para el día de hoy.");
        }
    }

    /** Copia los datos validados de la solicitud a la entidad. */
    private void copiarDatos(CitaSolicitud solicitud, Cita cita, Cliente cliente) {
        cita.setCliente(cliente);
        cita.setServicio(solicitud.servicio());
        cita.setPrecio(solicitud.precio());
        cita.setFecha(solicitud.fecha());
        cita.setHora(solicitud.hora());
        cita.setEstado(solicitud.estado() == null ? EstadoCita.PENDIENTE : solicitud.estado());
        String observaciones = solicitud.observaciones();
        cita.setObservaciones(observaciones == null || observaciones.isBlank() ? null : observaciones.trim());
    }
}

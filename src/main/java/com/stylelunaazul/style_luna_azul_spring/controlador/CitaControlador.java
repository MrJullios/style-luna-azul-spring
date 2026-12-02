package com.stylelunaazul.style_luna_azul_spring.controlador;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stylelunaazul.style_luna_azul_spring.dto.CitaRespuesta;
import com.stylelunaazul.style_luna_azul_spring.dto.CitaSolicitud;
import com.stylelunaazul.style_luna_azul_spring.dto.RespuestaMensaje;
import com.stylelunaazul.style_luna_azul_spring.dto.ServicioRespuesta;
import com.stylelunaazul.style_luna_azul_spring.modelo.EstadoCita;
import com.stylelunaazul.style_luna_azul_spring.modelo.ServicioSpa;
import com.stylelunaazul.style_luna_azul_spring.servicio.CitaServicio;

import jakarta.validation.Valid;

/**
 * API REST de citas: /api/citas
 */
@RestController
@RequestMapping("/api/citas")
public class CitaControlador {

    private final CitaServicio citaServicio;

    public CitaControlador(CitaServicio citaServicio) {
        this.citaServicio = citaServicio;
    }

    /** GET /api/citas?fecha=AAAA-MM-DD&estado=PENDIENTE&clienteId=1 - Lista con filtros opcionales (200). */
    @GetMapping
    public List<CitaRespuesta> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) EstadoCita estado,
            @RequestParam(required = false) Integer clienteId) {
        return citaServicio.listar(fecha, estado, clienteId);
    }

    /** GET /api/citas/servicios - Catálogo de servicios con su precio base (200). */
    @GetMapping("/servicios")
    public List<ServicioRespuesta> servicios() {
        return Arrays.stream(ServicioSpa.values()).map(ServicioRespuesta::desde).toList();
    }

    /** GET /api/citas/{id} - Consulta una cita (200 o 404). */
    @GetMapping("/{id}")
    public CitaRespuesta consultar(@PathVariable Integer id) {
        return citaServicio.consultar(id);
    }

    /** POST /api/citas - Agenda una cita (201, 400 o 409). */
    @PostMapping
    public ResponseEntity<CitaRespuesta> crear(@Valid @RequestBody CitaSolicitud solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(citaServicio.crear(solicitud));
    }

    /** PUT /api/citas/{id} - Actualiza o reprograma una cita (200, 400, 404 o 409). */
    @PutMapping("/{id}")
    public CitaRespuesta actualizar(@PathVariable Integer id, @Valid @RequestBody CitaSolicitud solicitud) {
        return citaServicio.actualizar(id, solicitud);
    }

    /** DELETE /api/citas/{id} - Elimina una cita (200 o 404). */
    @DeleteMapping("/{id}")
    public RespuestaMensaje eliminar(@PathVariable Integer id) {
        citaServicio.eliminar(id);
        return new RespuestaMensaje(true, "Cita eliminada correctamente.");
    }
}

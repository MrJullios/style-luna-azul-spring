package com.stylelunaazul.style_luna_azul_spring.servicio;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylelunaazul.style_luna_azul_spring.excepcion.ConflictoException;
import com.stylelunaazul.style_luna_azul_spring.excepcion.RecursoNoEncontradoException;
import com.stylelunaazul.style_luna_azul_spring.excepcion.ReglaNegocioException;
import com.stylelunaazul.style_luna_azul_spring.modelo.Cliente;
import com.stylelunaazul.style_luna_azul_spring.repositorio.CitaRepositorio;
import com.stylelunaazul.style_luna_azul_spring.repositorio.ClienteRepositorio;

/**
 * Lógica de negocio del módulo de clientes: registrar, consultar, actualizar y eliminar.
 */
@Service
public class ClienteServicio {

    /** Edad mínima para registrarse como cliente del spa. */
    public static final int EDAD_MINIMA = 14;

    /** Edad máxima aceptada, para descartar fechas de nacimiento erradas. */
    public static final int EDAD_MAXIMA = 100;

    private final ClienteRepositorio clienteRepositorio;
    private final CitaRepositorio citaRepositorio;
    private final Clock reloj;

    public ClienteServicio(ClienteRepositorio clienteRepositorio, CitaRepositorio citaRepositorio, Clock reloj) {
        this.clienteRepositorio = clienteRepositorio;
        this.citaRepositorio = citaRepositorio;
        this.reloj = reloj;
    }

    /** Lista todos los clientes o los que coinciden con el texto buscado. */
    @Transactional(readOnly = true)
    public List<Cliente> listar(String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return clienteRepositorio.findAllByOrderByNombreAsc();
        }
        String texto = buscar.trim();
        return clienteRepositorio.findByNombreContainingIgnoreCaseOrDocumentoContainingOrderByNombreAsc(texto, texto);
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Integer id) {
        return clienteRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un cliente con id " + id + "."));
    }

    /** Registra un cliente nuevo después de validar edad y datos únicos. */
    @Transactional
    public Cliente crear(Cliente cliente) {
        normalizar(cliente);
        validarEdad(cliente.getFechaNacimiento());
        if (clienteRepositorio.existsByDocumento(cliente.getDocumento())) {
            throw new ConflictoException("documento", "Ya existe un cliente con el documento " + cliente.getDocumento() + ".");
        }
        if (clienteRepositorio.existsByCorreoIgnoreCase(cliente.getCorreo())) {
            throw new ConflictoException("correo", "Ya existe un cliente con el correo " + cliente.getCorreo() + ".");
        }
        cliente.setId(null); // el id siempre lo genera la base de datos
        if (cliente.getActivo() == null) {
            cliente.setActivo(Boolean.TRUE);
        }
        return clienteRepositorio.save(cliente);
    }

    /** Actualiza los datos de un cliente existente. */
    @Transactional
    public Cliente actualizar(Integer id, Cliente datos) {
        Cliente cliente = buscarPorId(id);
        normalizar(datos);
        validarEdad(datos.getFechaNacimiento());
        if (clienteRepositorio.existsByDocumentoAndIdNot(datos.getDocumento(), id)) {
            throw new ConflictoException("documento", "Otro cliente ya tiene el documento " + datos.getDocumento() + ".");
        }
        if (clienteRepositorio.existsByCorreoIgnoreCaseAndIdNot(datos.getCorreo(), id)) {
            throw new ConflictoException("correo", "Otro cliente ya tiene el correo " + datos.getCorreo() + ".");
        }
        cliente.setDocumento(datos.getDocumento());
        cliente.setNombre(datos.getNombre());
        cliente.setCorreo(datos.getCorreo());
        cliente.setTelefono(datos.getTelefono());
        cliente.setFechaNacimiento(datos.getFechaNacimiento());
        cliente.setActivo(datos.getActivo() == null ? Boolean.TRUE : datos.getActivo());
        return clienteRepositorio.save(cliente);
    }

    /** Elimina un cliente solo si no tiene citas registradas. */
    @Transactional
    public void eliminar(Integer id) {
        Cliente cliente = buscarPorId(id);
        if (citaRepositorio.existsByClienteId(id)) {
            throw new ConflictoException(null,
                    "No se puede eliminar a " + cliente.getNombre() + " porque tiene citas registradas. Puede marcarlo como inactivo.");
        }
        clienteRepositorio.delete(cliente);
    }

    /** Verifica que la edad esté entre la mínima y la máxima permitidas. */
    private void validarEdad(LocalDate fechaNacimiento) {
        int edad = Period.between(fechaNacimiento, LocalDate.now(reloj)).getYears();
        if (edad < EDAD_MINIMA) {
            throw new ReglaNegocioException("fechaNacimiento", "El cliente debe tener al menos " + EDAD_MINIMA + " años.");
        }
        if (edad > EDAD_MAXIMA) {
            throw new ReglaNegocioException("fechaNacimiento", "La fecha de nacimiento no es válida (más de " + EDAD_MAXIMA + " años).");
        }
    }

    /** Quita espacios sobrantes y pasa el correo a minúsculas antes de guardar. */
    private void normalizar(Cliente cliente) {
        cliente.setNombre(cliente.getNombre().trim().replaceAll("\\s+", " "));
        cliente.setDocumento(cliente.getDocumento().trim());
        cliente.setCorreo(cliente.getCorreo().trim().toLowerCase(Locale.ROOT));
        cliente.setTelefono(cliente.getTelefono().trim());
    }
}

package com.stylelunaazul.style_luna_azul_spring.controlador;

import java.util.List;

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

import com.stylelunaazul.style_luna_azul_spring.dto.RespuestaMensaje;
import com.stylelunaazul.style_luna_azul_spring.modelo.Cliente;
import com.stylelunaazul.style_luna_azul_spring.servicio.ClienteServicio;

import jakarta.validation.Valid;

/**
 * API REST de clientes: /api/clientes
 */
@RestController
@RequestMapping("/api/clientes")
public class ClienteControlador {

    private final ClienteServicio clienteServicio;

    public ClienteControlador(ClienteServicio clienteServicio) {
        this.clienteServicio = clienteServicio;
    }

    /** GET /api/clientes?buscar=texto - Lista o busca clientes (200). */
    @GetMapping
    public List<Cliente> listar(@RequestParam(required = false) String buscar) {
        return clienteServicio.listar(buscar);
    }

    /** GET /api/clientes/{id} - Consulta un cliente (200 o 404). */
    @GetMapping("/{id}")
    public Cliente consultar(@PathVariable Integer id) {
        return clienteServicio.buscarPorId(id);
    }

    /** POST /api/clientes - Registra un cliente (201, 400 o 409). */
    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody Cliente cliente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteServicio.crear(cliente));
    }

    /** PUT /api/clientes/{id} - Actualiza un cliente (200, 400, 404 o 409). */
    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable Integer id, @Valid @RequestBody Cliente cliente) {
        return clienteServicio.actualizar(id, cliente);
    }

    /** DELETE /api/clientes/{id} - Elimina un cliente sin citas (200, 404 o 409). */
    @DeleteMapping("/{id}")
    public RespuestaMensaje eliminar(@PathVariable Integer id) {
        clienteServicio.eliminar(id);
        return new RespuestaMensaje(true, "Cliente eliminado correctamente.");
    }
}

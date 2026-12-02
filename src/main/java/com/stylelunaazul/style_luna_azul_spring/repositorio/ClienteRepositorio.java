package com.stylelunaazul.style_luna_azul_spring.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.stylelunaazul.style_luna_azul_spring.modelo.Cliente;

/**
 * Acceso a datos de la tabla clientes.
 * Spring Data JPA genera las consultas a partir del nombre de cada método.
 */
@Repository
public interface ClienteRepositorio extends JpaRepository<Cliente, Integer> {

    boolean existsByDocumento(String documento);

    boolean existsByDocumentoAndIdNot(String documento, Integer id);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Integer id);

    List<Cliente> findAllByOrderByNombreAsc();

    /** Búsqueda por parte del nombre o del documento. */
    List<Cliente> findByNombreContainingIgnoreCaseOrDocumentoContainingOrderByNombreAsc(String nombre, String documento);
}

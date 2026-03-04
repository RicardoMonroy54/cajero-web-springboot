package com.ricardo.cajero.repository;

import com.ricardo.cajero.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Repositorio JPA para la entidad Cliente.
 * Permite operaciones CRUD y consultas por documento.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Busca un cliente por su documento.
     *
     * @param documento Documento único del cliente.
     * @return Optional con el cliente si existe.
     */
    Optional<Cliente> findByDocumento(String documento);
}
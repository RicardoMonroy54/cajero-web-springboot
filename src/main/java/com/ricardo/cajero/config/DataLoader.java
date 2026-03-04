package com.ricardo.cajero.config;

import com.ricardo.cajero.model.Cliente;
import com.ricardo.cajero.repository.ClienteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Cargador de datos iniciales.
 *
 * Inserta clientes de ejemplo al iniciar la aplicación, solo si la tabla está vacía.
 * Esto garantiza el requisito de tener mínimo 3 clientes en base de datos.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final ClienteRepository clienteRepository;

    public DataLoader(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public void run(String... args) {

        // Si ya hay clientes, no volvemos a insertar para evitar duplicados
        if (clienteRepository.count() > 0) {
            return;
        }

        Cliente c1 = new Cliente("1001", "Ruddy", 120000, "1234");
        Cliente c2 = new Cliente("1002", "Ricardo", 50000, "1111");
        Cliente c3 = new Cliente("1003", "Alejandro", 10000, "2222");
        clienteRepository.save(c1);
        clienteRepository.save(c2);
        clienteRepository.save(c3);
    }
}
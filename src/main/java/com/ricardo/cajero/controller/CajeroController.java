package com.ricardo.cajero.controller;

import com.ricardo.cajero.model.Cliente;
import com.ricardo.cajero.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Controlador del Cajero.
 * Expone endpoints para consultar clientes, consultar saldo, retirar y transferir.
 */
@RestController
@RequestMapping("/api/cajero")
public class CajeroController {

    private final ClienteRepository clienteRepository;

    public CajeroController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @GetMapping("/clientes")
    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }

    @GetMapping("/saldo/{documento}")
    public ResponseEntity<String> consultarSaldo(@PathVariable String documento) {
        Optional<Cliente> clienteOpt = clienteRepository.findByDocumento(documento);

        if (clienteOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cliente no encontrado con documento: " + documento);
        }

        Cliente cliente = clienteOpt.get();
        return ResponseEntity.ok("Saldo de " + cliente.getNombre() + " (" + cliente.getDocumento() + "): " + cliente.getSaldo());
    }

    @PostMapping("/retirar/{documento}")
    public ResponseEntity<String> retirar(@PathVariable String documento, @RequestParam double monto) {
        Optional<Cliente> clienteOpt = clienteRepository.findByDocumento(documento);

        if (clienteOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cliente no encontrado con documento: " + documento);
        }

        if (monto <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El monto debe ser mayor que 0.");
        }

        Cliente cliente = clienteOpt.get();

        boolean retiroOk = cliente.retirar(monto);
        if (!retiroOk) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("No se pudo retirar. Verifique saldo disponible.");
        }

        clienteRepository.save(cliente);

        return ResponseEntity.ok("Retiro exitoso. Nuevo saldo: " + cliente.getSaldo());
    }

    @PostMapping("/transferir")
    public ResponseEntity<String> transferir(@RequestParam String origen,
                                             @RequestParam String destino,
                                             @RequestParam double monto) {

        if (monto <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El monto debe ser mayor que 0.");
        }

        Optional<Cliente> origenOpt = clienteRepository.findByDocumento(origen);
        Optional<Cliente> destinoOpt = clienteRepository.findByDocumento(destino);

        if (origenOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cliente origen no encontrado: " + origen);
        }
        if (destinoOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cliente destino no encontrado: " + destino);
        }

        Cliente clienteOrigen = origenOpt.get();
        Cliente clienteDestino = destinoOpt.get();

        if (monto > clienteOrigen.getSaldo()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Saldo insuficiente en el cliente origen.");
        }

        boolean retiroOk = clienteOrigen.retirar(monto);
        if (!retiroOk) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("No se pudo descontar al cliente origen.");
        }

        boolean consignoOk = clienteDestino.consignar(monto);
        if (!consignoOk) {
            clienteOrigen.consignar(monto);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("No se pudo consignar al destino. Se aplicó reverso.");
        }

        clienteRepository.save(clienteOrigen);
        clienteRepository.save(clienteDestino);

        return ResponseEntity.ok(
                "Transferencia exitosa. Nuevo saldo origen: " + clienteOrigen.getSaldo() +
                        " | Nuevo saldo destino: " + clienteDestino.getSaldo()
        );
    }
}
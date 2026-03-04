package com.ricardo.cajero.controller;

import com.ricardo.cajero.model.Cajero;
import com.ricardo.cajero.model.Cliente;
import com.ricardo.cajero.repository.ClienteRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Controlador puente para manejar formularios HTML.
 * Requiere sesión iniciada para operaciones del cajero.
 *
 * Seguridad: el cliente logueado se toma DESDE la sesión, no desde parámetros.
 */
@Controller
public class FormCajeroController {

    private final ClienteRepository clienteRepository;

    // Inventario de billetes del cajero (en memoria para el ejercicio)
    private final Cajero cajero = new Cajero();

    public FormCajeroController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // ---------------------------------------------------------------
    // Seguridad básica por sesión
    // ---------------------------------------------------------------

    private String accesoDenegado() {
        return "Acceso denegado. Debe iniciar sesión.";
    }

    /**
     * Obtiene el cliente logueado desde la sesión.
     * Se asume que en login guardas:
     * session.setAttribute("clienteLogueado", documento);
     */
    private Optional<Cliente> obtenerClienteLogueado(HttpSession session) {

        if (session == null) {
            return Optional.empty();
        }

        Object docObj = session.getAttribute("clienteLogueado");
        if (docObj == null) {
            return Optional.empty();
        }

        String documento = docObj.toString().trim();
        if (documento.isEmpty()) {
            return Optional.empty();
        }

        return clienteRepository.findByDocumento(documento);
    }

    // ---------------------------------------------------------------
    // Estado del cajero (disponibilidad de billetes)
    // ---------------------------------------------------------------

    @GetMapping("/cajero/estado")
    @ResponseBody
    public String estadoCajero() {
        return cajero.estadoBilletes();
    }

    // ---------------------------------------------------------------
    // Inventario del cajero (cuántos billetes quedan)
    // ---------------------------------------------------------------

    @GetMapping("/cajero/inventario")
    @ResponseBody
    public Object inventarioCajero() {
        return cajero.inventario();
    }

    // ---------------------------------------------------------------
    // Consultar saldo
    // ---------------------------------------------------------------

    @GetMapping("/cajero/saldo")
    @ResponseBody
    public String saldo(HttpSession session) {

        Optional<Cliente> clienteOpt = obtenerClienteLogueado(session);
        if (clienteOpt.isEmpty()) {
            return accesoDenegado();
        }

        Cliente cliente = clienteOpt.get();

        return "Saldo de " + cliente.getNombre()
                + " (" + cliente.getDocumento() + "): "
                + cliente.getSaldo();
    }

    // ---------------------------------------------------------------
    // Retirar dinero (cajero real: valida saldo -> dispensa billetes -> descuenta)
    // ---------------------------------------------------------------

    @PostMapping("/cajero/retirar")
    @ResponseBody
    public String retirar(@RequestParam double monto, HttpSession session) {

        Optional<Cliente> clienteOpt = obtenerClienteLogueado(session);
        if (clienteOpt.isEmpty()) {
            return accesoDenegado();
        }

        if (monto <= 0) {
            return "El monto debe ser mayor que 0.";
        }

        Cliente cliente = clienteOpt.get();

        // 1) Validar saldo del cliente primero (sin tocar billetes)
        if (monto > cliente.getSaldo()) {
            return "No se pudo retirar. Verifique saldo disponible.";
        }

        // 2) Validar que el cajero pueda dispensar el monto
        Map<Integer, Integer> desglose = cajero.dispensar(monto);
        if (desglose == null) {
            return "El cajero no puede dispensar ese monto. Use múltiplos de 10000 o verifique billetes disponibles.";
        }

        // 3) Descontar al cliente (ya sabemos que tiene saldo)
        boolean ok = cliente.retirar(monto);
        if (!ok) {
            // Plan B: si algo raro pasa, reponemos billetes
            cajero.reponer(desglose);
            return "No se pudo retirar. Intente de nuevo.";
        }

        clienteRepository.save(cliente);

        // 4) Mensaje pro: billetes entregados
        StringBuilder sb = new StringBuilder();
        sb.append("Retiro exitoso.\nBilletes entregados:\n");
        for (Map.Entry<Integer, Integer> e : desglose.entrySet()) {
            sb.append(e.getValue()).append(" billete(s) de ").append(e.getKey()).append("\n");
        }
        sb.append("Nuevo saldo: ").append(cliente.getSaldo()).append("\nSesión cerrada.");

        // 5) Cerrar sesión al finalizar operación (requisito de la guía)
        session.invalidate();

        return sb.toString();
    }

    // ---------------------------------------------------------------
    // Transferir dinero
    // ---------------------------------------------------------------

    @PostMapping("/cajero/transferir")
    @ResponseBody
    public String transferir(@RequestParam String destino,
                             @RequestParam double monto,
                             HttpSession session) {

        Optional<Cliente> origenOpt = obtenerClienteLogueado(session);
        if (origenOpt.isEmpty()) {
            return accesoDenegado();
        }

        if (monto <= 0) {
            return "El monto debe ser mayor que 0.";
        }

        String docDestino = (destino == null) ? "" : destino.trim();
        if (docDestino.isEmpty()) {
            return "El documento destino es obligatorio.";
        }

        Cliente clienteOrigen = origenOpt.get();

        Optional<Cliente> destinoOpt = clienteRepository.findByDocumento(docDestino);
        if (destinoOpt.isEmpty()) {
            return "Cliente destino no encontrado: " + docDestino;
        }

        Cliente clienteDestino = destinoOpt.get();

        if (clienteOrigen.getDocumento().equals(clienteDestino.getDocumento())) {
            return "No puede transferirse a usted mismo.";
        }

        if (!clienteOrigen.retirar(monto)) {
            return "Saldo insuficiente en el cliente origen.";
        }

        clienteDestino.consignar(monto);

        clienteRepository.save(clienteOrigen);
        clienteRepository.save(clienteDestino);

        // Cerrar sesión al finalizar operación (requisito de la guía)
        session.invalidate();

        return "Transferencia exitosa. Nuevo saldo origen: " + clienteOrigen.getSaldo()
                + " | Nuevo saldo destino: " + clienteDestino.getSaldo()
                + " | Sesión cerrada.";
    }

    // ---------------------------------------------------------------
    // Endpoint útil para UI o pruebas
    // ---------------------------------------------------------------

    @GetMapping("/cajero/me")
    @ResponseBody
    public Object me(HttpSession session) {

        Optional<Cliente> clienteOpt = obtenerClienteLogueado(session);
        if (clienteOpt.isEmpty()) {
            return new ApiResponse(false, "No hay sesión activa", null);
        }

        Cliente c = clienteOpt.get();

        return new ApiResponse(
                true,
                "Sesión activa",
                new ClienteDTO(c.getDocumento(), c.getNombre(), c.getSaldo())
        );
    }

    // ---------------------------------------------------------------
    // Clases auxiliares para respuesta JSON
    // ---------------------------------------------------------------

    static class ApiResponse {
        public boolean ok;
        public String message;
        public Object data;

        public ApiResponse(boolean ok, String message, Object data) {
            this.ok = ok;
            this.message = message;
            this.data = data;
        }
    }

    static class ClienteDTO {
        public String documento;
        public String nombre;
        public double saldo;

        public ClienteDTO(String documento, String nombre, double saldo) {
            this.documento = documento;
            this.nombre = nombre;
            this.saldo = saldo;
        }
    }
}
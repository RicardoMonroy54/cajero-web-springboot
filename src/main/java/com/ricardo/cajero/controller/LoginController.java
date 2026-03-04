package com.ricardo.cajero.controller;

import com.ricardo.cajero.model.Cliente;
import com.ricardo.cajero.repository.ClienteRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Controlador de autenticación por formulario HTML.
 * Guarda el documento del cliente en sesión al iniciar.
 */
@Controller
public class LoginController {

    private final ClienteRepository clienteRepository;

    public LoginController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @PostMapping("/login")
    @ResponseBody
    public String login(@RequestParam String documento,
                        @RequestParam String clave,
                        HttpSession session) {

        String doc = (documento == null) ? "" : documento.trim();
        String pass = (clave == null) ? "" : clave.trim();

        if (doc.isEmpty() || pass.isEmpty()) {
            return "Documento y clave son obligatorios.";
        }

        Optional<Cliente> clienteOpt = clienteRepository.findByDocumento(doc);
        if (clienteOpt.isEmpty()) {
            return "Documento o clave incorrectos.";
        }

        Cliente cliente = clienteOpt.get();

        if (cliente.estaBloqueado()) {
            return "Usuario bloqueado. Intente de nuevo en "
                    + cliente.minutosRestantesBloqueo() + " minuto(s).";
        }

        if (!cliente.validarClave(pass)) {
            clienteRepository.save(cliente);
            return "Documento o clave incorrectos. Si falla 3 veces se bloquea 10 minutos.";
        }

        clienteRepository.save(cliente);

        session.setAttribute("clienteLogueado", cliente.getDocumento());

        return "Login exitoso. Bienvenido: " + cliente.getNombre();
    }

    @PostMapping("/logout")
    @ResponseBody
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "Sesión cerrada.";
    }
}
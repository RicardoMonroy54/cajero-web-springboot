package com.ricardo.cajero.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Controlador de verificación del sistema.
 */
@RestController
public class HomeController {

    @GetMapping("/estado")
    public String verificarEstado() {
        return "Sistema de Cajero - Servicio Activo";
    }
}
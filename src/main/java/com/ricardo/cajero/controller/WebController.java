package com.ricardo.cajero.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

@Controller
public class WebController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/index.html";
    }
}
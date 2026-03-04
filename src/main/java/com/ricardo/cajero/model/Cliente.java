package com.ricardo.cajero.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.Duration;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Entidad que representa un cliente en el sistema de Cajero.
 * Incluye control de intentos fallidos y bloqueo temporal.
 */
@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String documento;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private double saldo;

    @Column(nullable = false)
    private String clave;

    private int intentosFallidos;

    private LocalDateTime bloqueadoHasta;

    public Cliente() {
    }

    public Cliente(String documento, String nombre, double saldo, String clave) {
        this.documento = documento;
        this.nombre = nombre;
        this.saldo = saldo;
        this.clave = clave;
        this.intentosFallidos = 0;
    }

    // -------------------------
    // Lógica de negocio
    // -------------------------

    public boolean consignar(double monto) {
        if (monto <= 0) return false;
        saldo += monto;
        return true;
    }

    public boolean retirar(double monto) {
        if (monto <= 0) return false;
        if (monto > saldo) return false;
        saldo -= monto;
        return true;
    }

    public boolean validarClave(String claveIngresada) {

        if (estaBloqueado()) {
            return false;
        }

        if (this.clave.equals(claveIngresada)) {
            intentosFallidos = 0;
            return true;
        } else {
            intentosFallidos++;

            if (intentosFallidos >= 3) {
                bloqueadoHasta = LocalDateTime.now().plusMinutes(10);
                intentosFallidos = 0;
            }

            return false;
        }
    }

    public boolean estaBloqueado() {
        return bloqueadoHasta != null &&
                LocalDateTime.now().isBefore(bloqueadoHasta);
    }

    public long minutosRestantesBloqueo() {
        if (!estaBloqueado()) return 0;
        return Duration.between(LocalDateTime.now(), bloqueadoHasta)
                .toMinutes() + 1;
    }

    // -------------------------
    // Getters y Setters
    // -------------------------

    public Long getId() {
        return id;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }
}
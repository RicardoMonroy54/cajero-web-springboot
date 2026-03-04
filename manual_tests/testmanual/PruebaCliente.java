package com.ricardo.cajero.testmanual;

import com.ricardo.cajero.model.Cliente;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Prueba manual para validar la entidad Cliente.
 */
public class PruebaCliente {

    public static void main(String[] args) {

        Cliente cliente = new Cliente("1001", "Alejandro", 50000, "1234");

        System.out.println("Cliente: " + cliente.getNombre());
        System.out.println("Saldo inicial: " + cliente.getSaldo());

        boolean consigno = cliente.consignar(25000);
        System.out.println("Consignar 25000: " + (consigno ? "OK" : "FALLÓ"));
        System.out.println("Saldo después de consignar: " + cliente.getSaldo());

        boolean retiro = cliente.retirar(60000);
        System.out.println("Retirar 60000: " + (retiro ? "OK" : "FALLÓ"));
        System.out.println("Saldo después de retirar: " + cliente.getSaldo());

        boolean retiro2 = cliente.retirar(20000);
        System.out.println("Retirar 20000: " + (retiro2 ? "OK" : "FALLÓ"));
        System.out.println("Saldo final: " + cliente.getSaldo());
    }
}
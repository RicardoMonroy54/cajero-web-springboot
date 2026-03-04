package com.ricardo.cajero.testmanual;

import com.ricardo.cajero.model.Cliente;
import com.ricardo.cajero.service.CajeroService;

import java.util.List;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Prueba manual para validar el comportamiento del CajeroService.
 * Esto permite revisar la lógica antes de conectarlo a Spring y a la base de datos.
 */
public class PruebaCajero {

    public static void main(String[] args) {

        CajeroService cajero = new CajeroService();

        // 1) Registrar clientes
        cajero.registrarCliente("1001", new Cliente("1001", "Ruddy", 120000));
        cajero.registrarCliente("1002", new Cliente("1002", "Ricardo", 50000));
        cajero.registrarCliente("1003", new Cliente("1003", "Alejandro", 10000));
        // 2) Consultar dinero disponible (billetes)
        System.out.println(cajero.consultarDineroDisponible());
        System.out.println();

        // 3) Verificar disponibilidad de billetes
        System.out.println(cajero.verificarDisponibilidadBilletes());
        System.out.println();

        // 4) Retiro exitoso
        boolean retiro1 = cajero.retirar("1001", 20000);
        System.out.println("Retiro 20000 (1001): " + (retiro1 ? "OK" : "FALLÓ"));

        // 5) Retiro fallido por saldo insuficiente
        boolean retiro2 = cajero.retirar("1003", 50000);
        System.out.println("Retiro 50000 (1003): " + (retiro2 ? "OK" : "FALLÓ"));

        System.out.println();

        // 6) Transferencia exitosa
        boolean trans1 = cajero.transferir("1002", "1003", 15000);
        System.out.println("Transferir 15000 (1002 -> 1003): " + (trans1 ? "OK" : "FALLÓ"));

        // 7) Transferencia fallida por saldo insuficiente
        boolean trans2 = cajero.transferir("1003", "1002", 999999);
        System.out.println("Transferir 999999 (1003 -> 1002): " + (trans2 ? "OK" : "FALLÓ"));

        System.out.println();

        // 8) Historial de operaciones
        System.out.println("HISTORIAL:");
        List<String> historial = cajero.consultarHistorialOperaciones();
        for (String op : historial) {
            System.out.println(op);
        }
    }
}
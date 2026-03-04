package com.ricardo.cajero.service;

import com.ricardo.cajero.model.Cliente;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Servicio del cajero.
 *
 * Maneja clientes, disponibilidades de billetes y registro de operaciones.
 * Por ahora todo funciona en memoria para validar la lógica del negocio.
 */
public class CajeroService {

    // Clientes disponibles en el sistema (clave: documento)
    private final Map<String, Cliente> clientes;

    // Registro simple de operaciones realizadas
    private final List<String> historialOperaciones;

    // Cantidad de billetes disponibles por denominación
    private final Map<Integer, Integer> billetesDisponibles;

    public CajeroService() {
        this.clientes = new HashMap<>();
        this.historialOperaciones = new ArrayList<>();
        this.billetesDisponibles = new HashMap<>();

        // Inicialización base del cajero (puedes ajustar valores)
        billetesDisponibles.put(100000, 10);
        billetesDisponibles.put(50000, 20);
        billetesDisponibles.put(20000, 30);
        billetesDisponibles.put(10000, 50);
    }

    // -------------------------
    // Gestión de clientes
    // -------------------------

    /**
     * Registra un cliente en el sistema.
     *
     * @param documento Clave única del cliente.
     * @param cliente   Objeto cliente.
     * @return true si se registró, false si el documento ya existe o datos inválidos.
     */
    public boolean registrarCliente(String documento, Cliente cliente) {
        if (documento == null || documento.isBlank() || cliente == null) {
            return false;
        }
        if (clientes.containsKey(documento)) {
            return false;
        }
        clientes.put(documento, cliente);
        registrarOperacion("REGISTRO", documento, 0, "Cliente registrado");
        return true;
    }

    /**
     * Busca un cliente por documento.
     *
     * @param documento Documento del cliente.
     * @return Cliente si existe, null si no existe.
     */
    public Cliente buscarCliente(String documento) {
        if (documento == null || documento.isBlank()) {
            return null;
        }
        return clientes.get(documento);
    }

    // -------------------------
    // Consultas del cajero
    // -------------------------

    /**
     * Retorna un resumen del dinero disponible, discriminado por billetes.
     *
     * @return Texto con el detalle de billetes y total.
     */
    public String consultarDineroDisponible() {
        int total = 0;
        StringBuilder sb = new StringBuilder();
        sb.append("Disponibilidad del cajero:\n");

        for (Map.Entry<Integer, Integer> entry : billetesDisponibles.entrySet()) {
            int denominacion = entry.getKey();
            int cantidad = entry.getValue();
            int subtotal = denominacion * cantidad;
            total += subtotal;
            sb.append("- ").append(denominacion).append(": ").append(cantidad)
                    .append(" billetes (").append(subtotal).append(")\n");
        }

        sb.append("TOTAL EN CAJERO: ").append(total);
        return sb.toString();
    }

    /**
     * Indica si falta algún tipo de billete.
     *
     * @return Texto indicando si hay disponibilidad completa o cuáles faltan.
     */
    public String verificarDisponibilidadBilletes() {
        List<Integer> faltantes = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : billetesDisponibles.entrySet()) {
            if (entry.getValue() <= 0) {
                faltantes.add(entry.getKey());
            }
        }

        if (faltantes.isEmpty()) {
            return "Hay disponibilidad de todos los billetes.";
        }

        return "Faltan billetes de: " + faltantes;
    }

    /**
     * Retorna el historial de operaciones en texto.
     *
     * @return Lista con operaciones realizadas.
     */
    public List<String> consultarHistorialOperaciones() {
        return new ArrayList<>(historialOperaciones);
    }

    // -------------------------
    // Operaciones financieras
    // -------------------------

    /**
     * Retira dinero de un cliente.
     *
     * Reglas básicas:
     * - Cliente debe existir
     * - Monto debe ser positivo
     * - Cliente debe tener saldo
     * - Cajero debe tener dinero suficiente (total)
     *
     * Por ahora no calculamos la combinación exacta de billetes, solo validamos total.
     *
     * @param documento Documento del cliente.
     * @param monto     Valor a retirar.
     * @return true si se realizó, false si no fue posible.
     */
    public boolean retirar(String documento, double monto) {
        Cliente cliente = buscarCliente(documento);
        if (cliente == null || monto <= 0) {
            return false;
        }

        if (monto > cliente.getSaldo()) {
            registrarOperacion("RETIRO_FALLIDO", documento, monto, "Saldo insuficiente");
            return false;
        }

        if (monto > obtenerTotalCajero()) {
            registrarOperacion("RETIRO_FALLIDO", documento, monto, "Cajero sin dinero suficiente");
            return false;
        }

        boolean retiroOk = cliente.retirar(monto);
        if (!retiroOk) {
            registrarOperacion("RETIRO_FALLIDO", documento, monto, "Validación del cliente falló");
            return false;
        }

        registrarOperacion("RETIRO", documento, monto, "Retiro exitoso");
        return true;
    }

    /**
     * Transfiere dinero entre dos clientes.
     *
     * @param documentoOrigen Documento del cliente origen.
     * @param documentoDestino Documento del cliente destino.
     * @param monto Valor a transferir.
     * @return true si se realizó, false si no fue posible.
     */
    public boolean transferir(String documentoOrigen, String documentoDestino, double monto) {
        Cliente origen = buscarCliente(documentoOrigen);
        Cliente destino = buscarCliente(documentoDestino);

        if (origen == null || destino == null || monto <= 0) {
            return false;
        }

        if (monto > origen.getSaldo()) {
            registrarOperacion("TRANSFERENCIA_FALLIDA", documentoOrigen, monto, "Saldo insuficiente");
            return false;
        }

        boolean retiroOk = origen.retirar(monto);
        if (!retiroOk) {
            registrarOperacion("TRANSFERENCIA_FALLIDA", documentoOrigen, monto, "No se pudo descontar al origen");
            return false;
        }

        boolean consignoOk = destino.consignar(monto);
        if (!consignoOk) {
            // Reverso si por alguna razón no se pudo consignar
            origen.consignar(monto);
            registrarOperacion("TRANSFERENCIA_FALLIDA", documentoOrigen, monto, "No se pudo consignar al destino (reverso aplicado)");
            return false;
        }

        registrarOperacion("TRANSFERENCIA", documentoOrigen, monto, "Transferencia hacia " + documentoDestino);
        return true;
    }

    // -------------------------
    // Utilidades internas
    // -------------------------

    private int obtenerTotalCajero() {
        int total = 0;
        for (Map.Entry<Integer, Integer> entry : billetesDisponibles.entrySet()) {
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }

    private void registrarOperacion(String tipo, String documento, double monto, String detalle) {
        String registro = LocalDateTime.now() + " | " + tipo +
                " | doc=" + documento +
                " | monto=" + monto +
                " | " + detalle;

        historialOperaciones.add(registro);
    }
}
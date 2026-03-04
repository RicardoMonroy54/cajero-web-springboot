package com.ricardo.cajero.model;

import java.util.LinkedHashMap;
import java.util.Map;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/**
 * Clase Cajero.
 * Maneja inventario de billetes y lógica para dispensar dinero.
 */
public class Cajero {

    // Denominación -> cantidad (ordenado de mayor a menor)
    private final Map<Integer, Integer> billetes = new LinkedHashMap<>();

    public Cajero() {
        billetes.put(100000, 5);
        billetes.put(50000, 10);
        billetes.put(20000, 20);
        billetes.put(10000, 30);
    }

    public String estadoBilletes() {
        for (Map.Entry<Integer, Integer> entry : billetes.entrySet()) {
            if (entry.getValue() <= 0) {
                return "No hay billetes de " + entry.getKey();
            }
        }
        return "Hay disponibilidad de todos los billetes";
    }

    /**
     * Retorna una copia del inventario actual (para mostrar en UI o debug).
     */
    public Map<Integer, Integer> inventario() {
        return new LinkedHashMap<>(billetes);
    }

    /**
     * Intenta dispensar el monto usando estrategia voraz (greedy).
     * Reglas:
     * - Monto debe ser múltiplo de 10000
     * - No puede exceder billetes disponibles
     * Retorna el desglose (denominación -> cantidad) o null si no se puede.
     */
    public Map<Integer, Integer> dispensar(double monto) {

        int valor = (int) Math.round(monto);

        if (valor <= 0) return null;
        if (valor % 10000 != 0) return null;

        Map<Integer, Integer> usado = new LinkedHashMap<>();
        Map<Integer, Integer> copia = new LinkedHashMap<>(billetes);

        int restante = valor;

        for (Map.Entry<Integer, Integer> e : copia.entrySet()) {

            int denom = e.getKey();
            int disponibles = e.getValue();

            int necesito = restante / denom;
            if (necesito > disponibles) {
                necesito = disponibles;
            }

            if (necesito > 0) {
                usado.put(denom, necesito);
                restante -= denom * necesito;
                copia.put(denom, disponibles - necesito);
            }
        }

        if (restante != 0) {
            return null;
        }

        // Descontar del inventario real
        for (Map.Entry<Integer, Integer> u : usado.entrySet()) {
            billetes.put(u.getKey(), billetes.get(u.getKey()) - u.getValue());
        }

        return usado;
    }
    public void reponer(Map<Integer, Integer> desglose) {
        if (desglose == null) return;

        for (Map.Entry<Integer, Integer> e : desglose.entrySet()) {
            int denom = e.getKey();
            int cant = e.getValue();
            billetes.put(denom, billetes.getOrDefault(denom, 0) + cant);
        }
    }
}
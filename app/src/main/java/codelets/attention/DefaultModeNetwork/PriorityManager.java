package codelets.attention.DefaultModeNetwork;

import java.util.HashMap;
import java.util.Map;

public class PriorityManager {
    private Map<String, Double> thresholds = new HashMap<>();
    private Map<String, Double> currentPriorities = new HashMap<>();

    public PriorityManager() {
        // Umbrales base (se pueden cargar desde DMN)
        thresholds.put("fire", 0.75);
        thresholds.put("person", 0.70);
        // Puedes añadir más tipos: "fall", "smoke", etc.
    }

    // Actualizar umbral base de un tipo
    public void setThreshold(String type, double value) {
        thresholds.put(type, Math.min(1, Math.max(0, value)));
    }

    // Obtener umbral base
    public double getThreshold(String type) {
        return thresholds.getOrDefault(type, 0.5);
    }

    // Calcular prioridad actual (combina umbral base con factores contextuales)
    public double calculatePriority(String type, double confidence, double urgencyFactor) {
        double base = getThreshold(type);
        // Ejemplo: prioridad = base * confidence + urgencyFactor (0-1)
        double raw = base * confidence + urgencyFactor * (1 - base);
        return Math.min(1, Math.max(0, raw));
    }

    // Actualizar prioridad actual (usado por CEN para reflejar contexto)
    public void setCurrentPriority(String type, double priority) {
        currentPriorities.put(type, Math.min(1, Math.max(0, priority)));
    }

    public double getCurrentPriority(String type) {
        return currentPriorities.getOrDefault(type, getThreshold(type));
    }
}

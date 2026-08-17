package codelets.attention.CentralExecutiveNetwork;

import codelets.attention.DefaultModeNetwork.PriorityItem;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Francisco
 */
public class fuctionToUpdateThresholds {
    
    private Double lastBlueAvg = null;
    private Double lastYellowAvg = null;
    
    private final float MIN_THRESHOLD = 0.75f;
    private final float MAX_THRESHOLD = 0.99f;
    private double defaultThreshold  = .80;
    private final float DELTA = 0.2f;

    /**
     * Ajusta la prioridad del color rojo basándose en el nivel de energía.
     * h = prioridad actual (0–1)
     * energy = energía del agente (0–100)
     */
    public double updateEnergyThreshold(double defaultThreshold, int energy) {
        
        double pendiente = (defaultThreshold - 1) / 100;
        
        //pendiente = c
        double hNew = pendiente * energy + 1;
        
         hNew = Math.round(hNew * 100.0) / 100.0;
         
        return hNew;
    }
    
    public void increaseAllThresholds(List<PriorityItem> thresholds) {
         float MAX_THRESHOLD = 1.0f;
         float INCREMENT = 0.03f;  // lo que tú pediste

        for (PriorityItem item : thresholds) {

            float newValue = item.getDefaultThreshold() + INCREMENT;

            // Limitar máximo para que no pase de 1.0
            if (newValue > MAX_THRESHOLD)
                newValue = MAX_THRESHOLD;

            // Crear un item nuevo con el mismo feature y label, pero threshold actualizado
            PriorityItem updated = new PriorityItem(
                item.getFeature(),
                newValue,
                item.getLabel()
            );

            // Reemplazar el objeto viejo con el nuevo
            int idx = thresholds.indexOf(item);
            thresholds.set(idx, updated);
        }
    }
    
    /**
     * Ajusta los umbrales azul/amarillo según el costo de energía por punto.
     */
    public void updateBlueYellowThresholdsPerPoint(List<PriorityItem> thresholds, int numBlue, double energyBlue, int numYellow, double energyYellow) {
        
        // ---- No hay datos ----
        if (energyBlue == 0 && energyYellow == 0) {
            System.out.println("[TH] Sin datos todavía.");
            return;
        }

        // ---- Obtener thresholds ----
        PriorityItem blueTH = null;
        PriorityItem yellowTH = null;

        for (PriorityItem p : thresholds) {
            if (p.getFeature().equals("blue")) blueTH = p;
            if (p.getFeature().equals("yellow")) yellowTH = p;
        }

        if (blueTH == null || yellowTH == null) {
            System.out.println("[TH] No encontré thresholds para blue/yellow.");
            return;
        }

        // ---- Promedios ----
        float blueAvg  = (numBlue > 0 ? round2((float)(energyBlue / numBlue)) : 0f);
        float yellowAvg = (numYellow > 0 ? round2((float)(energyYellow / numYellow)) : 0f);

        System.out.println("Blue avg = " + blueAvg + " | Yellow avg = " + yellowAvg);

        // ---- Si es primera vez, igual actualizamos ----
        if (lastBlueAvg == null || lastYellowAvg == null) {
            lastBlueAvg = (double) blueAvg;
            lastYellowAvg = (double) yellowAvg;
            System.out.println("[TH] First point → ajustando directamente.");
        }

        // ---- Ajuste siempre ----
        float DELTA = 0.01f; // ==== c

        if (blueAvg < yellowAvg) {
            // Azul más barato → subir azul, bajar amarillo
            blueTH.setDefaultThreshold(round2(blueTH.getDefaultThreshold() + DELTA));
            yellowTH.setDefaultThreshold(round2(yellowTH.getDefaultThreshold() - DELTA));

            System.out.println("[TH] Azul más barato → +blue -yellow");

        } else if (yellowAvg < blueAvg) {
            // Amarillo más barato → subir amarillo, bajar azul
            yellowTH.setDefaultThreshold(round2(yellowTH.getDefaultThreshold() + DELTA));
            blueTH.setDefaultThreshold(round2(blueTH.getDefaultThreshold() - DELTA));

            System.out.println("[TH] Amarillo más barato → +yellow -blue");

        } else {
            // Igual energía → pequeños ajustes neutros para evitar estancamiento
            blueTH.setDefaultThreshold(round2(blueTH.getDefaultThreshold() - DELTA / 2));
            yellowTH.setDefaultThreshold(round2(yellowTH.getDefaultThreshold() - DELTA / 2));

            System.out.println("[TH] Energía igual → pequeños ajustes neutros");
        }

        // ---- Guardar últimos valores ----
        lastBlueAvg = (double) blueAvg;
        lastYellowAvg = (double) yellowAvg;
    
    }

    private float round2(float value) {
        return Math.round(value * 100f) / 100f;
    }


}






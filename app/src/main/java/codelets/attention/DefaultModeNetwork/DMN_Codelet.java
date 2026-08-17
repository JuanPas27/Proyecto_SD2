package codelets.attention.DefaultModeNetwork;

/**
 *
 * @author Francisco
 */
import codelets.attention.CentralExecutiveNetwork.*;
import br.unicamp.cst.core.entities.Codelet;
import br.unicamp.cst.core.entities.Memory;
import br.unicamp.cst.core.entities.MemoryObject;
import environment.Environment;
import java.util.ArrayList;
import java.util.List;

public class DMN_Codelet extends Codelet{
    private Memory CEN_TO_DMN_MO;
    private Object lastSensorValue = null;
    private List<PriorityItem> thresholds;  // <---- UMBRALES GLOBALES
    private PriorityManager priorityManager = new PriorityManager();
    private Environment env;

    public DMN_Codelet(Environment env) {
        this.env = env;
        this.name = "CEN_Codelet";
        
        // Inicializar lista global
        thresholds = new ArrayList<>();

        thresholds.add(new PriorityItem("fuego", 0.75f, "fire"));
        thresholds.add(new PriorityItem("persona", 0.70f, "person"));
        /* Por hacer
        thresholds.add(new PriorityItem("caida", 0.65f, "fall"));
        thresholds.add(new PriorityItem("vigilancia", 0.80f, "surveillance"));
         */
    }

    @Override
    public void accessMemoryObjects() {
        synchronized(this) {
            this.CEN_TO_DMN_MO = (MemoryObject) this.getInput("CENTODMN");
        }
    }

    @Override
    public void calculateActivation() {
        // Puede mantenerse en 1.0 si quieres que siempre esté activo. Es solo ejemplo :/ falta explorar conciencia
        this.activation = 1.0;
        
    }

    @Override
    public void proc() {

        if (CEN_TO_DMN_MO == null) {
            accessMemoryObjects();
        }
        if (CEN_TO_DMN_MO == null) return;
        
        Object task;
        synchronized (CEN_TO_DMN_MO) 
        { task = CEN_TO_DMN_MO.getI(); }
        
        if (task == null) return;

        if (task.equals(lastSensorValue)) return; // no procesar si no hay cambios

        lastSensorValue = task; // actualizar último valor
        
        try {
            if("1".equals(task.toString())){
                System.out.println("Task Complete");
            }
        } catch (Exception e) {
            //System.out.println("FALLLEEEEEEEEEEEEEEE PORQUE: " + e);
        }
    }

    public PriorityManager getPriorityManager() {
        return priorityManager;
    }
    /*
    public void feedCOW() {
        for (PriorityItem item : thresholds) {

            // No actualizar red ni green
            if (item.getFeature().equalsIgnoreCase("red") ||
                item.getFeature().equalsIgnoreCase("green")) {
                continue;
            }

            env.sendCommand(
                "SETCOLORPRIORTY " +
                item.getFeature() + " " +
                item.getDefaultThreshold()
            );
        }

        env.sendCommand("NUMBER_RELEVANT_ITEMS 2");
    }

    public void managerHealthAgent(){
        String color = "green";
        float prioridad = 0.70f;
        env.sendCommand("SETCOLORPRIORTY " + color + " " + prioridad);
        env.sendCommand("NUMBER_RELEVANT_ITEMS " + 2);
    }

    public void feedHealthAgent1(){
        String color = "green";
        float prioridad = 0.99f;
        env.sendCommand("SETCOLORPRIORTY " + color + " " + prioridad);
        env.sendCommand("NUMBER_RELEVANT_ITEMS " + 1);
    }

    public void feedHealthAgent2(){
        String color = "green";
        float prioridad = 0.99f;
        env.sendCommand("SETCOLORPRIORTY " + color + " " + prioridad);
        env.sendCommand("NUMBER_RELEVANT_ITEMS " + 1);
    }

    private void printThresholds() {
        System.out.println("----- THRESHOLDS ACTUALES -----");
        for (PriorityItem item : thresholds) {
            System.out.println(
                "Feature: " + item.getFeature() +
                " | Threshold: " + item.getDefaultThreshold() +
                " | Label: " + item.getLabel()
            );
        }
        System.out.println("-------------------------------");
    }*/
}


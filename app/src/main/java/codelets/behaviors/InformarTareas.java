package codelets.behaviors;

import br.unicamp.cst.core.entities.Codelet;
import br.unicamp.cst.core.entities.Memory;
import br.unicamp.cst.core.entities.MemoryObject;
import environment.Environment;

public class InformarTareas extends Codelet {
    private Memory asignacionMonitor1MO;
    private Memory asignacionMonitor2MO;
    private Environment env;
    private String lastAsignacion1 = "";
    private String lastAsignacion2 = "";

    public InformarTareas(Environment env) {
        this.env = env;
        this.name = "InformarTareas";
    }

    @Override
    public void accessMemoryObjects() {
        synchronized(this) {
            this.asignacionMonitor1MO = (MemoryObject) this.getOutput("ASIGNACIONMONITOR1");
            this.asignacionMonitor2MO = (MemoryObject) this.getOutput("ASIGNACIONMONITOR2");
        }
    }

    @Override
    public void calculateActivation() {
        this.activation = 1.0;
    }

    @Override
    public void proc() {
        if (asignacionMonitor1MO == null || asignacionMonitor2MO == null) return;
        System.out.println("si");

        String tarea1 = (String) asignacionMonitor1MO.getI();
        String tarea2 = (String) asignacionMonitor2MO.getI();
        if (tarea1 == null || tarea2 == null) return;

        // Solo enviar si cambió respecto a la última vez
        if (tarea1.equals(lastAsignacion1) && tarea2.equals(lastAsignacion2)) return;
        lastAsignacion1 = tarea1;
        lastAsignacion2 = tarea2;

        // Enviar órdenes a las cámaras (usando los JIDs correctos)
        String camara1Jid = "monitor1@192.168.0.202";
        String camara2Jid = "monitor2@192.168.0.202";
        /*
        env.sendCommand(
                camara1Jid +
                "request" +
                "camera_task" +
                "fipa-request" +
                "SET_TASK " + tarea1
        );
        env.sendCommand(
                camara2Jid+
                "request"+
                "camera_task"+
                "fipa-request"+
                "SET_TASK " + tarea2
        );*/
        System.out.println("Si llega");
        env.sendCommand("SET_TASK monitor1@192.168.0.202 " + tarea1);
        env.sendCommand("SET_TASK monitor2@192.168.0.202 " + tarea2);
        System.out.println("[JAVA] Órdenes enviadas: " + camara1Jid + " -> " + tarea1 + ", " + camara2Jid + " -> " + tarea2);
    }
}

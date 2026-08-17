package codelets.attention.CentralExecutiveNetwork;

/**
 *
 * @author Francisco
 */
import br.unicamp.cst.core.entities.Codelet;
import br.unicamp.cst.core.entities.Memory;
import br.unicamp.cst.core.entities.MemoryObject;
import codelets.attention.DefaultModeNetwork.DMN_Codelet;
import com.google.gson.JsonObject;
import environment.Environment;

public class CEN_Codelet extends Codelet{
    private Memory sensorMonitor1DetectorMO;
    private Memory sensorMonitor2DetectorMO;
    private Memory sensorMonitor1FireDetectorMO;
    private Memory sensorMonitor2FireDetectorMO;
    private Memory sensorMonitor1VisionDetectorMO;
    private Memory sensorMonitor2VisionDetectorMO;

    private Memory asignacionMonitor1MO;
    private Memory asignacionMonitor2MO;

    private Memory SalienceNetMO;

    private Object lastStateMonitor1 = null;
    private Object lastFireMonitor1 = null;
    private Object lastVisionMonitor1 = null;
    private Object lastStateMonitor2 = null;
    private Object lastFireMonitor2 = null;
    private Object lastVisionMonitor2 = null;
    private Environment env;

    private String taskInProgress = "0";
    private double defaultEnergyTreshold = .75;

    private DMN_Codelet dmn;
    
    public CEN_Codelet(Environment env) {
        this.env = env;
        this.name = "CEN_Codelet";
        this.dmn = new DMN_Codelet(env);
    }

    @Override
    public void accessMemoryObjects() {
        synchronized(this) {
            this.sensorMonitor1DetectorMO = (MemoryObject) this.getInput("SENSORMONITOR1");
            this.sensorMonitor2DetectorMO = (MemoryObject) this.getInput("SENSORMONITOR2");
            this.sensorMonitor1FireDetectorMO = (MemoryObject) this.getInput("SENSORMONITOR1FIRE");
            this.sensorMonitor2FireDetectorMO = (MemoryObject) this.getInput("SENSORMONITOR2FIRE");
            this.sensorMonitor1VisionDetectorMO = (MemoryObject) this.getInput("SENSORMONITOR1VISION");
            this.sensorMonitor2VisionDetectorMO = (MemoryObject) this.getInput("SENSORMONITOR2VISION");
            this.SalienceNetMO = (MemoryObject) this.getInput("SN");

            this.asignacionMonitor1MO = (MemoryObject) this.getOutput("ASIGNACIONMONITOR1");
            this.asignacionMonitor2MO = (MemoryObject) this.getOutput("ASIGNACIONMONITOR2");
        }
    }

    @Override
    public void calculateActivation() {
        // Puede mantenerse en 1.0 si quieres que siempre esté activo. Es solo ejemplo :/ falta explorar conciencia
        this.activation = 1.0;
    }

    @Override
    public void proc() {
        // Aqui van intenciones
        asignarAcciones();
    }

    private void asignarAcciones() {
        int visionMonitor1 = 0;
        int visionMonitor2 = 0;
        Object stateMonitor1Obj;
        Object fireMonitor1Obj;
        Object visionMonitor1Obj;
        Object stateMonitor2Obj;
        Object fireMonitor2Obj;
        Object visionMonitor2Obj;

        // Monitor 1
        synchronized (sensorMonitor1DetectorMO) {
            stateMonitor1Obj = sensorMonitor1DetectorMO.getI();
        }
        if (stateMonitor1Obj == null) return;
        synchronized (sensorMonitor1FireDetectorMO) {
            fireMonitor1Obj = sensorMonitor1FireDetectorMO.getI();
        }
        if (fireMonitor1Obj == null) return;
        synchronized (sensorMonitor1VisionDetectorMO) {
            visionMonitor1Obj = sensorMonitor1VisionDetectorMO.getI();
        }
        if (visionMonitor1Obj == null) return;

        // Monitor 2
        synchronized (sensorMonitor2DetectorMO) {
            stateMonitor2Obj = sensorMonitor2DetectorMO.getI();
        }
        if (stateMonitor2Obj == null) return;
        synchronized (sensorMonitor2FireDetectorMO) {
            fireMonitor2Obj = sensorMonitor2FireDetectorMO.getI();
        }
        if (fireMonitor2Obj == null) return;
        synchronized (sensorMonitor2VisionDetectorMO) {
            visionMonitor2Obj = sensorMonitor2VisionDetectorMO.getI();
        }
        if (visionMonitor2Obj == null) return;

        // Monitor 1
        if (!stateMonitor1Obj.equals(lastStateMonitor1))
            lastStateMonitor1 = stateMonitor1Obj; // actualizar último valor

        if (!fireMonitor1Obj.equals(lastFireMonitor1))
            lastFireMonitor1 = fireMonitor1Obj; // actualizar último valor

        if (visionMonitor1Obj.equals(lastVisionMonitor1)) {
            lastVisionMonitor1 = visionMonitor1Obj; // actualizar último valor
            try {
                if (visionMonitor1Obj instanceof Number) {
                    float f = ((Number) visionMonitor1Obj).floatValue();
                    visionMonitor1 = Math.round(f);
                    System.out.println("visionMonitor1////////////// " + visionMonitor1);
                } else
                    System.out.println("Error: visionMonitor1Obj no es numérico: " + visionMonitor1Obj);
            } catch (Exception e) {
                System.out.println("Error convirtiendo visionMonitor1Obj: " + e.getMessage());
            }
        }

        // Monitor 2
        if (!stateMonitor2Obj.equals(lastStateMonitor2))
            lastStateMonitor2 = stateMonitor2Obj; // actualizar último valor

        if (!fireMonitor2Obj.equals(lastFireMonitor2))
            lastFireMonitor2 = fireMonitor2Obj; // actualizar último valor

        if (visionMonitor2Obj.equals(lastVisionMonitor2)) {
            lastVisionMonitor2 = visionMonitor2Obj; // actualizar último valor
            try {
                if (visionMonitor2Obj instanceof Number) {
                    float f = ((Number) visionMonitor2Obj).floatValue();
                    visionMonitor2 = Math.round(f);
                    System.out.println("visionMonitor2////////////// " + visionMonitor2);
                } else
                    System.out.println("Error: visionMonitor2Obj no es numérico: " + visionMonitor2Obj);
            } catch (Exception e) {
                System.out.println("Error convirtiendo visionMonitor2Obj: " + e.getMessage());
            }
        }

        // Convertir a tipos útiles
        boolean avail1 = lastStateMonitor1.toString().equals("true");
        boolean avail2 = lastStateMonitor2.toString().equals("true");
        boolean fireDet1 = lastFireMonitor1.toString().equals("true");
        boolean fireDet2 = lastFireMonitor2.toString().equals("true");
        boolean personDet1 = visionMonitor1 > 0;
        boolean personDet2 = visionMonitor2 > 0;
        double utility1 = personDet1 ? visionMonitor1 : 0.0;
        double utility2 = personDet2 ? visionMonitor2 : 0.0;
        System.out.println("Aqui");

        // Obtener prioridades desde DMN (PriorityManager)
        double prioridadFuego = dmn.getPriorityManager().getCurrentPriority("fire");
        double prioridadPersona = dmn.getPriorityManager().getCurrentPriority("person");
        // Calcular utilidades
        double u1f = calcularUtilidad(avail1, fireDet1, false, prioridadFuego, 0.0);
        double u1p = calcularUtilidad(avail1, false, personDet1, prioridadPersona, utility1);
        double u2f = calcularUtilidad(avail2, fireDet2, false, prioridadFuego, 0.0);
        double u2p = calcularUtilidad(avail2, false, personDet2, prioridadPersona, utility2);

        // Evaluar opciones
        double opcionA = u1f + u2p; // C1 -> Fuego, C2 -> Persona
        double opcionB = u1p + u2f; // C1 -> Persona, C2 -> Fuego

        String tareaMonitor1, tareaMonitor2;
        if (opcionA >= opcionB) {
            tareaMonitor1 = "detecta_fuego";
            tareaMonitor2 = "detecta_persona";
        } else {
            tareaMonitor1 = "detecta_persona";
            tareaMonitor2 = "detecta_fuego";
        }

        // Escribir en memorias de asignación
        synchronized (asignacionMonitor1MO) {
            asignacionMonitor1MO.setI(tareaMonitor1);
        }
        synchronized (asignacionMonitor2MO) {
            asignacionMonitor2MO.setI(tareaMonitor2);
        }
        asignar(tareaMonitor1, tareaMonitor2);

        //System.out.println("Asignación: Monitor1 -> " + tareaMonitor1 + ", Monitor2 -> " + tareaMonitor2);
    }

    private void asignar(String tarea1, String tarea2) {
        if (tarea1 == null || tarea2 == null) return;
        /*
        // Solo enviar si cambió respecto a la última vez
        if (tarea1.equals(lastAsignacion1) && tarea2.equals(lastAsignacion2)) return;
        lastAsignacion1 = tarea1;
        lastAsignacion2 = tarea2;
         */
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

    private double calcularUtilidad(boolean available, boolean fireDetected, boolean personDetected,
                                    double prioridad, double utilityPerson) {
        if (!available) return 0.0;
        if (fireDetected) {
            return 1.0 * prioridad; // fuego tiene prioridad alta si se detecta
        }
        if (personDetected) {
            return utilityPerson * 1.2 * prioridad; // persona con bonus
        }
        // Si no detecta nada, utilidad baja (0.3 * prioridad)
        return 0.3 * prioridad;
    }
}


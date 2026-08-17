package codelets.attention.SalienceNetwork;
import br.unicamp.cst.core.entities.Codelet;
import br.unicamp.cst.core.entities.Memory;
import br.unicamp.cst.core.entities.MemoryObject;
import br.unicamp.cst.motivational.Drive;
import codelets.attention.DefaultModeNetwork.DMN_Codelet;
import com.google.gson.JsonObject;
import environment.Environment;

/**
 *
 * @author Francisco
 */
public class SN_Codelet extends Codelet{
    private Memory sensorMonitor1FireDetectorMO;
    private Memory sensorMonitor2FireDetectorMO;
    private Memory sensorMonitor1VisionDetectorMO;
    private Memory sensorMonitor2VisionDetectorMO;
    private Memory SalienceNetMO;
    private Environment env;  // Referencia al entorno

    public SN_Codelet(Environment env) {
        this.env = env;
        this.name = "SN_Codelet";
    }

    @Override
    public void accessMemoryObjects() {
        synchronized(this) {
            this.sensorMonitor1FireDetectorMO = (MemoryObject) this.getInput("SENSORMONITOR1FIRE");
            this.sensorMonitor2FireDetectorMO = (MemoryObject) this.getInput("SENSORMONITOR2FIRE");
            this.sensorMonitor1VisionDetectorMO = (MemoryObject) this.getInput("SENSORMONITOR1VISION");
            this.sensorMonitor2VisionDetectorMO = (MemoryObject) this.getInput("SENSORMONITOR2VISION");
            this.SalienceNetMO = (MemoryObject) this.getOutput("SN");
        }
    }

    @Override
    public void calculateActivation() {
        // Puede mantenerse en 1.0 si quieres que siempre esté activo. Es solo ejemplo :/ falta explorar conciencia
        this.activation = 1.0;    
    }
    
    @Override
    public void proc() {
        if (sensorMonitor1FireDetectorMO == null ||
                sensorMonitor2FireDetectorMO == null) {
            accessMemoryObjects();
        }
        if (sensorMonitor1FireDetectorMO == null ||
                sensorMonitor2FireDetectorMO == null) return;

        salienceStimuli();
        activateAlarm();
    }

    private void salienceStimuli() {
        // Leer detecciones
        boolean fire1 = sensorMonitor1FireDetectorMO.getI() != null &&
                sensorMonitor1FireDetectorMO.getI().toString().equals("true");
        boolean fire2 = sensorMonitor2FireDetectorMO.getI() != null &&
                sensorMonitor2FireDetectorMO.getI().toString().equals("true");
        boolean hayFuego = fire1 || fire2;

        // Leer puntajes de persona
        double personScore1 = 0.0;
        double personScore2 = 0.0;
        try {
            Object v1 = sensorMonitor1VisionDetectorMO.getI();
            if (v1 instanceof Number) personScore1 = ((Number) v1).doubleValue();
            else if (v1 instanceof String) personScore1 = Double.parseDouble((String) v1);
        } catch (Exception e) { personScore1 = 0.0; }
        try {
            Object v2 = sensorMonitor2VisionDetectorMO.getI();
            if (v2 instanceof Number) personScore2 = ((Number) v2).doubleValue();
            else if (v2 instanceof String) personScore2 = Double.parseDouble((String) v2);
        } catch (Exception e) { personScore2 = 0.0; }
        boolean hayPersona = personScore1 > 0 || personScore2 > 0;

        // Determinar el estímulo más saliente
        String estimulo;
        if (hayFuego) {
            estimulo = "fire";
        } else if (hayPersona) {
            estimulo = "person";
        } else {
            estimulo = "none";
        }

        // Escribir en memoria (como String)
        synchronized (SalienceNetMO) {
            SalienceNetMO.setI(estimulo);
        }
        System.out.println("[SN] Estímulo saliente: " + estimulo);
    }

    private void activateAlarm(){
        /*
        Drive d = (Drive) driveMO.getI();
        d.setActivation(1.0); // activar drive
        driveMO.setI(d);       // actualizar memoria para notificar observadores
         */
    }
}

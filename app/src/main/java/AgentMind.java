import codelets.behaviors.InformarTareas;
import environment.Environment;
import br.unicamp.cst.core.entities.Codelet;
import br.unicamp.cst.core.entities.Memory;
import br.unicamp.cst.core.entities.Mind;
import codelets.sensors.SensorCodelet;
import codelets.attention.CentralExecutiveNetwork.CEN_Codelet;
import codelets.attention.SalienceNetwork.SN_Codelet;

import java.util.ArrayList;

/**
 *
 * @author Juan
 */
public class AgentMind extends Mind {
   private Environment env;
   public ArrayList<Codelet> behavioralCodelets = new ArrayList<Codelet>();

    public AgentMind(Environment env) {
        super();
        // Crear grupos
        createCodeletGroup("Sensory");
        createCodeletGroup("Beliefs");
        createCodeletGroup("Desires");
        createCodeletGroup("Intentions");
        createCodeletGroup("PerceptionINV");
        createCodeletGroup("Attention"); // Redes atencionales

        createMemoryGroup("Sensory");
        createMemoryGroup("Beliefs");
        createMemoryGroup("Desires");
        createMemoryGroup("Intentions");
        createMemoryGroup("Attention");
        
        // Declarar y registrar memorias sensoriales
        Memory sensorMonitor1DetectorMO = createMemoryObject("SENSORMONITOR1", "");
        registerMemory(sensorMonitor1DetectorMO, "Sensory");
        
        Memory sensorMonitor2DetectorMO = createMemoryObject("SENSORMONITOR2", "");
        registerMemory(sensorMonitor2DetectorMO, "Sensory");
        
        Memory sensorMonitor1PersonDetectorMO = createMemoryObject("SENSORMONITOR1PERSON", "");
        registerMemory(sensorMonitor1PersonDetectorMO, "Sensory");
        
        Memory sensorMonitor2PersonDetectorMO = createMemoryObject("SENSORMONITOR2PERSON", "");
        registerMemory(sensorMonitor2PersonDetectorMO, "Sensory");

        Memory sensorMonitor1FireDetectorMO = createMemoryObject("SENSORMONITOR1FIRE", "");
        registerMemory(sensorMonitor1FireDetectorMO, "Sensory");

        Memory sensorMonitor2FireDetectorMO = createMemoryObject("SENSORMONITOR2FIRE", "");
        registerMemory(sensorMonitor2FireDetectorMO, "Sensory");

        Memory sensorMonitor1VisionDetectorMO = createMemoryObject("SENSORMONITOR1VISION", "");
        registerMemory(sensorMonitor1VisionDetectorMO, "Sensory");

        Memory sensorMonitor2VisionDetectorMO = createMemoryObject("SENSORMONITOR2VISION", "");
        registerMemory(sensorMonitor2VisionDetectorMO, "Sensory");

        // Declarar y registrar memorias atencionales
        Memory salienceNetMO = createMemoryObject("SN", "");
        registerMemory(salienceNetMO, "Attention");
        Memory CEN_MO = createMemoryObject("CEN", "");
        registerMemory(CEN_MO, "Attention");
        Memory CEN_MO2 = createMemoryObject("CEN2", "");
        registerMemory(CEN_MO2, "Attention");
        
        // Declarar y registrar memorias de percepcion
        Memory asignacionMonitor1MO = createMemoryObject("ASIGNACIONMONITOR1", "");
        registerMemory(asignacionMonitor1MO, "Desires");
        Memory asignacionMonitor2MO = createMemoryObject("ASIGNACIONMONITOR2", "");
        registerMemory(asignacionMonitor2MO, "Desires");
        
        // Declarar y registrar memorias behaviors
        Memory informarTareasMO = createMemoryObject("INFORMARTAREAS", "");
        registerMemory(informarTareasMO, "Intentions");
        
        // ====== SENSOR CODELET ======
        SensorCodelet sensor = new SensorCodelet(env);
        sensor.addOutput(sensorMonitor1DetectorMO);
        sensor.addOutput(sensorMonitor2DetectorMO);
        sensor.addOutput(sensorMonitor1FireDetectorMO);
        sensor.addOutput(sensorMonitor2FireDetectorMO);
        sensor.addOutput(sensorMonitor1VisionDetectorMO);
        sensor.addOutput(sensorMonitor2VisionDetectorMO);
        insertCodelet(sensor);
        registerCodelet(sensor, "Sensory");
        
        // ====== SN CODELET ======
        SN_Codelet sn_codelet = new SN_Codelet(env);
        sn_codelet.addInput(sensorMonitor1FireDetectorMO);
        sn_codelet.addInput(sensorMonitor2FireDetectorMO);
        sn_codelet.addInput(sensorMonitor1VisionDetectorMO);
        sn_codelet.addInput(sensorMonitor2VisionDetectorMO);
        sn_codelet.addOutput(salienceNetMO);
        sn_codelet.setIsMemoryObserver(true);
        sensorMonitor1FireDetectorMO.addMemoryObserver(sn_codelet);
        sensorMonitor2FireDetectorMO.addMemoryObserver(sn_codelet);
        sensorMonitor1VisionDetectorMO.addMemoryObserver(sn_codelet);
        sensorMonitor2VisionDetectorMO.addMemoryObserver(sn_codelet);
        insertCodelet(sn_codelet);
        registerCodelet(sn_codelet, "Attention");
        behavioralCodelets.add(sn_codelet);
        
        // ======= CEN CODELET =======
        CEN_Codelet cen_Codelet = new CEN_Codelet(env);
        cen_Codelet.addInput(sensorMonitor1DetectorMO);
        cen_Codelet.addInput(sensorMonitor2DetectorMO);
        cen_Codelet.addInput(sensorMonitor1PersonDetectorMO);
        cen_Codelet.addInput(sensorMonitor2PersonDetectorMO);
        cen_Codelet.addInput(sensorMonitor1FireDetectorMO);
        cen_Codelet.addInput(sensorMonitor2FireDetectorMO);
        cen_Codelet.addInput(sensorMonitor1VisionDetectorMO);
        cen_Codelet.addInput(sensorMonitor2VisionDetectorMO);
        cen_Codelet.addOutput(asignacionMonitor1MO);
        cen_Codelet.addOutput(asignacionMonitor2MO);
        cen_Codelet.addInput(informarTareasMO);
        cen_Codelet.addOutput(CEN_MO);
        cen_Codelet.addOutput(CEN_MO2);
        cen_Codelet.setIsMemoryObserver(true);
        sensorMonitor1DetectorMO.addMemoryObserver(cen_Codelet);
        sensorMonitor2DetectorMO.addMemoryObserver(cen_Codelet);
        sensorMonitor1PersonDetectorMO.addMemoryObserver(cen_Codelet);
        sensorMonitor2PersonDetectorMO.addMemoryObserver(cen_Codelet);
        sensorMonitor1FireDetectorMO.addMemoryObserver(cen_Codelet);
        sensorMonitor2FireDetectorMO.addMemoryObserver(cen_Codelet);
        sensorMonitor1VisionDetectorMO.addMemoryObserver(cen_Codelet);
        sensorMonitor2VisionDetectorMO.addMemoryObserver(cen_Codelet);
        //asignacionMonitor1MO.addMemoryObserver(cen_Codelet);
        //asignacionMonitor2MO.addMemoryObserver(cen_Codelet);
        informarTareasMO.addMemoryObserver(cen_Codelet);
        insertCodelet(cen_Codelet);
        registerCodelet(cen_Codelet, "PerceptionINV");
        
        // ====== BEHAVIOR CODELET ======
        InformarTareas informarTareas = new InformarTareas(env);
        informarTareas.addInput(asignacionMonitor1MO);
        informarTareas.addInput(asignacionMonitor2MO);
        //informarTareas.addInput(CEN_MO);
        informarTareas.setIsMemoryObserver(true);
        asignacionMonitor1MO.addMemoryObserver(informarTareas);
        asignacionMonitor2MO.addMemoryObserver(informarTareas);
        //CEN_MO.addMemoryObserver(informarTareas);
        insertCodelet(informarTareas);
        registerCodelet(informarTareas, "Intentions");
        behavioralCodelets.add(informarTareas);
        
        // sets a time step for running the codelets to avoid heating too much your machine
        for (Codelet c : this.getCodeRack().getAllCodelets())
            c.setTimeStep(200);
        
        // Iniciar el ciclo de la mente
        start();
    }
}

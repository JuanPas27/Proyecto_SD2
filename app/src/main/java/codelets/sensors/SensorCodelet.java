package codelets.sensors;

import br.unicamp.cst.core.entities.Codelet;
import br.unicamp.cst.core.entities.Memory;
import br.unicamp.cst.core.entities.MemoryObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import environment.Environment;
import java.util.ArrayList;
import java.util.List;

public class SensorCodelet extends Codelet {
    private Memory sensorMonitor1DetectorMO;
    private Memory sensorMonitor2DetectorMO;
    //private Memory sensorMonitor1PersonDetectorMO;
    //private Memory sensorMonitor2PersonDetectorMO;
    private Memory sensorMonitor1FireDetectorMO;
    private Memory sensorMonitor2FireDetectorMO;
    private Memory sensorMonitor1VisionDetectorMO;
    private Memory sensorMonitor2VisionDetectorMO;
    private Environment env;  // eferencia al entorno

    boolean enviado = false;

    // Constructor recibe el entorno
    public SensorCodelet(Environment env) {
        this.env = env;
        this.name = "SensorCodelet";
    }

    @Override
    public void accessMemoryObjects() {
        synchronized(this) {
            this.sensorMonitor1DetectorMO = (MemoryObject) this.getOutput("SENSORMONITOR1");
            this.sensorMonitor2DetectorMO = (MemoryObject) this.getOutput("SENSORMONITOR2");
            //this.sensorMonitor1PersonDetectorMO = (MemoryObject) this.getOutput("SENSORMONITOR1PERSON");
            //this.sensorMonitor2PersonDetectorMO = (MemoryObject) this.getOutput("SENSORMONITOR2PERSON");
            this.sensorMonitor1FireDetectorMO = (MemoryObject) this.getOutput("SENSORMONITOR1FIRE");
            this.sensorMonitor2FireDetectorMO = (MemoryObject) this.getOutput("SENSORMONITOR2FIRE");
            this.sensorMonitor1VisionDetectorMO = (MemoryObject) this.getOutput("SENSORMONITOR1VISION");
            this.sensorMonitor2VisionDetectorMO = (MemoryObject) this.getOutput("SENSORMONITOR2VISION");
        }
    }

    @Override
    public void calculateActivation() {
        // Puede mantenerse en 1.0 si quieres que siempre esté activo
        this.activation = 1.0;
    }

    @Override
    public void proc() {
        /*
        if (!enviado) {
            env.sendCommand("SET_TASK monitor1@192.168.0.202 " + "detecta_fuego");
            enviado = true;
        }*/
        // Obtener informacion monitor 1
        /*
        String monitor1 = env.sendFipaRequest(
                "monitor1@192.168.0.202",
                "request",
                "ejemplo",
                "fipa-request",
                "GET_STATE"
        );*/
        String sensorsJsonStr = env.sendCommand("GET_STATE monitor1@192.168.0.202");
        if (sensorsJsonStr == null) return;
        try {
            JsonObject monitor1Json = JsonParser.parseString(sensorsJsonStr).getAsJsonObject();
            // ----- Estado -----
            String state = monitor1Json.get("state").getAsString();
            synchronized (sensorMonitor1DetectorMO) {
                sensorMonitor1DetectorMO.setI(state);
            }
            /*
            // ----- Hay persona -----
            String person = monitor1Json.get("persona").getAsString();
            synchronized (sensorMonitor1PersonDetectorMO) {
                sensorMonitor1PersonDetectorMO.setI(person);
            }*/
            // ----- Hay fuego -----
            String fire = monitor1Json.get("fire").getAsString();
            synchronized (sensorMonitor1FireDetectorMO) {
                sensorMonitor1FireDetectorMO.setI(fire);
            }

            // ----- puntaje -----
            float points = monitor1Json.get("points").getAsFloat();
            System.out.println("p:" + points);
            synchronized (sensorMonitor1VisionDetectorMO) {
                sensorMonitor1VisionDetectorMO.setI(points);
            }
        } catch (Exception e) {
            //System.out.println("Error parseando JSON de sensores: " + e);
        }
        /*
        // Obtener informacion monitor 2
        String monitor2 = env.sendFipaRequest(
                "monitor2@192.168.0.202",
                "request",
                "ejemplo",
                "fipa-request",
                "GET_STATE"
        );*/
        sensorsJsonStr = env.sendCommand("GET_STATE monitor2@192.168.0.202");
        if (sensorsJsonStr == null) return;
        try {
            JsonObject monitor2Json = JsonParser.parseString(sensorsJsonStr).getAsJsonObject();
            // ----- Estado -----
            String state = monitor2Json.get("state").getAsString();
            synchronized (sensorMonitor2DetectorMO) {
                sensorMonitor2DetectorMO.setI(state);
            }
            /*
            // ----- Hay persona -----
            String person = monitor2Json.get("persona").getAsString();
            synchronized (sensorMonitor2PersonDetectorMO) {
                sensorMonitor2PersonDetectorMO.setI(person);
            }*/

            // ----- Hay fuego -----
            String fire = monitor2Json.get("fire").getAsString();
            synchronized (sensorMonitor2FireDetectorMO) {
                sensorMonitor2FireDetectorMO.setI(fire);
            }

            // ----- puntaje -----
            float points = monitor2Json.get("points").getAsFloat();
            synchronized (sensorMonitor2VisionDetectorMO) {
                sensorMonitor2VisionDetectorMO.setI(points);
            }
        } catch (Exception e) {
            System.out.println("Error parseando JSON de sensores: " + e);
        }
        System.out.println("--------------------");
    }

}


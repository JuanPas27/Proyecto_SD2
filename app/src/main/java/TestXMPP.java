/*
import environment.Environment;

public class TestXMPP {
    public static void main(String[] args) {
        try {
            // Conectar al servidor XMPP
            String username = "mente";
            String password = "p@tr0ll";
            Environment env = new Environment(username, password);
            System.out.println("Conectado a XMPP");

            // Enviar mensajes de prueba
            String[] comandos = {
                    "DETECTAR_FUEGO",
                    "ESTADO_CAMARA"
            };
            for (String cmd : comandos) {
                System.out.println("\n--- Enviando: " + cmd + " ---");
                String respuesta = env.sendCommandTo("monitor1@192.168.0.202", "request", cmd);
                if (respuesta != null) {
                    System.out.println("Respuesta: " + respuesta);
                } else {
                    System.out.println("No se recibió respuesta (timeout)");
                }
                Thread.sleep(2000);
            }
            // Cerrar conexión
            env.close();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}*/

import environment.Environment;

public class TestXMPP {
    public static void main(String[] args) {
        /*
        try {
            // Configuración LAN
            String username = "mente";
            String password = "p@tr0ll";
            String serverIp = "192.168.0.202";   // IP del servidor Fedora
            String domain = "192.168.0.202";      // Mismo que VirtualHost en Prosody

            Environment env = new Environment(username, password, serverIp, domain);

            // Probar envío a camara1
            String respuesta = env.sendFipaRequest(
                    "monitor1@192.168.0.202",
                    "request",
                    "ejemplo",
                    "fipa-request",
                    "GET_STATE" );
            System.out.println("Respuesta final: " + respuesta);

            env.close();
        } catch (Exception e) {
            e.printStackTrace();
        }*/
    }
}
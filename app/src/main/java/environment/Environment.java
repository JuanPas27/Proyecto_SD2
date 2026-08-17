package environment;

import codelets.attention.DefaultModeNetwork.DMN_Codelet;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import java.util.Base64;

public class Environment {
    private String host = "localhost";
    private int port = 5050;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public Environment() {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            System.out.println("[JAVA] Conectado a agente puente Python en " + host + ":" + port);

            DMN_Codelet dmn = new DMN_Codelet(this);
            //dmn.useDefaultSet();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String sendCommand(String cmd) {
        try {
            out.println(cmd);
            String respuesta = in.readLine();
            System.out.println("Enviando comando: "+cmd.toString());
            System.out.println("[PYTHON] → " + respuesta);
            return respuesta;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void close() {
        try {
            in.close();
            out.close();
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

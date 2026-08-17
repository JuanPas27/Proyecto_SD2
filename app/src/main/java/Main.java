import environment.Environment;
import org.slf4j.LoggerFactory;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Juan
 */
public class Main {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(Main.class);
    public Logger logger = Logger.getLogger(Main.class.getName());

    public Main() {
        try {
            Logger.getLogger("codelets").setLevel(Level.SEVERE);
            // Create Environment
            //String username = "mente";
            //String password = "p@tr0ll";
            //String server = "192.168.0.202";
            //String domain = "192.168.0.202";
            // Conectar Agente al servidor XMPP
            //Environment env = new Environment(username, password, server, domain);
            Environment env = new Environment();
            AgentMind a = new AgentMind(env);  // Creates the Agent Mind and start it
            // The following lines create the MindViewer and configure it
            //MindViewer mv = new MindViewer(a,"MindViewer",a.behavioralCodelets);
            //mv.setVisible(true)
        } catch (Exception e) {
            log.error("e: ", e);
        }
    }

    /**
     * @param args execution
     */
    public static void main(String[] args) {
            Main em = new Main();
        }

}

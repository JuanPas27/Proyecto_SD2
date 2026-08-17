package environment;

import org.jivesoftware.smack.AbstractXMPPConnection;
import org.jivesoftware.smack.ConnectionConfiguration.SecurityMode;
import org.jivesoftware.smack.chat2.ChatManager;
import org.jivesoftware.smack.packet.ExtensionElement;
import org.jivesoftware.smack.packet.Message;
import org.jivesoftware.smack.packet.StandardExtensionElement;
import org.jivesoftware.smack.tcp.XMPPTCPConnection;
import org.jivesoftware.smack.tcp.XMPPTCPConnectionConfiguration;
import org.jivesoftware.smackx.xdata.FormField;
import org.jivesoftware.smackx.xdata.packet.DataForm;
import org.jxmpp.jid.impl.JidCreate;

import javax.net.ssl.*;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class EnvironmentXMPP {
    // Configuración de la conexión
    private static final int PORT = 5222;
    private static final int TIMEOUT = 10000;
    // Datos de conexión (se pasan en el constructor)
    private final String server;
    private final String xmppDomain;
    private AbstractXMPPConnection connection;
    private ChatManager chatManager;
    private String myJid;

    // Mapa para manejar respuestas síncronas (threadId -> cola de respuesta)
    private final ConcurrentHashMap<String, BlockingQueue<String>> pendingResponses = new ConcurrentHashMap<>();

    /**
     * Constructor principal.
     * @param username   Nombre de usuario
     * @param password   Contraseña
     * @param server   Dirección IP del servidor XMPP
     * @param xmppDomain Dominio XMPP
     * @throws Exception Si falla la conexión o autenticación
     */
    public EnvironmentXMPP(String username, String password, String server, String xmppDomain) throws Exception {
        this.server = server;
        this.xmppDomain = xmppDomain;
        connect(username, password);
        setupMessageListener();
    }

    /**
     * Constructor de que usa la IP como dominio.
     */
    public EnvironmentXMPP(String username, String password, String server) throws Exception {
        this(username, password, server, server);
    }

    /**
     * Establece la conexión XMPP con SSL/TLS forzado y confianza en cualquier certificado.
     */
    private void connect(String username, String password) throws Exception {
        try {
            System.out.println("[JAVA] Conectando a " + server + ":" + PORT + " (dominio: " + xmppDomain + ")...");

            // TrustManager universal (confía en cualquier certificado)
            X509TrustManager trustAllManager = new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                public void checkServerTrusted(X509Certificate[] certs, String authType) {}
            };

            // SSLContext con TrustManager
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{trustAllManager}, new SecureRandom());

            // Establecer el SSLContext como el predeterminado de la JVM
            SSLContext.setDefault(sslContext);

            // HostnameVerifier que acepta cualquier host (para evitar errores de commonName)
            HostnameVerifier allHostsValid = (hostname, session) -> {
                System.out.println("[JAVA] HostnameVerifier llamado con: " + hostname);
                return true;
            };
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

            // Configuración de Smack
            XMPPTCPConnectionConfiguration config = XMPPTCPConnectionConfiguration.builder()
                    .setUsernameAndPassword(username, password)
                    .setXmppDomain(xmppDomain)
                    .setHost(server)
                    .setPort(PORT)
                    .setSecurityMode(SecurityMode.required)
                    .setCustomSSLContext(sslContext)
                    .setCustomX509TrustManager(trustAllManager)
                    .setHostnameVerifier(allHostsValid)
                    .setConnectTimeout(TIMEOUT)
                    .build();
            connection = new XMPPTCPConnection(config);
            connection.connect();
            connection.login();

            myJid = connection.getUser().asEntityBareJidString();
            System.out.println("[JAVA] Conectado a XMPP como: " + myJid);
        } catch (Exception e) {
            System.err.println("[JAVA] Error de conexión: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Configura el listener para mensajes entrantes.
     * Asocia respuestas a la cola correspondiente según el thread.
     */
    private void setupMessageListener() {
        chatManager = ChatManager.getInstanceFor(connection);
        chatManager.addIncomingListener((from, message, chat) -> {
            String body = message.getBody();
            String thread = message.getThread();
            System.out.println(message);
            System.out.println(thread);
            if (body == null) return;

            System.out.println("[JAVA] Mensaje de " + from);
            System.out.println("  Body: " + body);

            // Obtener el Data Form (XEP-0004) que contiene los metadatos
            ExtensionElement dataFormExt = message.getExtension("x", "jabber:x:data");
            if (dataFormExt != null) {
                // Convertir a DataForm
                DataForm dataForm = (DataForm) dataFormExt;
                System.out.println("  DataForm type: " + dataForm.getType());
                System.out.println("  DataForm title: " + dataForm.getTitle());

                // Extraer los campos de FIPA-ACL (performative, ontology, language, protocol, etc.)
                for (FormField field : dataForm.getFields()) {
                    String var = field.getVariable();
                    String value = field.getFirstValue();
                    if (var != null && value != null)
                        System.out.println("  " + var + ": " + value);
                }

                // Alternativamente, si solo necesitas un campo específico:
                FormField performativeField = dataForm.getField("performative");
                String performative = performativeField != null ? performativeField.getFirstValue() : null;
                FormField ontologyField = dataForm.getField("ontology");
                String ontology = ontologyField != null ? ontologyField.getFirstValue() : null;
                FormField languageField = dataForm.getField("language");
                String language = languageField != null ? languageField.getFirstValue() : null;
                FormField protocolField = dataForm.getField("protocol");
                String protocol = protocolField != null ? protocolField.getFirstValue() : null;

                System.out.println("  Performative (extraído): " + performative);
                System.out.println("  Ontology (extraído): " + ontology);
                System.out.println("  Language (extraído): " + language);
                System.out.println("  Protocol (extraído): " + protocol);
            } else
                System.out.println("  No se encontró Data Form con metadatos");

            // Manejar respuestas pendientes (thread)
            String threadId = message.getThread();
            if (threadId != null && pendingResponses.containsKey(threadId)) {
                System.out.println("T: "+threadId);
                pendingResponses.get(threadId).offer(body);
            }
        });
        System.out.println("[JAVA] Listener de mensajes configurado");
    }

    /**
     * Envía un comando a un agente destino y espera su respuesta.
     * @param targetJid JID del agente destino (ej. "camara1@192.168.0.202")
     * @param command   Comando a enviar
     * @return Respuesta del agente o null si timeout
     */
    public String sendCommandTo(String targetJid, String command) {
        try {
            // Crear un thread ID único para seguir la conversación
            String threadId = command + "-" + System.currentTimeMillis();
            BlockingQueue<String> responseQueue = new LinkedBlockingQueue<>(1);
            pendingResponses.put(threadId, responseQueue);

            // Crear mensaje base
            Message msg = new Message();
            msg.setTo(JidCreate.entityBareFrom(targetJid));
            msg.setBody(command);
            msg.setThread(threadId); // Esto equivale a "conversation-id" / "reply-with"

            // Metadatos FIPA-ACL estándar (como ExtensionElement)
            StandardExtensionElement performativeElement = StandardExtensionElement.builder("performative", "fipa-acl")
                    .setText("request").build();
            msg.addExtension(performativeElement);

            if ("ontology" != null) {
                StandardExtensionElement ontologyElement = StandardExtensionElement.builder("ontology", "fipa-acl")
                        .setText("ejemplo").build();
                msg.addExtension(ontologyElement);
            }

            // Enviar el mensaje
            chatManager.chatWith(JidCreate.entityBareFrom(targetJid)).send(msg);
            System.out.println("[JAVA] Enviado a " + targetJid + " [thread: " + threadId + "]: " + command);

            // Esperar respuesta (con timeout)
            String response = responseQueue.poll(TIMEOUT, TimeUnit.MILLISECONDS);
            pendingResponses.remove(threadId);

            if (response == null)
                System.out.println("[JAVA] Timeout esperando respuesta de " + targetJid);
            else
                System.out.println("[JAVA] Respuesta recibida: " + response);
            return response;
        } catch (Exception e) {
            System.err.println("[JAVA] Error enviando comando: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public String sendFipaRequest(
            String targetJid,
            String performative,
            String ontology,
            String protocol,
            String content ) {
        try {
            String threadId = content + "-" + System.currentTimeMillis();
            BlockingQueue<String> responseQueue = new LinkedBlockingQueue<>(1);
            pendingResponses.put(threadId, responseQueue);

            // Construir el Data Form con los metadatos FIPA-ACL
            DataForm dataForm = DataForm.builder(DataForm.Type.form)
                    .setTitle("spade:x:metadata")
                    .addField(FormField.builder("conversation-id")
                            .addValue(threadId)
                            .build())
                    .addField(FormField.builder("performative")
                            .addValue(performative)
                            .build())
                    .addField(FormField.builder("sender")
                            .addValue(getMyJid())
                            .build())
                    .addField(FormField.builder("receiver")
                            .addValue(JidCreate.entityBareFrom(targetJid))
                            .build())
                    .addField(FormField.builder("ontology")
                            .addValue(ontology)
                            .build())
                    .addField(FormField.builder("language")
                            .addValue("json")
                            .build())
                    .addField(FormField.builder("protocol")
                            .addValue(protocol)
                            .build())
                    .addField(FormField.builder("content")
                            .addValue(content)
                            .build())
                    .addField(FormField.builder("thread")
                            .addValue(threadId)
                            .build())
                    .build();

            // Crear el mensaje XMPP
            Message msg = new Message();
            msg.setTo(JidCreate.entityBareFrom(targetJid));
            msg.setBody(content);
            msg.setThread(threadId);
            msg.addExtension(dataForm);

            // Enviar
            chatManager.chatWith(JidCreate.entityBareFrom(targetJid)).send(msg);
            System.out.println("[JAVA] Enviado a " + targetJid + " (ontología: " + ontology + ")");

            // Esperar respuesta
            String response = responseQueue.poll(TIMEOUT, TimeUnit.MILLISECONDS);
            pendingResponses.remove(threadId);
            return response;
        } catch (Exception e) {
            System.err.println("[JAVA] Error enviando mensaje FIPA: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Cierra la conexión XMPP.
     */
    public void close() {
        if (connection != null && connection.isConnected()) {
            connection.disconnect();
            System.out.println("[JAVA] Desconectado de XMPP");
        }
    }

    /**
     * Devuelve el JID completo del agente orquestador.
     */
    public String getMyJid() {
        return myJid;
    }

    /**
     * Verifica si la conexión está activa.
     */
    public boolean isConnected() {
        return connection != null && connection.isConnected();
    }
}
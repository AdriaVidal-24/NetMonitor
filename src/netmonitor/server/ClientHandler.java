package netmonitor.server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final ClientRegistry clientRegistry;
    private final UdpBroadcaster udpBroadcaster;
    private final Socket socket;

    public ClientHandler(ClientRegistry clientRegistry, UdpBroadcaster udpBroadcaster, Socket socket) {
        this.clientRegistry = clientRegistry;
        this.udpBroadcaster = udpBroadcaster;
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            try (
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));) {
                String linia = in.readLine();
                if (linia == null || !linia.startsWith("UDPPORT ")) {
                    out.println("ERROR|El port UDP no és correcte.");
                    return;
                }
                int port = Integer.parseInt(linia.substring(8));
                ClientInfo clientInfo = new ClientInfo(socket.getInetAddress(), port);
                clientRegistry.registrarClient(clientInfo);
                udpBroadcaster
                        .enviarMissatge("NEW_CLIENT|" + socket.getInetAddress().getHostAddress() + " s'ha connectat");
                udpBroadcaster.enviarMissatge(
                        "TOTAL|Actualment hi ha " + clientRegistry.getTotalClients() + " clients connectats");
            }
        } catch (NumberFormatException e) {
            System.out.println("ERROR|El port UDP no és un nombre.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

}

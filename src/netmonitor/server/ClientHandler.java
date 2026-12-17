package netmonitor.server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;

public class ClientHandler implements Runnable {
    private final ClientRegistry clientRegistry;
    private final UdpBroadcaster udpBroadcaster;
    private final ServerSocket serverSocket;
    private final Socket socket;

    public ClientHandler(ClientRegistry clientRegistry, UdpBroadcaster udpBroadcaster, ServerSocket serverSocket,
            Socket socket) {
        this.clientRegistry = clientRegistry;
        this.udpBroadcaster = udpBroadcaster;
        this.serverSocket = serverSocket;
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));) {
            String ip = socket.getInetAddress().getHostAddress();
            String linia = in.readLine();
            if (linia == null || !linia.startsWith("UDPPORT ")) {
                out.println("ERROR|El port UDP no és correcte.");
                return;
            }
            int port = Integer.parseInt(linia.substring(8));
            ClientInfo clientInfo = new ClientInfo(socket.getInetAddress(), port);
            clientRegistry.registrarClient(clientInfo);
            udpBroadcaster
                    .enviarMissatge("NEW_CLIENT|" + ip + " s'ha connectat");
            udpBroadcaster.enviarMissatge(
                    "TOTAL|Actualment hi ha " + clientRegistry.getTotalClients() + " clients connectats");
            try {

                String comanda;
                while ((comanda = in.readLine()) != null) {
                    if (comanda.equals("TIME")) {
                        out.println(LocalTime.now());
                    } else if (comanda.equals("COUNT")) {
                        out.println("CLIENTS|" + clientRegistry.getTotalClients());
                    } else if (comanda.startsWith("ECHO ")) {
                        out.println("OK");
                        udpBroadcaster.enviarMissatge(
                                "MSG|" + ip + ": " + comanda.substring(5));
                    } else if (comanda.equals("BYE")) {
                        out.println("BYE");
                        break;
                    } else if (comanda.equals("SHUTDOWN")) {
                        if (socket.getInetAddress().isLoopbackAddress()) {
                            udpBroadcaster.enviarMissatge("SERVER_DOWN|El servidor s'apaga");
                            serverSocket.close();
                            break;
                        } else {
                            out.println("ERROR|Permís denegat");
                        }
                    } else {
                        out.println("ERROR|No existeix la comanda enviada.");
                    }
                }
            } finally {
                clientRegistry.eliminarClient(clientInfo);
                udpBroadcaster.enviarMissatge("CLIENT_LEFT|" + ip + " s'ha desconnectat");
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

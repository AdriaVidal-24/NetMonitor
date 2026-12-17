package netmonitor.server;

import java.io.IOException;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TcpServer {

    public static void main(String[] args) {
        try {
            ClientRegistry clientRegistry = new ClientRegistry();
            UdpBroadcaster udpBroadcaster = new UdpBroadcaster(clientRegistry);

            List<Socket> socketsClients = new ArrayList<>();
            ExecutorService pool = Executors.newCachedThreadPool();

            try (ServerSocket serverSocket = new ServerSocket(5000)) {

                while (true) {
                    Socket socket = serverSocket.accept();
                    pool.execute(new ClientHandler(clientRegistry, udpBroadcaster, serverSocket, socket));
                    socketsClients.add(socket);
                }
            } catch (BindException e) {
                System.out.println("El port 5000 ja està en ús.");
                tancarRecursos(pool, udpBroadcaster);

            } catch (SocketException e) {
                System.out.println("Aturant servidor...");

                for (Socket socket : socketsClients) {
                    socket.close();
                }

                tancarRecursos(pool, udpBroadcaster);
            }

        } catch (InterruptedException | IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void tancarRecursos(ExecutorService pool, UdpBroadcaster udpBroadcaster) throws InterruptedException {
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        udpBroadcaster.tancarSocket();
    }
}

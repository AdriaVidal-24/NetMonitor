package netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpServer {
    public static void main(String[] args) {
        try {
            ClientRegistry clientRegistry = new ClientRegistry();
            UdpBroadcaster udpBroadcaster = new UdpBroadcaster(clientRegistry);
            try (
                    ServerSocket serverSocket = new ServerSocket(5000)) {
                ExecutorService pool = Executors.newCachedThreadPool();
                while (true) {
                    Socket socket = serverSocket.accept();
                    pool.execute(new ClientHandler(clientRegistry, udpBroadcaster, socket));

                }
            }

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }
}

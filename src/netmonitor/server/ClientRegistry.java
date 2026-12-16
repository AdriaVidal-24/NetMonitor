package netmonitor.server;

import java.util.ArrayList;
import java.util.List;

public class ClientRegistry {
    private final List<ClientInfo> clients = new ArrayList<>();

    synchronized void registrarClient(ClientInfo info) {
        clients.add(info);
    }

    synchronized void eliminarClient(ClientInfo info) {
        clients.remove(info);
    }

    synchronized int getTotalClients() {
        return clients.size();
    }

    synchronized List<ClientInfo> obtenirCopiaClients() {
        return new ArrayList<>(clients);
    }

}

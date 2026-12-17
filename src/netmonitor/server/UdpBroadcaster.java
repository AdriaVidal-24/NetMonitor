package netmonitor.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class UdpBroadcaster {

    private final DatagramSocket datagramSocket;
    private final ClientRegistry registre;

    public UdpBroadcaster(ClientRegistry registre) throws SocketException {
        this.datagramSocket = new DatagramSocket(6000);
        this.registre = registre;
    }

    public synchronized void enviarMissatge(String missatge) {
        for (ClientInfo clientInfo : registre.obtenirCopiaClients()) {
            try {
                byte[] missatgeBytes = missatge.getBytes();
                DatagramPacket datagramPacket = new DatagramPacket(missatgeBytes, missatgeBytes.length, clientInfo.getAddress(), clientInfo.getPort());

                datagramSocket.send(datagramPacket);
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public synchronized void tancarSocket() {
        datagramSocket.close();
    }
}

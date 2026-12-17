package netmonitor.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class UdpNotificationListener implements Runnable {

    private final DatagramSocket socketUDP;

    public UdpNotificationListener(DatagramSocket datagramSocket) {
        this.socketUDP = datagramSocket;
    }

    @Override
    public void run() {
        try {
            byte[] buffer = new byte[1024];

            while (!socketUDP.isClosed()) {
                DatagramPacket rebut = new DatagramPacket(buffer, buffer.length);
                socketUDP.receive(rebut);

                String missatgeRebut = new String(rebut.getData(), 0, rebut.getLength());
                System.out.println("\n[ALERTA UDP] " + missatgeRebut);
            }
        } catch (SocketException e) {
            System.out.println("Socket tancat.");
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}

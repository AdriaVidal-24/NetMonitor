package netmonitor.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.DatagramSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Scanner;

public class TcpClient {

    public static void main(String[] args) {
        try (
                Socket socket = new Socket("127.0.0.1", 5000);
                DatagramSocket datagramSocket = new DatagramSocket()) {

            try (
                    Scanner scanner = new Scanner(System.in);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                out.println("UDPPORT " + datagramSocket.getLocalPort());
                new Thread(new UdpNotificationListener(datagramSocket)).start();

                boolean sortir = false;

                while (!sortir) {
                    mostrarMenu();
                    String seleccio = scanner.nextLine();

                    switch (seleccio) {
                        case "1":
                            out.println("TIME");
                            break;

                        case "2":
                            System.out.println("Escriu el missatge que vols repetir:");
                            String missatgeEcho = scanner.nextLine();
                            out.println("ECHO " + missatgeEcho);
                            break;

                        case "3":
                            out.println("COUNT");
                            break;

                        case "4":
                            out.println("BYE");
                            sortir = true;
                            break;

                        case "5":
                            out.println("SHUTDOWN");
                            break;

                        default:
                            System.out.println("Opció no vàlida, selecciona una de les següents opcions:");
                            continue;
                    }

                    String resposta = in.readLine();

                    if (resposta != null) {
                        System.out.println("Resposta: " + resposta);
                    } else {
                        System.out.println("El servidor ha tancat la connexió.");
                        sortir = true;
                    }
                }
            }
        } catch (ConnectException e) {
            System.out.println("No s'ha pogut connectar amb el servidor.");
        } catch (SocketException e) {
            System.out.println("El servidor ha tancat la connexió.");
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.println("1. TIME");
        System.out.println("2. ECHO");
        System.out.println("3. COUNT");
        System.out.println("4. BYE");
        System.out.println("5. SHUTDOWN");
        System.out.println("Opció:");
    }
}

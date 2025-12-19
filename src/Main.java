import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.net.SocketAddress;
import java.net.InetSocketAddress;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        //String startIP = "190.214.25.254";
        //String endIP = "1910.214.0.1";

        String startIP = "188.171.254.254";
        String endIP = "188.171.1.1";
        int port = 8765;
        int timeout = 500; // milisegundos

        try {
            long start = ipToLong(startIP);
            long end = ipToLong(endIP);

            if (start < end) {
                System.out.println("La IP inicial debe ser mayor que la final.");
                return;
            }

            int previousThirdOctet = -1;

            for (long ip = start; ip >= end; ip--) {
                String currentIP = longToIP(ip);
                String[] octets = currentIP.split("\\.");
                int thirdOctet = Integer.parseInt(octets[2]);

                if (thirdOctet != previousThirdOctet) {
                    System.out.println("------ Cambio a rango " + octets[0] + "." + octets[1] + "." + octets[2] + ".x ------");
                    previousThirdOctet = thirdOctet;
                }

                if (isPortOpen(currentIP, port, timeout)) {
                    System.out.println("Puerto " + port + " ABIERTO en: " + currentIP);
                }
            }

        } catch (UnknownHostException e) {
            System.err.println("IP inválida: " + e.getMessage());
        }
    }

    public static boolean isPortOpen(String ip, int port, int timeout) {
        try {
            Socket socket = new Socket();
            SocketAddress sockaddr = new InetSocketAddress(ip, port);
            socket.connect(sockaddr, timeout);
            socket.close();
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    public static long ipToLong(String ipAddress) throws UnknownHostException {
        byte[] bytes = InetAddress.getByName(ipAddress).getAddress();
        long result = 0;
        for (byte b : bytes) {
            result = (result << 8) | (b & 0xFF);
        }
        return result;
    }

    public static String longToIP(long ip) {
        return String.format("%d.%d.%d.%d",
                (ip >> 24) & 0xFF,
                (ip >> 16) & 0xFF,
                (ip >> 8) & 0xFF,
                ip & 0xFF);
    }
}

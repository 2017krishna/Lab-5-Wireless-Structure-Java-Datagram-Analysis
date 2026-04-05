import java.io.IOException;
import java.net.*;
import java.util.Scanner;

public class EchoServer {
    public static void main(String[] args) throws Exception { // Main method to start the server
        try (DatagramSocket socket = new DatagramSocket(5000)) { // Create a DatagramSocket to listen on port 5000
            byte[] buffer = new byte[1024];
            System.out.println("Server is listening on port 5000...");

            while (true) { // Infinite loop to keep the server running
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length); // Create a DatagramPacket to receive data
                socket.receive(packet);

                String received = new String(packet.getData(), 0, packet.getLength()); // Convert the received bytes to a string
                System.out.println("UDP Packet Received: " + received);

                try { // Fetch a random technology quote from the Quotable API
                    URL url = new URL("http://api.quotable.io/random?tags=technology");
                    try (Scanner s = new Scanner(url.openStream())) {
                        String webData = s.useDelimiter("\\A").next();

                        byte[] quoteBytes = webData.getBytes();
                        DatagramPacket responsePacket = new DatagramPacket(
                                quoteBytes,
                                quoteBytes.length,
                                packet.getAddress(),
                                packet.getPort());
                        socket.send(responsePacket);
                        System.out.println("Sent Quote: " + webData);
                    }
                } catch (IOException e) {
                    System.out.println("Proxy Error: " + e.getMessage());
                }
            }
        }
    }
}
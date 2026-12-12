import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ChatClient {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        try (Socket socket = new Socket(host, 5000);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in))) {

            Thread receiver = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) System.out.println(line);
                } catch (IOException e) {
                    // socket closed
                }
                System.out.println("Disconnected. Press Enter to exit.");
            });
            receiver.setDaemon(true);
            receiver.start();

            String line;
            while (receiver.isAlive() && (line = keyboard.readLine()) != null) {
                out.println(line);
                if (line.equalsIgnoreCase("QUIT")) {
                    receiver.join(1000);
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Cannot connect: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

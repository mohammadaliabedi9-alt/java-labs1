import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class StudentClient {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 7000);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner keyboard = new Scanner(System.in)) {
            System.out.println("Commands: ADD|name|email|dept  FIND|id  LIST  UPDATE|id|name|email|dept  DELETE|id  QUIT");
            while (true) {
                System.out.print("> ");
                if (!keyboard.hasNextLine()) break;
                String command = keyboard.nextLine();
                out.println(command);
                if (command.equalsIgnoreCase("QUIT")) break;
                String line;
                while ((line = in.readLine()) != null && !line.equals("END")) System.out.println(line);
                if (line == null) {
                    System.out.println("Server disconnected.");
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Cannot reach server: " + e.getMessage());
        }
    }
}

import java.io.*;
import java.net.*;

public class StudentClient {
    public static void main(String[] args) {
        int id = args.length > 0 ? Integer.parseInt(args[0]) : 101;
        String name = args.length > 1 ? args[1] : "Ahmad";
        double score = args.length > 2 ? Double.parseDouble(args[2]) : 95.5;
        try (Socket socket = new Socket("localhost", 5100);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream())) {
            socket.setSoTimeout(10000);
            out.writeInt(id);
            out.writeUTF(name);
            out.writeDouble(score);
            out.flush();
            System.out.println("Status: " + in.readInt());
            System.out.println("Response: " + in.readUTF());
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}

import java.io.*;
import java.net.*;

public class StudentServer {
    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(5100)) {
            System.out.println("Student server listening on port 5100");
            try (Socket socket = server.accept();
                 DataInputStream in = new DataInputStream(socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {
                socket.setSoTimeout(10000);
                int id = in.readInt();
                String name = in.readUTF();
                double score = in.readDouble();
                System.out.println("Student id=" + id + " name=" + name + " score=" + score);
                boolean valid = id > 0 && !name.isBlank()
                        && name.length() <= 100 && Double.isFinite(score)
                        && score >= 0 && score <= 100;
                out.writeInt(valid ? 200 : 400);
                out.writeUTF(valid ? "Student record accepted" : "Invalid student record");
                out.flush();
            } catch (IOException e) {
                System.err.println("Session error: " + e.getMessage());
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}

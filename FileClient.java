import java.io.*;
import java.net.*;
import java.nio.file.*;

public class FileClient {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java FileClient <file>");
            return;
        }
        Path path = Paths.get(args[0]);
        if (!Files.isRegularFile(path)) {
            System.out.println("File not found: " + path);
            return;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("localhost", 6000), 3000);
            socket.setSoTimeout(30_000);
            try (DataOutputStream out = new DataOutputStream(
                         new BufferedOutputStream(socket.getOutputStream()));
                 DataInputStream in = new DataInputStream(socket.getInputStream());
                 InputStream file = new BufferedInputStream(Files.newInputStream(path))) {
                long size = Files.size(path);
                out.writeUTF(path.getFileName().toString());
                out.writeLong(size);
                out.flush();
                String reply = in.readUTF();
                if (!reply.equals("OK")) {
                    System.out.println(reply);
                    return;
                }
                byte[] buffer = new byte[8192];
                long sent = 0;
                int n, last = -1;
                while ((n = file.read(buffer)) != -1) {
                    out.write(buffer, 0, n);
                    sent += n;
                    int percent = (int) (sent * 100 / Math.max(size, 1));
                    if (percent / 10 != last) {
                        last = percent / 10;
                        System.out.println("Sent " + sent + "/" + size + " bytes (" + percent + "%)");
                    }
                }
                out.flush();
                System.out.println(in.readUTF());
            }
        } catch (IOException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }
}

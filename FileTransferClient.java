import java.io.*;
import java.net.*;
import java.nio.file.*;

public class FileTransferClient {
    public static void main(String[] args) {
        Path file = Path.of(args.length > 0 ? args[0] : "sample.bin");
        boolean interrupt = args.length > 1 && args[1].equals("--interrupt");
        try {
            String filename = file.getFileName().toString();
            long size = Files.size(file);
            try (Socket socket = new Socket("localhost", 5200);
                 DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                 DataInputStream in = new DataInputStream(socket.getInputStream());
                 InputStream source = Files.newInputStream(file)) {
                socket.setSoTimeout(15000);
                out.writeUTF(filename);
                out.writeLong(size);
                byte[] buffer = new byte[8192];
                long maximumToSend = interrupt ? size / 2 : size;
                long sent = 0;
                while (sent < maximumToSend) {
                    int n = source.read(buffer, 0,
                            (int) Math.min(buffer.length, maximumToSend - sent));
                    if (n == -1) throw new EOFException("Input file ended early");
                    out.write(buffer, 0, n);
                    sent += n;
                    System.out.println("Progress: " + sent + "/" + size + " bytes");
                }
                out.flush();
                if (interrupt) {
                    System.out.println("Simulated interrupted upload: closing after " + sent + " bytes");
                    return; // Server will see EOF and delete any .part file.
                }
                System.out.println("Server: " + in.readUTF());
            }
        } catch (IOException e) {
            System.err.println("Transfer error: " + e.getMessage());
        }
    }
}

import java.io.*;
import java.net.*;
import java.nio.file.*;

public class FileServer {
    static final int PORT = 6000;
    static final long MAX_SIZE = 100L * 1024 * 1024; // 100 MB
    static final Path DIR = Paths.get("received");

    public static void main(String[] args) throws IOException {
        Files.createDirectories(DIR);
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("File server on port " + PORT);
            while (true) {
                try (Socket socket = server.accept()) {
                    socket.setSoTimeout(30_000);
                    receive(socket);
                } catch (EOFException e) {
                    System.err.println("Client closed before the transfer finished.");
                } catch (SocketTimeoutException e) {
                    System.err.println("Client timed out.");
                } catch (IOException e) {
                    System.err.println("Transfer error: " + e.getMessage());
                }
            }
        }
    }

    static void receive(Socket socket) throws IOException {
        DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        String name = in.readUTF();
        long size = in.readLong();

        if (!name.matches("[\\p{L}\\p{N} _.()-]{1,100}") || name.startsWith(".")) {
            out.writeUTF("ERROR Invalid file name");
            return;
        }
        if (size < 0 || size > MAX_SIZE) {
            out.writeUTF("ERROR File too large or invalid size");
            return;
        }
        out.writeUTF("OK");

        Path temp = Files.createTempFile(DIR, "upload-", ".part");
        try {
            try (OutputStream file = new BufferedOutputStream(Files.newOutputStream(temp))) {
                byte[] buffer = new byte[8192];
                long left = size;
                while (left > 0) {
                    int n = in.read(buffer, 0, (int) Math.min(buffer.length, left));
                    if (n == -1) throw new EOFException();
                    file.write(buffer, 0, n);
                    left -= n;
                }
            }
            Path target = DIR.resolve(name);
            for (int i = 1; Files.exists(target); i++) {
                target = DIR.resolve(i + "_" + name); // never overwrite
            }
            Files.move(temp, target);
            out.writeUTF("DONE " + size);
            System.out.println("Saved " + target + " (" + size + " bytes)");
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}

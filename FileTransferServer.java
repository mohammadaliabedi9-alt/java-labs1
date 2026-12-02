import java.io.*;
import java.net.*;
import java.nio.file.*;

public class FileTransferServer {
    private static final long LIMIT = 5L * 1024 * 1024; // 5 MiB

    public static void main(String[] args) {
        Path folder = Path.of("received");
        try {
            Files.createDirectories(folder);
            try (ServerSocket server = new ServerSocket(5200)) {
                System.out.println("File server listening on port 5200 (max 5 MiB)");
                try (Socket socket = server.accept();
                     DataInputStream in = new DataInputStream(socket.getInputStream());
                     DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {
                    socket.setSoTimeout(15000);
                    String name = in.readUTF();
                    long size = in.readLong();
                    if (!name.matches("[A-Za-z0-9._-]{1,100}") || name.equals(".")
                            || name.equals("..") || name.contains("..")
                            || size < 0 || size > LIMIT) {
                        out.writeUTF("ERROR invalid filename or size");
                        out.flush();
                        return;
                    }
                    Path destination = folder.resolve(name);
                    Path partial = folder.resolve(name + ".part");
                    if (Files.exists(destination) || Files.exists(partial)) {
                        out.writeUTF("ERROR file already exists");
                        out.flush();
                        return;
                    }
                    long remaining = size;
                    try {
                        try (OutputStream file = Files.newOutputStream(partial,
                                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                            byte[] buffer = new byte[8192];
                            while (remaining > 0) {
                                int count = in.read(buffer, 0,
                                        (int) Math.min(buffer.length, remaining));
                                if (count < 0) throw new EOFException("Upload interrupted");
                                file.write(buffer, 0, count);
                                remaining -= count;
                            }
                        }
                        Files.move(partial, destination);
                        System.out.println("Saved: " + destination + " bytes=" + size);
                        out.writeUTF("OK bytes=" + size);
                        out.flush();
                    } catch (IOException e) {
                        Files.deleteIfExists(partial);
                        System.err.println("Transfer rejected: " + e.getMessage());
                        try { out.writeUTF("ERROR " + e.getClass().getSimpleName()); out.flush(); }
                        catch (IOException ignored) { /* Peer may be gone. */ }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("File server error: " + e.getMessage());
        }
    }
}

import java.io.*;
import java.nio.file.*;

public class BinaryCopyLab {
    public static void main(String[] args) {
        Path source = Path.of(args.length > 0 ? args[0] : "sample.bin");
        Path target = Path.of(args.length > 1 ? args[1] : "copied.bin");
        Path nioTarget = Path.of("nio-copied.bin");
        if (source.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize())) {
            System.err.println("Source and target must be different files.");
            return;
        }
        byte[] buffer = new byte[8192];
        long total = 0;
        try (InputStream in = new FileInputStream(source.toFile());
             OutputStream out = new FileOutputStream(target.toFile())) {
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
                total += bytesRead;
            }
        } catch (IOException e) {
            System.err.println("Copy failed: " + e.getMessage());
            return;
        }
        try {
            Files.copy(source, nioTarget, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Bytes copied using stream: " + total);
            System.out.println("Source size: " + Files.size(source));
            System.out.println("Target size: " + Files.size(target));
            System.out.println("Stream copy identical: " + (Files.mismatch(source, target) == -1));
            System.out.println("Files.copy identical: " + (Files.mismatch(source, nioTarget) == -1));
        } catch (IOException e) {
            System.err.println("Verification failed: " + e.getMessage());
        }
    }
}

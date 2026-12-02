import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class TextFileLab {
    public static void main(String[] args) {
        Path input = Path.of("input.txt");
        Path output = Path.of("summary.txt");
        int lines = 0, words = 0, characters = 0;
        try (BufferedReader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines++;
                characters += line.codePointCount(0, line.length());
                if (!line.isBlank()) words += line.trim().split("\\s+").length;
            }
            try (BufferedWriter writer = Files.newBufferedWriter(output,
                    StandardCharsets.UTF_8)) {
                writer.write("Lines: " + lines); writer.newLine();
                writer.write("Words: " + words); writer.newLine();
                writer.write("Characters (excluding line breaks): " + characters);
                writer.newLine();
            }
            System.out.println("Lines=" + lines + ", Words=" + words
                    + ", Characters=" + characters);
            System.out.println("Saved report to: " + output.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Text I/O error: " + e.getMessage());
        }
    }
}

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.List;
import java.util.concurrent.*;

public class StudentServer {
    private static final StudentDao dao = new StudentDao();

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(10);
        try (ServerSocket server = new ServerSocket(7000)) {
            System.out.println("Student server on port 7000");
            while (true) {
                Socket socket = server.accept();
                pool.execute(() -> handle(socket));
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    private static void handle(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equalsIgnoreCase("QUIT")) break;
                out.println(process(line));
                out.println("END");
            }
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }

    static String process(String line) {
        String[] p = line.split("\\|", -1);
        for (int i = 0; i < p.length; i++) p[i] = p[i].trim();
        try {
            switch (p[0].toUpperCase()) {
                case "ADD": {
                    if (p.length != 4 || !valid(p[1], p[2], p[3])) return "ERROR|INVALID|Use ADD|name|email|department";
                    return "OK|Added with id " + dao.add(p[1], p[2], p[3]);
                }
                case "FIND": {
                    if (p.length != 2) return "ERROR|INVALID|Use FIND|id";
                    List<String> rows = dao.find(Integer.parseInt(p[1]));
                    return rows.isEmpty() ? "ERROR|NOT_FOUND|No such student" : "OK|" + rows.get(0);
                }
                case "LIST": {
                    List<String> rows = dao.find(null);
                    return "OK|" + rows.size() + " students" + (rows.isEmpty() ? "" : "\n" + String.join("\n", rows));
                }
                case "UPDATE": {
                    if (p.length != 5 || !valid(p[2], p[3], p[4])) return "ERROR|INVALID|Use UPDATE|id|name|email|department";
                    return dao.update(Integer.parseInt(p[1]), p[2], p[3], p[4])
                            ? "OK|Updated" : "ERROR|NOT_FOUND|No such student";
                }
                case "DELETE": {
                    if (p.length != 2) return "ERROR|INVALID|Use DELETE|id";
                    return dao.delete(Integer.parseInt(p[1])) ? "OK|Deleted" : "ERROR|NOT_FOUND|No such student";
                }
                default:
                    return "ERROR|UNKNOWN|Unknown command";
            }
        } catch (NumberFormatException e) {
            return "ERROR|INVALID|id must be a number";
        } catch (SQLIntegrityConstraintViolationException e) {
            return "ERROR|DUPLICATE|Email already exists";
        } catch (SQLException e) {
            System.err.println("DB error: " + e.getMessage());
            return "ERROR|DATABASE|Database operation failed";
        }
    }

    private static boolean valid(String name, String email, String dept) {
        return !name.isEmpty() && name.length() <= 100
                && email.length() <= 150 && email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                && !dept.isEmpty() && dept.length() <= 100;
    }
}

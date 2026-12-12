import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.*;

public class ChatServer {
    private static final int PORT = 5000;
    private static final int MAX_CLIENTS = 20;
    private static final Map<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        // SynchronousQueue: when all threads are busy, new clients are rejected, not queued.
        ExecutorService pool = new ThreadPoolExecutor(0, MAX_CLIENTS, 60, TimeUnit.SECONDS,
                new SynchronousQueue<>());
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Chat server listening on port " + PORT);
            while (true) {
                Socket socket = server.accept();
                try {
                    pool.execute(() -> handle(socket));
                } catch (RejectedExecutionException e) {
                    try (socket; PrintWriter out = writer(socket)) {
                        out.println("ERROR Server is full");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdownNow();
        }
    }

    private static PrintWriter writer(Socket s) throws IOException {
        return new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    private static void handle(Socket socket) {
        String name = null;
        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = writer(socket)) {
            out.println("INFO Send: JOIN <username>");
            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = line.trim().split(" ", 2);
                String command = parts[0].toUpperCase();
                String arg = parts.length > 1 ? parts[1].trim() : "";

                if (command.equals("QUIT")) {
                    out.println("OK Bye");
                    break;
                } else if (command.equals("JOIN")) {
                    if (name != null) out.println("ERROR Already joined");
                    else if (!arg.matches("[A-Za-z0-9_]{2,20}")) out.println("ERROR Invalid username");
                    else if (clients.putIfAbsent(arg, out) != null) out.println("ERROR Username taken");
                    else {
                        name = arg;
                        out.println("OK Welcome " + name);
                        broadcast("INFO " + name + " joined");
                    }
                } else if (name == null) {
                    out.println("ERROR Join first");
                } else if (command.equals("MSG")) {
                    if (arg.isEmpty() || arg.length() > 500) out.println("ERROR Message must be 1-500 characters");
                    else broadcast("MSG " + name + ": " + arg);
                } else if (command.equals("USERS")) {
                    out.println("USERS " + String.join(",", clients.keySet()));
                } else {
                    out.println("ERROR Unknown command");
                }
            }
        } catch (SocketException e) {
            System.out.println("Connection lost: " + name);
        } catch (IOException e) {
            System.err.println("I/O error for " + name + ": " + e.getMessage());
        } finally {
            if (name != null) {
                clients.remove(name);
                broadcast("INFO " + name + " left");
            }
        }
    }

    private static void broadcast(String message) {
        System.out.println(message);
        for (PrintWriter out : clients.values()) {
            out.println(message);
        }
    }
}

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ConnectionTester {

    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            System.out.print("Hostname: ");
            String host = in.nextLine().trim();
            if (!isValidHost(host)) {
                System.out.println("Invalid hostname (empty, too long, or bad characters).");
                return;
            }
            System.out.print("Port (1-65535): ");
            Integer port = parseInRange(in.nextLine(), 1, 65535);
            if (port == null) {
                System.out.println("Invalid port. Enter a number from 1 to 65535.");
                return;
            }
            System.out.print("Timeout in ms (100-60000, Enter = 3000): ");
            String text = in.nextLine().trim();
            Integer timeout = text.isEmpty() ? Integer.valueOf(3000) : parseInRange(text, 100, 60000);
            if (timeout == null) {
                System.out.println("Invalid timeout. Enter a number from 100 to 60000.");
                return;
            }
            test(host, port, timeout);
        }
    }

    static boolean isValidHost(String host) {
        return !host.isEmpty() && host.length() <= 253 && host.matches("[A-Za-z0-9._:-]+");
    }

    static Integer parseInRange(String text, int min, int max) {
        try {
            int value = Integer.parseInt(text.trim());
            return (value >= min && value <= max) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static void test(String host, int port, int timeout) {
        long start = System.currentTimeMillis();
        try {
            InetAddress address = InetAddress.getByName(host);
            System.out.println("Resolved to " + address.getHostAddress());
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(address, port), timeout);
                System.out.println("SUCCESS: connected in " + elapsed(start) + " ms");
            }
        } catch (UnknownHostException e) {
            report("The host name could not be found.", e, start);
        } catch (SocketTimeoutException e) {
            report("No answer before the timeout.", e, start);
        } catch (ConnectException e) {
            report("Connection refused or failed. Is a server listening on that port?", e, start);
        } catch (NoRouteToHostException e) {
            report("No network route to the host.", e, start);
        } catch (SecurityException e) {
            report("Connection blocked by a security policy.", e, start);
        } catch (IOException e) {
            report("A network I/O error occurred.", e, start);
        }
    }

    static long elapsed(long start) {
        return System.currentTimeMillis() - start;
    }

    static void report(String friendly, Exception e, long start) {
        System.out.println("FAILED: " + friendly);
        System.err.println("[DEBUG] " + e.getClass().getName() + ": " + e.getMessage()
                + " (after " + elapsed(start) + " ms)");
    }
}

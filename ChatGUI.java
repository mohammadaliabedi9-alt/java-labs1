import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ChatGUI extends JFrame {
    private final JTextField host = new JTextField("localhost", 8);
    private final JTextField port = new JTextField("5000", 4);
    private final JTextField user = new JTextField(8);
    private final JTextField message = new JTextField();
    private final JTextArea chat = new JTextArea();
    private final JLabel status = new JLabel("Disconnected");
    private final JButton connect = new JButton("Connect");
    private final JButton send = new JButton("Send");
    private final JButton users = new JButton("Users");
    private final JButton ping = new JButton("Ping");
    private Socket socket;
    private PrintWriter out;

    public ChatGUI() {
        super("Java Chat");
        JPanel top = new JPanel();
        top.add(new JLabel("Host")); top.add(host);
        top.add(new JLabel("Port")); top.add(port);
        top.add(new JLabel("User")); top.add(user);
        top.add(connect);

        JPanel buttons = new JPanel();
        buttons.add(send); buttons.add(users); buttons.add(ping);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(message, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.EAST);
        bottom.add(status, BorderLayout.SOUTH);

        chat.setEditable(false);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(chat), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        connect.addActionListener(e -> { if (socket == null) connect(); else command("QUIT"); });
        send.addActionListener(e -> sendMessage());
        message.addActionListener(e -> sendMessage());
        users.addActionListener(e -> command("USERS"));
        ping.addActionListener(e -> command("PING"));
        setConnected(false);

        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void connect() {
        String h = host.getText().trim();
        String name = user.getText().trim();
        int p;
        try {
            p = Integer.parseInt(port.getText().trim());
            if (p < 1 || p > 65535) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            status.setText("Invalid port");
            return;
        }
        if (!name.matches("[A-Za-z0-9_]{2,20}")) {
            status.setText("Username: 2-20 letters, digits or _");
            return;
        }
        connect.setEnabled(false);
        status.setText("Connecting...");
        Thread receiver = new Thread(() -> receive(h, p, name));
        receiver.setDaemon(true);
        receiver.start();
    }

    // Runs on the background thread; all UI changes go through invokeLater.
    private void receive(String h, int p, String name) {
        String result = "Disconnected";
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(h, p), 3000);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
            writer.println("LOGIN " + name);
            SwingUtilities.invokeLater(() -> { socket = s; out = writer; setConnected(true); });
            String line;
            while ((line = in.readLine()) != null) {
                String text = line;
                SwingUtilities.invokeLater(() -> chat.append(text + "\n"));
                if (line.equals("ERROR Username taken")) {
                    result = "Username taken, choose another";
                    break;
                }
            }
        } catch (IOException e) {
            result = "Connection error: " + e.getMessage();
        }
        String finalResult = result;
        SwingUtilities.invokeLater(() -> {
            socket = null;
            out = null;
            setConnected(false);
            status.setText(finalResult);
        });
    }

    private void setConnected(boolean on) {
        connect.setText(on ? "Disconnect" : "Connect");
        connect.setEnabled(true);
        send.setEnabled(on);
        users.setEnabled(on);
        ping.setEnabled(on);
        message.setEnabled(on);
        status.setText(on ? "Connected" : "Disconnected");
    }

    private void sendMessage() {
        String text = message.getText().trim();
        if (!text.isEmpty()) {
            command("MSG " + text);
            message.setText("");
        }
    }

    private void command(String line) {
        if (out != null) out.println(line);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatGUI().setVisible(true));
    }
}

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.*;

public class TCPClient {
    final JTextField input = new JTextField();
    final JTextArea history = new JTextArea(14, 52);
    private final Socket socket = new Socket();
    private final String host;
    private final int port;
    private BufferedWriter writer;

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
        SwingUtilities.invokeAndWait(() -> {
            TCPClient client = new TCPClient(host, port);
            JFrame frame = new JFrame("TCP | " + host + ":" + port);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) { client.close(); }
            });
            frame.add(new JScrollPane(client.history));
            frame.add(client.input, BorderLayout.SOUTH);
            frame.pack();
            frame.setVisible(true);
            new Thread(client::connect).start();
        });
    }

    TCPClient(String host, int port) {
        this.host = host;
        this.port = port;
        history.setEditable(false);
        history.setLineWrap(true);
        history.append("PgDn — отправить строку. Выход: disconnect "
                + host + " " + port + "\n");
        input.setEnabled(false);
        // Клавиша действует, когда курсор находится в поле ввода.
        KeyStroke key = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
        input.getInputMap().put(key, "send");
        input.getActionMap().put("send", new AbstractAction() {
            public void actionPerformed(ActionEvent event) {
                String line = input.getText();
                input.setText("");
                send(line);
            }
        });
    }

    void connect() {
        boolean connected = false;
        try (socket) {
            socket.connect(new InetSocketAddress(host, port), 5000);
            connected = true;
            log("START " + host + " " + port);
            writer = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream(), UTF_8));
            var reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), UTF_8));
            SwingUtilities.invokeLater(() -> {
                input.setEnabled(true);
                input.requestFocusInWindow();
            });
            // Приём идёт независимо от ввода. Ответы видны только в окне.
            show("Подключено");
            String reply;
            while ((reply = reader.readLine()) != null) show("< " + reply);
        } catch (IOException ex) {
            if (!socket.isClosed() || !connected) show(ex.toString());
        } finally {
            if (connected) log("END " + host + " " + port);
            SwingUtilities.invokeLater(() -> input.setEnabled(false));
            show("Соединение закрыто");
        }
    }

    private synchronized void send(String line) {
        String[] parts = line.strip().split("\\s+");
        // Команду отключения обрабатываем локально, даже во время save.
        if (parts[0].equals("disconnect")) {
            if (parts.length == 3 && parts[1].equals(host)
                    && parts[2].equals(String.valueOf(port))) close();
            else show("Укажите disconnect " + host + " " + port);
            return;
        }
        try {
            writer.write(line + "\n");
            writer.flush();
            log("SEND " + line);
            show("> " + line);
        } catch (IOException ex) {
            show(ex.toString());
            close();
        }
    }

    private synchronized void log(String event) {
        var format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
        try {
            Files.writeString(Path.of("client.log"),
                    LocalDateTime.now().format(format) + " " + event + "\n",
                    UTF_8, CREATE, APPEND);
        } catch (IOException ex) {
            show("Ошибка журнала: " + ex.getMessage());
        }
    }

    private void show(String text) {
        SwingUtilities.invokeLater(() -> history.append(text + "\n"));
    }

    private void close() {
        try { socket.close(); }
        catch (IOException ex) { show(ex.toString()); }
    }
}

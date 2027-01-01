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

public class UdpClient implements AutoCloseable {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 666;
    static final String STOP = "disconnect " + HOST + " " + PORT;
    private final DatagramSocket socket = new DatagramSocket();
    private final BufferedWriter log;

    UdpClient() throws IOException {
        // connect задаёт получателя UDP и фильтрует входящие пакеты.
        socket.connect(InetAddress.getByName(HOST), PORT);
        socket.setSoTimeout(3000);
        log = Files.newBufferedWriter(Path.of("client.log"), UTF_8, CREATE, APPEND);
        event("START " + HOST + ":" + PORT);
    }

    private synchronized void event(String message) throws IOException {
        var format = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSS");
        log.write(LocalDateTime.now().format(format) + " " + message);
        log.newLine();
        log.flush();
    }

    String send(String line) throws IOException {
        byte[] data = line.getBytes(UTF_8);
        socket.send(new DatagramPacket(data, data.length));
        event("SEND " + line.replace("\n", "\\n"));
        // Ожидаем ответ до следующей отправки. Повтор мог бы удвоить текст.
        byte[] buffer = new byte[2048];
        DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
        socket.receive(reply);
        String result = new String(buffer, 0, reply.getLength(), UTF_8);
        if (result.startsWith("ERROR") || result.equals("BYE")) close();
        return result;
    }

    public synchronized void close() throws IOException {
        if (socket.isClosed()) return;
        socket.close();
        try (log) {
            event("END " + HOST + ":" + PORT);
        }
    }

    // Переносы из поля сохраняются. PgDn сам символов не добавляет.
    static void bind(JTextArea input, Runnable action) {
        var key = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
        input.getInputMap().put(key, "send");
        input.getActionMap().put("send", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (input.isEditable()) action.run();
            }
        });
    }

    private void show() {
        JFrame frame = new JFrame("UDP • " + HOST + ":" + PORT);
        JTextArea input = new JTextArea(5, 44);
        JTextArea history = new JTextArea("PgDn — отправить. Введите save <имя>\n", 12, 44);
        history.setEditable(false);
        frame.add(new JScrollPane(history), BorderLayout.CENTER);
        frame.add(new JScrollPane(input), BorderLayout.SOUTH);
        bind(input, () -> {
            String line = input.getText();
            input.setEditable(false);
            history.append("> " + line + "\n");
            // Сетевое ожидание выполняется вне потока интерфейса.
            new SwingWorker<String, Void>() {
                protected String doInBackground() throws IOException {
                    return send(line);
                }
                protected void done() {
                    try {
                        history.append(get() + "\n");
                    } catch (Exception ex) {
                        history.append("Сбой обмена: " + ex.getMessage() + "\n");
                        finish();
                    }
                    input.setText("");
                    input.setEditable(!socket.isClosed());
                    input.requestFocusInWindow();
                    history.setCaretPosition(history.getDocument().getLength());
                }
            }.execute();
        });
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                // Отменяем незавершённую запись без ожидания ответа.
                if (!socket.isClosed()) {
                    try {
                        byte[] bytes = STOP.getBytes(UTF_8);
                        socket.send(new DatagramPacket(bytes, bytes.length));
                        event("SEND " + STOP);
                    } catch (IOException ex) {
                        System.err.println(ex);
                    }
                }
                finish();
            }
        });
        frame.pack();
        frame.setVisible(true);
        input.requestFocusInWindow();
    }

    private void finish() {
        try {
            close();
        } catch (IOException ex) {
            System.err.println(ex);
        }
    }

    public static void main(String[] args) throws IOException {
        UdpClient client = new UdpClient();
        SwingUtilities.invokeLater(client::show);
    }
}

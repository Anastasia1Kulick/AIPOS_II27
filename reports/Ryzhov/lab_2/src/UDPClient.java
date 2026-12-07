import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.logging.*;
import javax.swing.*;

/** Вариант 9: задание клиента 4. Отправка по PgDn, журнал событий 1/2/3. */
public class UDPClient {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 666;
    private static final Logger LOG = Logger.getLogger("UDPClient");
    private final DatagramSocket socket;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final JFrame frame = new JFrame("UDP-клиент — вариант 9");
    private final JTextArea input = new JTextArea("load fname.txt", 3, 60);
    private final JTextArea output = new JTextArea(18, 60);
    private boolean closed;
    private boolean busy;

    private UDPClient() throws IOException {
        socket = new DatagramSocket();
        // UDP не устанавливает физическое соединение: connect задаёт адрес получателя.
        socket.connect(InetAddress.getByName(HOST), PORT);
        socket.setSoTimeout(4000);
        LOG.info("Начало сеанса: " + HOST + ":" + PORT);
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("127.0.0.1:666 | Введите load <имя файла> и нажмите PgDn"), BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        panel.add(new JScrollPane(input), BorderLayout.SOUTH);
        input.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0), "send");
        input.getActionMap().put("send", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { send(); }
        });
        frame.setContentPane(panel);
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                closeSession();
                frame.dispose();
            }
        });
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        input.requestFocusInWindow();
        output.append("Сеанс начат. Для выхода закройте окно.\n");
    }

    private void send() {
        if (closed || busy) return;
        String command = input.getText().trim();
        if (command.isEmpty()) return;
        if (command.indexOf('\n') >= 0 || command.indexOf('\r') >= 0) {
            output.append("Введите одну команду в одной строке.\n");
            return;
        }
        if (command.getBytes(StandardCharsets.UTF_8).length > 4096) {
            output.append("Слишком длинная команда.\n");
            return;
        }
        busy = true;
        input.setEditable(false);
        output.append("> " + command + "\n");
        worker.submit(() -> {
            try {
                Response response = exchange(socket, command);
                SwingUtilities.invokeLater(() -> {
                    output.append(response.text + "\n");
                    if (response.status == 2) closeSession();
                    finishRequest();
                });
            } catch (IOException ex) {
                LOG.warning("Ошибка обмена: " + ex.getMessage());
                SwingUtilities.invokeLater(() -> {
                    if (!closed) output.append("Ответ не получен: проверьте, запущен ли сервер.\n");
                    finishRequest();
                });
            }
        });
    }

    private void finishRequest() {
        busy = false;
        input.setEditable(!closed);
        if (!closed) input.requestFocusInWindow();
    }

    private void closeSession() {
        if (closed) return;
        closed = true;
        input.setEditable(false);
        socket.close();
        worker.shutdownNow();
        LOG.info("Окончание сеанса: " + HOST + ":" + PORT);
        for (Handler handler : LOG.getHandlers()) handler.close();
    }

    // Собираем части файла в порядке следования; повторные части только подтверждаем.
    static Response exchange(DatagramSocket socket, String command) throws IOException {
        String id = UUID.randomUUID().toString();
        byte[] request = (id + "\n" + command).getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(request, request.length));
        LOG.info("Передано: " + command);
        ByteArrayOutputStream content = new ByteArrayOutputStream();
        int expected = 0;
        int total = -1;
        int status = -1;
        long deadline = System.nanoTime() + 4_000_000_000L;
        while (true) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) throw new SocketTimeoutException("Истекло время ожидания ответа");
            socket.setSoTimeout(Math.max(1, (int) (remaining / 1_000_000)));
            DatagramPacket packet = new DatagramPacket(new byte[1200], 1200);
            socket.receive(packet);
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(
                    packet.getData(), packet.getOffset(), packet.getLength()));
            if (!id.equals(in.readUTF())) continue;
            int currentStatus = in.readUnsignedByte();
            int sequence = in.readInt();
            int currentTotal = in.readInt();
            if (currentStatus > 2 || currentTotal < 1 || sequence < 0 || sequence >= currentTotal
                    || sequence > expected) continue;
            if (total != -1 && (total != currentTotal || status != currentStatus)) continue;
            total = currentTotal;
            status = currentStatus;
            if (sequence == expected) {
                byte[] part = new byte[in.available()];
                in.readFully(part);
                content.write(part);
                expected++;
                deadline = System.nanoTime() + 4_000_000_000L;
            }
            byte[] ack = ("ACK " + id + " " + sequence).getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(ack, ack.length));
            if (expected == total) {
                String text = new String(content.toByteArray(), StandardCharsets.UTF_8);
                LOG.info("Принято: " + text.replace("\r", "\\r").replace("\n", "\\n"));
                return new Response(status, text);
            }
        }
    }

    static class Response {
        final int status;
        final String text;
        Response(int status, String text) { this.status = status; this.text = text; }
    }

    public static void main(String[] args) throws IOException {
        LOG.setUseParentHandlers(false);
        FileHandler handler = new FileHandler("client.log", true);
        handler.setEncoding("UTF-8");
        handler.setFormatter(new SimpleFormatter());
        LOG.addHandler(handler);
        SwingUtilities.invokeLater(() -> {
            try {
                new UDPClient();
            } catch (IOException ex) {
                LOG.severe("Не удалось запустить клиент: " + ex.getMessage());
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                handler.close();
            }
        });
    }
}

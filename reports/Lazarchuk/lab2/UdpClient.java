import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.*;

/**
 * Лабораторная работа №3. UDP-клиент.
 * Вариант 5, задание клиента №4:
 *   - ввод символов с отправкой введённой строки по нажатию клавиши PgDn;
 *   - файл протокола udp-client.log:
 *       1) время начала и окончания "соединения" (сеанса);
 *       2) передаваемая серверу строка и время передачи;
 *       3) принимаемая от сервера строка и время приёма;
 *   - команды disconnect нет;
 *   - автоматическая настройка на сервер по умолчанию (127.0.0.1:666) при запуске.
 *
 * Запуск: java UdpClient [адрес] [порт]
 */
public class UdpClient extends JFrame {

    static final String DEFAULT_HOST = "127.0.0.1";
    static final int DEFAULT_PORT = 666;
    private static final Charset CHARSET = Charset.forName("UTF-8");

    private final String host;
    private final int port;
    private InetAddress serverAddress;
    private DatagramSocket socket;
    private boolean closed = false;

    private final JTextArea dialog = new JTextArea();
    private final JTextField input = new JTextField();
    private final JLabel status = new JLabel("Нет сеанса");

    private static final Logger LOG = Logger.getLogger("UdpClient");

    public UdpClient(String host, int port) {
        super("UDP-клиент (вариант 5)");
        this.host = host;
        this.port = port;
        initLog();
        initGui();
        connect();                       // автоматический "вход в сеанс" при запуске
    }

    private void initLog() {
        try {
            FileHandler fh = new FileHandler("udp-client.log", true);
            fh.setEncoding("UTF-8");
            fh.setFormatter(new Formatter() {
                private final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
                @Override
                public String format(LogRecord r) {
                    return df.format(new Date(r.getMillis())) + "  " + r.getMessage() + "\n";
                }
            });
            LOG.setUseParentHandlers(false);
            LOG.addHandler(fh);
            LOG.setLevel(Level.INFO);
        } catch (IOException e) {
            System.err.println("Не удалось открыть файл протокола: " + e);
        }
    }

    private void initGui() {
        dialog.setEditable(false);
        dialog.setLineWrap(true);
        setLayout(new BorderLayout(4, 4));
        add(new JScrollPane(dialog), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.add(new JLabel("Ввод (PgDn - отправить): "), BorderLayout.WEST);
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(status, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        input.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {   // клавиша PgDn
                    e.consume();
                    sendLine();
                }
            }
        });

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeSession("закрытие окна клиента");
                dispose();
                System.exit(0);
            }
        });
        setSize(520, 380);
        setLocationRelativeTo(null);
    }

    /**
     * "Подключение": UDP соединения не устанавливает, поэтому просто создаём
     * датаграммный сокет, запоминаем адрес сервера и запускаем приём ответов.
     */
    private void connect() {
        try {
            serverAddress = InetAddress.getByName(host);
            socket = new DatagramSocket();                  // свободный локальный порт
            LOG.info("НАЧАЛО СОЕДИНЕНИЯ с " + host + ":" + port);          // п.1 протокола
            status.setText("Сервер " + host + ":" + port);
            show("[сеанс с " + host + ":" + port + " начат]");

            Thread receiver = new Thread(() -> {
                byte[] buf = new byte[1024];
                try {
                    while (true) {
                        DatagramPacket p = new DatagramPacket(buf, buf.length);
                        socket.receive(p);                  // ждём ответ сервера
                        String line = new String(p.getData(), 0, p.getLength(), CHARSET);
                        LOG.info("ПРИНЯТО от сервера: " + line);           // п.3 протокола
                        show("Сервер: " + line);
                        if (line.startsWith("Session finished")) {
                            closeSession("сервер завершил сеанс");
                            break;
                        }
                    }
                } catch (IOException e) {
                    // сокет закрыт - выходим
                }
            });
            receiver.setDaemon(true);
            receiver.start();
        } catch (IOException e) {
            status.setText("Ошибка");
            show("[ошибка: " + e.getMessage() + "]");
        }
    }

    /** Отправка введённой строки одной датаграммой (по PgDn). */
    private void sendLine() {
        String text = input.getText();
        if (closed || socket == null || text.isEmpty()) {
            return;
        }
        try {
            LOG.info("ПЕРЕДАНО серверу: " + text);                         // п.2 протокола
            byte[] data = text.getBytes(CHARSET);
            socket.send(new DatagramPacket(data, data.length, serverAddress, port));
            show("Вы: " + text);
            input.setText("");
        } catch (IOException e) {
            show("[ошибка отправки: " + e.getMessage() + "]");
        }
    }

    /** Окончание сеанса с записью времени в протокол (один раз). */
    private synchronized void closeSession(String reason) {
        if (!closed) {
            closed = true;
            if (socket != null) {
                socket.close();
            }
            LOG.info("ОКОНЧАНИЕ СОЕДИНЕНИЯ (" + reason + ")");             // п.1 протокола
            status.setText("Сеанс завершён");
            show("[сеанс завершён: " + reason + "]");
        }
    }

    private void show(String s) {
        SwingUtilities.invokeLater(() -> dialog.append(s + "\n"));
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        SwingUtilities.invokeLater(() -> new UdpClient(host, port).setVisible(true));
    }
}

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.Date;

public class UdpClient extends JFrame {

    JTextField input = new JTextField();
    JTextArea log = new JTextArea();
    JLabel status = new JLabel("Не подключено");

    DatagramSocket socket;
    InetAddress server;
    int serverPort;
    PrintWriter logFile;

    public UdpClient() {
        super("UDP-клиент - вариант 3");
        setSize(700, 500);
        setLocationRelativeTo(null);

        log.setEditable(false);
        add(new JScrollPane(log), BorderLayout.CENTER);
        add(input, BorderLayout.SOUTH);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(new JLabel(" PgUp - отправить строку, Enter - команда connect <адрес> <порт>"));
        top.add(status);
        add(top, BorderLayout.NORTH);

        // Enter - выполнить команду connect
        input.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                command();
            }
        });

        // PgUp - отправить введённую строку
        input.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_PAGE_UP) {
                    e.consume();
                    sendLine();
                }
            }
        });

        // файл протокола
        try {
            logFile = new PrintWriter(new FileWriter("udp-client-protocol.log", true));
        } catch (IOException e) {
            log.append("Не удалось открыть файл протокола\n");
        }

        // при закрытии окна закрываем сокет и файл
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (socket != null) {
                    socket.close();
                }
                if (logFile != null) {
                    logFile.close();
                }
                System.exit(0);
            }
        });
    }

    // обработка Enter: понимаем только команду connect
    void command() {
        String text = input.getText().trim();

        if (text.startsWith("connect ")) {
            String[] parts = text.split(" ");
            if (parts.length != 3) {
                status.setText("Формат: connect <адрес> <порт>");
                return;
            }
            try {
                int port = Integer.parseInt(parts[2]);
                connect(parts[1], port);
                input.setText("");
            } catch (NumberFormatException e) {
                status.setText("Неверный порт");
            }
        } else {
            status.setText("Для отправки строки нажмите PgUp");
        }
    }

    // запоминаем адрес сервера и создаём UDP-сокет
    void connect(String host, int port) {
        if (socket != null) {
            status.setText("Уже подключено");
            return;
        }

        try {
            server = InetAddress.getByName(host);
            socket = new DatagramSocket();
            serverPort = port;

            status.setText("Клиент готов: " + host + ":" + port);
            log.append("Сервер: " + host + ":" + port + "\n");

            // отдельный поток принимает ответы сервера
            new Thread(new Runnable() {
                public void run() {
                    readServer();
                }
            }).start();
        } catch (IOException e) {
            status.setText("Ошибка подключения");
            log.append("Ошибка: " + e.getMessage() + "\n");
            socket = null;
        }
    }

    // приём ответов сервера
    void readServer() {
        byte[] data = new byte[1024];

        try {
            while (true) {
                DatagramPacket packet = new DatagramPacket(data, data.length);
                socket.receive(packet);

                String answer = new String(packet.getData(), 0, packet.getLength());

                // в одном ответе может быть несколько строк
                String[] lines = answer.split("\n");
                for (int i = 0; i < lines.length; i++) {
                    log.append("Сервер: " + lines[i] + "\n");
                    writeLog("RX", lines[i]);
                }
            }
        } catch (IOException e) {
            log.append("Приём остановлен\n");
        }
    }

    // отправка строки по PgUp
    void sendLine() {
        String text = input.getText();

        if (text.isEmpty()) {
            return;
        }
        if (socket == null) {
            status.setText("Сначала подключитесь: connect <адрес> <порт>");
            return;
        }

        try {
            log.append("Я: " + text + "\n");
            writeLog("TX", text);

            byte[] data = text.getBytes();
            DatagramPacket packet = new DatagramPacket(data, data.length,
                    server, serverPort);
            socket.send(packet);

            input.setText("");
        } catch (IOException e) {
            status.setText("Ошибка отправки");
            log.append("Ошибка: " + e.getMessage() + "\n");
        }
    }

    // запись события в файл протокола
    void writeLog(String type, String text) {
        if (logFile == null) {
            return;
        }

        String time = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date());
        logFile.println(time + " " + type + ": " + text);
        logFile.flush();
    }

    public static void main(String[] args) {
        UdpClient client = new UdpClient();
        client.setVisible(true);
        client.input.requestFocusInWindow();
    }
}

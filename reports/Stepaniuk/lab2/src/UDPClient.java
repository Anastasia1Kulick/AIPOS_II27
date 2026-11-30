import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// UDP-клиент, вариант 10, задание 3
// connect / disconnect, лог отправки и приема
public class UDPClient {
    private static DatagramSocket socket;
    private static InetAddress serverAddr;
    private static int serverPort;
    private static boolean connected = false;
    private static final String LOG = "client_log.txt";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        System.out.println("UDP-клиент");
        System.out.println("connect <адрес> <порт>");
        System.out.println("disconnect <адрес> <порт>");
        System.out.println("После connect вводите строки (отправка по Enter).");

        try {
            socket = new DatagramSocket();
            BufferedReader cons = new BufferedReader(new InputStreamReader(System.in));
            String line;

            while ((line = cons.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                if (line.startsWith("connect ")) {
                    String[] p = line.split("\\s+");
                    if (p.length != 3) {
                        System.out.println("Формат: connect <адрес> <порт>");
                        continue;
                    }
                    try {
                        serverAddr = InetAddress.getByName(p[1]);
                        serverPort = Integer.parseInt(p[2]);
                        socket.connect(serverAddr, serverPort);
                        connected = true;
                        System.out.println("Подключено к " + p[1] + ":" + p[2]);
                        log("начало соединения с " + p[1] + ":" + p[2]);
                    } catch (Exception e) {
                        System.out.println("Не удалось подключиться: " + e.getMessage());
                    }
                    continue;
                }

                if (line.startsWith("disconnect ")) {
                    String[] p = line.split("\\s+");
                    if (p.length != 3) {
                        System.out.println("Формат: disconnect <адрес> <порт>");
                        continue;
                    }
                    if (connected) {
                        socket.disconnect();
                        connected = false;
                        System.out.println("Соединение разорвано");
                        log("конец соединения с " + p[1] + ":" + p[2]);
                    } else {
                        System.out.println("Сейчас нет соединения");
                    }
                    continue;
                }

                if (!connected) {
                    System.out.println("Сначала: connect <адрес> <порт>");
                    continue;
                }

                // по заданию отправка по End; в обычной консоли Java — по Enter
                byte[] data = line.getBytes();
                DatagramPacket sendPacket =
                        new DatagramPacket(data, data.length, serverAddr, serverPort);
                socket.send(sendPacket);
                String tSend = LocalDateTime.now().format(FMT);
                System.out.println("Отправлено [" + tSend + "]: " + line);
                log("отправка: \"" + line + "\" в " + tSend);

                byte[] buf = new byte[1024];
                DatagramPacket recvPacket = new DatagramPacket(buf, buf.length);
                socket.setSoTimeout(3000);
                try {
                    socket.receive(recvPacket);
                    String ans = new String(recvPacket.getData(), 0, recvPacket.getLength());
                    String tRecv = LocalDateTime.now().format(FMT);
                    System.out.println("Сервер [" + tRecv + "]: " + ans.trim());
                    log("прием: \"" + ans.trim() + "\" в " + tRecv);
                } catch (SocketTimeoutException e) {
                    System.out.println("Нет ответа (нужно ещё символов до 10 или сервер молчит)");
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка клиента: " + e.getMessage());
        } finally {
            if (socket != null) {
                socket.close();
            }
        }
    }

    private static void log(String msg) {
        try {
            FileWriter fw = new FileWriter(LOG, true);
            fw.write("[" + LocalDateTime.now().format(FMT) + "] " + msg + "\n");
            fw.close();
        } catch (IOException e) {
            System.out.println("Не записался лог");
        }
    }
}

import java.io.*;
import java.net.*;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

/**
 * Лабораторная работа №3. UDP-сервер (функции - по заданию сервера №5, как в лабе 1).
 *   Цепочка символов, заканчивающаяся '.', возвращается клиенту
 *   со словами в обратном порядке. Два символа '..' подряд - сервер отсылает
 *   сообщение об окончании сеанса и "забывает" клиента.
 *
 * Адрес 127.0.0.1, порт 666.
 */
public class UdpServer {

    public static final int PORT = 666;
    private static final Charset CHARSET = Charset.forName("UTF-8");

    /** Состояние сеанса одного клиента (UDP не имеет соединения, поэтому храним сами). */
    static class Session {
        StringBuilder chain = new StringBuilder();   // накопленная цепочка
        int prev = -1;                               // предыдущий символ
    }

    public static void main(String[] args) throws IOException {
        DatagramSocket socket = new DatagramSocket(PORT, InetAddress.getByName("127.0.0.1"));
        System.out.println("UDP-сервер запущен: 127.0.0.1:" + PORT);

        // Сеансы клиентов: ключ - "адрес:порт" отправителя датаграммы
        Map<String, Session> sessions = new HashMap<String, Session>();

        while (true) {
            // Приём датаграммы (блокируется до прихода пакета)
            byte[] buf = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);

            // Адрес и порт клиента берём из самой датаграммы
            InetAddress address = packet.getAddress();
            int port = packet.getPort();
            String key = address.getHostAddress() + ":" + port;
            // Используем только реально принятые байты (packet.getLength())
            String received = new String(packet.getData(), 0, packet.getLength(), CHARSET);

            Session s = sessions.get(key);
            if (s == null) {
                s = new Session();
                sessions.put(key, s);
            }

            for (int i = 0; i < received.length(); i++) {
                char c = received.charAt(i);
                if (c == '\r' || c == '\n') {
                    continue;
                }
                if (c == '.') {
                    if (s.prev == '.') {
                        // '..' - конец сеанса
                        reply(socket, address, port, "Session finished (..)");
                        sessions.remove(key);
                        break;
                    }
                    reply(socket, address, port, reverseWords(s.chain.toString()) + ".");
                    s.chain.setLength(0);
                } else {
                    s.chain.append(c);
                }
                s.prev = c;
            }
            System.out.println("От " + key + ": " + received.trim());
        }
    }

    /** Отправка ответной датаграммы клиенту. */
    static void reply(DatagramSocket socket, InetAddress address, int port, String text)
            throws IOException {
        byte[] data = text.getBytes(CHARSET);
        socket.send(new DatagramPacket(data, data.length, address, port));
    }

    /** Слова строки (разделитель - пробел) в обратном порядке. */
    static String reverseWords(String s) {
        String[] words = s.trim().split(" +");
        StringBuilder sb = new StringBuilder();
        for (int i = words.length - 1; i >= 0; i--) {
            if (words[i].isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(words[i]);
        }
        return sb.toString();
    }
}

import java.io.*;
import java.net.*;
import java.util.HashMap;

// UDP-сервер, вариант 10, задание 3
// каждые 10 символов -> сумма ASCII
public class UDPServer {
    public static final int PORT = 6666;

    public static void main(String[] args) {
        HashMap<String, int[]> clients = new HashMap<String, int[]>();
        // для каждого клиента: [сколько символов набрано, сумма текущей группы]
        // и отдельно буфер символов не нужен — считаем сумму на лету

        try {
            DatagramSocket socket = new DatagramSocket(PORT);
            System.out.println("UDP-сервер запущен, порт " + PORT);

            byte[] buf = new byte[2048];

            while (true) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);

                String key = packet.getAddress().getHostAddress() + ":" + packet.getPort();
                System.out.println("Пакет от " + key);

                if (!clients.containsKey(key)) {
                    clients.put(key, new int[] {0, 0}); // count, sum
                }
                int[] state = clients.get(key);

                int len = packet.getLength();
                for (int i = 0; i < len; i++) {
                    int b = buf[i] & 0xFF;
                    state[0] = state[0] + 1;
                    state[1] = state[1] + b;

                    if (state[0] == 10) {
                        String ans = "Контрольная сумма: " + state[1] + "\n";
                        byte[] out = ans.getBytes();
                        DatagramPacket reply = new DatagramPacket(
                                out, out.length, packet.getAddress(), packet.getPort());
                        socket.send(reply);
                        System.out.println("Отправлена сумма: " + state[1] + " -> " + key);
                        state[0] = 0;
                        state[1] = 0;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
        }
    }
}

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.HashMap;

public class UdpServer {

    static final int PORT = 666;

    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(PORT);
        System.out.println("UDP-сервер запущен, порт " + PORT);

        // для каждого клиента (адрес:порт) храним его недобранные символы
        HashMap<String, String> buffers = new HashMap<String, String>();
        byte[] data = new byte[2048];

        while (true) {
            DatagramPacket packet = new DatagramPacket(data, data.length);
            socket.receive(packet);

            String text = new String(packet.getData(), 0, packet.getLength());
            String key = packet.getAddress() + ":" + packet.getPort();

            String buffer = buffers.get(key);
            if (buffer == null) {
                buffer = "";
            }
            buffer = buffer + text;

            String answer = "";

            // вырезаем все цепочки по 10 символов
            while (buffer.length() >= 10) {
                String block = buffer.substring(0, 10);
                buffer = buffer.substring(10);

                int sum = 0;
                for (int i = 0; i < block.length(); i++) {
                    sum += block.charAt(i);
                }

                answer = answer + "Sum = " + sum + "\n";
                System.out.println("Блок " + block + " -> сумма " + sum);
            }

            buffers.put(key, buffer);

            if (answer.equals("")) {
                answer = "Need more characters";
            }

            byte[] out = answer.getBytes();
            DatagramPacket response = new DatagramPacket(out, out.length,
                    packet.getAddress(), packet.getPort());
            socket.send(response);

            System.out.println("Клиент " + key + " прислал: " + text);
        }
    }
}

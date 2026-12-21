import java.io.IOException;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class UdpServer {
    private static final String END = "#end##";
    private static final String STOP = "disconnect 127.0.0.1 666";

    // Порт отправителя отличает клиентов с одним IP-адресом.
    private record Upload(Path file, StringBuilder text) {}
    private final Map<SocketAddress, Upload> active = new HashMap<>();

    private String handle(SocketAddress peer, String line) {
        if (line.equals(STOP)) {
            active.remove(peer);
            return "BYE";
        }
        Upload job = active.get(peer);
        if (job == null) {
            if (!line.startsWith("save ")) return "Введите save <имя файла>";
            String name = line.substring(5).strip();
            // Принимаем только простые имена в рабочем каталоге.
            if (!name.matches("[\\p{L}\\p{N}_-][\\p{L}\\p{N}_. -]{0,119}"))
                return "ERROR Недопустимое имя файла";
            Path path = Path.of(name);
            if (Files.exists(path)) return "ERROR Файл уже существует";
            active.put(peer, new Upload(path, new StringBuilder()));
            return "READY " + name;
        }

        // Начало маркера могло прийти в предыдущей датаграмме.
        StringBuilder text = job.text();
        int from = Math.max(0, text.length() - END.length() + 1);
        text.append(line);
        int end = text.indexOf(END, from);
        if (end < 0 && text.length() <= 1_000_000) return "OK";

        // И успешное завершение, и ошибка снимают состояние передачи.
        active.remove(peer);
        if (end < 0 || end > 1_000_000) return "ERROR Слишком много данных";
        try {
            // CREATE_NEW исключает перезапись при одновременных запросах.
            Files.writeString(job.file(), text.substring(0, end), UTF_8,
                              StandardOpenOption.CREATE_NEW);
            return "SAVED " + job.file();
        } catch (IOException e) {
            return "ERROR Не удалось создать " + job.file();
        }
    }

    public static void main(String[] args) throws IOException {
        UdpServer server = new UdpServer();
        var local = new InetSocketAddress("127.0.0.1", 666);
        try (DatagramSocket socket = new DatagramSocket(local)) {
            System.out.println("UDP " + local);
            byte[] buffer = new byte[65535];
            while (true) {
                DatagramPacket p = new DatagramPacket(buffer, buffer.length);
                socket.receive(p);
                String line = new String(buffer, 0, p.getLength(), UTF_8);
                SocketAddress peer = p.getSocketAddress();
                String reply = server.handle(peer, line);
                System.out.println(peer + " " + reply);
                byte[] data = reply.getBytes(UTF_8);
                socket.send(new DatagramPacket(data, data.length, peer));
            }
        }
    }
}

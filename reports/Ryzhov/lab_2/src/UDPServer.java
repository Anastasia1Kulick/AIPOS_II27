import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;
import java.util.logging.*;

/** Вариант 9: задание сервера 1. Файлы берутся из каталога запуска. */
public class UDPServer {
    private static final int PORT = 666;
    private static final int CHUNK = 1024;
    private static final Logger LOG = Logger.getLogger("UDPServer");

    public static void main(String[] args) throws IOException {
        configureLog();
        Path directory = Paths.get(".").toRealPath();
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            LOG.info("Сервер запущен, порт " + PORT + ", каталог " + directory);
            System.out.println("UDP-сервер: порт 666. Каталог файлов: " + directory);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                LOG.info("Сервер остановлен");
                socket.close();
                for (Handler handler : LOG.getHandlers()) handler.close();
            }));
            while (!socket.isClosed()) {
                DatagramPacket request = new DatagramPacket(new byte[65507], 65507);
                try {
                    socket.receive(request);
                    String text = new String(request.getData(), request.getOffset(),
                            request.getLength(), StandardCharsets.UTF_8);
                    int separator = text.indexOf('\n');
                    if (separator < 0 || !text.substring(0, separator).matches("[0-9a-f-]{36}")) {
                        continue; // Чужие пакеты и запоздавшие подтверждения.
                    }
                    String id = text.substring(0, separator);
                    String command = text.substring(separator + 1).trim();
                    LOG.info("Начало обмена с " + request.getSocketAddress());
                    LOG.info("Принято: " + printable(command));
                    int status = 0;
                    byte[] content;
                    if (!command.startsWith("load ") || command.substring(5).trim().isEmpty()) {
                        status = 1;
                        content = bytes("Команда: load <имя файла>, например load fname.txt");
                    } else {
                        try {
                            Path file = directory.resolve(command.substring(5).trim()).toRealPath();
                            if (!directory.equals(file.getParent()) || !Files.isRegularFile(file)) {
                                throw new IOException("Файл должен находиться в каталоге сервера");
                            }
                            content = Files.readAllBytes(file);
                        } catch (IOException | InvalidPathException | SecurityException ex) {
                            status = 2;
                            content = bytes("Файл отсутствует или недоступен. Сеанс завершён.");
                        }
                    }
                    // Длинный файл передаётся частями; каждую часть клиент подтверждает.
                    sendResponse(socket, request, id, status, content);
                    LOG.info("Отправлено: " + printable(new String(content, StandardCharsets.UTF_8)));
                    LOG.info("Окончание обмена с " + request.getSocketAddress());
                } catch (IOException ex) {
                    if (!socket.isClosed()) LOG.warning("Ошибка обмена: " + ex.getMessage());
                } finally {
                    if (!socket.isClosed()) socket.setSoTimeout(0);
                }
            }
        } catch (BindException ex) {
            LOG.severe("Порт 666 недоступен: " + ex.getMessage());
            throw ex;
        }
    }

    private static void sendResponse(DatagramSocket socket, DatagramPacket request,
                                     String id, int status, byte[] content) throws IOException {
        int total = (int) Math.max(1L, (content.length + (long) CHUNK - 1) / CHUNK);
        socket.setSoTimeout(500);
        for (int sequence = 0; sequence < total; sequence++) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buffer);
            out.writeUTF(id);
            out.writeByte(status); // 0: файл, 1: ошибка команды, 2: завершить сеанс.
            out.writeInt(sequence);
            out.writeInt(total);
            int start = sequence * CHUNK;
            out.write(Arrays.copyOfRange(content, start, Math.min(start + CHUNK, content.length)));
            byte[] data = buffer.toByteArray();
            boolean acknowledged = false;
            for (int attempt = 0; attempt < 5 && !acknowledged; attempt++) {
                socket.send(new DatagramPacket(data, data.length, request.getSocketAddress()));
                long deadline = System.nanoTime() + 500_000_000L;
                while (System.nanoTime() < deadline) {
                    socket.setSoTimeout(Math.max(1, (int) ((deadline - System.nanoTime()) / 1_000_000)));
                    DatagramPacket ack = new DatagramPacket(new byte[128], 128);
                    try {
                        socket.receive(ack);
                    } catch (SocketTimeoutException ex) {
                        break;
                    }
                    String value = new String(ack.getData(), 0, ack.getLength(), StandardCharsets.UTF_8);
                    if (ack.getSocketAddress().equals(request.getSocketAddress())
                            && value.equals("ACK " + id + " " + sequence)) {
                        acknowledged = true;
                        break;
                    }
                }
            }
            if (!acknowledged) throw new SocketTimeoutException("Клиент не подтвердил часть " + sequence);
        }
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static String printable(String text) {
        return text.replace("\r", "\\r").replace("\n", "\\n");
    }

    private static void configureLog() throws IOException {
        LOG.setUseParentHandlers(false);
        FileHandler handler = new FileHandler("server.log", true);
        handler.setEncoding("UTF-8");
        handler.setFormatter(new SimpleFormatter());
        LOG.addHandler(handler);
    }
}

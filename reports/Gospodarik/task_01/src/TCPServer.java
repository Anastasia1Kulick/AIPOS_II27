import java.io.*;
import java.net.*;
import java.nio.file.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.CREATE_NEW;

public class TCPServer {
    private static final String END = "#end##";

    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        try (ServerSocket server = new ServerSocket(port, 50,
                InetAddress.getByName("127.0.0.1"))) {
            System.out.println("TCP 127.0.0.1:" + port);
            while (true) {
                Socket peer = server.accept();
                // Медленный клиент не блокирует приём новых соединений.
                new Thread(() -> session(peer)).start();
            }
        }
    }

    private static void session(Socket peer) {
        try (peer) {
            var in = new BufferedReader(
                    new InputStreamReader(peer.getInputStream(), UTF_8));
            var out = new PrintWriter(peer.getOutputStream(), true, UTF_8);
            String line;
            while ((line = in.readLine()) != null) {
                // После маркера может остаться перевод строки.
                if (line.isBlank()) continue;
                if (!line.startsWith("save ")) {
                    out.println("ERROR Ожидается save <имя файла>");
                    continue;
                }
                String name = line.substring(5).strip();
                try {
                    // Разрешено только имя в рабочем каталоге сервера.
                    if (name.isEmpty() || name.matches(".*[/\\\\:].*")
                            || name.equals(".") || name.equals(".."))
                        throw new IOException("Недопустимое имя");
                    save(in, Path.of(name));
                } catch (IOException | InvalidPathException ex) {
                    out.println("ERROR Не удалось создать файл " + name);
                    return;
                }
                out.println("OK Создан файл " + name);
                System.out.println("Создан файл " + name);
            }
        } catch (IOException ex) {
            System.err.println("Сеанс прерван: " + ex.getMessage());
        }
    }

    private static void save(Reader in, Path file) throws IOException {
        // CREATE_NEW защищает существующий файл даже при двух запросах.
        Writer target = Files.newBufferedWriter(file, UTF_8, CREATE_NEW);
        try (target) {
            StringBuilder tail = new StringBuilder();
            int ch;
            while ((ch = in.read()) != -1) {
                tail.append((char) ch);
                // В памяти остаётся только возможное начало маркера.
                // Границы чтений TCP не влияют на поиск последовательности.
                while (!END.startsWith(tail.toString())) {
                    target.write(tail.charAt(0));
                    tail.deleteCharAt(0);
                }
                if (tail.length() == END.length()) return;
            }
            throw new EOFException("Нет маркера завершения");
        } catch (IOException ex) {
            // Удаляем незаконченный файл только после успешного открытия.
            Files.deleteIfExists(file);
            throw ex;
        }
    }
}

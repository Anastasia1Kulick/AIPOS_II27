import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TcpClient {
    private static final String LOG_FILE = "client.log";
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        Socket socket = null;
        BufferedReader in = null;
        PrintWriter out = null;
        boolean isConnected = false;
        StringBuilder inputBuffer = new StringBuilder();

        System.out.println("Введите команду для подключения: connect 127.0.0.1 8080");
        System.out.println("Для активации команды или отправки текста нажмите PgUp.");

        // Включаем перехват клавиш (Raw Mode) для Linux
        enableRawMode();

        try {
            while (true) {
                // 1. Прием данных от сервера
                if (isConnected && in != null) {
                    if (in.ready()) {
                        String response = in.readLine();
                        if (response != null) {
                            log("Received: " + response + " at " + LocalDateTime.now().format(fmt));
                            System.out.println("\n[Ответ сервера]: " + response);
                        }
                    }
                }

                // 2. Чтение нажатий клавиш
                if (System.in.available() > 0) {
                    int ch = System.in.read();

                    // Перехват PgUp (ESC [ 5 ~)
                    if (ch == 27) { 
                        if (System.in.available() >= 2) {
                            int n1 = System.in.read();
                            int n2 = System.in.read();
                            if (n1 == '[' && n2 == '5') {
                                System.in.read(); // читаем '~'
                                
                                String currentInput = inputBuffer.toString().trim();
                                
                                if (!isConnected) {
                                    // ЭТАП 1: Обработка команды connect по PgUp
                                    if (currentInput.startsWith("connect ")) {
                                        String[] parts = currentInput.split("\\s+");
                                        if (parts.length == 3) {
                                            try {
                                                socket = new Socket(parts[1], Integer.parseInt(parts[2]));
                                                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                                                out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
                                                isConnected = true;
                                                log("Connection established to " + parts[1] + ":" + parts[2] + " at " + LocalDateTime.now().format(fmt));
                                                System.out.println("\n[Подключено! Теперь вводите текст и жмите PgUp]");
                                                inputBuffer.setLength(0); // Очищаем буфер
                                            } catch (Exception e) {
                                                System.out.println("\n[Ошибка] " + e.getMessage());
                                            }
                                        } else {
                                            System.out.println("\n[Неверный формат. Используйте: connect 127.0.0.1 8080]");
                                        }
                                    } else {
                                        System.out.println("\n[Для подключения введите: connect <host> <port>]");
                                    }
                                } else {
                                    // ЭТАП 2: Отправка текста по PgUp
                                    if (currentInput.length() > 0) {
                                        out.println(currentInput);
                                        log("Sent: " + currentInput + " at " + LocalDateTime.now().format(fmt));
                                        System.out.println("\n[Отправлено по PgUp!]");
                                        inputBuffer.setLength(0); // Очищаем буфер
                                    }
                                }
                            }
                        }
                    } 
                    // Обработка Backspace
                    else if (ch == 127 || ch == 8) {
                        if (inputBuffer.length() > 0) {
                            inputBuffer.deleteCharAt(inputBuffer.length() - 1);
                            System.out.print("\b \b");
                        }
                    } 
                    // Ввод обычных символов
                    else if (ch >= 32 && ch <= 126) {
                        inputBuffer.append((char) ch);
                        System.out.print((char) ch);
                    }
                } else {
                    Thread.sleep(10);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            disableRawMode(); // Возвращаем терминал в норму
            try { if (socket != null) socket.close(); } catch (IOException e) {}
        }
    }

    private static void log(String message) {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(LOG_FILE, true)))) {
            out.println(message);
        } catch (IOException e) {}
    }

    private static void enableRawMode() {
        try {
            Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", "stty -icanon -echo < /dev/tty"}).waitFor();
        } catch (Exception e) {}
    }

    private static void disableRawMode() {
        try {
            Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", "stty sane < /dev/tty"}).waitFor();
        } catch (Exception e) {}
    }
}

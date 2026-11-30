import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UdpClient {
    private static final String LOG_FILE = "client.log";
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        DatagramSocket socket = null;
        boolean isConnected = false;
        InetAddress serverAddress = null;
        int serverPort = 0;
        StringBuilder inputBuffer = new StringBuilder();

        System.out.println("Введите команду для подключения: connect 127.0.0.1 6666");
        System.out.println("Для активации команды или отправки текста нажмите PgUp.");

        // Включаем перехват клавиш (Raw Mode) для Linux
        enableRawMode();

        try {
            socket = new DatagramSocket();
            socket.setSoTimeout(100); // Таймаут для приема данных, чтобы не блокировать ввод

            while (true) {
                // 1. Прием данных от сервера
                if (isConnected) {
                    try {
                        byte[] receiveBuf = new byte[2048];
                        DatagramPacket packet = new DatagramPacket(receiveBuf, receiveBuf.length);
                        socket.receive(packet);
                        
                        String response = new String(packet.getData(), 0, packet.getLength());
                        log("Received: " + response + " at " + LocalDateTime.now().format(fmt));
                        System.out.println("\n[Ответ сервера]: " + response);
                    } catch (SocketTimeoutException e) {
                        // Таймаут — это нормально, просто данных пока нет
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
                                    // ЭТАП 1: Подключение по команде connect
                                    if (currentInput.startsWith("connect ")) {
                                        String[] parts = currentInput.split("\\s+");
                                        if (parts.length == 3) {
                                            try {
                                                serverAddress = InetAddress.getByName(parts[1]);
                                                serverPort = Integer.parseInt(parts[2]);
                                                isConnected = true;
                                                log("Connection established to " + parts[1] + ":" + parts[2] + " at " + LocalDateTime.now().format(fmt));
                                                System.out.println("\n[Подключено! Теперь вводите текст и жмите PgUp]");
                                                inputBuffer.setLength(0);
                                            } catch (Exception e) {
                                                System.out.println("\n[Ошибка] " + e.getMessage());
                                            }
                                        } else {
                                            System.out.println("\n[Неверный формат. Используйте: connect 127.0.0.1 666]");
                                        }
                                    } else {
                                        System.out.println("\n[Для подключения введите: connect 127.0.0.1 666]");
                                    }
                                } else {
                                    // ЭТАП 2: Отправка текста
                                    if (currentInput.length() > 0) {
                                        byte[] sendData = currentInput.getBytes();
                                        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, serverPort);
                                        socket.send(sendPacket);
                                        
                                        log("Sent: " + currentInput + " at " + LocalDateTime.now().format(fmt));
                                        System.out.println("\n[Отправлено по PgUp!]");
                                        inputBuffer.setLength(0);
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
            if (socket != null) socket.close();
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

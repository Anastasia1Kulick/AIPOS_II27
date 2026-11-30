# Отчет по лабораторной работе №2 (UDP)

<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">“Брестский Государственный технический университет”</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №2</p>
<p align="center">По дисциплине “Аппаратное и Программное обеспечение сетей”</p>
<p align="center">Тема: “Организация UDP – сервера/клиента”</p>
<p align="center">Вариант: 11</p>
<br><br><br><br><br>
<p align="right">Выполнил:</p>
<p align="right">Студент 3 курса</p>
<p align="right">Группы ИИ-27</p>
<p align="right">Федотов Д. А.</p>
<p align="right">Проверила:</p>
<p align="right">Кулик А.Д.</p>
<br><br><br><br><br>
<p align="center">Брест 2026</p>

# Цель
Изучить основы программирования сетевых приложений на базе библиотеки `java.net`. Приобрести навыки по практическому использованию библиотеки для реализации сетевых приложений на базе протокола UDP.

# Задание на выполнение
1. Изучить теоретический материал, функции и классы пакета `java.net` и листинг программы реализации UDP-сервера и UDP-клиента.
2. Разработать программу работы UDP-сервера, выполняющую функции согласно варианту задания.
3. Разработать программу работы UDP-клиента.
4. Выполнить проверку программ, используя адрес `127.0.0.1` и порт `6666`.
5. Представить отчет, содержащий титульный лист и листинг программы с подробными комментариями.

# Задания для реализации (Вариант 11)
**Сервер:** После приема каждой группы из 48 символов отсылает подтверждение в виде контрольной суммы ASCII-кодов символов группы и количество символов, принятых сервером от начала сеанса. Если в потоке принятых символов встречается последовательность «~#~», сервер отсылает сообщение об окончании сеанса и разрывает соединение (в UDP соединение просто прекращается, сервер сбрасывает состояние для этого клиента).

**Клиент:** Ввод символов с отправкой введенной строки по нажатию на клавишу **PgUp**. Ведение файла протокола событий: время начала и окончания соединения; передаваемая серверу строка и время передачи строки; принимаемая от сервера строка и время приема строки. Подключение к серверу командой `connect <адрес> <порт>` (активируется также нажатием **PgUp**).

# Структура программы
```
reports/fedotov/lab2/
├── rep/
│   └── README.md
└── src/
    ├── UdpServer.java
    ├── UdpClient.java
    ├── server.log (создаётся автоматически)
    └── client.log (создаётся автоматически)
```

# Код программы

## UDP Сервер (`UdpServer.java`)

```java
import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class UdpServer {
    private static final int PORT = 666;
    private static final int CHUNK_SIZE = 48;

    // Класс для хранения состояния каждого клиента
    static class ClientState {
        int totalChars = 0;
        int bufIndex = 0;
        char[] buffer = new char[CHUNK_SIZE];
        StringBuilder sessionData = new StringBuilder();
    }

    public static void main(String[] args) {
        System.out.println("UDP Сервер запущен на порту " + PORT + "...");
        
        // Храним состояния клиентов: ключ - строка "IP:Порт"
        Map<String, ClientState> clients = new HashMap<>();

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] receiveBuf = new byte[2048];

            while (true) {
                DatagramPacket packet = new DatagramPacket(receiveBuf, receiveBuf.length);
                socket.receive(packet); // Ожидание пакета

                String clientKey = packet.getAddress().toString() + ":" + packet.getPort();
                ClientState state = clients.computeIfAbsent(clientKey, k -> new ClientState());

                String receivedText = new String(packet.getData(), 0, packet.getLength());

                // Обработка каждого символа из принятого пакета
                for (int i = 0; i < receivedText.length(); i++) {
                    char c = receivedText.charAt(i);

                    // Игнорируем символы перевода строки
                    if (c == '\n' || c == '\r') continue;

                    state.sessionData.append(c);

                    // Проверка на завершение сеанса "~#~"
                    if (state.sessionData.length() >= 3 && 
                        state.sessionData.substring(state.sessionData.length() - 3).equals("~#~")) {
                        
                        String response = "Session ended by server.";
                        byte[] sendData = response.getBytes();
                        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, packet.getAddress(), packet.getPort());
                        socket.send(sendPacket);
                        
                        System.out.println("Клиент " + clientKey + " завершил сеанс.");
                        clients.remove(clientKey); // Сбрасываем состояние
                        break;
                    }

                    state.buffer[state.bufIndex++] = c;
                    state.totalChars++;

                    // Как только набралось 48 символов
                    if (state.bufIndex == CHUNK_SIZE) {
                        int checksum = 0;
                        for (int j = 0; j < CHUNK_SIZE; j++) {
                            checksum += (int) state.buffer[j];
                        }

                        String response = "Checksum: " + checksum + ", Total chars: " + state.totalChars;
                        byte[] sendData = response.getBytes();
                        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, packet.getAddress(), packet.getPort());
                        socket.send(sendPacket);

                        System.out.println("Отправлен ответ " + clientKey + ": " + response);
                        state.bufIndex = 0; // Сброс буфера для следующей группы
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }
}
```

## UDP Клиент (`UdpClient.java`)

```java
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

        System.out.println("Введите команду для подключения: connect 127.0.0.1 666");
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
```



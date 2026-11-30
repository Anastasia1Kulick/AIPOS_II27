# Отчет по лабораторной работе №1

<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">“Брестский Государственный технический университет”</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №1</p>
<p align="center">По дисциплине “Аппаратное и Программное обеспечение сетей”</p>
<p align="center">Тема: “Организация TCP – сервера/клиента”</p>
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
Изучить основы программирования сетевых приложений на базе библиотеки `java.net`. Приобрести навыки по практическому использованию библиотеки для реализации сетевых приложений на базе протоколов TCP и UDP.

# Задание на выполнение
1. Изучить теоретический материал, функции и классы пакета `java.net` и листинг программы реализации TCP-сервера.
2. Разработать программу работы TCP-эхо-сервера, выполняющую функции согласно варианту задания. В качестве клиента использовать программу telnet. Выполнить проверку программы согласно методике. Продемонстрировать работу системы преподавателю.
3. Представить отчет, содержащий титульный лист, листинг программы с подробными комментариями основных фрагментов программы.
4. Подготовиться к защите лабораторной работы.

# Задания для реализации TCP сервера (Вариант 11)
После приема каждой группы из 48 символов сервер отсылает подтверждение в виде контрольной суммы ASCII-кодов символов группы и количество символов, принятых сервером от начала сеанса. Если в потоке принятых символов встречается последовательность «~#~», то сервер отсылает сообщение об окончании сеанса и разрывает соединение.

# Задания для реализации TCP клиента (Вариант 11)
Ввод символов с отправкой введенной строки по нажатию на клавишу **PgUp**. Ведение файла протокола событий: время начала и окончания соединения; передаваемая серверу строка и время передачи строки; принимаемая от сервера строка и время приема строки. Подключение к серверу командой `connect <адрес> <порт>` (активируется также нажатием **PgUp**).

# Структура программы
```
reports/fedotov/lab1/
├── rep/
│   └── README.md
└── src/
    ├── TcpServer.java
    ├── TcpClient.java
    ├── client.log (создаётся автоматически)
    └── server.log (создаётся автоматически)
```

# Код программы

## Серверная часть (`TcpServer.java`)

```java
import java.io.*;
import java.net.*;

public class TcpServer {
    public static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Сервер запущен на порту " + PORT);
        try {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Новый клиент: " + clientSocket);
                // Каждый клиент обрабатывается в отдельном потоке
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } finally {
            serverSocket.close();
        }
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
    }

    @Override
    public void run() {
        try {
            int totalChars = 0;
            char[] buffer = new char[48];
            int bufIndex = 0;
            int ch;
            StringBuilder sessionData = new StringBuilder(); // Для отслеживания "~#~"

            while ((ch = in.read()) != -1) {
                char c = (char) ch;
                
                // Игнорируем символы новой строки
                if (c == '\n' || c == '\r') continue;

                sessionData.append(c);
                
                // Проверка на наличие последовательности "~#~"
                if (sessionData.length() >= 3 && sessionData.substring(sessionData.length() - 3).equals("~#~")) {
                    out.println("Session ended by server.");
                    System.out.println("Обнаружена последовательность ~#~. Сеанс завершен.");
                    break; // Разрыв соединения
                }

                buffer[bufIndex++] = c;
                totalChars++;

                // Как только набралось 48 символов, считаем сумму и отправляем
                if (bufIndex == 48) {
                    int checksum = 0;
                    for (char x : buffer) {
                        checksum += (int) x;
                    }
                    // Отправка контрольной суммы и общего количества символов
                    out.println("Checksum: " + checksum + ", Total chars: " + totalChars);
                    
                    // Очистка буфера для следующей группы
                    bufIndex = 0; 
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e);
        } finally {
            try { socket.close(); } catch (IOException e) { /* ignore */ }
            System.out.println("Клиент отключен.");
        }
    }
}
```

## Клиентская часть (`TcpClient.java`)

```java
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
```

### Описание работы программы
1. **Сервер** (`TcpServer`) запускается на порту `8080` и ожидает подключений. При подключении клиента создается отдельный поток (`ClientHandler`), который накапливает поступившие символы. Как только накапливается ровно 48 символов, вычисляется их ASCII-сумма, и клиенту отправляется строка вида `Checksum: <сумма>, Total chars: <всего>`. Если в потоке встречается `~#~`, сервер отправляет `Session ended by server.` и закрывает сокет.
2. **Клиент** (`TcpClient`) переводит терминал Linux в режим без буферизации (Raw Mode) с помощью системного вызова `stty`. Это позволяет перехватывать нажатия клавиш до того, как они будут обработаны оболочкой. При нажатии **PgUp** программа анализирует введенную строку: если соединение не установлено, она пытается выполнить команду `connect`; если соединение есть — отправляет строку серверу. Все события логируются в файл `client.log` с указанием точного времени.

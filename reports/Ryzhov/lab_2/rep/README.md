<p align="center">Министерство образования Республики Беларусь</p>
<p align="center">Учреждение образования</p>
<p align="center">«Брестский государственный технический университет»</p>
<p align="center">Кафедра ИИТ</p>
<br><br><br><br><br><br><br>
<p align="center">Лабораторная работа №3</p>
<p align="center">По дисциплине «Аппаратное и программное обеспечение сетей»</p>
<p align="center">Тема: «Организация UDP – сервера и UDP – клиента»</p>
<p align="center">Вариант: 9</p>
<br><br><br><br><br>
<p align="right">Выполнил:</p>
<p align="right">Студент 3 курса</p>
<p align="right">Рыжов И.А.</p>
<p align="right">Проверила:</p>
<p align="right">Кулик А.Д.</p>
<br><br><br><br><br>
<p align="center">Брест 2026</p>

# Цель

Изучить основы программирования сетевых приложений на базе библиотеки java.net. Приобрести практические навыки разработки клиента и сервера, обменивающихся дейтаграммами по протоколу UDP.

# Задание на выполнение

10.1 Изучить теоретический материал, функции и классы пакета java.net и листинги программ реализации UDP-сервера и UDP-клиента. Получить индивидуальное задание у преподавателя.

10.2 Разработать программу работы UDP-сервера, выполняющую функции согласно варианту задания к лабораторной работе №1.

10.3 Разработать программу работы UDP-клиента согласно индивидуальному заданию.

10.4 Выполнить проверку программ UDP-сервера и UDP-клиента, используя адрес 127.0.0.1 и порт 666. Продемонстрировать работу системы преподавателю.

10.5 Представить отчёт, содержащий титульный лист и листинги программ с подробными комментариями основных фрагментов.

10.6 Подготовиться к защите лабораторной работы по теоретическому материалу, функциям и результатам выполнения работы.

# Задания для реализации UDP сервера

Вариант 9, задание №1: при получении команды `load fname.txt` сервер отправляет клиенту содержимое указанного текстового файла, находящегося в каталоге сервера. Если файл отсутствует, сервер отправляет соответствующее сообщение и завершает сеанс с клиентом.

UDP не устанавливает транспортное соединение. Поэтому требование о разрыве соединения реализовано на уровне приложения: сервер передаёт ответ с признаком завершения сеанса, а клиент закрывает свой сокет и блокирует дальнейший ввод. Сервер продолжает работать и обрабатывать новые запросы.

# Задания для реализации UDP клиента

Вариант 9, задание №4:

- Отправка введённой строки по нажатию клавиши PgDn.
- Ведение журнала событий: время начала и окончания сеанса, передаваемая серверу строка и время передачи, принимаемая от сервера строка и время приёма.
- Автоматическое задание адреса сервера `127.0.0.1` и порта `666` при запуске клиента.
- Команда `disconnect` не предусмотрена. Для завершения работы пользователь закрывает окно клиента.

# Структура программы

```text
proger/
├── README.md
├── UDPClient.java
├── UDPServer.java
├── fname.txt       — тестовый текстовый файл, создаётся пользователем
├── client.log      — создаётся автоматически при запуске клиента
└── server.log      — создаётся автоматически при запуске сервера
```

Сервер ищет запрашиваемые файлы непосредственно в своём текущем рабочем каталоге. Подкаталог `server_files` не используется. Текстовые файлы должны иметь кодировку UTF-8. Журналы создаются в рабочих каталогах соответствующих программ; новые записи добавляются к существующим.

# Описание работы программы

## Серверная часть

Класс `UDPServer` создаёт `DatagramSocket`, привязанный к порту 666. Метод `receive()` ожидает дейтаграмму клиента. Из запроса извлекаются идентификатор обмена и введённая пользователем команда.

Если команда имеет вид `load <имя файла>`, сервер определяет путь к файлу и проверяет, что это обычный файл непосредственно в каталоге запуска сервера. Затем содержимое считывается с помощью `Files.readAllBytes()`.

Данные передаются частями размером до 1024 байт. Заголовок каждой ответной дейтаграммы содержит идентификатор запроса, статус ответа, номер части и общее количество частей. Нумерация частей начинается с нуля. Используются три статуса:

| Статус | Значение |
| --- | --- |
| 0 | Содержимое файла, включая пустой файл. |
| 1 | Неверная команда; сеанс можно продолжать. |
| 2 | Файл отсутствует или недоступен; клиент должен завершить сеанс. |

После каждой части сервер ожидает подтверждение `ACK <идентификатор> <номер части>`. При отсутствии подтверждения в течение 500 мс часть передаётся повторно. Для каждой части предусмотрено до пяти попыток отправки. Если подтверждение не получено, текущий обмен прекращается. Запросы обрабатываются последовательно.

## Клиентская часть

Класс `UDPClient` создаёт окно Swing с полем ввода команды и областью отображения ответа. При запуске создаётся дейтаграммный сокет и автоматически задаётся получатель `127.0.0.1:666`. Вызов `DatagramSocket.connect()` задаёт адрес удалённой стороны и ограничивает приём пакетов этой стороной; установления TCP-соединения или проверки доступности сервера при этом не происходит.

Клавиша PgDn связана с действием `send`. Клиент проверяет, что введена одна непустая строка длиной не более 4096 байт в UTF-8. Для запроса формируется уникальный идентификатор UUID. В дейтаграмму помещаются идентификатор, перевод строки и пользовательская команда.

Обмен выполняется в отдельном потоке `ExecutorService`, поэтому ожидание ответа не блокирует окно. На время запроса редактирование поля отключается, а повторная отправка блокируется. Полученные части собираются по порядку, и каждая часть подтверждается. Повторно полученная часть подтверждается без повторного добавления в результат. После сборки всего ответа байты преобразуются в строку UTF-8 и отображаются в окне.

Время ожидания следующей части ограничено четырьмя секундами. Если ответ не получен или возникает ошибка обмена, клиент выводит сообщение с предложением проверить запуск сервера. При статусе 2 клиент закрывает сокет и блокирует ввод. Для нового сеанса необходимо заново запустить клиент.

## Журналирование

В обеих программах используется `java.util.logging`: `FileHandler` записывает события в файл, `SimpleFormatter` добавляет время и уровень сообщения. Кодировка журналов — UTF-8.

Клиентский журнал `client.log` содержит все три требуемых типа событий:

1. `Начало сеанса` и `Окончание сеанса` с адресом сервера.
2. `Передано` с текстом отправленной команды.
3. `Принято` с полным текстом ответа сервера.

Время передачи фиксируется после отправки запроса, время приёма — после сборки полного ответа. В многострочном ответе переводы строк записываются как `\n` и `\r`. Сервер дополнительно ведёт `server.log`, содержащий запуск и остановку сервера, начало и окончание обмена, запросы, отправленное содержимое и ошибки.

# Код программы

## Клиентская часть

```java
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.logging.*;
import javax.swing.*;

/** Вариант 9: задание клиента 4. Отправка по PgDn, журнал событий 1/2/3. */
public class UDPClient {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 666;
    private static final Logger LOG = Logger.getLogger("UDPClient");
    private final DatagramSocket socket;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final JFrame frame = new JFrame("UDP-клиент — вариант 9");
    private final JTextArea input = new JTextArea("load fname.txt", 3, 60);
    private final JTextArea output = new JTextArea(18, 60);
    private boolean closed;
    private boolean busy;

    private UDPClient() throws IOException {
        socket = new DatagramSocket();
        // UDP не устанавливает физическое соединение: connect задаёт адрес получателя.
        socket.connect(InetAddress.getByName(HOST), PORT);
        socket.setSoTimeout(4000);
        LOG.info("Начало сеанса: " + HOST + ":" + PORT);
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("127.0.0.1:666 | Введите load <имя файла> и нажмите PgDn"), BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        panel.add(new JScrollPane(input), BorderLayout.SOUTH);
        input.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0), "send");
        input.getActionMap().put("send", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { send(); }
        });
        frame.setContentPane(panel);
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                closeSession();
                frame.dispose();
            }
        });
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        input.requestFocusInWindow();
        output.append("Сеанс начат. Для выхода закройте окно.\n");
    }

    private void send() {
        if (closed || busy) return;
        String command = input.getText().trim();
        if (command.isEmpty()) return;
        if (command.indexOf('\n') >= 0 || command.indexOf('\r') >= 0) {
            output.append("Введите одну команду в одной строке.\n");
            return;
        }
        if (command.getBytes(StandardCharsets.UTF_8).length > 4096) {
            output.append("Слишком длинная команда.\n");
            return;
        }
        busy = true;
        input.setEditable(false);
        output.append("> " + command + "\n");
        worker.submit(() -> {
            try {
                Response response = exchange(socket, command);
                SwingUtilities.invokeLater(() -> {
                    output.append(response.text + "\n");
                    if (response.status == 2) closeSession();
                    finishRequest();
                });
            } catch (IOException ex) {
                LOG.warning("Ошибка обмена: " + ex.getMessage());
                SwingUtilities.invokeLater(() -> {
                    if (!closed) output.append("Ответ не получен: проверьте, запущен ли сервер.\n");
                    finishRequest();
                });
            }
        });
    }

    private void finishRequest() {
        busy = false;
        input.setEditable(!closed);
        if (!closed) input.requestFocusInWindow();
    }

    private void closeSession() {
        if (closed) return;
        closed = true;
        input.setEditable(false);
        socket.close();
        worker.shutdownNow();
        LOG.info("Окончание сеанса: " + HOST + ":" + PORT);
        for (Handler handler : LOG.getHandlers()) handler.close();
    }

    // Собираем части файла в порядке следования; повторные части только подтверждаем.
    static Response exchange(DatagramSocket socket, String command) throws IOException {
        String id = UUID.randomUUID().toString();
        byte[] request = (id + "\n" + command).getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(request, request.length));
        LOG.info("Передано: " + command);
        ByteArrayOutputStream content = new ByteArrayOutputStream();
        int expected = 0;
        int total = -1;
        int status = -1;
        long deadline = System.nanoTime() + 4_000_000_000L;
        while (true) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) throw new SocketTimeoutException("Истекло время ожидания ответа");
            socket.setSoTimeout(Math.max(1, (int) (remaining / 1_000_000)));
            DatagramPacket packet = new DatagramPacket(new byte[1200], 1200);
            socket.receive(packet);
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(
                    packet.getData(), packet.getOffset(), packet.getLength()));
            if (!id.equals(in.readUTF())) continue;
            int currentStatus = in.readUnsignedByte();
            int sequence = in.readInt();
            int currentTotal = in.readInt();
            if (currentStatus > 2 || currentTotal < 1 || sequence < 0 || sequence >= currentTotal
                    || sequence > expected) continue;
            if (total != -1 && (total != currentTotal || status != currentStatus)) continue;
            total = currentTotal;
            status = currentStatus;
            if (sequence == expected) {
                byte[] part = new byte[in.available()];
                in.readFully(part);
                content.write(part);
                expected++;
                deadline = System.nanoTime() + 4_000_000_000L;
            }
            byte[] ack = ("ACK " + id + " " + sequence).getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(ack, ack.length));
            if (expected == total) {
                String text = new String(content.toByteArray(), StandardCharsets.UTF_8);
                LOG.info("Принято: " + text.replace("\r", "\\r").replace("\n", "\\n"));
                return new Response(status, text);
            }
        }
    }

    static class Response {
        final int status;
        final String text;
        Response(int status, String text) { this.status = status; this.text = text; }
    }

    public static void main(String[] args) throws IOException {
        LOG.setUseParentHandlers(false);
        FileHandler handler = new FileHandler("client.log", true);
        handler.setEncoding("UTF-8");
        handler.setFormatter(new SimpleFormatter());
        LOG.addHandler(handler);
        SwingUtilities.invokeLater(() -> {
            try {
                new UDPClient();
            } catch (IOException ex) {
                LOG.severe("Не удалось запустить клиент: " + ex.getMessage());
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                handler.close();
            }
        });
    }
}
```

## Серверная часть

```java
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
```

# Запуск программы

Требуется установленный JDK 8 или новее и графическая среда для окна клиента. Компиляция и работа проверены на JDK 17.

В папке с исходными файлами создать текстовый файл `fname.txt` в кодировке UTF-8. Например:

```text
Проверка передачи текстового файла по UDP.
Вариант 9.
```

В обоих терминалах перейти в папку с исходными файлами. Выполнить компиляцию:

```bash
javac -encoding UTF-8 UDPClient.java UDPServer.java
```

В первом терминале запустить сервер:

```bash
java UDPServer
```

Во втором терминале запустить клиент:

```bash
java UDPClient
```

В окне клиента установить курсор в поле ввода, ввести `load fname.txt` и нажать PgDn. На клавиатуре Mac без отдельной клавиши PgDn используется Fn + стрелка вниз. Содержимое файла появится в области ответа.

Для проверки отсутствующего файла ввести `load missing.txt` и нажать PgDn. Клиент выведет сообщение об отсутствии или недоступности файла и завершит сеанс. Сервер продолжит работу. Для выхода из клиента закрыть окно, для остановки сервера нажать Ctrl+C в его терминале.

# Проверка работы

| Проверка | Результат |
| --- | --- |
| Компиляция `UDPClient.java` и `UDPServer.java` на JDK 17 | Оба файла скомпилированы без ошибок. |
| Загрузка существующего файла UTF-8 | Полученное содержимое совпало с исходным, включая кириллицу и переводы строк. |
| Загрузка большого файла | Файл передан несколькими дейтаграммами и собран без изменения содержимого. |
| Загрузка пустого файла | Получен успешный ответ с пустым содержимым. |
| Неверная команда | Получен статус 1 с подсказкой по команде `load`. |
| Отсутствующий файл | Получен статус 2 с сообщением о завершении сеанса. |
| Новый запрос после ответа об отсутствии файла | Сервер продолжил обслуживать запросы. |
| Оконный клиент и действие PgDn | Действие отправки вызвано через привязку PgDn; ответ отображён в окне. |
| Журнал клиента | Проверены автоматическое создание `client.log`, записи начала и окончания сеанса, команды и ответа. |
| Журнал сервера | Проверены автоматическое создание `server.log`, время событий, запросы и ответы. |

Подтверждения и повторы реализованы на уровне приложения, поскольку UDP сам по себе не гарантирует доставку. Проверки выполнены локально; поведение при искусственной потере пакетов отдельно не проверялось.

# Вывод

Разработаны UDP-клиент и UDP-сервер на Java для варианта 9. Сервер передаёт содержимое текстового файла по команде `load`, а при отсутствии файла уведомляет клиента о завершении сеанса. Клиент автоматически использует адрес `127.0.0.1` и порт `666`, отправляет команду по PgDn и ведёт журнал событий. Реализованы передача файла частями, подтверждение получения частей, повторная отправка и обработка ошибок обмена.

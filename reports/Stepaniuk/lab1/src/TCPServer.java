import java.io.*;
import java.net.*;

// TCP-сервер, вариант 10, задание 3:
// каждые 10 символов -> сумма ASCII -> ответ клиенту
public class TCPServer {
    public static final int PORT = 6666;

    public static void main(String[] args) {
        try {
            // слушаем порт
            ServerSocket ss = new ServerSocket(PORT);
            System.out.println("TCP-сервер запущен, порт " + PORT);
            System.out.println("Подключение: telnet 127.0.0.1 " + PORT);

            while (true) {
                // ждём клиента и отдаём его в отдельный поток
                Socket s = ss.accept();
                System.out.println("Подключился клиент: " + s.getInetAddress().getHostAddress());
                new ClientThread(s).start();
            }
        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
        }
    }
}

class ClientThread extends Thread {
    private Socket socket;

    public ClientThread(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try {
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            String hello = "Привет, студент!\r\nКаждые 10 символов — контрольная сумма ASCII.\r\n";
            out.write(hello.getBytes());
            out.flush();

            int[] buf = new int[10];
            int n = 0;
            int b;

            // читаем поток побайтно
            while ((b = in.read()) != -1) {
                buf[n] = b;
                n++;

                if (n == 10) {
                    // набрали 10 символов — считаем сумму
                    int sum = 0;
                    for (int i = 0; i < 10; i++) {
                        sum = sum + buf[i];
                    }

                    String ans = "Контрольная сумма: " + sum + "\r\n";
                    out.write(ans.getBytes());
                    out.flush();

                    System.out.println("Отправлена сумма: " + sum);
                    n = 0;
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка обмена: " + e.getMessage());
        } finally {
            try {
                socket.close();
                System.out.println("Клиент отключился");
            } catch (IOException e) {
                System.out.println("Не удалось закрыть сокет");
            }
        }
    }
}

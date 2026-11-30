import java.io.*;
import java.net.*;

public class TcpServer {
    private static final int PORT = 8080;
    private static final int CHUNK_SIZE = 10;

    public static void main(String[] args) {
        System.out.println("TCP СЕРВЕР (ЗАДАНИЕ 3)");
        System.out.println("Запущен на порту " + PORT + ". Ожидание клиента...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                try (Socket clientSocket = serverSocket.accept()) {
                    System.out.println("Подключился клиент: " + clientSocket.getInetAddress() + ":" + clientSocket.getPort());
                    
                    BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), "UTF-8"));
                    PrintWriter out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), "UTF-8"), true);

                    StringBuilder accumulatedData = new StringBuilder();
                    int ch;

                    // Чтение данных посимвольно для точного отслеживания блоков по 10 символов
                    while ((ch = in.read()) != -1) {
                        accumulatedData.append((char) ch);

                        // Обработка, как только набралось 10 символов
                        while (accumulatedData.length() >= CHUNK_SIZE) {
                            String chunk = accumulatedData.substring(0, CHUNK_SIZE);
                            accumulatedData.delete(0, CHUNK_SIZE); 

                            // Подсчет контрольной суммы ASCII
                            int checksum = 0;
                            for (int i = 0; i < chunk.length(); i++) {
                                checksum += chunk.charAt(i);
                            }

                            System.out.println("Принята цепочка: '" + chunk + "' -> Сумма ASCII: " + checksum);
                            
                            // Отправка результата клиенту
                            out.println("Checksum: " + checksum);
                        }
                    }
                    System.out.println("Клиент отключился.");
                } catch (IOException e) {
                    System.err.println("Ошибка соединения: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Не удалось запустить сервер: " + e.getMessage());
        }
    }
}

import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class UdpServer {
    private static final int PORT = 6666;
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

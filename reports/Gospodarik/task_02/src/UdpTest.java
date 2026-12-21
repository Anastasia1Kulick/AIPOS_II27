import java.nio.file.*;
import javax.swing.*;
import java.awt.event.*;
import java.io.*;

public class UdpTest {
    // Запускается при работающем сервере из той же папки.
    static void check(UdpClient client, String line, String expected) {
        try {
            String actual = client.send(line);
            System.out.println(line + " -> " + actual);
            if (!actual.equals(expected)) throw new AssertionError(actual);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void main(String[] args) throws Exception {
        Path file = Path.of("demo.txt");
        if (Files.exists(file)) throw new IOException("demo.txt уже существует");
        try (UdpClient client = new UdpClient()) {
            // Вызываем действие, назначенное PgDn в поле ввода Swing.
            JTextArea input = new JTextArea("save demo.txt");
            UdpClient.bind(input, () -> check(client, input.getText(), "READY demo.txt"));
            Object key = input.getInputMap().get(KeyStroke.getKeyStroke("PAGE_DOWN"));
            input.getActionMap().get(key).actionPerformed(
                new ActionEvent(input, ActionEvent.ACTION_PERFORMED, "send"));
            check(client, "Брест, ", "OK");
            check(client, "ИИ-27#en", "OK");
            check(client, "d##хвост#end##", "SAVED demo.txt");
            check(client, UdpClient.STOP, "BYE");
        }
        try (UdpClient second = new UdpClient()) {
            check(second, "save demo.txt", "ERROR Файл уже существует");
        }
        String text = Files.readString(file);
        if (!text.equals("Брест, ИИ-27")) throw new AssertionError(text);
        System.out.println("PASS demo.txt = " + text);
    }
}

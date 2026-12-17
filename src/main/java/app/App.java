package app;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class App {
    public static String greet(String name){
        if (name == null) {
            throw new IllegalArgumentException("Имя не должно быть null");
        }
        
        return "Привет, %s!".formatted(name);
    }

    public static void main(String[] args) {
        Properties props = new Properties();
        try (InputStream in = App.class.getClassLoader().getResourceAsStream("app.properties")) {
            if (in == null) {
                throw new IllegalStateException("Файл app.properties не найден в resources");
            }

            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));

        }
        catch (IOException e){
            throw new RuntimeException("Ошибка при чтении app.properties", e);
        }

        String name = props.getProperty("student.name", "Anonym");

        System.out.println(App.greet(name));
    }
}

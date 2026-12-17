package app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AppTest {
    @Test
    void greetShouldReturnGreetingForRegularName() {
        assertEquals("Привет, Игорь!", App.greet("Игорь"));
    }

    @Test
    void greetShouldHandleEmptyString() {
        assertEquals("Привет, !", App.greet(""));
    }

    @Test
    void greetShouldThrowExceptionWhenNameIsNull() {
        assertThrows(IllegalArgumentException.class, () -> App.greet(null));
    }
}

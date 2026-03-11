package emulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScrollbackTest {

    @Test
    void addLine() {
    }

    @Test
    void shouldClearScrollback() {
        Scrollback scrollback = new Scrollback(5, 10);
        scrollback.addLine(new CharacterCell[5]);
        scrollback.addLine(new CharacterCell[5]);

        scrollback.clear();

        assertEquals(0, scrollback.rows.size());
    }
}
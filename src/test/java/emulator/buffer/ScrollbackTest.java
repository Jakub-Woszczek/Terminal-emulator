package emulator.buffer;

import emulator.cell.CellAttributes;
import emulator.cell.CharacterCell;
import emulator.cell.StyleFlag;
import emulator.cell.TerminalColour;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScrollbackTest {

    private Scrollback scrollback(int width, int maxSize) {
        return new Scrollback(width, maxSize);
    }
    private CharacterCell[] rowOf(String text) {
        CharacterCell[] row = new CharacterCell[text.length()];
        for (int i = 0; i < text.length(); i++) {
            row[i] = new CharacterCell(text.charAt(i), TerminalColour.WHITE, TerminalColour.BLACK, StyleFlag.CASUAL);
        }
        return row;
    }

    @Test
    void addLine() {
        Scrollback scrollback = scrollback(5, 3);

        scrollback.addLine(rowOf("AAAAA"));
        scrollback.addLine(rowOf("BBBBB"));
        scrollback.addLine(rowOf("CCCCC"));
        scrollback.addLine(rowOf("DDDDD")); // should evict AAAAA

        assertEquals(3, scrollback.rows.size());
        assertEquals('B', scrollback.rows.get(0)[0].getCharacter()); // AAAAA evicted
        assertEquals('D', scrollback.rows.get(2)[0].getCharacter()); // DDDDD is last
    }

    @Test
    void shouldClearScrollback() {
        Scrollback scrollback = new Scrollback(5, 10);
        scrollback.addLine(new CharacterCell[5]);
        scrollback.addLine(new CharacterCell[5]);

        scrollback.clear();

        assertEquals(0, scrollback.rows.size());
    }

    @Test
    void shouldGetChar_FromScrollback() {
        Scrollback scrollback = scrollback(5, 10);
        scrollback.addLine(rowOf("ABCDE"));

        assertEquals('A', scrollback.getChar(0, 0));
        assertEquals('E', scrollback.getChar(0, 4));
    }

    @Test
    void shouldGetAttributes_FromScrollback() {
        Scrollback scrollback = scrollback(5, 10);
        CharacterCell[] row = new CharacterCell[5];
        for (int i = 0; i < 5; i++) row[i] = new CharacterCell(' ', TerminalColour.WHITE, TerminalColour.BLACK, StyleFlag.CASUAL);
        scrollback.addLine(row);

        CellAttributes attrs = scrollback.getAttributes(0, 0);
        assertEquals(TerminalColour.WHITE, attrs.getForegroundColour());
        assertEquals(TerminalColour.BLACK, attrs.getBackgroundColour());
        assertEquals(StyleFlag.CASUAL, attrs.getStyleFlag());
    }

    @Test
    void shouldGetLine_FromScrollback() {
        Scrollback scrollback = scrollback(5, 10);
        scrollback.addLine(rowOf("ABCDE"));

        assertEquals("ABCDE", scrollback.getLine(0));
    }

    @Test
    void shouldGetAsString_FromScrollback() {
        Scrollback scrollback = scrollback(5, 10);
        scrollback.addLine(rowOf("ABCDE"));
        scrollback.addLine(rowOf("FGHIJ"));

        assertEquals("ABCDE\nFGHIJ\n", scrollback.getAsString());
    }
}
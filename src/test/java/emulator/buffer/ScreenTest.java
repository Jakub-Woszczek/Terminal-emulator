package emulator.buffer;

import emulator.cell.CellAttributes;
import emulator.cell.CharacterCell;
import emulator.cell.StyleFlag;
import emulator.cell.TerminalColour;
import emulator.cursor.CursorOutOfBoundsException;
import emulator.cursor.Position;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScreenTest {

    private Screen screen(int width, int height) {
        return new Screen(width, height, TerminalColour.WHITE, TerminalColour.BLACK, StyleFlag.CASUAL);
    }

    private void writeText(Screen screen, String text) {
        for (char c : text.toCharArray()) screen.writeChar(c);
    }

    @Test
    void shouldUpdateAttributes_WhenSet() {
        Screen screen = screen(80, 24);

        screen.setAttributes(TerminalColour.RED, TerminalColour.BLUE, StyleFlag.BOLD);

        CellAttributes attrs = screen.getCurrentAttributes();
        assertEquals(TerminalColour.RED, attrs.getForegroundColour());
        assertEquals(TerminalColour.BLUE, attrs.getBackgroundColour());
        assertEquals(StyleFlag.BOLD, attrs.getStyleFlag());
    }

    @Test
    void shouldFillCurrentLine_WithGivenCharacter() {
        Screen screen = screen(5, 3);
        screen.setCursorPosition(1, 2); // cursor in middle of row 1

        screen.fillLine('-');

        assertEquals(1,screen.getCursorPosition().getRow()); // Cursor check
        assertEquals('-', screen.rows.get(1)[0].getCharacter()); // first
        assertEquals('-', screen.rows.get(1)[4].getCharacter()); // last
    }

    // ScreenTest
    @Test
    void shouldClearScreen_AndResetCursor() {
        Screen screen = screen(5, 3);
        writeText(screen,"AAAAA");
        screen.setCursorPosition(2, 3);

        screen.clear();

        assertEquals(' ', screen.rows.get(0)[0].getCharacter());
        assertEquals(' ', screen.rows.get(2)[4].getCharacter());
        assertEquals(0, screen.getCursorPosition().getRow());
        assertEquals(0, screen.getCursorPosition().getCol());
    }

    @Test
    void shouldKeepCorrectSize_AfterClear() {
        Screen screen = screen(5, 3);

        screen.clear();

        assertEquals(3, screen.rows.size());
        assertEquals(5, screen.rows.getFirst().length);
    }

    @Test
    void shouldOverwriteExistingContent_WhenFillingLine() {
        Screen screen = screen(5, 3);
        writeText(screen,"AAAAA"); // writes to row 0
        screen.setCursorPosition(0, 0);

        screen.fillLine('-');

        assertEquals('-', screen.rows.getFirst()[0].getCharacter());
        assertEquals('-', screen.rows.getFirst()[4].getCharacter());
    }

    @Test
    void shouldHaveCorrectSize_WhenInitialized() {
        Screen screen = screen(80, 24);

        assertEquals(24, screen.rows.size());
        assertEquals(80, screen.rows.getFirst().length);
    }

    @Test
    void shouldReturnOrigin_WhenInitialized() {
        Screen screen = screen(80, 24);

        Position pos = screen.getCursorPosition();

        assertEquals(0, pos.getRow(), "Initial row should be 0");
        assertEquals(0, pos.getCol(), "Initial column should be 0");
    }

    @Test
    void shouldUpdatePosition_WhenMovingToValidCoordinates() {
        Screen screen = screen(80, 24);

        screen.setCursorPosition(10, 20);

        assertEquals(10, screen.getCursorPosition().getRow());
        assertEquals(20, screen.getCursorPosition().getCol());
    }

    @Test
    void shouldThrowException_WhenMovingOutOfBounds() {
        Screen screen = screen(80, 24);

        assertThrows(CursorOutOfBoundsException.class, () -> screen.setCursorPosition(25, 81));
        assertThrows(CursorOutOfBoundsException.class, () -> screen.setCursorPosition(25, 70));
        assertThrows(CursorOutOfBoundsException.class, () -> screen.setCursorPosition(24, 81));
        assertThrows(CursorOutOfBoundsException.class, () -> screen.setCursorPosition(-1, 7));
    }

    @Test
    void shouldKeepOldPosition_WhenNewPositionIsIncorrect() {
        Screen screen = screen(80, 24);
        screen.setCursorPosition(5, 5);

        try { screen.setCursorPosition(-1, -1); } catch (CursorOutOfBoundsException _) {}

        assertEquals(5, screen.getCursorPosition().getRow());
        assertEquals(5, screen.getCursorPosition().getCol());
    }

    @Test
    void shouldWriteText_AtCursorPosition() {
        Screen screen = screen(80, 24);

        writeText(screen,"Hi");

        assertEquals('H', screen.rows.getFirst()[0].getCharacter());
        assertEquals('i', screen.rows.getFirst()[1].getCharacter());
    }

    @Test
    void shouldMoveCursor_AfterWritingText() {
        Screen screen = screen(80, 24);

        writeText(screen,"Hi");

        assertEquals(0, screen.getCursorPosition().getRow());
        assertEquals(2, screen.getCursorPosition().getCol());
    }

    @Test
    void shouldWrapToNextLine_WhenReachingEndOfRow() {
        Screen screen = screen(5, 24);

        writeText(screen, "AAAAA");

        assertEquals(1, screen.getCursorPosition().getRow());
        assertEquals(0, screen.getCursorPosition().getCol());
    }

    @Test
    void shouldScrollScreen_WhenWritingBeyondLastRow() {
        Screen screen = screen(5, 3);

        writeText(screen, "AAAAA");
        writeText(screen, "BBBBB");
        writeText(screen, "CCCCC");

        assertEquals('B', screen.getChar(0, 0));
        assertEquals('C', screen.getChar(1, 0));
        assertEquals(' ', screen.getChar(2, 0));
    }

    @Test
    void shouldOverwriteExistingContent_WhenWritingAtSamePosition() {
        Screen screen = screen(80, 24);

        writeText(screen, "AAA");
        screen.setCursorPosition(0, 0);
        screen.writeChar('B');

        assertEquals('B', screen.getChar(0, 0));
        assertEquals('A', screen.getChar(0, 1));
    }

    @Test
    void shouldKeepCursorOnLastRow_AfterScroll() {
        Screen screen = screen(5, 3);

        writeText(screen, "AAAAABBBBBCCCCC");

        assertEquals(2, screen.getCursorPosition().getRow());
    }

    @Test
    void shouldReturnEvictedRow_WhenScrolling() {
        Screen screen1 = screen(5, 3);
        Screen screen2 = screen(5, 1);

        writeText(screen1, "AAAAABBBBBCCCC");
        CharacterCell[] evicted1 = screen1.writeChar('C');
        writeText(screen2, "ABCD");
        CharacterCell[] evicted2 = screen2.writeChar('E');

        assertNotNull(evicted1);
        assertEquals('A', evicted2[0].getCharacter());
        assertEquals('B', evicted2[1].getCharacter());
        assertEquals('C', evicted2[2].getCharacter());
        assertEquals('D', evicted2[3].getCharacter());
        assertEquals('E', evicted2[4].getCharacter());
    }

    @Test
    void shouldGetChar_FromScreen() {
        Screen screen = screen(5, 3);
        writeText(screen, "AB");

        assertEquals('A', screen.getChar(0, 0));
        assertEquals('B', screen.getChar(0, 1));
    }

    @Test
    void shouldGetAttributes_FromScreen() {
        Screen screen = screen(5, 3);
        screen.setAttributes(TerminalColour.RED, TerminalColour.BLUE, StyleFlag.BOLD);
        screen.writeChar('A');

        CellAttributes attrs = screen.getAttributes(0, 0);

        assertEquals(TerminalColour.RED, attrs.getForegroundColour());
        assertEquals(TerminalColour.BLUE, attrs.getBackgroundColour());
        assertEquals(StyleFlag.BOLD, attrs.getStyleFlag());
    }

    @Test
    void shouldGetLine_FromScreen() {
        Screen screen = screen(5, 3);
        writeText(screen, "ABCDE");

        assertEquals("ABCDE", screen.getLine(0));
    }

    @Test
    void shouldGetAsString_FromScreen() {
        Screen screen = screen(3, 3);
        writeText(screen, "ABC");
        screen.setCursorPosition(1, 0);
        writeText(screen, "DEF");

        assertEquals("ABC\nDEF\n   \n", screen.getAsString());
    }
}
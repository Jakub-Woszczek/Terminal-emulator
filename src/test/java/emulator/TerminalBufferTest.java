package emulator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TerminalBufferTest {

    @Test
    void shouldReturnOrigin_WhenInitialized() {
        TerminalBuffer buffer = new TerminalBuffer(80, 24, 100);

        Position pos = buffer.getCursorPosition();

        assertEquals(0, pos.getRow(), "Initial row should be 0");
        assertEquals(0, pos.getCol(), "Initial column should be 0");
    }

    @Test
    void shouldUpdatePosition_WhenMovingToValidCoordinates() {
        TerminalBuffer buffer = new TerminalBuffer(80, 24, 100);
        int targetRow = 10;
        int targetCol = 20;

        buffer.setCursorPosition(targetRow, targetCol);
        Position pos = buffer.getCursorPosition();

        assertEquals(targetRow, pos.getRow());
        assertEquals(targetCol, pos.getCol());
    }

    @Test
    void shouldThrowException_WhenMovingOutOfBounds() {
        TerminalBuffer buffer = new TerminalBuffer(80, 24, 100);

        assertThrows(CursorOutOfBoundsException.class, () -> {
            buffer.setCursorPosition(25, 81);
        }, "Setting cursor out of bounds should throw CursorOutOfBoundsException");
        assertThrows(CursorOutOfBoundsException.class, () -> {
            buffer.setCursorPosition(25, 70);
        }, "Setting cursor out of bounds should throw CursorOutOfBoundsException");
        assertThrows(CursorOutOfBoundsException.class, () -> {
            buffer.setCursorPosition(24, 81);
        }, "Setting cursor out of bounds should throw CursorOutOfBoundsException");
        assertThrows(CursorOutOfBoundsException.class, () -> {
            buffer.setCursorPosition(-1, 7);
        }, "Setting cursor out of bounds should throw CursorOutOfBoundsException");

    }

    @Test
    void shouldKeepOldPosition_WhenNewPositionIsIncorrect() {
        TerminalBuffer buffer = new TerminalBuffer(80, 24, 100);
        buffer.setCursorPosition(5, 5);

        try {
            buffer.setCursorPosition(-1, -1);
        } catch (CursorOutOfBoundsException _) {}

        Position pos = buffer.getCursorPosition();
        assertEquals(5, pos.getRow(), "Position should not have changed after failed update");
        assertEquals(5, pos.getCol(), "Position should not have changed after failed update");
    }

    @Test
    void shouldWriteText_AtCursorPosition() {
        TerminalBuffer buffer = new TerminalBuffer(80, 24, 100);

        buffer.writeText("Hi");

        assertEquals('H', buffer.screen.getFirst()[0].getCharacter());
        assertEquals('i', buffer.screen.getFirst()[1].getCharacter());
    }

    @Test
    void shouldMoveCursor_AfterWritingText() {
        TerminalBuffer buffer = new TerminalBuffer(80, 24, 100);

        buffer.writeText("Hi");

        assertEquals(0, buffer.getCursorPosition().getRow());
        assertEquals(2, buffer.getCursorPosition().getCol());
    }

    @Test
    void shouldWrapToNextLine_WhenReachingEndOfRow() {
        TerminalBuffer buffer = new TerminalBuffer(5, 24, 100);

        buffer.writeText("AAAAA"); // fills row 0 completely

        assertEquals(1, buffer.getCursorPosition().getRow());
        assertEquals(0, buffer.getCursorPosition().getCol());
    }

    @Test
    void shouldScrollScreen_WhenWritingBeyondLastRow() {
        TerminalBuffer buffer = new TerminalBuffer(5, 3, 100); // 3 rows, 5 cols

        buffer.writeText("AAAAA"); // row 0
        buffer.writeText("BBBBB"); // row 1
        buffer.writeText("CCCCC"); // row 2 - last row, should scroll

        // after scroll, row 0 should be B, row 1 C, row 2 empty
        assertEquals('B', buffer.screen.get(0)[0].getCharacter());
        assertEquals('C', buffer.screen.get(1)[0].getCharacter());
        assertEquals(' ', buffer.screen.get(2)[0].getCharacter());
    }

    @Test
    void shouldOverwriteExistingContent_WhenWritingAtSamePosition() {
        TerminalBuffer buffer = new TerminalBuffer(80, 24, 100);

        buffer.writeText("AAA");
        buffer.setCursorPosition(0, 0);
        buffer.writeText("B");

        assertEquals('B', buffer.screen.getFirst()[0].getCharacter());
        assertEquals('A', buffer.screen.getFirst()[1].getCharacter()); // untouched
    }

    @Test
    void shouldKeepCursorOnLastRow_AfterScroll() {
        TerminalBuffer buffer = new TerminalBuffer(5, 3, 100);

        buffer.writeText("AAAAABBBBBCCCCC");

        assertEquals(2, buffer.getCursorPosition().getRow()); // stays at last row
    }
}
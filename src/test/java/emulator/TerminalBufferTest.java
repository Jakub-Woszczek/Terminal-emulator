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
}
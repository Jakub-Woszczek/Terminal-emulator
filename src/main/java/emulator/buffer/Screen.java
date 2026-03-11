package emulator.buffer;

import emulator.cell.CellAttributes;
import emulator.cell.CharacterCell;
import emulator.cell.StyleFlag;
import emulator.cell.TerminalColour;
import emulator.cursor.CursorDirection;
import emulator.cursor.CursorOutOfBoundsException;
import emulator.cursor.Position;

import java.util.ArrayList;

public class Screen extends TextGrid {
    private final int height;
    private TerminalColour currentForegroundColour;
    private TerminalColour currentBackgroundColour;
    private StyleFlag currentStyleFlag;

    private int cursorRowPos;
    private int cursorColumnPos;

    public Screen(int width, int height, TerminalColour fg, TerminalColour bg, StyleFlag style) {
        this.width = width;
        this.height = height;
        this.currentForegroundColour = fg;
        this.currentBackgroundColour = bg;
        this.currentStyleFlag = style;
        this.cursorRowPos = 0;
        this.cursorColumnPos = 0;
        this.rows = new ArrayList<>();
        for (int i = 0; i < height; i++) {
            insertEmptyLine();
        }
    }

    public Position getCursorPosition() {
        return new Position(cursorRowPos, cursorColumnPos);
    }

    /**
    Sets cursor position. Represents user clicking at a specific buffer location.
    */
    public void setCursorPosition(int row, int col) {
        if (row < 0 || row >= height || col < 0 || col >= width) {
            throw new CursorOutOfBoundsException(
                    "Cursor at (" + row + "," + col + ") is outside bounds: " + width + "x" + height
            );
        }
        cursorRowPos = row;
        cursorColumnPos = col;
    }

    /**
    Moves cursor one cell in given direction. Represents arrow key movement.
     */
    public void moveCursor(CursorDirection direction) {
        switch (direction) {
            case UP    -> setCursorPosition(cursorRowPos - 1, cursorColumnPos);
            case DOWN  -> setCursorPosition(cursorRowPos + 1, cursorColumnPos);
            case LEFT  -> setCursorPosition(cursorRowPos, cursorColumnPos - 1);
            case RIGHT -> setCursorPosition(cursorRowPos, cursorColumnPos + 1);
        }
    }

    /**
     * Writes a character at cursor position and advances cursor.
     * Scrolls screen and returns evicted row when last line is full, otherwise returns null.
     */
    public CharacterCell[] writeChar(char c) {
        rows.get(cursorRowPos)[cursorColumnPos] = new CharacterCell(c, currentForegroundColour, currentBackgroundColour, currentStyleFlag);

        if (cursorColumnPos == width - 1) {
            if (cursorRowPos == height - 1) {
                CharacterCell[] evicted = rows.removeFirst();
                insertEmptyLine();
                cursorColumnPos = 0;
                return evicted;
            } else {
                cursorRowPos++;
            }
            cursorColumnPos = 0;
        } else {
            cursorColumnPos++;
        }
        return null;
    }

    /**
     * Inserts char at cursor position, shifting existing content right.
     * Existing content on the line from cursor onwards is preserved and appended after inserted text.
     * Combined text wraps to next line if needed.
     */
    public void insertText(String text) {
        int startRow = cursorRowPos;
        int startCol = cursorColumnPos;

        // Capture suffix
        StringBuilder s2 = new StringBuilder();
        CharacterCell[] currentRow = rows.get(startRow);
        for (int col = startCol; col < width; col++) {
            s2.append(currentRow[col].getCharacter());
        }
        for (int row = startRow + 1; row < height; row++) {
            for (int col = 0; col < width; col++) {
                s2.append(rows.get(row)[col].getCharacter());
            }
        }
        String suffix = s2.toString().stripTrailing();

        // Clear from cursor to end of screen
        for (int col = startCol; col < width; col++) {
            rows.get(startRow)[col] = new CharacterCell(' ', currentForegroundColour, currentBackgroundColour, currentStyleFlag);
        }
        for (int row = startRow + 1; row < height; row++) {
            for (int col = 0; col < width; col++) {
                rows.get(row)[col] = new CharacterCell(' ', currentForegroundColour, currentBackgroundColour, currentStyleFlag);
            }
        }

        int targetRow = startRow + (startCol + text.length()) / width;
        int targetCol = (startCol + text.length()) % width;

        // Write combined
        int evictions = 0;
        for (char c : (text + suffix).toCharArray()) {
            if (writeChar(c) != null) evictions++;
        }

        targetRow = Math.max(0, Math.min(targetRow - evictions, height - 1));
        setCursorPosition(targetRow, targetCol);
    }

    public void render() {
        for (int row = 0; row < height; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < width; col++) {
                if (row == cursorRowPos && col == cursorColumnPos) {
                    line.append('@'); // @ as cursor indicator
                } else {
                    line.append(getChar(row, col));
                }
            }
            System.out.println(line.toString());
        }

        System.out.println("Under cursor: '" + getChar(cursorRowPos, cursorColumnPos) + "'");
    }

    public void insertEmptyLine() {
        CharacterCell[] row = new CharacterCell[width];
        for (int col = 0; col < width; col++) {
            row[col] = new CharacterCell(' ', currentForegroundColour, currentBackgroundColour, currentStyleFlag);
        }
        rows.add(row);
    }

    public void setAttributes(TerminalColour fg, TerminalColour bg, StyleFlag style) {
        currentForegroundColour = fg;
        currentBackgroundColour = bg;
        currentStyleFlag = style;
    }

    public CellAttributes getCurrentAttributes() {
        return new CellAttributes(currentForegroundColour, currentBackgroundColour, currentStyleFlag);
    }

    public void fillLine(char c) {
        for  (int col = 0; col < width; col++) {
            rows.get(cursorRowPos)[col] = new CharacterCell(c, currentForegroundColour, currentBackgroundColour, currentStyleFlag);
        }
    }

    public void clear() {
        rows.clear();
        for (int i = 0; i < height; i++) {
            insertEmptyLine();
        }
        cursorRowPos = 0;
        cursorColumnPos = 0;
    }
}
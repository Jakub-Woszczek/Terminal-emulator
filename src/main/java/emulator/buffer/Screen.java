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

    public void setCursorPosition(int row, int col) {
        /*
        Sets cursor position. Represents user clicking at a specific buffer location.
         */
        if (row < 0 || row >= height || col < 0 || col >= width) {
            throw new CursorOutOfBoundsException(
                    "Cursor at (" + row + "," + col + ") is outside bounds: " + width + "x" + height
            );
        }
        cursorRowPos = row;
        cursorColumnPos = col;
    }

    public void moveCursor(CursorDirection direction) {
        /*
        Moves cursor one cell in given direction. Represents arrow key movement.
         */
        switch (direction) {
            case UP    -> setCursorPosition(cursorRowPos - 1, cursorColumnPos);
            case DOWN  -> setCursorPosition(cursorRowPos + 1, cursorColumnPos);
            case LEFT  -> setCursorPosition(cursorRowPos, cursorColumnPos - 1);
            case RIGHT -> setCursorPosition(cursorRowPos, cursorColumnPos + 1);
        }
    }

    public void writeText(String text) {
        /*
        Represents user pasting line of text.
         */
        for (char c : text.toCharArray()) writeChar(c);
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

    public void render() {
        for (int row = 0; row < height; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < width; col++) {
                if (row == cursorRowPos && col == cursorColumnPos) {
                    line.append('@'); // @ as cursor indicator
                } else {
                    line.append(rows.get(row)[col].getCharacter());
                }
            }
            System.out.println(line.toString());
        }

        System.out.println("Under cursor: '" + rows.get(cursorRowPos)[cursorColumnPos].getCharacter() + "'");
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
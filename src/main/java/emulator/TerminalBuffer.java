package emulator;

import java.util.ArrayList;
import java.util.Arrays;

public class TerminalBuffer {
    Integer screenWidth;
    Integer screenHeight;
    Integer scrollbackSize;
    TerminalColour currentForegroundColour;
    TerminalColour currentBackgroundColour;
    StyleFlag currentStyleFlag;
    ArrayList<CharacterCell[]> screen;

    Integer cursorColumnPos;
    Integer cursorRowPos;

    public TerminalBuffer(int initialWidth, int initialHeight, int initialMaxScrollbackSize) {
        this.screenWidth = initialWidth;
        this.screenHeight = initialHeight;
        this.scrollbackSize = initialMaxScrollbackSize;

        this.cursorColumnPos = 0;
        this.cursorRowPos = 0;

        //Default terminal style settings
        this.currentBackgroundColour = TerminalColour.BLACK;
        this.currentForegroundColour = TerminalColour.WHITE;
        this.currentStyleFlag = StyleFlag.CASUAL;

        // Screen setup
        this.screen = new ArrayList<>();
        for (int rowIndex = 0; rowIndex < this.screenHeight; rowIndex++) {
            this.screen.add(createEmptyRow());
        }
    }

    public void render() {
        for (int row = 0; row < screenHeight; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < screenWidth; col++) {
                if (row == cursorRowPos && col == cursorColumnPos) {
                    line.append('@'); // @ as cursor indicator
                } else {
                    line.append(screen.get(row)[col].getCharacter());
                }
            }
            System.out.println(line.toString());
        }

        System.out.println("Under cursor: '" + screen.get(cursorRowPos)[cursorColumnPos].getCharacter() + "'");
    }

    public Position getCursorPosition() {
        return new Position(cursorRowPos, cursorColumnPos);
    }

    public void setCursorPosition(int row, int col) {
        /*
          Sets cursor position. Represents user clicking at a specific buffer location.
         */
        if (row < 0 || row >= screenHeight || col < 0 || col >= screenWidth) {
            throw new CursorOutOfBoundsException(
                    "Cursor at (" + row + "," + col + ") is outside bounds: " +
                            screenWidth + "x" + screenHeight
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
        for (char c : text.toCharArray()) {
            writeChar(c);
        }
    }

    public void writeChar(char c) {
        /*
        Represents user typing.
         */
        screen.get(cursorRowPos)[cursorColumnPos] = new CharacterCell(c, currentForegroundColour, currentBackgroundColour, currentStyleFlag);

        if (cursorColumnPos == screenWidth - 1) {
            if (cursorRowPos == screenHeight - 1) {
                screen.removeFirst();
                screen.add(createEmptyRow());
            } else {
                cursorRowPos++;
            }
            cursorColumnPos = 0;
        } else {
            cursorColumnPos++;
        }
    }

    private CharacterCell[] createEmptyRow() {
        CharacterCell[] row = new CharacterCell[screenWidth];
        for (int col = 0; col < screenWidth; col++) {
            row[col] = new CharacterCell(' ', currentForegroundColour, currentBackgroundColour, currentStyleFlag);
        }
        return row;
    }
}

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
        if (row < 0 || row >= screenHeight || col < 0 || col >= screenWidth) {
            throw new CursorOutOfBoundsException(
                    "Cursor at (" + row + "," + col + ") is outside bounds: " +
                            screenWidth + "x" + screenHeight
            );
        }
        cursorRowPos = row;
        cursorColumnPos = col;
    }

    public void writeText(String text) {
        for (char c : text.toCharArray()) {
            // add char where cursor is
            CharacterCell cell = new CharacterCell(c,currentForegroundColour,currentBackgroundColour,currentStyleFlag);
            screen.get(cursorRowPos)[cursorColumnPos] = cell;

            // Handling cursor to next line, (cursor is at the end of row)
            if (cursorColumnPos == screenWidth - 1) {
                if (cursorRowPos == screenHeight - 1) {
                    // Removing last line and adding new one
                    CharacterCell[] removedRow;
                    removedRow = screen.removeFirst();
                    System.out.println("Removed row: " + Arrays.toString(removedRow));
                    screen.add(createEmptyRow());
                } else {
                    // Executes when moving row downward, when adding row - row stays the same
                    cursorRowPos++;
                }
                cursorColumnPos = 0;

            } else {
                cursorColumnPos++;
            }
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

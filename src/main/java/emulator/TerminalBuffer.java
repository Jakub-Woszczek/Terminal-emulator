package emulator;

public class TerminalBuffer {
    Integer screenWidth;
    Integer screenHeight;
    Integer scrollbackSize;
    TerminalColour currentForegroundColour;
    TerminalColour currentBackgroundColour;
    StyleFlag currentStyleFlag;
    CharacterCell[][] screen;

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
        this.screen = new CharacterCell[this.screenHeight][this.screenWidth];
        for (int row = 0; row < this.screenHeight; row++) {
            for (int col = 0; col < this.screenWidth; col++) {
                screen[row][col] = new CharacterCell(' ',currentForegroundColour,currentBackgroundColour,currentStyleFlag);
            }
        }
    }

    public void render() {
        for (int row = 0; row < screenHeight; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < screenWidth; col++) {
                if (row == cursorRowPos && col == cursorColumnPos) {
                    line.append('@'); // @ as cursor indicator
                } else {
                    line.append(screen[row][col].getCharacter());
                }
            }
            System.out.println(line.toString());
        }

        System.out.println("Under cursor: '" + screen[cursorRowPos][cursorColumnPos].getCharacter() + "'");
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
            screen[cursorRowPos][cursorColumnPos] = cell;

            // Handling cursor to next line, (cursor is at the end of row)
            if (cursorColumnPos == screenWidth - 1) {
                if (cursorRowPos == screenHeight - 1) {
                    // Case when i need to add new line (store prev one, i need to change screen data structure)
                    continue;
                } else {
                    cursorColumnPos = 0;
                    cursorRowPos++;
                }
            } else {
                cursorColumnPos++;
            }
        }
    }
}

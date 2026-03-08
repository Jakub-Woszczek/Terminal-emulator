package emulator;

public class TerminalBuffer {
    Integer screenWidth;
    Integer screenHeight;
    Integer scrollbackSize;
    TerminalColour currentForegroundColour;
    TerminalColour currentBackgroundColour;
    StyleFlag currentStyleFlag;

    public TerminalBuffer(int initialWidth, int initialHeight, int initialMaxScrollbackSize) {
        this.screenWidth = initialWidth;
        this.screenHeight = initialHeight;
        this.scrollbackSize = initialMaxScrollbackSize;

        //Default terminal style settings
        this.currentBackgroundColour = TerminalColour.BLACK;
        this.currentForegroundColour = TerminalColour.WHITE;
        this.currentStyleFlag = StyleFlag.CASUAL;

        // Screen setup
        CharacterCell[][] screen = new CharacterCell[this.screenHeight][this.screenWidth];
        for (int row = 0; row < this.screenHeight; row++) {
            for (int col = 0; col < this.screenWidth; col++) {
                screen[row][col] = new CharacterCell(' ',currentForegroundColour,currentBackgroundColour,currentStyleFlag);
            }
        }
    }
}

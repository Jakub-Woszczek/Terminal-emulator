package emulator.cell;

public class CharacterCell {
    private char character;
    private final TerminalColour foregroundColour;
    private final TerminalColour backgroundColour;
    private final StyleFlag styleFlag;

    public CharacterCell(char character, TerminalColour foregroundColour, TerminalColour backgroundColour, StyleFlag styleFlag) {
        this.character = character;
        this.foregroundColour = foregroundColour;
        this.backgroundColour = backgroundColour;
        this.styleFlag = styleFlag;
    }

    public char getCharacter() {
        return character;
    }

    public void setCharacter(char character) {
        this.character = character;
    }
    public TerminalColour getForegroundColour() {
        return foregroundColour;
    }
    public TerminalColour getBackgroundColour() {
        return backgroundColour;
    }
    public StyleFlag getStyleFlag() {
        return styleFlag;
    }
}

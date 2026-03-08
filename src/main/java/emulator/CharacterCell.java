package emulator;

public class CharacterCell {
    char character;
    TerminalColour foregroundColour;
    TerminalColour backgroundColour;
    StyleFlag styleFlag;

    public CharacterCell(char character, TerminalColour foregroundColour, TerminalColour backgroundColour, StyleFlag styleFlag) {
        this.character = character;
        this.foregroundColour = foregroundColour;
        this.backgroundColour = backgroundColour;
        this.styleFlag = styleFlag;
    }

}

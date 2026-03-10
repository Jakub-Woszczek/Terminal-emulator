package emulator;

public class CellAttributes {
    TerminalColour  foregroundColour;
    TerminalColour backgroundColour;
    StyleFlag styleFlag;

    public CellAttributes(TerminalColour foregroundColour, TerminalColour backgroundColour, StyleFlag styleFlag) {
        this.foregroundColour = foregroundColour;
        this.backgroundColour = backgroundColour;
        this.styleFlag = styleFlag;
    }
}

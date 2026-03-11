package emulator.cell;

public class CellAttributes {
    TerminalColour  foregroundColour;
    TerminalColour backgroundColour;
    StyleFlag styleFlag;

    public CellAttributes(TerminalColour foregroundColour, TerminalColour backgroundColour, StyleFlag styleFlag) {
        this.foregroundColour = foregroundColour;
        this.backgroundColour = backgroundColour;
        this.styleFlag = styleFlag;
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

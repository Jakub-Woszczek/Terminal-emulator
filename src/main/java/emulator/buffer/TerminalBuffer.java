package emulator.buffer;

import emulator.cell.CellAttributes;
import emulator.cell.CharacterCell;
import emulator.cell.StyleFlag;
import emulator.cell.TerminalColour;
import emulator.cursor.CursorDirection;
import emulator.cursor.Position;

public class TerminalBuffer {
    Screen screen;
    Scrollback scrollback;

    public TerminalBuffer(int initialWidth, int initialHeight, int initialMaxScrollbackSize) {
        this.screen = new Screen(initialWidth, initialHeight, TerminalColour.BLACK, TerminalColour.WHITE, StyleFlag.CASUAL);
        this.scrollback = new Scrollback(initialWidth, initialMaxScrollbackSize);
    }

    // --- Attributes ---
    public void setAttributes(TerminalColour fg, TerminalColour bg, StyleFlag style) {
        screen.setAttributes(fg, bg, style);
    }

    // --- Cursor ---
    public Position getCursorPosition()                  { return screen.getCursorPosition(); }
    public void setCursorPosition(int row, int col)      { screen.setCursorPosition(row, col); }
    public void moveCursor(CursorDirection direction)    { screen.moveCursor(direction); }

    // --- Editing: cursor dependent ---
    public void writeChar(char c) {
        CharacterCell[] evicted = screen.writeChar(c);
        if (evicted != null) scrollback.addLine(evicted);
    }
    public void writeText(String text)                   { for (char c : text.toCharArray()) writeChar(c); }
    public void fillLine(char c)                         { screen.fillLine( c); }
    public void insertText(String text)                  { screen.insertText(text); }

    // --- Editing: cursor independent ---
    public void insertEmptyLine()                        { screen.insertEmptyLine(); }
    public void clearScreen()                            { screen.clear(); }
    public void clearScreenAndScrollback()               { screen.clear(); scrollback.clear(); }

    // --- Content Access: Screen ---
    public char getChar(int row, int col)                { return screen.getChar(row, col); }
    public CellAttributes getAttributes(int row, int col){ return screen.getAttributes(row, col); }
    public String getLine(int row)                       { return screen.getLine(row); }
    public String getScreenAsString()                    { return screen.getAsString(); }

    // --- Content Access: Scrollback ---
    public char getCharFromScrollback(int row, int col)                 { return scrollback.getChar(row, col); }
    public CellAttributes getAttributesFromScrollback(int row, int col) { return scrollback.getAttributes(row, col); }
    public String getLineFromScrollback(int row)                        { return scrollback.getLine(row); }
    public String getScrollbackAsString()                               { return scrollback.getAsString(); }

    // --- Content Access: Combined ---
    public String getAllAsString() {
        return scrollback.getAsString() + screen.getAsString();
    }

    // --- Render ---
    public void render()                                 { screen.render(); }
}
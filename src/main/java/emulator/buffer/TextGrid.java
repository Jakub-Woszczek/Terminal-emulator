package emulator.buffer;

import emulator.cell.CellAttributes;
import emulator.cell.CharacterCell;

import java.util.ArrayList;

public class TextGrid {
    protected ArrayList<CharacterCell[]> rows;
    protected int width;

    public char getChar(int row, int col) {
        return rows.get(row)[col].getCharacter();
    }
    public CellAttributes getAttributes(int row, int col) {
        CharacterCell cell = rows.get(row)[col];
        return new CellAttributes(cell.getForegroundColour(), cell.getBackgroundColour(), cell.getStyleFlag());
    }
    public String getLine(int row) {
        StringBuilder line = new StringBuilder();
        for (CharacterCell cell : rows.get(row)) {
            line.append(cell.getCharacter());
        }
        return line.toString();
    }
    public String getAsString() {
        StringBuilder result = new StringBuilder();
        for (CharacterCell[] row : rows) {
            for (CharacterCell cell : row) {
                result.append(cell.getCharacter());
            }
            result.append('\n');
        }
        return result.toString();
    }
}

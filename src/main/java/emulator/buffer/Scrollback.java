package emulator.buffer;

import emulator.cell.CharacterCell;

import java.util.ArrayList;

public class Scrollback extends TextGrid {
    private final int maxSize;

    public Scrollback(int width, int maxSize) {
        this.width = width;
        this.maxSize = maxSize;
        this.rows = new ArrayList<>();
    }

    public void addLine(CharacterCell[] line) {
        if (rows.size() == maxSize) {
            rows.removeFirst();
        }
        rows.add(line);
    }

    public void clear() {
        rows.clear();
    }
}
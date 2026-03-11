package emulator;

import emulator.buffer.TerminalBuffer;

public class Main {
    public static void main(String[] args) {
        int screenWidth = 5;
        int screenHeight = 5;
        int scrollbackSize = 15;
        TerminalBuffer terminalBuffer = new TerminalBuffer(screenWidth,screenHeight,scrollbackSize);
        terminalBuffer.render();
        terminalBuffer.writeText("Hello World");
        terminalBuffer.render();
        terminalBuffer.writeText("Hello World");
        terminalBuffer.render();
        terminalBuffer.writeText("Hello World");
        terminalBuffer.render();
        terminalBuffer.writeText("Hello World");
        terminalBuffer.render();
        terminalBuffer.writeText("Hello World");
        terminalBuffer.render();
        terminalBuffer.writeText("Hello World");
        terminalBuffer.render();
        terminalBuffer.writeText("Hello World");
        terminalBuffer.render();
    }
}
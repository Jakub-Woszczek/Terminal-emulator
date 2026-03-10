package emulator;

public class Main {
    public static void main(String[] args) {
        int screenWidth = 15;
        int screenHeight = 15;
        int scrollbackSize = 15;
        TerminalBuffer terminalBuffer = new TerminalBuffer(screenWidth,screenHeight,scrollbackSize);
        terminalBuffer.render();
        terminalBuffer.writeText("Hello WorldHello WorldHello World");
        terminalBuffer.render();
    }
}
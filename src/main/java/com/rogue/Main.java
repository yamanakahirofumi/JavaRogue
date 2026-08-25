package com.rogue;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.rogue.engine.GameEngine;
import com.rogue.ui.InputHandler;
import com.rogue.ui.TerminalRenderer;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        DefaultTerminalFactory terminalFactory = new DefaultTerminalFactory();
        terminalFactory.setInitialTerminalSize(new TerminalSize(80, 24));

        try (Screen screen = terminalFactory.createScreen()) {
            screen.startScreen();
            screen.setCursorPosition(null); // Hide cursor

            GameEngine engine = new GameEngine();
            TerminalRenderer renderer = new TerminalRenderer(screen);
            InputHandler inputHandler = new InputHandler();

            renderer.render(engine);

            boolean running = true;
            while (running && !engine.isGameOver() && !engine.isGameWon()) {
                running = inputHandler.handleInput(screen, renderer, engine);
            }

            if (engine.isGameOver() || engine.isGameWon()) {
                // Pause before exit to let player read victory/death screen
                Thread.sleep(2000);
            }

            screen.stopScreen();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}

package com.rogue.ui;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.rogue.engine.GameEngine;

import java.io.IOException;

public class InputHandler {
    private enum UIState {
        GAMEPLAY,
        INVENTORY_EQUIP,
        INVENTORY_USE,
        INVENTORY_DROP,
        HELP
    }

    private UIState state = UIState.GAMEPLAY;

    public boolean handleInput(Screen screen, TerminalRenderer renderer, GameEngine engine) throws IOException {
        KeyStroke key = screen.readInput();
        if (key == null) return true;

        if (state == UIState.HELP) {
            state = UIState.GAMEPLAY;
            renderer.render(engine);
            return true;
        }

        if (state == UIState.INVENTORY_EQUIP || state == UIState.INVENTORY_USE || state == UIState.INVENTORY_DROP) {
            if (key.getKeyType() == KeyType.Escape) {
                state = UIState.GAMEPLAY;
                renderer.render(engine);
                return true;
            }

            Character c = key.getCharacter();
            if (c != null && c >= 'a' && c <= 'z') {
                int index = c - 'a';
                if (state == UIState.INVENTORY_EQUIP || state == UIState.INVENTORY_USE) {
                    engine.useItem(index);
                } else if (state == UIState.INVENTORY_DROP) {
                    engine.dropItem(index);
                }
                state = UIState.GAMEPLAY;
                renderer.render(engine);
                return true;
            }
        }

        // Gameplay state key bindings
        if (key.getKeyType() == KeyType.Escape) {
            return false; // Exit
        }

        if (key.getKeyType() == KeyType.ArrowUp) { engine.movePlayer(0, -1); }
        else if (key.getKeyType() == KeyType.ArrowDown) { engine.movePlayer(0, 1); }
        else if (key.getKeyType() == KeyType.ArrowLeft) { engine.movePlayer(-1, 0); }
        else if (key.getKeyType() == KeyType.ArrowRight) { engine.movePlayer(1, 0); }
        else {
            Character c = key.getCharacter();
            if (c != null) {
                switch (c) {
                    // Movement keys (vi-keys & diagonals)
                    case 'k' -> engine.movePlayer(0, -1);
                    case 'j' -> engine.movePlayer(0, 1);
                    case 'h' -> engine.movePlayer(-1, 0);
                    case 'l' -> engine.movePlayer(1, 0);
                    case 'y' -> engine.movePlayer(-1, -1);
                    case 'u' -> engine.movePlayer(1, -1);
                    case 'b' -> engine.movePlayer(-1, 1);
                    case 'n' -> engine.movePlayer(1, 1);

                    // Actions
                    case '.' -> engine.waitTurn();
                    case ',', 'g' -> engine.pickupItem();
                    case '>' -> engine.descendStairs();

                    // UI sub-screens
                    case 'i', 'w' -> {
                        state = UIState.INVENTORY_USE;
                        renderer.renderInventory(engine);
                        return true;
                    }
                    case 'q' -> {
                        state = UIState.INVENTORY_USE;
                        renderer.renderInventory(engine);
                        return true;
                    }
                    case 'd' -> {
                        state = UIState.INVENTORY_DROP;
                        renderer.renderInventory(engine);
                        return true;
                    }
                    case '?' -> {
                        state = UIState.HELP;
                        renderer.renderHelp();
                        return true;
                    }
                    case 'Q' -> {
                        return false; // Quit
                    }
                }
            }
        }

        renderer.render(engine);
        return true;
    }
}

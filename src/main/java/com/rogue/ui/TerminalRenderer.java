package com.rogue.ui;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.rogue.engine.GameEngine;
import com.rogue.model.*;

import java.io.IOException;

public class TerminalRenderer {
    private final Screen screen;

    public TerminalRenderer(Screen screen) {
        this.screen = screen;
    }

    public void render(GameEngine engine) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();

        // Top line: Message Log
        String lastMsg = engine.getLastMessage();
        tg.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);
        tg.putString(0, 0, truncateOrPad(lastMsg, 80));

        DungeonMap map = engine.getCurrentMap();
        Player player = engine.getPlayer();

        // Center 80x22: Dungeon Map & Entities
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Position pos = new Position(x, y);
                Tile tile = map.getTile(pos);

                int screenY = y + 1; // Row 1 to 22

                if (!tile.isDiscovered()) {
                    tg.setCharacter(x, screenY, ' ');
                    continue;
                }

                if (tile.isVisible()) {
                    // Visible entities priority: Player > Monster > Item > Tile
                    if (player.getPosition().equals(pos)) {
                        tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
                        tg.setCharacter(x, screenY, '@');
                    } else {
                        Monster monster = engine.getMonsterAt(pos);
                        if (monster != null) {
                            tg.setForegroundColor(TextColor.ANSI.RED_BRIGHT);
                            tg.setCharacter(x, screenY, monster.getSymbol());
                        } else {
                            Item item = engine.getItemAt(pos);
                            if (item != null) {
                                setItemColor(tg, item.getType());
                                tg.setCharacter(x, screenY, item.getSymbol());
                            } else {
                                setTileColor(tg, tile.getType());
                                tg.setCharacter(x, screenY, tile.getType().getSymbol());
                            }
                        }
                    }
                } else {
                    // Discovered but not currently visible (fog of war)
                    tg.setForegroundColor(TextColor.ANSI.BLACK_BRIGHT);
                    tg.setCharacter(x, screenY, tile.getType().getSymbol());
                }
            }
        }

        // Bottom row (row 23): Status line
        String status = String.format("Level: %d  Gold: %-4d  Hp: %d(%d)  Str: %d(%d)  Arm: %-2d  Exp: %d/%d  %s",
                engine.getDungeonDepth(),
                player.getGold(),
                player.getHp(), player.getMaxHp(),
                player.getStrength(), player.getMaxStrength(),
                player.getArmorClass(),
                player.getLevel(), player.getExp(),
                player.getHungerStatus());

        tg.setForegroundColor(TextColor.ANSI.CYAN);
        tg.putString(0, 23, truncateOrPad(status, 80));

        screen.refresh();
    }

    public void renderInventory(GameEngine engine) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);
        tg.putString(2, 1, "-- Inventory -- (Press key letter to select, or ESC to return)");

        Player player = engine.getPlayer();
        var inv = player.getInventory();

        if (inv.isEmpty()) {
            tg.putString(2, 3, "Your inventory is empty.");
        } else {
            for (int i = 0; i < inv.size(); i++) {
                char letter = (char) ('a' + i);
                Item item = inv.get(i);
                String tag = "";
                if (item == player.getEquippedWeapon()) tag += " [in hand]";
                if (item == player.getEquippedArmor()) tag += " [being worn]";

                tg.putString(2, 3 + i, String.format("%c) %s%s", letter, item.getDisplayName(), tag));
            }
        }

        screen.refresh();
    }

    public void renderHelp() throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.setForegroundColor(TextColor.ANSI.YELLOW);
        tg.putString(2, 1, "-- ROGUE COMMANDS --");

        String[] helpText = {
            "h, j, k, l / Arrows : Move West, South, North, East",
            "y, u, b, n        : Move Diagonally (NW, NE, SW, SE)",
            ".                 : Wait a turn",
            ", or g            : Pick up item",
            "i                 : View inventory",
            "w                 : Wield weapon / Wear armor",
            "q                 : Drink potion / Eat food",
            "d                 : Drop item",
            ">                 : Descend stairs",
            "?                 : Show this help screen",
            "Q                 : Quit game",
            "",
            "Press any key to return to game..."
        };

        for (int i = 0; i < helpText.length; i++) {
            tg.putString(2, 3 + i, helpText[i]);
        }

        screen.refresh();
    }

    private void setTileColor(TextGraphics tg, TileType type) {
        switch (type) {
            case WALL -> tg.setForegroundColor(TextColor.ANSI.WHITE);
            case FLOOR -> tg.setForegroundColor(TextColor.ANSI.BLACK_BRIGHT);
            case CORRIDOR -> tg.setForegroundColor(TextColor.ANSI.WHITE);
            case DOOR -> tg.setForegroundColor(TextColor.ANSI.YELLOW);
            case STAIRS_DOWN, STAIRS_UP -> tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            default -> tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        }
    }

    private void setItemColor(TextGraphics tg, ItemType type) {
        switch (type) {
            case GOLD -> tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            case POTION -> tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
            case SCROLL -> tg.setForegroundColor(TextColor.ANSI.BLUE_BRIGHT);
            case WEAPON, ARMOR -> tg.setForegroundColor(TextColor.ANSI.GREEN_BRIGHT);
            case FOOD -> tg.setForegroundColor(TextColor.ANSI.RED);
            case AMULET -> tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
        }
    }

    private String truncateOrPad(String str, int len) {
        if (str == null) str = "";
        if (str.length() > len) return str.substring(0, len);
        return String.format("%-" + len + "s", str);
    }
}

package com.rogue.engine;

import com.rogue.model.Item;
import com.rogue.model.ItemType;
import com.rogue.model.Player;

import java.util.List;

public class ItemSystem {
    public static final int MAX_INVENTORY_SIZE = 26; // a-z letters

    public String pickupItem(Player player, Item item) {
        if (item.getType() == ItemType.GOLD) {
            player.addGold(item.getValue());
            return String.format("You picked up %d gold pieces.", item.getValue());
        }

        if (player.getInventory().size() >= MAX_INVENTORY_SIZE) {
            return "Your pack is full.";
        }

        player.getInventory().add(item);
        item.setPosition(null);

        if (item.getType() == ItemType.AMULET) {
            player.setHasAmulet(true);
            return "You found the Amulet of Yendor! Now escape to the surface!";
        }

        return String.format("You picked up %s.", item.getDisplayName());
    }

    public String useItem(Player player, int inventoryIndex) {
        List<Item> inv = player.getInventory();
        if (inventoryIndex < 0 || inventoryIndex >= inv.size()) {
            return "Invalid item choice.";
        }

        Item item = inv.get(inventoryIndex);
        switch (item.getType()) {
            case WEAPON -> {
                player.setEquippedWeapon(item);
                return String.format("You wield the %s.", item.getDisplayName());
            }
            case ARMOR -> {
                player.setEquippedArmor(item);
                return String.format("You wear the %s.", item.getDisplayName());
            }
            case POTION -> {
                inv.remove(inventoryIndex);
                if (item.getName().toLowerCase().contains("heal")) {
                    int healAmount = 10 + (int)(Math.random() * 10);
                    player.setHp(player.getHp() + healAmount);
                    return String.format("You drink the %s. You feel better! (+%d HP)", item.getName(), healAmount);
                } else if (item.getName().toLowerCase().contains("strength")) {
                    player.setMaxStrength(player.getMaxStrength() + 1);
                    player.setStrength(player.getStrength() + 1);
                    return String.format("You drink the %s. You feel stronger!", item.getName());
                } else {
                    player.setHp(player.getHp() + 5);
                    return String.format("You drink the %s.", item.getName());
                }
            }
            case FOOD -> {
                inv.remove(inventoryIndex);
                player.setHunger(Math.min(1500, player.getHunger() + 600));
                return "Yum! That food was delicious.";
            }
            case SCROLL -> {
                inv.remove(inventoryIndex);
                return String.format("You read the %s. You feel enlightened.", item.getName());
            }
            default -> {
                return "You can't use that.";
            }
        }
    }

    public String dropItem(Player player, int inventoryIndex) {
        List<Item> inv = player.getInventory();
        if (inventoryIndex < 0 || inventoryIndex >= inv.size()) {
            return "Invalid item choice.";
        }

        Item item = inv.remove(inventoryIndex);
        if (item == player.getEquippedWeapon()) {
            player.setEquippedWeapon(null);
        }
        if (item == player.getEquippedArmor()) {
            player.setEquippedArmor(null);
        }

        item.setPosition(player.getPosition());
        return String.format("You dropped %s.", item.getDisplayName());
    }
}

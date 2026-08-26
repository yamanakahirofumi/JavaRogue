package com.rogue.engine;

import com.rogue.model.Item;
import com.rogue.model.ItemType;
import com.rogue.model.Player;
import com.rogue.model.Position;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ItemSystemTest {

    @Test
    public void testPickupAndUsePotion() {
        ItemSystem itemSystem = new ItemSystem();
        Player player = new Player(new Position(10, 10));
        player.setHp(5); // Injured

        Item healthPotion = new Item(ItemType.POTION, "Potion of Healing", 10, null);
        itemSystem.pickupItem(player, healthPotion);

        assertTrue(player.getInventory().contains(healthPotion));

        int invIndex = player.getInventory().indexOf(healthPotion);
        String msg = itemSystem.useItem(player, invIndex);

        assertTrue(msg.contains("drink"));
        assertTrue(player.getHp() > 5, "HP should be restored by potion");
        assertFalse(player.getInventory().contains(healthPotion), "Potion should be consumed after use");
    }

    @Test
    public void testEquipWeaponAndArmor() {
        ItemSystem itemSystem = new ItemSystem();
        Player player = new Player(new Position(10, 10));

        Item sword = new Item(ItemType.WEAPON, "Longsword", 4, null);
        itemSystem.pickupItem(player, sword);

        int invIndex = player.getInventory().indexOf(sword);
        itemSystem.useItem(player, invIndex);

        assertEquals(sword, player.getEquippedWeapon());
    }

    @Test
    public void testPickupGold() {
        ItemSystem itemSystem = new ItemSystem();
        Player player = new Player(new Position(10, 10));
        int initialGold = player.getGold();

        Item gold = new Item(ItemType.GOLD, "Gold", 45, player.getPosition());
        String msg = itemSystem.pickupItem(player, gold);

        assertEquals(initialGold + 45, player.getGold());
        assertTrue(msg.contains("45 gold"));
    }
}

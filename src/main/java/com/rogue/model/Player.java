package com.rogue.model;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private Position position;
    private int hp;
    private int maxHp;
    private int strength;
    private int maxStrength;
    private int armorClass; // Lower is better (10 = unarmored)
    private int level;
    private int exp;
    private int gold;
    private int hunger; // Hunger counter
    private final List<Item> inventory;
    private Item equippedWeapon;
    private Item equippedArmor;
    private boolean hasAmulet;

    public Player(Position position) {
        this.position = position;
        this.maxHp = 12;
        this.hp = 12;
        this.strength = 16;
        this.maxStrength = 16;
        this.armorClass = 8;
        this.level = 1;
        this.exp = 0;
        this.gold = 0;
        this.hunger = 1200;
        this.inventory = new ArrayList<>();
        this.hasAmulet = false;

        // Starting gear
        Item mace = new Item(ItemType.WEAPON, "Mace", 2, null);
        Item leather = new Item(ItemType.ARMOR, "Leather Armor", 3, null);
        inventory.add(mace);
        inventory.add(leather);
        inventory.add(new Item(ItemType.FOOD, "Ration of food", 0, null));
        this.equippedWeapon = mace;
        this.equippedArmor = leather;
    }

    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = Math.min(hp, maxHp); }

    public int getMaxHp() { return maxHp; }
    public void setMaxHp(int maxHp) { this.maxHp = maxHp; }

    public int getStrength() { return strength; }
    public void setStrength(int strength) { this.strength = Math.min(strength, maxStrength); }

    public int getMaxStrength() { return maxStrength; }
    public void setMaxStrength(int maxStrength) { this.maxStrength = maxStrength; }

    public int getArmorClass() {
        int ac = armorClass;
        if (equippedArmor != null) {
            ac -= equippedArmor.getValue();
        }
        return ac;
    }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public int getExp() { return exp; }
    public void addExp(int amount) {
        this.exp += amount;
        int expNeeded = level * 10;
        if (this.exp >= expNeeded) {
            this.level++;
            int hpGain = 4 + (int)(Math.random() * 6);
            this.maxHp += hpGain;
            this.hp += hpGain;
        }
    }

    public int getGold() { return gold; }
    public void addGold(int amount) { this.gold += amount; }

    public int getHunger() { return hunger; }
    public void setHunger(int hunger) { this.hunger = hunger; }
    public void decreaseHunger() {
        if (hunger > 0) hunger--;
    }

    public String getHungerStatus() {
        if (hunger <= 0) return "Faint";
        if (hunger < 150) return "Weak";
        if (hunger < 300) return "Hungry";
        return "";
    }

    public List<Item> getInventory() { return inventory; }

    public Item getEquippedWeapon() { return equippedWeapon; }
    public void setEquippedWeapon(Item weapon) { this.equippedWeapon = weapon; }

    public Item getEquippedArmor() { return equippedArmor; }
    public void setEquippedArmor(Item armor) { this.equippedArmor = armor; }

    public boolean hasAmulet() { return hasAmulet; }
    public void setHasAmulet(boolean hasAmulet) { this.hasAmulet = hasAmulet; }
}

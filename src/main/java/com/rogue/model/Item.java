package com.rogue.model;

public class Item {
    private final ItemType type;
    private final String name;
    private final char symbol;
    private int value; // Damage bonus, AC bonus, Gold amount, or heal amount
    private boolean identified;
    private Position position;

    public Item(ItemType type, String name, int value, Position position) {
        this.type = type;
        this.name = name;
        this.symbol = type.getSymbol();
        this.value = value;
        this.identified = true;
        this.position = position;
    }

    public ItemType getType() { return type; }
    public String getName() { return name; }
    public char getSymbol() { return symbol; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
    public boolean isIdentified() { return identified; }
    public void setIdentified(boolean identified) { this.identified = identified; }
    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }

    public String getDisplayName() {
        if (type == ItemType.GOLD) {
            return value + " gold pieces";
        }
        if (value > 0 && (type == ItemType.WEAPON || type == ItemType.ARMOR)) {
            return name + " (+" + value + ")";
        }
        return name;
    }
}

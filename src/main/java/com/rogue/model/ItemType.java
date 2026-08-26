package com.rogue.model;

public enum ItemType {
    WEAPON(')'),
    ARMOR(']'),
    POTION('!'),
    SCROLL('?'),
    FOOD(':'),
    GOLD('*'),
    AMULET(',');

    private final char symbol;

    ItemType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }
}

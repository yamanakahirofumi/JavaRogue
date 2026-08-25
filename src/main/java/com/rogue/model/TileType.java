package com.rogue.model;

public enum TileType {
    WALL('#', false, false),
    FLOOR('.', true, true),
    CORRIDOR('#', true, true),
    DOOR('+', true, true),
    STAIRS_DOWN('>', true, true),
    STAIRS_UP('<', true, true),
    EMPTY(' ', false, false);

    private final char symbol;
    private final boolean walkable;
    private final boolean transparent;

    TileType(char symbol, boolean walkable, boolean transparent) {
        this.symbol = symbol;
        this.walkable = walkable;
        this.transparent = transparent;
    }

    public char getSymbol() {
        return symbol;
    }

    public boolean isWalkable() {
        return walkable;
    }

    public boolean isTransparent() {
        return transparent;
    }
}

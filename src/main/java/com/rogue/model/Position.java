package com.rogue.model;

import java.util.Objects;

/**
 * Represents a 2D position on the dungeon map (x = column, y = row).
 */
public record Position(int x, int y) {
    public Position translate(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }

    public int distanceTo(Position other) {
        return Math.max(Math.abs(x - other.x), Math.abs(y - other.y));
    }

    public boolean isAdjacentTo(Position other) {
        return distanceTo(other) == 1;
    }
}

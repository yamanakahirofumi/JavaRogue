package com.rogue.model;

import java.util.Random;

public class Room {
    private final int x; // top-left x
    private final int y; // top-left y
    private final int width;
    private final int height;

    public Room(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public int getRight() { return x + width - 1; }
    public int getBottom() { return y + height - 1; }

    public Position getCenter() {
        return new Position(x + width / 2, y + height / 2);
    }

    public Position getRandomPosition(Random random) {
        int rx = x + 1 + random.nextInt(Math.max(1, width - 2));
        int ry = y + 1 + random.nextInt(Math.max(1, height - 2));
        return new Position(rx, ry);
    }

    public boolean contains(Position pos) {
        return pos.x() >= x && pos.x() <= getRight() && pos.y() >= y && pos.y() <= getBottom();
    }

    public boolean overlaps(Room other) {
        return x <= other.getRight() + 1 && getRight() + 1 >= other.x &&
               y <= other.getBottom() + 1 && getBottom() + 1 >= other.y;
    }
}

package com.rogue.model;

import java.util.ArrayList;
import java.util.List;

public class DungeonMap {
    private final int width;
    private final int height;
    private final Tile[][] tiles;
    private final List<Room> rooms;
    private Position stairsDownPos;

    public DungeonMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.tiles = new Tile[width][height];
        this.rooms = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = new Tile(TileType.EMPTY);
            }
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public boolean isInBounds(Position pos) {
        return isInBounds(pos.x(), pos.y());
    }

    public Tile getTile(int x, int y) {
        if (!isInBounds(x, y)) {
            return new Tile(TileType.EMPTY);
        }
        return tiles[x][y];
    }

    public Tile getTile(Position pos) {
        return getTile(pos.x(), pos.y());
    }

    public void setTile(int x, int y, TileType type) {
        if (isInBounds(x, y)) {
            tiles[x][y].setType(type);
        }
    }

    public void setTile(Position pos, TileType type) {
        setTile(pos.x(), pos.y(), type);
    }

    public List<Room> getRooms() { return rooms; }

    public Position getStairsDownPos() { return stairsDownPos; }
    public void setStairsDownPos(Position pos) {
        this.stairsDownPos = pos;
        if (pos != null) {
            setTile(pos, TileType.STAIRS_DOWN);
        }
    }

    public void clearVisibility() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y].setVisible(false);
            }
        }
    }
}

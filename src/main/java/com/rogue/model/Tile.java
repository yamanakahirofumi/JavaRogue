package com.rogue.model;

public class Tile {
    private TileType type;
    private boolean discovered;
    private boolean visible;

    public Tile(TileType type) {
        this.type = type;
        this.discovered = false;
        this.visible = false;
    }

    public TileType getType() {
        return type;
    }

    public void setType(TileType type) {
        this.type = type;
    }

    public boolean isDiscovered() {
        return discovered;
    }

    public void setDiscovered(boolean discovered) {
        this.discovered = discovered;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if (visible) {
            this.discovered = true;
        }
    }

    public boolean isWalkable() {
        return type.isWalkable();
    }
}

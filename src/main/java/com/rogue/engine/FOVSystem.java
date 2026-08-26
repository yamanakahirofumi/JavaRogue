package com.rogue.engine;

import com.rogue.model.DungeonMap;
import com.rogue.model.Position;
import com.rogue.model.Room;
import com.rogue.model.TileType;

/**
 * Handles Field of View calculation and Fog-of-war map discovery.
 */
public class FOVSystem {
    private static final int DEFAULT_VIEW_RADIUS = 8;

    public void updateFOV(DungeonMap map, Position playerPos) {
        map.clearVisibility();

        // Check if player is inside a room
        Room currentRoom = null;
        for (Room room : map.getRooms()) {
            if (room.contains(playerPos)) {
                currentRoom = room;
                break;
            }
        }

        if (currentRoom != null) {
            // Entire room is lit and visible
            for (int x = currentRoom.getX(); x <= currentRoom.getRight(); x++) {
                for (int y = currentRoom.getY(); y <= currentRoom.getBottom(); y++) {
                    if (map.isInBounds(x, y)) {
                        map.getTile(x, y).setVisible(true);
                    }
                }
            }
        }

        // Raycasting FOV for immediate surrounding / corridors
        for (int octant = 0; octant < 8; octant++) {
            castLight(map, playerPos, 1, 1.0, 0.0, DEFAULT_VIEW_RADIUS, octant);
        }

        // Always reveal player's own tile
        map.getTile(playerPos).setVisible(true);
    }

    private void castLight(DungeonMap map, Position pos, int row, double startSlope, double endSlope, int radius, int octant) {
        if (startSlope < endSlope) return;

        double nextStartSlope = startSlope;

        for (int i = row; i <= radius; i++) {
            boolean blocked = false;

            for (int dx = -i; dx <= 0; dx++) {
                int dy = -i;
                double currentStartSlope = (dx - 0.5) / (dy + 0.5);
                double currentEndSlope = (dx + 0.5) / (dy - 0.5);

                if (currentStartSlope < endSlope) continue;
                if (currentEndSlope > startSlope) break;

                Position currentPos = transformOctant(pos, dx, dy, octant);

                if (map.isInBounds(currentPos) && pos.distanceTo(currentPos) <= radius) {
                    map.getTile(currentPos).setVisible(true);

                    if (!map.getTile(currentPos).getType().isTransparent()) {
                        if (blocked) {
                            nextStartSlope = currentEndSlope;
                        } else {
                            blocked = true;
                            castLight(map, pos, i + 1, startSlope, currentStartSlope, radius, octant);
                            nextStartSlope = currentEndSlope;
                        }
                    } else {
                        if (blocked) {
                            blocked = false;
                            startSlope = nextStartSlope;
                        }
                    }
                }
            }

            if (blocked) break;
        }
    }

    private Position transformOctant(Position origin, int dx, int dy, int octant) {
        return switch (octant) {
            case 0 -> new Position(origin.x() + dx, origin.y() + dy);
            case 1 -> new Position(origin.x() + dy, origin.y() + dx);
            case 2 -> new Position(origin.x() - dy, origin.y() + dx);
            case 3 -> new Position(origin.x() - dx, origin.y() + dy);
            case 4 -> new Position(origin.x() - dx, origin.y() - dy);
            case 5 -> new Position(origin.x() - dy, origin.y() - dx);
            case 6 -> new Position(origin.x() + dy, origin.y() - dx);
            case 7 -> new Position(origin.x() + dx, origin.y() - dy);
            default -> origin;
        };
    }
}

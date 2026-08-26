package com.rogue.engine;

import com.rogue.model.DungeonMap;
import com.rogue.model.Position;
import com.rogue.model.Room;
import com.rogue.model.TileType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Procedurally generates 3x3 grid rooms connected by corridors.
 */
public class DungeonGenerator {
    private final Random random;

    public DungeonGenerator() {
        this.random = new Random();
    }

    public DungeonGenerator(long seed) {
        this.random = new Random(seed);
    }

    public DungeonMap generateMap(int mapWidth, int mapHeight, int dungeonDepth) {
        DungeonMap map = new DungeonMap(mapWidth, mapHeight);

        // Grid 3x3 layout
        int cellWidth = mapWidth / 3;
        int cellHeight = mapHeight / 3;

        Room[][] roomGrid = new Room[3][3];
        List<Room> activeRooms = new ArrayList<>();

        for (int gx = 0; gx < 3; gx++) {
            for (int gy = 0; gy < 3; gy++) {
                // Decide whether to spawn a room (most grid cells have rooms)
                if (random.nextDouble() < 0.85 || (gx == 1 && gy == 1)) {
                    int maxW = cellWidth - 3;
                    int maxH = cellHeight - 3;
                    int minW = 4;
                    int minH = 4;

                    int rw = minW + random.nextInt(Math.max(1, maxW - minW + 1));
                    int rh = minH + random.nextInt(Math.max(1, maxH - minH + 1));

                    int rx = gx * cellWidth + 1 + random.nextInt(Math.max(1, cellWidth - rw - 2));
                    int ry = gy * cellHeight + 1 + random.nextInt(Math.max(1, cellHeight - rh - 2));

                    Room room = new Room(rx, ry, rw, rh);
                    roomGrid[gx][gy] = room;
                    map.getRooms().add(room);
                    activeRooms.add(room);

                    // Carve room
                    for (int x = rx; x < rx + rw; x++) {
                        for (int y = ry; y < ry + rh; y++) {
                            if (x == rx || x == rx + rw - 1 || y == ry || y == ry + rh - 1) {
                                map.setTile(x, y, TileType.WALL);
                            } else {
                                map.setTile(x, y, TileType.FLOOR);
                            }
                        }
                    }
                }
            }
        }

        // Connect adjacent rooms in the grid
        for (int gx = 0; gx < 3; gx++) {
            for (int gy = 0; gy < 3; gy++) {
                Room r1 = roomGrid[gx][gy];
                if (r1 == null) continue;

                // Right neighbor
                if (gx + 1 < 3 && roomGrid[gx + 1][gy] != null) {
                    carveCorridor(map, r1.getCenter(), roomGrid[gx + 1][gy].getCenter());
                }
                // Down neighbor
                if (gy + 1 < 3 && roomGrid[gx][gy + 1] != null) {
                    carveCorridor(map, r1.getCenter(), roomGrid[gx][gy + 1].getCenter());
                }
            }
        }

        // Set stairs down in one room
        if (!activeRooms.isEmpty()) {
            Room stairRoom = activeRooms.get(random.nextInt(activeRooms.size()));
            Position stairPos = stairRoom.getRandomPosition(random);
            map.setStairsDownPos(stairPos);
        }

        return map;
    }

    private void carveCorridor(DungeonMap map, Position p1, Position p2) {
        int x = p1.x();
        int y = p1.y();

        while (x != p2.x()) {
            carveTile(map, x, y);
            x += (p2.x() > x) ? 1 : -1;
        }
        while (y != p2.y()) {
            carveTile(map, x, y);
            y += (p2.y() > y) ? 1 : -1;
        }
        carveTile(map, x, y);
    }

    private void carveTile(DungeonMap map, int x, int y) {
        if (map.isInBounds(x, y)) {
            TileType current = map.getTile(x, y).getType();
            if (current == TileType.EMPTY || current == TileType.WALL) {
                map.setTile(x, y, TileType.CORRIDOR);
            }
        }
    }
}

package com.rogue.engine;

import com.rogue.model.DungeonMap;
import com.rogue.model.Position;
import com.rogue.model.TileType;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DungeonGeneratorTest {

    @Test
    public void testMapGenerationDimensionsAndRooms() {
        DungeonGenerator generator = new DungeonGenerator(12345L);
        DungeonMap map = generator.generateMap(80, 22, 1);

        assertEquals(80, map.getWidth());
        assertEquals(22, map.getHeight());
        assertFalse(map.getRooms().isEmpty(), "Generated map should contain rooms");
        assertNotNull(map.getStairsDownPos(), "Map should contain stairs leading down");

        Position stairsPos = map.getStairsDownPos();
        assertEquals(TileType.STAIRS_DOWN, map.getTile(stairsPos).getType());
    }

    @Test
    public void testMapWalkableAreas() {
        DungeonGenerator generator = new DungeonGenerator(42L);
        DungeonMap map = generator.generateMap(80, 22, 1);

        int walkableCount = 0;
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (map.getTile(x, y).isWalkable()) {
                    walkableCount++;
                }
            }
        }

        assertTrue(walkableCount > 50, "Map should have multiple walkable tiles");
    }
}

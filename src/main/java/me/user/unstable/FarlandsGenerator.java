package me.user.unstable;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import java.util.Random;

public class FarlandsGenerator extends ChunkGenerator {

    @Override
    public void generateNoise(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
        int minHeight = worldInfo.getMinHeight();
        int maxHeight = worldInfo.getMaxHeight();
        int seaLevel = 63;
        int farlandsThreshold = 500000;

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int realX = chunkX * 16 + x;
                int realZ = chunkZ * 16 + z;

                // Default ground height (Plains/Hills)
                int groundHeight = 70; 

                // NORTHERN SEA LOGIC (Negative Z is North)
                if (realZ < 0) {
                    // Lower the ground to 40 with slight waves
                    groundHeight = 40 + (int)(Math.sin(realX * 0.02) * 5);
                    
                    // Sparse Islands logic (Random spikes in the sea)
                    double islandNoise = Math.sin(realX * 0.1) * Math.cos(realZ * 0.1);
                    if (islandNoise > 0.92) {
                        groundHeight += 35; // Pushes it above sea level
                    }
                }

                // FARLANDS LOGIC (Starts at 500,000 blocks)
                if (Math.abs(realX) > farlandsThreshold || Math.abs(realZ) > farlandsThreshold) {
                    double distortion = Math.tan((realX + realZ) * 0.05);
                    groundHeight += (int)(distortion * 20);
                }

                // BLOCK PLACEMENT
                for (int y = minHeight; y < maxHeight; y++) {
                    // 1. Bedrock Floor (Dynamic minHeight)
                    if (y == minHeight) {
                        chunkData.setBlock(x, y, z, Material.BEDROCK);
                    } 
                    // 2. Terrain Filling
                    else if (y < groundHeight) {
                        // Underwater Sand logic
                        if (y >= groundHeight - 1 && y < seaLevel) {
                            chunkData.setBlock(x, y, z, Material.SAND);
                        } else {
                            chunkData.setBlock(x, y, z, Material.STONE);
                        }
                    } 
                    // 3. The Sea
                    else if (y < seaLevel && realZ < 0) {
                        chunkData.setBlock(x, y, z, Material.WATER);
                    }
                }
            }
        }
    }
}
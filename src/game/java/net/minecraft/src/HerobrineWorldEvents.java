package net.minecraft.src;
import java.util.Random;
public class HerobrineWorldEvents {
    public static void doRandomEvent(World world, Random rand, int x, int y, int z) {
        int event = rand.nextInt(3);
        switch (event) {
            case 0: stripNearbyTrees(world, rand, x, y, z); break;
            case 1: placeSandPyramid(world, x, y, z); break;
            case 2: digTunnel(world, rand, x, y, z); break;
        }
    }
    private static void stripNearbyTrees(World world, Random rand, int x, int y, int z) {
        int radius = 12;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -4; dy <= 8; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int bx = x + dx, by = y + dy, bz = z + dz;
                    int id = world.getBlockId(bx, by, dz);
                    if (id == Block.leaves.blockID) {
                        world.setBlockWithNotify(bx, by, bz, 0);
                    }
                }
            }
        }
    }
    private static void placeSandPyramid(World world, int x, int y, int z) {
        x += 8;
        z += 8;
        y = world.getHeightValue(x, z);
        int[] radii = {3, 2, 1, 0};
        for (int layer = 0; layer < 4; layer++) {
            int r = radii[layer];
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    world.setBlockWithNotify(x + dx, y + layer, z + dz, Block.sand.blockID);
                }
            }
        }
    }
    private static void digTunnel(World world, Random rand, int x, int y, int z) {
        int length = 8 + rand.nextInt(8);
        int bx = x, bz = z;
        int[] ddx = {1, -1, 0, 0};
        int[] ddz = {0, 0, 1, -1};
        int dir = rand.nextInt(4);
        for (int i = 0; i < length; i++) {
            world.setBlockWithNotify(bx, y, bz, 0);
            world.setBlockWithNotify(bx, y + 1, bz, 0);
            bx += ddx[dir];
            bz += ddz[dir];
        }
    }
}
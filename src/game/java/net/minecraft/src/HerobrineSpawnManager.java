package net.minecraft.src;
public class HerobrineSpawnManager {
    private static final int BASE_CHANCE = 18000;
    private static int cooldownTicks = 0;
    public static void onWorldTick(World world) {
        if (world.multiplayerWorld) return;
        if (cooldownTicks > 0) {
            cooldownTicks--;
            return;
        }
        for (Object obj : world.loadedEntityList) {
            if (obj instanceof EntityHerobrine) return;
        } 
        for (Object obj : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) obj;
            trySpawnNear(world, player);
        }
    }
    private static void trySpawnNear(World world, EntityPlayer player) {
        if (world.isDaytime()) return;
        if (world.canBlockSeeTheSky((int)player.posX, (int)(player.posY + 1), (int)player.posZ)) {
            if (world.rand.nextInt(BASE_CHANCE) != 0) return;
            double angle = Math.toRadians(player.rotationYaw + 180.0 + world.rand.nextFloat() * 80 - 40);
            double dist = 24 + world.rand.nextInt(24);
            double tx = player.posX + Math.sin(angle) * dist;
            double tz = player.posZ + Math.cos(angle) * dist;
            int ty = world.getHeightValue((int)tx, (int)tz);
            if (ty > 0 && ty < 128) {
                EntityHerobrine herobrine = new EntityHerobrine(world);
                herobrine.setLocationAndAngles(tx, ty, tz, world.rand.nextFloat() * 360F, 0F);
                world.spawnEntityInWorld(herobrine);
                cooldownTicks = 12000;
            }
        }
    }
}
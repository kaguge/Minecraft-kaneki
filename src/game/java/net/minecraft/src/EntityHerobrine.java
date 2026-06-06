package net.minecraft.src;
import java.util.Random;
public class EntityHerobrine extends EntityLiving {
    private EntityPlayer target;
    private int stalkTimer = 0;
    private int despawnTimer = 0;
    private boolean playerLooking = false;
    private static final int STALK_DISTANCE = 32;
    public EntityHerobrine(World world) {
        super(world);
        this.texture = "/char.png";
        this.health = 20;
        this.moveSpeed = 0.0F;
        this.width = 0.6F;
        this.height = 1.8F;
        this.stepHeight = 0.5F;
        this.noClip = false;
        this.fireResistance = 1000;
    }
    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.multiplayerWorld) {
            spawnEyeParticles();
            return;
        }
        if (target == null || target.isDead) {
            target = findNearestPlayer();
        }
        if (target == null) {
            despawnTimer++;
            if (despawnTimer > 200) {
                this.setEntityDead();
            }
            return;
        }
        despawnTimer = 0;
        playerLooking = isPlayerLookingAtMe(target);
        if (playerLooking) {
            teleportAway();
            return;
        }
        stalkTimer++;
        double dx = target.posX - this.posX;
        double dz = target.posZ - this.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        this.rotationYaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        this.renderYawOffset = this.rotationYaw;
        if (dist > STALK_DISTANCE) {
            double speed = 0.18;
            this.motionX = (dx / dist) * speed;
            this.motionZ = (dz / dist) * speed;
            this.moveEntity(this.motionX, this.motionY - 0.08, this.motionZ);
        } else if (dist < 6.0) {
            this.motionX = -(dx / dist) * 0.15;
            this.motionZ = -(dz / dist) * 0.15;
            this.moveEntity(this.motionX, this.motionY - 0.08, this.motionZ);
        }
        if (stalkTimer % 400 == 0) {
            HerobrineWorldEvents.doRandomEvent(this.worldObj, this.rand,
                (int)this.posX, (int)this.posY, (int)this.posZ);
        }
        if (stalkTimer % 600 == 0) {
            teleportNearPlayer(target);
        }
    }
    private void spawnEyeParticles() {
        double eyeX = this.posX;
        double eyeY = this.posY + 1.62;
        double eyeZ = this.posZ;
        this.worldObj.spawnParticle("explode", eyeX - 0.1, eyeY, eyeZ, 0, 0, 0);
        this.worldObj.spawnParticle("explode", eyeX + 0.1, eyeY, eyeZ, 0, 0, 0);
    }
    private EntityPlayer findNearestPlayer() {
        double closest = Double.MAX_VALUE;
        EntityPlayer found = null;
        for (Object obj : this.worldObj.playerEntities) {
            EntityPlayer p = (EntityPlayer) obj;
            double d = this.getDistanceSqToEntity(p);
            if (d < closest) {
                closest = d;
                found = p;
            }
        }
        return found;
    }
    private boolean isPlayerLookingAtMe(EntityPlayer player) {
        double dx = this.posX - player.posX;
        double dy = (this.posY + 0.9) - (player.posY + player.getEyeHeight());
        double dz = this.posZ - player.posZ;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist > 60.0) return false;
        double yawRad   = Math.toRadians(player.rotationYaw);
        double pitchRad = Math.toRadians(player.rotationPitch);
        double lx = -Math.sin(yawRad) * Math.cos(pitchRad);
        double ly = -Math.sin(pitchRad);
        double lz =  Math.cos(yawRad) * Math.cos(pitchRad);
        double dot = (lx * dx + ly * dy + lz * dz) / dist;
        return dot > 0.990;
    }
    private void teleportAway() {
        if (target == null) {
            this.setEntityDead();
            return;
        }
        for (int i = 0; i < 8; i++) {
            this.worldObj.spawnParticle("largesmoke",
                this.posX + (this.rand.nextDouble() - 0.5),
                this.posY + this.rand.nextDouble() * 2.0,
                this.posZ + (this.rand.nextDouble() - 0.5),
                0, 0, 0);
        }
        double angle = Math.toRadians(target.rotationYaw + 180.0 + this.rand.nextFloat() * 60 - 30);
        double tx = target.posX + Math.sin(angle) * (60 + this.rand.nextInt(40));
        double tz = target.posZ + Math.cos(angle) * (60 + this.rand.nextInt(40));
        int ty = this.worldObj.getHeightValue((int)tx, (int)tz);
        this.setPosition(tx, ty, tz);
        this.stalkTimer = 0;
    }
    private void teleportNearPlayer(EntityPlayer player) {
        Random r = this.rand;
        double angle = Math.toRadians(player.rotationYaw + 180.0 + r.nextFloat() * 120 - 60);
        double dist  = STALK_DISTANCE + r.nextInt(20);
        double tx = player.posX + Math.sin(angle) * dist;
        double tz = player.posZ + Math.cos(angle) * dist;
        int    ty = this.worldObj.getHeightValue((int)tx, (int)tz);
        this.setPosition(tx, ty, tz);
    }
    @Override
    protected String getLivingSound()  { return null; }
    @Override
    protected String getHurtSound()    { return null; }
    @Override
    protected String getDeathSound()   { return null; }
    @Override
    public boolean attackEntityFrom(Entity source, int amount) {
        teleportAway();
        return false;
    }
    @Override
    public boolean canBePushed() { return false; }
    public String getEntityName() { return "Herobrine"; }
}

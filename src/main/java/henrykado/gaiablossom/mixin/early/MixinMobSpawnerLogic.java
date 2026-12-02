package henrykado.gaiablossom.mixin.early;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import henrykado.gaiablossom.Config;

@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerLogic {

    @Shadow
    public abstract World getSpawnerWorld();

    @Shadow
    public abstract int getSpawnerX();

    @Shadow
    public abstract int getSpawnerY();

    @Shadow
    public abstract int getSpawnerZ();

    @Shadow
    private int activatingRangeFromPlayer = 16;
    @Shadow
    public double field_98287_c;
    @Shadow
    public double field_98284_d;

    @Unique
    public boolean blossom_of_Gaia$isBattleTowers = false;

    @Unique
    public int blossom_of_Gaia$spawnedCount = 0;

    @Unique
    public int blossom_of_Gaia$rotationTimer = 0;

    @Inject(method = "setDelayToMin", at = @At("HEAD"))
    public void checkForBattleTowers(int p_98268_1_, CallbackInfoReturnable<Boolean> cir) {
        if (p_98268_1_ == -1) blossom_of_Gaia$isBattleTowers = true;
    }

    @Unique
    public boolean blossom_of_Gaia$spawnsAreLimited() {
        return (Config.betterBattleTowerSpawner && blossom_of_Gaia$isBattleTowers) || Config.mobSpawnerHasLimitedSpawns;
    }

    @Inject(
        method = "updateSpawner",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playAuxSFX(IIIII)V"))
    public void updateSpawnedCount(CallbackInfo ci) {
        if (blossom_of_Gaia$spawnsAreLimited()) {
            blossom_of_Gaia$spawnedCount++;
            if (blossom_of_Gaia$spawnedCount >= Config.mobSpawnerMaxSpawns) {
                getSpawnerWorld().setBlock(getSpawnerX(), getSpawnerY(), getSpawnerZ(), Blocks.air);
                getSpawnerWorld().markBlockForUpdate(getSpawnerX(), getSpawnerY(), getSpawnerZ());
            }
        }
    }

    /**
     * @author Henrykado
     * @reason
     */
    @Overwrite
    public boolean isActivated() {
        return this.getSpawnerWorld()
            .getClosestPlayer(
                (double) this.getSpawnerX() + 0.5D,
                (double) this.getSpawnerY() + 0.5D,
                (double) this.getSpawnerZ() + 0.5D,
                Config.mobSpawnerActivatingRange != 16 ? Config.mobSpawnerActivatingRange : activatingRangeFromPlayer)
            != null;
    }

    @Inject(method = "updateSpawner", at = @At("HEAD"))
    public void modifyRenderRotation(CallbackInfo ci) {
        if (!isActivated() && getSpawnerWorld().isRemote) {
            blossom_of_Gaia$rotationTimer++;

            this.field_98284_d = this.field_98287_c;
            this.field_98287_c = (this.field_98287_c + (double) blossom_of_Gaia$rotationTimer % 5) % 360.0D;

            if (blossom_of_Gaia$rotationTimer % 3 == 0) {
                double d0 = (float) this.getSpawnerX() + this.getSpawnerWorld().rand.nextFloat();
                double d1 = (float) this.getSpawnerY() + this.getSpawnerWorld().rand.nextFloat();
                double d2 = (float) this.getSpawnerZ() + this.getSpawnerWorld().rand.nextFloat();
                this.getSpawnerWorld()
                    .spawnParticle("smoke", d0, d1, d2, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    public void readFromNBTInject(NBTTagCompound p_98270_1_, CallbackInfo ci) {
        if (p_98270_1_.hasKey("SpawnedCount", 99)) {
            blossom_of_Gaia$spawnedCount = p_98270_1_.getShort("SpawnedCount");
        }
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    public void writeToNBTInject(NBTTagCompound p_98280_1_, CallbackInfo ci) {
        if (blossom_of_Gaia$spawnsAreLimited()) {
            p_98280_1_.setShort("SpawnedCount", (short) blossom_of_Gaia$spawnedCount);
        }
    }
}

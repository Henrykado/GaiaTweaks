package henrykado.gaiablossom.mixin.early;

import net.minecraft.world.gen.MapGenCaves;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import henrykado.gaiablossom.Config;

@Mixin(MapGenCaves.class)
public class MixinMapGenCaves {

    @ModifyArg(
        method = { "func_151538_a(Lnet/minecraft/world/World;IIII[Lnet/minecraft/block/Block;)V" },
        at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 2))
    private int val1(int bound) {
        return Config.caveGenChance1;
    }

    @ModifyArg(
        method = { "func_151538_a(Lnet/minecraft/world/World;IIII[Lnet/minecraft/block/Block;)V" },
        at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 3))
    private int val2(int bound) {
        return Config.caveGenChance2;
    }
}

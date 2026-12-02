package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.StellarisRadiationCompat;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(OreFeature.class)
public abstract class StellarisMercuryOrePatchSizeMixin {
    @Redirect(
        method = "place",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/level/levelgen/feature/configurations/OreConfiguration;size:I",
            opcode = Opcodes.GETFIELD
        )
    )
    private int createway$increaseMercuryOrePatchSize(OreConfiguration configuration) {
        int size = configuration.size;
        return StellarisRadiationCompat.targetsMercuryUraniumOre(configuration)
            ? Math.max(8, size * 4)
            : size;
    }
}

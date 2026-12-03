package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.StellarisRadiationCompat;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.st0x0ef.stellaris.common.blocks.entities.RadioactiveBlockEntity")
public abstract class StellarisNearbyRadiationMixin {
    @Unique
    private static final int CREATEWAY_RADIATION_DURATION_TICKS = 100;

    @Redirect(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"
        )
    )
    private boolean createway$useFiveSecondCreateNuclearRadiation(
        LivingEntity entity,
        MobEffectInstance stellarisEffect
    ) {
        BlockEntity blockEntity = (BlockEntity) (Object) this;
        if (blockEntity.getLevel() != null
            && StellarisRadiationCompat.isMercuryUraniumOre(blockEntity.getBlockState())) {
            Holder<MobEffect> radiation = StellarisRadiationCompat.createNuclearRadiationEffect();
            if (radiation != null) {
                stellarisEffect = new MobEffectInstance(
                    radiation,
                    CREATEWAY_RADIATION_DURATION_TICKS,
                    stellarisEffect.getAmplifier(),
                    stellarisEffect.isAmbient(),
                    stellarisEffect.isVisible(),
                    stellarisEffect.showIcon()
                );
            }
        }
        return entity.addEffect(stellarisEffect);
    }
}

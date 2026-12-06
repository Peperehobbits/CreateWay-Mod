package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.StellarisRadiationCompat;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.st0x0ef.stellaris.common.blocks.entities.RadioactiveBlockEntity")
public abstract class StellarisNearbyRadiationMixin {
    @Unique
    private static final int CREATEWAY_RADIATION_DURATION_TICKS = 100;

    @Unique
    private int createway$radiationRefreshTicks;

    @Inject(method = "tick", at = @At("HEAD"))
    private void createway$refreshRadiationWhileNearOre(CallbackInfo callback) {
        if (++createway$radiationRefreshTicks < 20) {
            return;
        }
        createway$radiationRefreshTicks = 0;

        BlockEntity blockEntity = (BlockEntity) (Object) this;
        if (!StellarisRadiationCompat.isCreateNuclearLoaded()
            || blockEntity.getLevel() == null
            || !StellarisRadiationCompat.isMercuryUraniumOre(blockEntity.getBlockState())) {
            return;
        }

        AABB area = new AABB(blockEntity.getBlockPos()).inflate(5.0);
        for (LivingEntity entity : blockEntity.getLevel().getEntitiesOfClass(LivingEntity.class, area)) {
            StellarisRadiationCompat.markNearbyMercuryRadiationExposure(entity);
            StellarisRadiationCompat.refreshCreateNuclearRadiation(entity);
        }
    }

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

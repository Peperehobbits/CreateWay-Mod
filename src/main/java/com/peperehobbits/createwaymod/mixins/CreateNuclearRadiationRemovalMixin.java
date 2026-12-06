package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.StellarisRadiationCompat;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.nuclearteam.createnuclear.content.radiation.capability.RadiationCapability")
public abstract class CreateNuclearRadiationRemovalMixin {
    @Inject(
        method = "applyEffects(Lnet/minecraft/world/entity/LivingEntity;D)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private static void createway$keepRadiationDuringMercuryExposure(
        LivingEntity entity,
        double radiationDose,
        CallbackInfo callback
    ) {
        if (radiationDose <= 0
            && StellarisRadiationCompat.isMercuryRadiationExposureActive(entity)) {
            callback.cancel();
        }
    }
}

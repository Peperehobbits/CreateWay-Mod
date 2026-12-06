package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.StellarisRadiationCompat;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class StellarisJetSuitRadiationMixin {
    @Inject(
        method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private void createway$jetSuitResistsCreateNuclearRadiation(
        MobEffectInstance effect,
        CallbackInfoReturnable<Boolean> callback
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (StellarisRadiationCompat.isWearingFullJetSuit(entity)
            && StellarisRadiationCompat.isCreateNuclearRadiation(effect)) {
            callback.setReturnValue(false);
        }
    }
}

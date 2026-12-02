package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.StellarisRadiationCompat;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.st0x0ef.stellaris.common.events.Events")
public abstract class StellarisHeldRadiationMixin {
    @Redirect(
        method = "lambda$registerEvents$2",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"
        )
    )
    private static boolean createway$useCreateNuclearForMercuryOre(
        Player player,
        MobEffectInstance stellarisEffect
    ) {
        if (StellarisRadiationCompat.hasMercuryUraniumOre(player)) {
            Holder<MobEffect> radiation = StellarisRadiationCompat.createNuclearRadiationEffect();
            if (radiation != null) {
                stellarisEffect = new MobEffectInstance(
                    radiation,
                    stellarisEffect.getDuration(),
                    stellarisEffect.getAmplifier(),
                    stellarisEffect.isAmbient(),
                    stellarisEffect.isVisible(),
                    stellarisEffect.showIcon()
                );
            }
        }
        return player.addEffect(stellarisEffect);
    }
}

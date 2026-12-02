package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.StellarisRadiationCompat;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.st0x0ef.stellaris.common.blocks.entities.RadioactiveBlockEntity")
public abstract class StellarisNearbyRadiationMixin {
    @Redirect(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lcom/st0x0ef/stellaris/common/registry/EffectsRegistry;getHolder(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/core/Holder;"
        )
    )
    private Holder<MobEffect> createway$useCreateNuclearForMercuryOre(ResourceLocation stellarisEffectId) {
        BlockEntity blockEntity = (BlockEntity) (Object) this;
        if (blockEntity.getLevel() != null
            && StellarisRadiationCompat.isMercuryUraniumOre(blockEntity.getBlockState())) {
            Holder<MobEffect> radiation = StellarisRadiationCompat.createNuclearRadiationEffect();
            if (radiation != null) {
                return radiation;
            }
        }
        ResourceKey<MobEffect> effectKey = ResourceKey.create(Registries.MOB_EFFECT, stellarisEffectId);
        return BuiltInRegistries.MOB_EFFECT.getHolderOrThrow(effectKey);
    }
}

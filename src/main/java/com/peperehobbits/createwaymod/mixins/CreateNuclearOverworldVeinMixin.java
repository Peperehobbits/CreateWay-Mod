package com.peperehobbits.createwaymod.mixins;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BiomeModifiers.AddFeaturesBiomeModifier.class)
public abstract class CreateNuclearOverworldVeinMixin {
    @Unique
    private static final ResourceLocation createway$STRIATED_OVERWORLD_VEIN =
        ResourceLocation.fromNamespaceAndPath("createnuclear", "striated_ores_overworld");

    @Inject(method = "modify", at = @At("HEAD"), cancellable = true)
    private void createway$disableCreateNuclearOverworldVein(
        Holder<Biome> biome,
        BiomeModifier.Phase phase,
        ModifiableBiomeInfo.BiomeInfo.Builder builder,
        CallbackInfo callbackInfo
    ) {
        BiomeModifiers.AddFeaturesBiomeModifier modifier =
            (BiomeModifiers.AddFeaturesBiomeModifier) (Object) this;
        if (phase == BiomeModifier.Phase.ADD
            && modifier.step() == GenerationStep.Decoration.UNDERGROUND_ORES
            && biome.is(BiomeTags.IS_OVERWORLD)
            && modifier.features().stream().map(Holder::unwrapKey)
                .flatMap(java.util.Optional::stream)
                .anyMatch(key -> key.location().equals(createway$STRIATED_OVERWORLD_VEIN))) {
            callbackInfo.cancel();
        }
    }
}

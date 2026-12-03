package com.peperehobbits.createwaymod.mixins;

import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.heightproviders.BiasedToBottomHeight;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(PlacedFeature.class)
public abstract class StellarisMercuryOreGenerationMixin {
    @Unique
    private static final ResourceLocation createway$MERCURY_URANIUM_CONFIGURED_FEATURE =
        ResourceLocation.fromNamespaceAndPath("stellaris", "mercury_uranium_ore_key");
    @Unique
    private static final int createway$MERCURY_URANIUM_PATCH_COUNT = 42;

    @Shadow @Final @Mutable
    private Holder<ConfiguredFeature<?, ?>> feature;

    @Shadow @Final @Mutable
    private List<PlacementModifier> placement;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void createway$enrichMercuryUraniumOre(
        Holder<ConfiguredFeature<?, ?>> feature,
        List<PlacementModifier> placement,
        CallbackInfo callbackInfo
    ) {
        if (!this.feature.unwrapKey()
            .map(key -> key.location().equals(createway$MERCURY_URANIUM_CONFIGURED_FEATURE))
            .orElse(false)) {
            return;
        }

        List<PlacementModifier> moreFrequentPlacement = new ArrayList<>(this.placement);
        for (int index = 0; index < moreFrequentPlacement.size(); index++) {
            PlacementModifier modifier = moreFrequentPlacement.get(index);
            if (modifier instanceof CountPlacement) {
                moreFrequentPlacement.set(index, CountPlacement.of(createway$MERCURY_URANIUM_PATCH_COUNT));
            } else if (modifier instanceof HeightRangePlacement) {
                moreFrequentPlacement.set(index, HeightRangePlacement.of(
                    BiasedToBottomHeight.of(
                        VerticalAnchor.absolute(-63),
                        VerticalAnchor.absolute(192),
                        1
                    )
                ));
            }
        }
        this.placement = List.copyOf(moreFrequentPlacement);
    }
}

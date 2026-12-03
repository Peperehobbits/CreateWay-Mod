package com.peperehobbits.createwaymod.worldgen;

import com.peperehobbits.createwaymod.CreateWayMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CreateWayFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
        DeferredRegister.create(Registries.FEATURE, CreateWayMod.MODID);

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> MERCURY_URANIUM_VEIN =
        FEATURES.register(
            "mercury_uranium_vein",
            () -> new MercuryUraniumVeinFeature()
        );

    private CreateWayFeatures() {
    }
}

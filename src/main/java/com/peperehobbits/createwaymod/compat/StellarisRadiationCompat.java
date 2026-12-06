package com.peperehobbits.createwaymod.compat;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public final class StellarisRadiationCompat {
    private static final ResourceLocation MERCURY_URANIUM_ORE =
        ResourceLocation.fromNamespaceAndPath("stellaris", "mercury_uranium_ore");
    private static final ResourceLocation JET_SUIT_HELMET =
        ResourceLocation.fromNamespaceAndPath("stellaris", "jet_suit_helmet");
    private static final ResourceLocation JET_SUIT_CHESTPLATE =
        ResourceLocation.fromNamespaceAndPath("stellaris", "jet_suit_chestplate");
    private static final ResourceLocation JET_SUIT_LEGGINGS =
        ResourceLocation.fromNamespaceAndPath("stellaris", "jet_suit_leggings");
    private static final ResourceLocation JET_SUIT_BOOTS =
        ResourceLocation.fromNamespaceAndPath("stellaris", "jet_suit_boots");
    private static final ResourceKey<MobEffect> CREATE_NUCLEAR_RADIATION =
        ResourceKey.create(Registries.MOB_EFFECT,
            ResourceLocation.fromNamespaceAndPath("createnuclear", "radiation"));

    private StellarisRadiationCompat() {
    }

    public static boolean hasMercuryUraniumOre(Player player) {
        return player.getInventory().items.stream().map(ItemStack::getItem)
            .anyMatch(item -> BuiltInRegistries.ITEM.getKey(item).equals(MERCURY_URANIUM_ORE));
    }

    public static boolean isMercuryUraniumOre(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(MERCURY_URANIUM_ORE);
    }

    public static boolean targetsMercuryUraniumOre(OreConfiguration configuration) {
        return configuration.targetStates.stream().anyMatch(target ->
            isMercuryUraniumOre(target.state));
    }

    public static Holder<MobEffect> createNuclearRadiationEffect() {
        return BuiltInRegistries.MOB_EFFECT.getHolder(CREATE_NUCLEAR_RADIATION).orElse(null);
    }

    public static boolean isCreateNuclearRadiation(MobEffectInstance effect) {
        return effect.getEffect().is(CREATE_NUCLEAR_RADIATION);
    }

    public static boolean isWearingFullJetSuit(LivingEntity entity) {
        return isWearing(entity, EquipmentSlot.HEAD, JET_SUIT_HELMET)
            && isWearing(entity, EquipmentSlot.CHEST, JET_SUIT_CHESTPLATE)
            && isWearing(entity, EquipmentSlot.LEGS, JET_SUIT_LEGGINGS)
            && isWearing(entity, EquipmentSlot.FEET, JET_SUIT_BOOTS);
    }

    private static boolean isWearing(LivingEntity entity, EquipmentSlot slot, ResourceLocation itemId) {
        return BuiltInRegistries.ITEM.getKey(entity.getItemBySlot(slot).getItem()).equals(itemId);
    }
}

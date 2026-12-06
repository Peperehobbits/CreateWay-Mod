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
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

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
    private static final int RADIATION_DURATION_TICKS = 100;
    private static final int RADIATION_REFRESH_INTERVAL_TICKS = 20;
    private static final int NEARBY_EXPOSURE_GRACE_TICKS = 40;
    private static final Map<LivingEntity, Long> NEARBY_EXPOSURES =
        Collections.synchronizedMap(new WeakHashMap<>());
    private static final ResourceKey<MobEffect> CREATE_NUCLEAR_RADIATION =
        ResourceKey.create(Registries.MOB_EFFECT,
            ResourceLocation.fromNamespaceAndPath("createnuclear", "radiation"));

    private StellarisRadiationCompat() {
    }

    public static boolean hasMercuryUraniumOre(Player player) {
        return player.getInventory().items.stream().map(ItemStack::getItem)
            .anyMatch(item -> BuiltInRegistries.ITEM.getKey(item).equals(MERCURY_URANIUM_ORE))
            || BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()).equals(MERCURY_URANIUM_ORE);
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

    public static boolean isCreateNuclearLoaded() {
        return ModList.get().isLoaded("createnuclear");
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

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player)
            || player.level().isClientSide
            || player.tickCount % RADIATION_REFRESH_INTERVAL_TICKS != 0
            || !hasMercuryUraniumOre(player)) {
            return;
        }

        refreshCreateNuclearRadiation(player);
    }

    public static void refreshCreateNuclearRadiation(LivingEntity entity) {
        if (!isCreateNuclearLoaded() || isWearingFullJetSuit(entity)) {
            return;
        }

        Holder<MobEffect> radiation = createNuclearRadiationEffect();
        if (radiation == null) {
            return;
        }

        MobEffectInstance current = entity.getEffect(radiation);
        int amplifier = current == null ? 0 : current.getAmplifier();
        entity.addEffect(new MobEffectInstance(radiation, RADIATION_DURATION_TICKS, amplifier));
    }

    public static void markNearbyMercuryRadiationExposure(LivingEntity entity) {
        if (!entity.level().isClientSide && !isWearingFullJetSuit(entity)) {
            NEARBY_EXPOSURES.put(
                entity,
                entity.level().getGameTime() + NEARBY_EXPOSURE_GRACE_TICKS
            );
        }
    }

    public static boolean isMercuryRadiationExposureActive(LivingEntity entity) {
        if (isWearingFullJetSuit(entity)) {
            return false;
        }
        if (entity instanceof Player player && hasMercuryUraniumOre(player)) {
            return true;
        }

        Long exposureExpiresAt = NEARBY_EXPOSURES.get(entity);
        return exposureExpiresAt != null
            && exposureExpiresAt >= entity.level().getGameTime();
    }

    private static boolean isWearing(LivingEntity entity, EquipmentSlot slot, ResourceLocation itemId) {
        return BuiltInRegistries.ITEM.getKey(entity.getItemBySlot(slot).getItem()).equals(itemId);
    }
}

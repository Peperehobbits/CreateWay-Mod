package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.JustQuestsCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.erikedits.justquests.progress.QuestProgressService")
public abstract class JustQuestsCountEarlierMixin {
    @Inject(method = "countEarlier", at = @At("TAIL"), remap = false)
    private static void createway$countFoodEarlier(
        ServerPlayer player,
        ResourceLocation questId,
        CallbackInfo callback
    ) {
        JustQuestsCompat.countEarlierFoodObjectives(player, questId);
    }
}

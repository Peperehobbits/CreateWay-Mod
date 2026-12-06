package com.peperehobbits.createwaymod.mixins;

import com.peperehobbits.createwaymod.compat.JustQuestsCompat;
import com.erikedits.justquests.data.PlayerQuestData;
import com.erikedits.justquests.data.Quest;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "earlierShown", at = @At("HEAD"), cancellable = true, remap = false)
    private static void createway$showLockedFoodProgress(
        PlayerQuestData data,
        ResourceLocation questId,
        Quest quest,
        CallbackInfoReturnable<Boolean> callback
    ) {
        if (JustQuestsCompat.shouldShowEarlierFoodProgress(data, questId, quest)) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "earlier", at = @At("TAIL"), remap = false)
    private static void createway$addFoodEarlierCounts(
        ServerPlayer player,
        Quest quest,
        CallbackInfoReturnable<int[]> callback
    ) {
        JustQuestsCompat.addEarlierFoodCounts(player, quest, callback.getReturnValue());
    }
}

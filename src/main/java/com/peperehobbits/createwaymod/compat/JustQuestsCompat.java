package com.peperehobbits.createwaymod.compat;

import com.erikedits.justquests.data.PlayerQuestData;
import com.erikedits.justquests.data.Quest;
import com.erikedits.justquests.data.QuestManager;
import com.erikedits.justquests.data.objective.QuestObjective;
import com.erikedits.justquests.player.QuestProgress;
import com.erikedits.justquests.progress.QuestProgressService;
import com.erikedits.justquests.storage.WorldQuestStore;
import com.peperehobbits.createwaymod.compat.justquests.DistinctFoodObjective;
import com.peperehobbits.createwaymod.compat.justquests.FoodConsumptionEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;

public final class JustQuestsCompat {
    private JustQuestsCompat() {
    }

    public static void register() {
        QuestObjective.register(DistinctFoodObjective.TYPE_ID, DistinctFoodObjective.MAP_CODEC);
        NeoForge.EVENT_BUS.addListener(FoodConsumptionEvents::onItemFinish);
    }

    public static void countEarlierFoodObjectives(ServerPlayer player, ResourceLocation questId) {
        Quest quest = QuestManager.INSTANCE.get(questId);
        if (quest == null || !quest.countEarlier() || quest.team()) {
            return;
        }

        WorldQuestStore store = WorldQuestStore.get();
        if (store == null) {
            return;
        }
        PlayerQuestData data = store.peek(player.getUUID());
        QuestProgress progress = data == null ? null : data.active.get(questId);
        if (progress == null) {
            return;
        }

        boolean changed = false;
        for (int index = 0; index < quest.objectives().size(); index++) {
            if (!(quest.objectives().get(index) instanceof DistinctFoodObjective objective)) {
                continue;
            }

            int remaining = objective.requiredCount() - progress.get(index);
            if (remaining <= 0) {
                continue;
            }

            int counted = 0;
            for (var item : BuiltInRegistries.ITEM) {
                ItemStack stack = new ItemStack(item);
                if (stack.get(DataComponents.FOOD) != null
                    && player.getStats().getValue(Stats.ITEM_USED, item) > 0
                    && progress.see(index, QuestProgressService.kind(stack))) {
                    counted++;
                }
            }

            if (counted > 0) {
                progress.increment(index, Math.min(counted, remaining));
                changed = true;
            }
        }

        if (changed) {
            store.markDirty();
        }
    }

    public static boolean shouldShowEarlierFoodProgress(
        PlayerQuestData data,
        ResourceLocation questId,
        Quest quest
    ) {
        return quest.countEarlier()
            && !quest.team()
            && (data == null || (!data.isActive(questId)
                && !data.isClaimable(questId)
                && !data.isCompleted(questId)))
            && quest.objectives().stream().anyMatch(DistinctFoodObjective.class::isInstance);
    }

    public static void addEarlierFoodCounts(ServerPlayer player, Quest quest, int[] earlierCounts) {
        if (!quest.countEarlier() || quest.team()) {
            return;
        }

        for (int index = 0; index < quest.objectives().size(); index++) {
            if (!(quest.objectives().get(index) instanceof DistinctFoodObjective objective)) {
                continue;
            }

            int count = 0;
            for (var item : BuiltInRegistries.ITEM) {
                ItemStack stack = new ItemStack(item);
                if (stack.get(DataComponents.FOOD) != null
                    && player.getStats().getValue(Stats.ITEM_USED, item) > 0) {
                    count++;
                }
            }
            earlierCounts[index] = Math.min(count, objective.requiredCount());
        }
    }
}

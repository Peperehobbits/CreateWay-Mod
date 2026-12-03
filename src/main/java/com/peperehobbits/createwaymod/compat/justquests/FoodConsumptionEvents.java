package com.peperehobbits.createwaymod.compat.justquests;

import com.erikedits.justquests.progress.QuestProgressService;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

public final class FoodConsumptionEvents {
    private FoodConsumptionEvents() {
    }

    public static void onItemFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        var consumedStack = event.getItem();
        if (consumedStack.isEmpty() || consumedStack.get(DataComponents.FOOD) == null) {
            return;
        }

        QuestProgressService.advance(
            player,
            QuestProgressService.kind(consumedStack),
            objective -> objective instanceof DistinctFoodObjective ? 1 : 0
        );
    }
}

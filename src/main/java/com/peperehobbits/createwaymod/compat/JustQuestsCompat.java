package com.peperehobbits.createwaymod.compat;

import com.erikedits.justquests.data.objective.QuestObjective;
import com.peperehobbits.createwaymod.compat.justquests.DistinctFoodObjective;
import com.peperehobbits.createwaymod.compat.justquests.FoodConsumptionEvents;
import net.neoforged.neoforge.common.NeoForge;

public final class JustQuestsCompat {
    private JustQuestsCompat() {
    }

    public static void register() {
        QuestObjective.register(DistinctFoodObjective.TYPE_ID, DistinctFoodObjective.MAP_CODEC);
        NeoForge.EVENT_BUS.addListener(FoodConsumptionEvents::onItemFinish);
    }
}

package com.peperehobbits.createwaymod.compat.justquests;

import com.erikedits.justquests.data.objective.QuestObjective;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public record DistinctFoodObjective(int count) implements QuestObjective {
    public static final String TYPE_ID = "createwaymod:distinct_food";
    public static final MapCodec<DistinctFoodObjective> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Codec.INT.fieldOf("count").forGetter(DistinctFoodObjective::count)
        ).apply(instance, DistinctFoodObjective::new)
    );

    @Override
    public String typeId() {
        return TYPE_ID;
    }

    @Override
    public boolean distinct() {
        return true;
    }

    @Override
    public int requiredCount() {
        return count;
    }

    @Override
    public String displayName() {
        return "Eat " + count + " different food items";
    }

    @Override
    public Component display() {
        return Component.translatable("goal.createwaymod.distinct_food_count", count);
    }

    @Override
    public Component goal() {
        return Component.translatable("goal.createwaymod.distinct_food");
    }

    @Override
    public Item icon() {
        return Items.BREAD;
    }
}

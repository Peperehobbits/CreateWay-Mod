package com.peperehobbits.createwaymod.mixins;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cazsius.solcarrot.tracking.FoodTracker")
public abstract class SpiceOfLifeMilestoneMessageMixin {
    @Redirect(
        method = {"onFoodEaten", "showChatMessage"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;displayClientMessage(Lnet/minecraft/network/chat/Component;Z)V"
        )
    )
    private static void createway$suppressMilestoneMessages(
        Player player,
        Component message,
        boolean actionBar
    ) {
    }
}

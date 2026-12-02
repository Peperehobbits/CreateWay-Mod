package com.peperehobbits.createwaymod.network;

import com.peperehobbits.createwaymod.CreateWayMod;
import com.peperehobbits.createwaymod.config.CreateWayConfig;
import com.peperehobbits.createwaymod.manager.VoteManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public record VoteScreenAccessPayload(boolean canVote, List<String> selectedDates, boolean accessResponse)
    implements CustomPacketPayload {
    public static final Type<VoteScreenAccessPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(CreateWayMod.MODID, "vote_screen_access"));
    public static final StreamCodec<RegistryFriendlyByteBuf, VoteScreenAccessPayload> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.BOOL,
            VoteScreenAccessPayload::canVote,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(VoteManager.MAX_DATES_PER_BALLOT)),
            VoteScreenAccessPayload::selectedDates,
            ByteBufCodecs.BOOL,
            VoteScreenAccessPayload::accessResponse,
            VoteScreenAccessPayload::new
        );

    public VoteScreenAccessPayload {
        selectedDates = List.copyOf(selectedDates);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void sendTo(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new VoteScreenAccessPayload(canVote(player), List.of(), false));
    }

    public static void sendToAll(MinecraftServer server) {
        if (server.isSingleplayer()) {
            return;
        }
        var data = new VoteManager(server.overworld()).getData();
        boolean canVote = CreateWayConfig.isVoteSystemEnabled() && data != null && !data.isVoteFinished;
        PacketDistributor.sendToAllPlayers(new VoteScreenAccessPayload(canVote, List.of(), false));
    }

    public static boolean canVote(ServerPlayer player) {
        var data = new VoteManager(player.serverLevel()).getData();
        return !player.getServer().isSingleplayer()
            && CreateWayConfig.isVoteSystemEnabled()
            && data != null
            && !data.isVoteFinished;
    }
}

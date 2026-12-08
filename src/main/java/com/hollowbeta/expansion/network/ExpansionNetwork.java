package com.hollowbeta.expansion.network;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.expansion.client.ClientExpansion;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/** Canal separado del canal original hollowbeta:main para no mezclar paquetes. */
public final class ExpansionNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HollowBeta.MODID, "expansion"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, HauntEffectPacket.class,
                HauntEffectPacket::encode, HauntEffectPacket::decode, HauntEffectPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendToPlayer(ServerPlayer player, int effectId, int duration, String line) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new HauntEffectPacket(effectId, duration, line));
    }

    public record HauntEffectPacket(int effectId, int duration, String line) {
        public static void encode(HauntEffectPacket message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.effectId);
            buffer.writeVarInt(message.duration);
            buffer.writeUtf(message.line == null ? "" : message.line, 120);
        }

        public static HauntEffectPacket decode(FriendlyByteBuf buffer) {
            return new HauntEffectPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readUtf(120));
        }

        public static void handle(HauntEffectPacket message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientExpansion.trigger(message.effectId, message.duration, message.line)));
            context.setPacketHandled(true);
        }
    }

    private ExpansionNetwork() {}
}
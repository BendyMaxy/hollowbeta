package com.hollowbeta.dread;

import com.hollowbeta.HollowBeta;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Comandos para probar el mod (solo operadores): /hollow ... */
@Mod.EventBusSubscriber(modid = HollowBeta.MODID)
public final class HollowCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        List<String> names = new ArrayList<>();
        for (Haunts.Haunt h : Haunts.Haunt.values()) names.add(h.name().toLowerCase());

        event.getDispatcher().register(Commands.literal("hollow")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("enter").executes(c -> {
                    DreadManager.enterHollow(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("field").executes(c -> {
                    DreadManager.enterField(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("leave").executes(c -> {
                    DreadManager.leaveHollow(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("layer")
                        .then(Commands.argument("n", IntegerArgumentType.integer(1, 15)).executes(c -> {
                            Story.enter(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "n") + 1);
                            return 1;
                        })))
                .then(Commands.literal("ending").executes(c -> {
                    Story.ending(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("intro").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    com.hollowbeta.network.ModNetwork.sendTo(p, new com.hollowbeta.network.HauntPacket(
                            com.hollowbeta.network.HauntPacket.INTRO, 0, p.getGameProfile().getName()));
                    return 1;
                }))
                .then(Commands.literal("dread")
                        .then(Commands.argument("valor", IntegerArgumentType.integer(0, 100)).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            int v = IntegerArgumentType.getInteger(c, "valor");
                            DreadManager.setDread(p, v);
                            c.getSource().sendSuccess(() -> Component.literal("Miedo = " + v), false);
                            return 1;
                        })))
                .then(Commands.literal("haunt")
                        .then(Commands.argument("nombre", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(names, b))
                                .executes(c -> {
                                    ServerPlayer p = c.getSource().getPlayerOrException();
                                    String n = StringArgumentType.getString(c, "nombre").toUpperCase();
                                    try {
                                        Haunts.Haunt h = Haunts.Haunt.valueOf(n);
                                        boolean ok = Haunts.run(h, p);
                                        c.getSource().sendSuccess(() -> Component.literal(
                                                ok ? "Susto lanzado: " + h.name() : "No se pudo lanzar ahora: " + h.name()), false);
                                    } catch (IllegalArgumentException ex) {
                                        c.getSource().sendFailure(Component.literal("Susto desconocido: " + n));
                                    }
                                    return 1;
                                })))
                .then(Commands.literal("diary")
                        .then(Commands.argument("n", IntegerArgumentType.integer(1, 6)).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            ItemStack book = Diaries.make(IntegerArgumentType.getInteger(c, "n"));
                            if (!p.getInventory().add(book)) p.drop(book, false);
                            return 1;
                        }))));
    }

    private HollowCommands() {}
}

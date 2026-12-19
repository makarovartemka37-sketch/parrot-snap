package com.parrotsnap.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.parrotsnap.capability.ParrotDexProvider;
import com.parrotsnap.entity.ExoticParrotEntity;
import com.parrotsnap.network.ModNetworking;
import com.parrotsnap.network.SyncEncyclopediaPacket;
import com.parrotsnap.registry.ModEntities;
import com.parrotsnap.species.ParrotSpecies;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Parrot;

import java.util.Arrays;

public class ParrotSnapCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("parrotsnap")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("spawn")
                        .then(Commands.argument("species", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(ParrotSpecies.values()).map(ParrotSpecies::getId), builder))
                                .executes(ctx -> {
                                    String id = StringArgumentType.getString(ctx, "species");
                                    ParrotSpecies species = ParrotSpecies.findById(id);
                                    if (species == null) {
                                        ctx.getSource().sendFailure(Component.literal("Unknown species: " + id));
                                        return 0;
                                    }
                                    ServerLevel level = ctx.getSource().getLevel();
                                    var pos = ctx.getSource().getPosition();

                                    if (species.isVanilla()) {
                                        Parrot parrot = EntityType.PARROT.create(level);
                                        if (parrot != null) {
                                            parrot.setPos(pos.x, pos.y + 0.5, pos.z);
                                            if (species.getVanillaVariant() != null) {
                                                parrot.setVariant(species.getVanillaVariant());
                                            }
                                            level.addFreshEntity(parrot);
                                        }
                                    } else {
                                        ExoticParrotEntity parrot = ModEntities.EXOTIC_PARROT.get().create(level);
                                        if (parrot != null) {
                                            parrot.setPos(pos.x, pos.y + 0.5, pos.z);
                                            parrot.setSpecies(species);
                                            level.addFreshEntity(parrot);
                                        }
                                    }

                                    ctx.getSource().sendSuccess(() ->
                                            Component.translatable("command.parrotsnap.spawned", species.getDisplayName())
                                                    .withStyle(ChatFormatting.GREEN), false);
                                    return 1;
                                })))
                .then(Commands.literal("unlockall")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            long day = player.level().getDayTime() / 24000L;
                            player.getCapability(ParrotDexProvider.PARROT_DEX).ifPresent(dex -> {
                                dex.unlockAll(day);
                                ModNetworking.sendToPlayer(player, new SyncEncyclopediaPacket(dex.saveNBT()));
                            });
                            ctx.getSource().sendSuccess(() ->
                                    Component.translatable("command.parrotsnap.unlocked_all")
                                            .withStyle(ChatFormatting.GOLD), false);
                            return 1;
                        }))
                .then(Commands.literal("reset")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            player.getCapability(ParrotDexProvider.PARROT_DEX).ifPresent(dex -> {
                                dex.reset();
                                ModNetworking.sendToPlayer(player, new SyncEncyclopediaPacket(dex.saveNBT()));
                            });
                            ctx.getSource().sendSuccess(() ->
                                    Component.translatable("command.parrotsnap.reset")
                                            .withStyle(ChatFormatting.YELLOW), false);
                            return 1;
                        }))
        );
    }
}

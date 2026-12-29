package dev.tigykalash.castaway.command;

import com.mojang.brigadier.Command;
import dev.tigykalash.castaway.fishing.FishingService;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class CastawayCommands {
    private CastawayCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("castaway")
                        .then(Commands.literal("fish")
                                .then(Commands.literal("cast").executes(context ->
                                        execute(context.getSource(), FishingService.cast(context.getSource().getPlayerOrException()))
                                ))
                                .then(Commands.literal("status").executes(context ->
                                        execute(context.getSource(), FishingService.status(context.getSource().getPlayerOrException()))
                                ))
                                .then(Commands.literal("pool").executes(context ->
                                        execute(context.getSource(), FishingService.pool(context.getSource().getPlayerOrException()))
                                ))
                                .then(Commands.literal("reel").executes(context ->
                                        execute(context.getSource(), FishingService.reel(context.getSource().getPlayerOrException()))
                                ))
                                .then(Commands.literal("slack").executes(context ->
                                        execute(context.getSource(), FishingService.easeLine(context.getSource().getPlayerOrException()))
                                ))
                                .then(Commands.literal("cancel").executes(context ->
                                        execute(context.getSource(), FishingService.cancel(context.getSource().getPlayerOrException()))
                                ))
                                .then(Commands.literal("sell").executes(context ->
                                        execute(context.getSource(), FishingService.sell(context.getSource().getPlayerOrException()))
                                ))
                        )
                        .executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.literal(
                                            "Castaway Fishing: rod RMB on water; R reel; F slack; /castaway fish pool, status, sell"
                                    ),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        })
                )
        );
    }

    private static int execute(CommandSourceStack source, String message) {
        source.sendSuccess(() -> Component.literal(message), false);
        return Command.SINGLE_SUCCESS;
    }
}

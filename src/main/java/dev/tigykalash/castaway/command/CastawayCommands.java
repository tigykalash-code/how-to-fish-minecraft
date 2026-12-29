package dev.tigykalash.castaway.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.tigykalash.castaway.fishing.FishingService;
import dev.tigykalash.castaway.progress.FishingProgressService;
import dev.tigykalash.castaway.progress.UpgradeKind;
import dev.tigykalash.castaway.quest.QuestService;
import dev.tigykalash.castaway.quest.IslandDiscoveryService;
import dev.tigykalash.castaway.shop.FishingShopService;
import com.mojang.brigadier.arguments.IntegerArgumentType;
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
                                .then(Commands.literal("spot").executes(context ->
                                        execute(context.getSource(), FishingService.spot(context.getSource().getPlayerOrException()))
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
                        .then(Commands.literal("shop")
                                .executes(context -> execute(context.getSource(),
                                        FishingShopService.catalog(context.getSource().getPlayerOrException())))
                                .then(Commands.literal("buy")
                                        .then(Commands.argument("id", StringArgumentType.word())
                                                .executes(context -> execute(context.getSource(),
                                                        FishingShopService.buyBait(
                                                                context.getSource().getPlayerOrException(),
                                                                StringArgumentType.getString(context, "id"), 1)))
                                                .then(Commands.argument("bundles", IntegerArgumentType.integer(1, 8))
                                                        .executes(context -> execute(context.getSource(),
                                                                FishingShopService.buyBait(
                                                                        context.getSource().getPlayerOrException(),
                                                                        StringArgumentType.getString(context, "id"),
                                                                        IntegerArgumentType.getInteger(context, "bundles"))))
                                                )
                                        )
                                )
                        )
                        .then(Commands.literal("journal").executes(context ->
                                execute(context.getSource(), FishingProgressService.journal(context.getSource().getPlayerOrException()))
                        ))
                        .then(Commands.literal("rods").executes(context ->
                                execute(context.getSource(), FishingProgressService.rods(context.getSource().getPlayerOrException()))
                        ))
                        .then(Commands.literal("rod")
                                .then(Commands.literal("buy").then(Commands.argument("id", StringArgumentType.word()).executes(context ->
                                        execute(context.getSource(), FishingProgressService.buyRod(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "id")))
                                )))
                                .then(Commands.literal("equip").then(Commands.argument("id", StringArgumentType.word()).executes(context ->
                                        execute(context.getSource(), FishingProgressService.equipRod(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "id")))
                                )))
                        )
                        .then(Commands.literal("reels").executes(context ->
                                execute(context.getSource(), FishingProgressService.reels(context.getSource().getPlayerOrException()))
                        ))
                        .then(Commands.literal("lines").executes(context ->
                                execute(context.getSource(), FishingProgressService.lines(context.getSource().getPlayerOrException()))
                        ))
                        .then(Commands.literal("reel")
                                .then(Commands.literal("buy").then(Commands.argument("id", StringArgumentType.word()).executes(context ->
                                        execute(context.getSource(), FishingProgressService.buyReel(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "id")))
                                )))
                                .then(Commands.literal("equip").then(Commands.argument("id", StringArgumentType.word()).executes(context ->
                                        execute(context.getSource(), FishingProgressService.equipReel(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "id")))
                                )))
                        )
                        .then(Commands.literal("line")
                                .then(Commands.literal("buy").then(Commands.argument("id", StringArgumentType.word()).executes(context ->
                                        execute(context.getSource(), FishingProgressService.buyLine(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "id")))
                                )))
                                .then(Commands.literal("equip").then(Commands.argument("id", StringArgumentType.word()).executes(context ->
                                        execute(context.getSource(), FishingProgressService.equipLine(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "id")))
                                )))
                        )
                        .then(Commands.literal("upgrades").executes(context ->
                                execute(context.getSource(), FishingProgressService.upgrades(context.getSource().getPlayerOrException()))
                        ))
                        .then(Commands.literal("quests").executes(context ->
                                execute(context.getSource(), QuestService.list(context.getSource().getPlayerOrException()))
                        ))
                        .then(Commands.literal("island")
                                .then(Commands.argument("id", StringArgumentType.word()).executes(context -> {
                                    String id = StringArgumentType.getString(context, "id");
                                    String details = switch (id) {
                                        case "harbour" -> "Harbour Island (0, 0): стартовая гавань, торговец, лавка и доска контрактов. Рыбалка: спокойная прибрежная вода.";
                                        case "riverwood" -> "Riverwood (-38, 8): берёзовая роща и речная заводь. Ищи речные виды рыб; зелёные буи ведут обратно к гавани.";
                                        case "coral" -> "Coral Shelf (38, 8): тёплая коралловая отмель. Здесь чаще встречаются морские виды; следуй голубым буям.";
                                        case "deepwatch" -> "Deepwatch (0, 42): глубоководная башня у синего маршрута. Подходит для поиска редких глубоководных рыб.";
                                        case "lighthouse" -> "Lighthouse Isle (0, -70): остров маяка на красном маршруте. Хороший ориентир для дальнего плавания.";
                                        case "wreck" -> "Shipwreck Cove (-66, -45): бухта с затонувшим кораблём и фиолетовым маршрутом. Исследуй воду вокруг обломков.";
                                        case "mangrove" -> "Mangrove Delta (66, -45): мангровая протока на лаймовом маршруте. Здесь можно искать речные и прибрежные виды.";
                                        default -> "Неизвестный остров. Используй: harbour, riverwood, coral, deepwatch, lighthouse, wreck, mangrove.";
                                    };
                                    String discovery = IslandDiscoveryService.discover(
                                            context.getSource().getPlayerOrException(), id);
                                    return execute(context.getSource(), details + "\\n" + discovery);
                                }))
                        )
                        .then(Commands.literal("map").executes(context ->
                                execute(context.getSource(),
                                        "Castaway Archipelago — морские маршруты от гавани (X/Z):\n"
                                                + "Harbour Island: 0, 0 — старт и торговец.\n"
                                                + "Riverwood: -38, 8 — зелёные буи, берёзовая роща.\n"
                                                + "Coral Shelf: 38, 8 — голубые буи, коралловая отмель.\n"
                                                + "Deepwatch: 0, 42 — синие буи, глубоководная башня.\n"
                                                + "Lighthouse Isle: 0, -70 — красные буи, маяк.\n"
                                                + "Shipwreck Cove: -66, -45 — фиолетовые буи, затонувший корабль.\n"
                                                + "Mangrove Delta: 66, -45 — лаймовые буи, мангры.\n"
                                                + "Координаты указаны относительно гавани. Возьми лодку на причале и следуй за буями."
                                )
                        ))
                        .then(Commands.literal("routes").executes(context ->
                                execute(context.getSource(),
                                        "Морские маршруты: /castaway map. Лодки стоят у каждого из семи причалов; цветные буи ведут от гавани к островам."
                                )
                        ))
                        .then(Commands.literal("quest")
                                .then(Commands.literal("claim")
                                        .then(Commands.argument("id", StringArgumentType.word()).executes(context ->
                                                execute(context.getSource(), QuestService.claim(
                                                        context.getSource().getPlayerOrException(),
                                                        StringArgumentType.getString(context, "id")
                                                ))
                                        ))
                                )
                        )
                        .then(Commands.literal("upgrade")
                                .then(Commands.literal("rod").executes(context ->
                                        execute(context.getSource(), FishingProgressService.upgrade(
                                                context.getSource().getPlayerOrException(), UpgradeKind.ROD
                                        ))
                                ))
                                .then(Commands.literal("reel").executes(context ->
                                        execute(context.getSource(), FishingProgressService.upgrade(
                                                context.getSource().getPlayerOrException(), UpgradeKind.REEL
                                        ))
                                ))
                                .then(Commands.literal("line").executes(context ->
                                        execute(context.getSource(), FishingProgressService.upgrade(
                                                context.getSource().getPlayerOrException(), UpgradeKind.LINE
                                        ))
                                ))
                        )
                        .executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.literal(
                                            "Castaway Fishing: /castaway shop; /castaway fish pool, status, sell; /castaway journal; "
                                                    + "/castaway rods, /castaway reels, /castaway lines; /castaway upgrades; /castaway quests"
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

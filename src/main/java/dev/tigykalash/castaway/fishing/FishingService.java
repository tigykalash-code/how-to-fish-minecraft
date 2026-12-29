package dev.tigykalash.castaway.fishing;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class FishingService {
    private static final Map<UUID, FishingSession> ACTIVE_SESSIONS = new ConcurrentHashMap<>();
    private static final Map<UUID, FishingControls> CONTROLS = new ConcurrentHashMap<>();
    private static final int REEL_SIMULATION_TICKS = 8;
    private static final FishingControls NO_INPUT = new FishingControls(false, false);

    private FishingService() {
    }

    public static String cast(ServerPlayer player) {
        FishingSession current = ACTIVE_SESSIONS.get(player.getUUID());
        if (current != null) {
            return "У тебя уже есть активная рыбалка. Используй /castaway fish status.";
        }

        Optional<FishProfile> selectedFish = FishCatalog.selectFor(player);
        if (selectedFish.isEmpty()) {
            return "В этом водоёме сейчас не находится подходящей рыбы.";
        }

        FishProfile fish = selectedFish.get();
        int biteDelay = ThreadLocalRandom.current().nextInt(100, 181);
        ACTIVE_SESSIONS.put(player.getUUID(), new FishingSession(fish, biteDelay));
        CONTROLS.put(player.getUUID(), NO_INPUT);

        return "Заброс! Следи за водой и жди поклёвки. Место ловли и время суток влияют на вид рыбы.";
    }

    /**
     * Called when a player uses the vanilla fishing rod. The vanilla hook is
     * intentionally suppressed while this project prototype owns the fishing loop.
     */
    public static String useRod(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null) {
            return cast(player);
        }

        return switch (session.state()) {
            case WAITING_FOR_BITE -> "Снасть в воде. Жди поклёвки.";
            case HOOKED -> "Поклёвка! Удерживай R, чтобы подтягивать леску, или F, чтобы ослаблять.";
            case REELING -> "Рыба на крючке! R — подтягивать, F — ослаблять леску.";
            case LANDED -> "Улов готов.";
            case ESCAPED -> "Рыба ушла. Забрось удочку ещё раз.";
        };
    }

    /**
     * Receives client input. The server verifies that the player is still
     * holding a fishing rod before accepting reeling controls.
     */
    public static void updateControls(ServerPlayer player, boolean reeling, boolean slack) {
        UUID playerId = player.getUUID();
        if (!ACTIVE_SESSIONS.containsKey(playerId)) {
            return;
        }

        boolean holdingRod = player.getMainHandItem().is(Items.FISHING_ROD)
                || player.getOffhandItem().is(Items.FISHING_ROD);

        if (!holdingRod) {
            CONTROLS.put(playerId, NO_INPUT);
            return;
        }

        // Slack has priority if both keys are pressed.
        CONTROLS.put(playerId, new FishingControls(reeling && !slack, slack));
    }

    public static String status(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null) {
            return "Сейчас ты не рыбачишь. Возьми удочку и нажми ПКМ.";
        }

        return describe(session);
    }

    public static String reel(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null) {
            return "Сначала забрось удочку.";
        }
        if (session.state() == FishingSession.State.WAITING_FOR_BITE) {
            return "Пока нет поклёвки. Подожди немного.";
        }
        if (session.state() == FishingSession.State.HOOKED) {
            session.beginReeling();
        }
        if (session.state() != FishingSession.State.REELING) {
            return "Сейчас вываживание невозможно.";
        }

        for (int tick = 0; tick < REEL_SIMULATION_TICKS; tick++) {
            double resistance = ThreadLocalRandom.current().nextDouble(0.25, 0.8);
            FishingSession.State state = session.applyReelInput(0.55, resistance);
            if (state != FishingSession.State.REELING) {
                break;
            }
        }

        return finishOrDescribe(player, session);
    }

    public static String easeLine(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null || session.state() != FishingSession.State.REELING) {
            return "Сначала нужна поклёвка и начатое вываживание.";
        }

        session.easeLine(16.0);
        return String.format(
                java.util.Locale.ROOT,
                "Ты ослабил леску. Натяжение теперь %.0f%%.",
                session.lineTension()
        );
    }

    public static String cancel(ServerPlayer player) {
        UUID playerId = player.getUUID();
        FishingSession removed = ACTIVE_SESSIONS.remove(playerId);
        CONTROLS.remove(playerId);
        return removed == null ? "Активной рыбалки нет." : "Ты завершил рыбалку.";
    }

    public static String sell(ServerPlayer player) {
        int fishCount = 0;
        int emeraldReward = 0;

        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(Items.COD)) {
                continue;
            }

            Component customName = stack.get(DataComponents.CUSTOM_NAME);
            if (customName == null) {
                continue;
            }

            Optional<FishCatalog.CaughtFish> caughtFish = FishCatalog.parseCatchName(customName.getString());
            if (caughtFish.isEmpty()) {
                continue;
            }

            int count = stack.getCount();
            fishCount += count;
            emeraldReward += count * caughtFish.get().sellPrice();
            stack.shrink(count);
        }

        if (fishCount == 0) {
            return "В инвентаре нет улова из Castaway Fishing.";
        }

        player.getInventory().placeItemBackInInventory(
                new ItemStack(Items.EMERALD, emeraldReward),
                Prediction.SERVER_ONLY
        );
        return "Продано рыб: " + fishCount + ". Получено изумрудов: " + emeraldReward + ".";
    }

    public static void tick(MinecraftServer server) {
        for (Map.Entry<UUID, FishingSession> entry : ACTIVE_SESSIONS.entrySet()) {
            UUID playerId = entry.getKey();
            FishingSession session = entry.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);

            if (player == null) {
                ACTIVE_SESSIONS.remove(playerId);
                CONTROLS.remove(playerId);
                continue;
            }

            if (session.state() == FishingSession.State.WAITING_FOR_BITE) {
                if (session.tickWaitingForBite()) {
                    player.sendSystemMessage(Component.literal(
                            "Поклёвка! Удерживай R для вываживания. F ослабляет леску."
                    ));
                }
                if (server.getTickCount() % 10 == 0) {
                    player.connection.send(new ClientboundSetActionBarTextPacket(Component.literal(describe(session))));
                }
                continue;
            }

            FishingControls controls = CONTROLS.getOrDefault(playerId, NO_INPUT);

            if (session.state() == FishingSession.State.HOOKED && controls.reeling()) {
                session.beginReeling();
            }

            if (session.state() == FishingSession.State.REELING) {
                if (controls.slack()) {
                    session.easeLine(0.9);
                } else if (controls.reeling()) {
                    double resistance = fishResistance(server.getTickCount(), playerId);
                    session.applyReelInput(0.72, resistance);
                }

                if (session.state() == FishingSession.State.LANDED
                        || session.state() == FishingSession.State.ESCAPED) {
                    String result = finishOrDescribe(player, session);
                    player.sendSystemMessage(Component.literal(result));
                    CONTROLS.remove(playerId);
                    continue;
                }
            }

            if (server.getTickCount() % 5 == 0) {
                player.connection.send(new ClientboundSetActionBarTextPacket(Component.literal(describe(session))));
            }
        }
    }

    private static double fishResistance(int serverTick, UUID playerId) {
        // A smooth resistance pulse gives the fish short surges and calmer moments.
        double phase = (serverTick + (playerId.hashCode() & 0x7fffffff) % 97) / 11.0;
        return 0.48 + Math.sin(phase) * 0.34;
    }

    private static String describe(FishingSession session) {
        return switch (session.state()) {
            case WAITING_FOR_BITE -> "Ожидание поклёвки: около "
                    + Math.max(0, (session.biteTicksRemaining() + 19) / 20) + " сек.";
            case HOOKED -> "Поклёвка! Удерживай R для вываживания.";
            case REELING -> String.format(
                    java.util.Locale.ROOT,
                    "Вываживание — леска: %.0f%% | рыба: %.0f%% | R тянуть / F ослабить",
                    session.lineTension(), session.fishStamina()
            );
            case LANDED -> "Рыба почти у берега!";
            case ESCAPED -> "Рыба ушла.";
        };
    }

    private static String finishOrDescribe(ServerPlayer player, FishingSession session) {
        switch (session.state()) {
            case LANDED -> {
                ItemStack catchStack = new ItemStack(Items.COD);
                catchStack.set(
                        DataComponents.CUSTOM_NAME,
                        Component.literal(FishCatalog.formatCatchName(session.fish(), session.catchWeightKg()))
                );
                player.getInventory().placeItemBackInInventory(catchStack, Prediction.SERVER_ONLY);
                ACTIVE_SESSIONS.remove(player.getUUID());
                return String.format(
                        java.util.Locale.ROOT,
                        "Поймана %s (%.2f кг, %s). Продать улов: /castaway fish sell.",
                        session.fish().displayName(),
                        session.catchWeightKg(),
                        session.fish().rarity().name().toLowerCase(java.util.Locale.ROOT)
                );
            }
            case ESCAPED -> {
                ACTIVE_SESSIONS.remove(player.getUUID());
                return "Рыба сорвалась! Попробуй чередовать подтягивание и ослабление лески.";
            }
            default -> {
                return describe(session);
            }
        }
    }

    private record FishingControls(boolean reeling, boolean slack) {
    }
}

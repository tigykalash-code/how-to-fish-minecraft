package dev.tigykalash.castaway.fishing;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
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
    private static final int REEL_SIMULATION_TICKS = 8;

    private FishingService() {
    }

    public static String cast(ServerPlayer player) {
        FishingSession current = ACTIVE_SESSIONS.get(player.getUUID());
        if (current != null) {
            return "У тебя уже есть активная рыбалка. Используй /castaway fish status.";
        }

        var profiles = FishCatalog.all().stream().toList();
        if (profiles.isEmpty()) {
            return "Каталог рыб пока пуст.";
        }

        FishProfile fish = profiles.get(ThreadLocalRandom.current().nextInt(profiles.size()));
        int biteDelay = ThreadLocalRandom.current().nextInt(80, 161);
        ACTIVE_SESSIONS.put(player.getUUID(), new FishingSession(fish, biteDelay));

        return "Ты забросил снасть. Жди поклёвки — примерно "
                + Math.max(1, biteDelay / 20) + "–" + Math.max(1, (biteDelay + 19) / 20)
                + " секунд.";
    }

    public static String status(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null) {
            return "Сейчас ты не рыбачишь. Начни командой /castaway fish cast.";
        }

        return switch (session.state()) {
            case WAITING_FOR_BITE -> "Ожидание поклёвки: осталось около "
                    + Math.max(0, (session.biteTicksRemaining() + 19) / 20) + " сек.";
            case HOOKED -> "Поклёвка! Начинай вываживание: /castaway fish reel.";
            case REELING -> String.format(
                    java.util.Locale.ROOT,
                    "Рыба на крючке. Натяжение лески: %.0f%%. Выносливость рыбы: %.0f%%.",
                    session.lineTension(), session.fishStamina()
            );
            case LANDED -> "Улов уже готов.";
            case ESCAPED -> "Рыба ушла.";
        };
    }

    public static String reel(ServerPlayer player) {
        FishingSession session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null) {
            return "Сначала забрось снасть: /castaway fish cast.";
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
        FishingSession removed = ACTIVE_SESSIONS.remove(player.getUUID());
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

            Optional<FishProfile> profile = FishCatalog.findByDisplayName(customName.getString());
            if (profile.isEmpty()) {
                continue;
            }

            int count = stack.getCount();
            fishCount += count;
            emeraldReward += count * profile.get().baseSellPrice();
            stack.shrink(count);
        }

        if (fishCount == 0) {
            return "В инвентаре нет улова из Castaway Fishing.";
        }

        player.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, emeraldReward), Prediction.SERVER_ONLY);
        return "Продано рыб: " + fishCount + ". Получено изумрудов: " + emeraldReward + ".";
    }

    public static void tick(MinecraftServer server) {
        ACTIVE_SESSIONS.forEach((playerId, session) -> {
            if (session.state() != FishingSession.State.WAITING_FOR_BITE) {
                return;
            }

            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player != null && session.tickWaitingForBite()) {
                player.sendSystemMessage(Component.literal("Поклёвка! Используй /castaway fish reel."));
            }
        });
    }

    private static String finishOrDescribe(ServerPlayer player, FishingSession session) {
        switch (session.state()) {
            case LANDED -> {
                ItemStack catchStack = new ItemStack(Items.COD);
                catchStack.set(DataComponents.CUSTOM_NAME, Component.literal(session.fish().displayName()));
                player.getInventory().placeItemBackInInventory(catchStack, Prediction.SERVER_ONLY);
                ACTIVE_SESSIONS.remove(player.getUUID());
                return "Поймана рыба: " + session.fish().displayName()
                        + " (" + session.fish().rarity().name().toLowerCase(java.util.Locale.ROOT)
                        + "). Продать улов: /castaway fish sell.";
            }
            case ESCAPED -> {
                ACTIVE_SESSIONS.remove(player.getUUID());
                return "Рыба сорвалась! Попробуй чередовать вываживание и ослабление лески.";
            }
            default -> {
                return String.format(
                        java.util.Locale.ROOT,
                        "Вываживание продолжается. Натяжение: %.0f%%, выносливость: %.0f%%. Команды: reel / slack.",
                        session.lineTension(), session.fishStamina()
                );
            }
        }
    }
}

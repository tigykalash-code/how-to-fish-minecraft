package dev.tigykalash.castaway.progress;

import dev.tigykalash.castaway.CastawayFishingMod;
import dev.tigykalash.castaway.fishing.FishCatalog;
import dev.tigykalash.castaway.fishing.FishProfile;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

public final class FishingProgressService {
    public static final AttachmentType<FishingProgress> PROGRESS = AttachmentRegistry.create(
            CastawayFishingMod.id("fishing_progress"),
            builder -> builder
                    .initializer(FishingProgress::empty)
                    .persistent(FishingProgress.CODEC)
                    .copyOnDeath()
    );

    private FishingProgressService() {
    }

    public static FishingProgress get(ServerPlayer player) {
        return player.getAttachedOrCreate(PROGRESS);
    }

    public static void recordCatch(ServerPlayer player, FishProfile fish, double weightKg) {
        player.setAttached(PROGRESS, get(player).recordCatch(fish, weightKg));
    }

    public static void recordEarnings(ServerPlayer player, int amount) {
        if (amount > 0) {
            player.setAttached(PROGRESS, get(player).addEarnings(amount));
        }
    }

    public static String journal(ServerPlayer player) {
        FishingProgress progress = get(player);
        String recordFish = FishCatalog.find(progress.recordFishId())
                .map(FishProfile::displayName)
                .orElse("пока нет");

        String mostCaught = progress.fishCatches().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .flatMap(entry -> FishCatalog.find(entry.getKey())
                        .map(profile -> profile.displayName() + " × " + entry.getValue()))
                .orElse("пока нет");

        String upgrades = "Удочка " + progress.rodLevel()
                + " • Катушка " + progress.reelLevel()
                + " • Леска " + progress.lineLevel();

        return "Журнал рыбака\n"
                + "Всего поймано: " + progress.totalCatches() + "\n"
                + "Открыто видов: " + progress.discoveredSpecies() + "/" + FishCatalog.size() + "\n"
                + "Самая тяжёлая рыба: " + recordFish + " — "
                + String.format(java.util.Locale.ROOT, "%.2f кг", progress.heaviestCatchKg()) + "\n"
                + "Чаще всего ловил: " + mostCaught + "\n"
                + "Всего заработано: " + progress.totalEarnings() + " изумрудов\n"
                + upgrades;
    }

    public static String upgrades(ServerPlayer player) {
        FishingProgress progress = get(player);
        StringBuilder message = new StringBuilder("Улучшения снастей (максимум уровень 3):");

        for (UpgradeKind kind : UpgradeKind.values()) {
            int level = progress.level(kind);
            message.append("\n")
                    .append(kind.displayName())
                    .append(": уровень ")
                    .append(level)
                    .append("/").append(UpgradeKind.MAX_LEVEL);

            if (level < UpgradeKind.MAX_LEVEL) {
                message.append(", следующее улучшение — ")
                        .append(kind.nextUpgradeCost(level))
                        .append(" изумрудов; команда /castaway upgrade ")
                        .append(kind.commandName());
            } else {
                message.append(" — максимум");
            }
        }

        return message.toString();
    }

    public static String upgrade(ServerPlayer player, UpgradeKind kind) {
        FishingProgress progress = get(player);
        int currentLevel = progress.level(kind);

        if (currentLevel >= UpgradeKind.MAX_LEVEL) {
            return kind.displayName() + " уже улучшена до максимального уровня.";
        }

        int cost = kind.nextUpgradeCost(currentLevel);
        int emeralds = countEmeralds(player);

        if (emeralds < cost) {
            return "Не хватает изумрудов. Нужно: " + cost + ", у тебя: " + emeralds + ".";
        }

        removeEmeralds(player, cost);
        player.setAttached(PROGRESS, progress.withUpgrade(kind));

        return "Улучшение куплено: " + kind.displayName()
                + " теперь уровня " + (currentLevel + 1) + ". "
                + upgradeEffect(kind, currentLevel + 1);
    }

    private static String upgradeEffect(UpgradeKind kind, int level) {
        return switch (kind) {
            case ROD -> "Поклёвка приходит быстрее.";
            case REEL -> "Подтягивание сильнее утомляет рыбу.";
            case LINE -> "Леска лучше выдерживает рывки.";
        };
    }

    private static int countEmeralds(ServerPlayer player) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            var stack = player.getInventory().getItem(slot);
            if (stack.is(Items.EMERALD)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void removeEmeralds(ServerPlayer player, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            var stack = player.getInventory().getItem(slot);
            if (!stack.is(Items.EMERALD)) {
                continue;
            }

            int removed = Math.min(stack.getCount(), remaining);
            stack.shrink(removed);
            remaining -= removed;
        }

        if (remaining != 0) {
            throw new IllegalStateException("Inventory changed while purchasing an upgrade.");
        }
    }
}

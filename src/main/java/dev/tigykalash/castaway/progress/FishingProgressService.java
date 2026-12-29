package dev.tigykalash.castaway.progress;

import dev.tigykalash.castaway.CastawayFishingMod;
import dev.tigykalash.castaway.fishing.FishCatalog;
import dev.tigykalash.castaway.fishing.FishProfile;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import dev.tigykalash.castaway.progress.RodType;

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
                + "Снасти: " + progress.equippedRod().displayName() + " / "
                + progress.equippedReel().displayName() + " / " + progress.equippedLine().displayName() + "\n"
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

    public static String rods(ServerPlayer player) {
        FishingProgress progress = get(player);
        StringBuilder out = new StringBuilder("Удочки (выбрана: ").append(progress.equippedRod().displayName()).append("):");
        for (RodType rod : RodType.values()) {
            out.append("\n").append(progress.ownedRodIds().contains(rod.id()) ? "[открыта] " : "[закрыта] ")
                    .append(rod.id()).append(" — ").append(rod.displayName())
                    .append(rod.price() > 0 ? " (" + rod.price() + " изумрудов)" : "")
                    .append(rod.id().equals(progress.equippedRodId()) ? " [выбрана]" : "")
                    .append("\n  ").append(rod.description());
        }
        return out.append("\nКупить: /castaway rod buy <id>; выбрать: /castaway rod equip <id>.").toString();
    }

    public static String buyRod(ServerPlayer player, String id) {
        RodType rod = RodType.find(id).orElse(null);
        if (rod == null) return "Неизвестная удочка. Список: /castaway rods.";
        FishingProgress progress = get(player);
        if (progress.ownedRodIds().contains(rod.id())) return "Эта удочка уже разблокирована.";
        int emeralds = countEmeralds(player);
        if (emeralds < rod.price()) return "Не хватает изумрудов. Нужно: " + rod.price() + ", у тебя: " + emeralds + ".";
        removeEmeralds(player, rod.price());
        player.setAttached(PROGRESS, progress.unlockRod(rod));
        return "Разблокирована " + rod.displayName() + "! Выбрать: /castaway rod equip " + rod.id() + ".";
    }

    public static String equipRod(ServerPlayer player, String id) {
        RodType rod = RodType.find(id).orElse(null);
        if (rod == null) return "Неизвестная удочка. Список: /castaway rods.";
        FishingProgress progress = get(player);
        if (!progress.ownedRodIds().contains(rod.id())) return "Удочка закрыта. Купить: /castaway rod buy " + rod.id() + ".";
        player.setAttached(PROGRESS, progress.equipRod(rod));
        return "Выбрана " + rod.displayName() + ". " + rod.description();
    }

    public static String reels(ServerPlayer player) {
        FishingProgress progress = get(player);
        StringBuilder out = new StringBuilder("Катушки (выбрана: ").append(progress.equippedReel().displayName()).append("):");
        for (ReelType reel : ReelType.values()) {
            out.append("\n").append(progress.ownedReelIds().contains(reel.id()) ? "[открыта] " : "[закрыта] ")
                    .append(reel.id()).append(" — ").append(reel.displayName())
                    .append(reel.price() > 0 ? " (" + reel.price() + " изумрудов)" : "")
                    .append(reel.id().equals(progress.equippedReelId()) ? " [выбрана]" : "")
                    .append("\n  ").append(reel.description());
        }
        return out.append("\nКупить: /castaway reel buy <id>; выбрать: /castaway reel equip <id>.").toString();
    }

    public static String lines(ServerPlayer player) {
        FishingProgress progress = get(player);
        StringBuilder out = new StringBuilder("Лески (выбрана: ").append(progress.equippedLine().displayName()).append("):");
        for (LineType line : LineType.values()) {
            out.append("\n").append(progress.ownedLineIds().contains(line.id()) ? "[открыта] " : "[закрыта] ")
                    .append(line.id()).append(" — ").append(line.displayName())
                    .append(line.price() > 0 ? " (" + line.price() + " изумрудов)" : "")
                    .append(line.id().equals(progress.equippedLineId()) ? " [выбрана]" : "")
                    .append("\n  ").append(line.description());
        }
        return out.append("\nКупить: /castaway line buy <id>; выбрать: /castaway line equip <id>.").toString();
    }

    public static String buyReel(ServerPlayer player, String id) {
        ReelType reel = ReelType.find(id).orElse(null);
        if (reel == null) return "Неизвестная катушка. Список: /castaway reels.";
        FishingProgress progress = get(player);
        if (progress.ownedReelIds().contains(reel.id())) return "Эта катушка уже разблокирована.";
        if (countEmeralds(player) < reel.price()) return "Не хватает изумрудов. Нужно: " + reel.price() + ".";
        removeEmeralds(player, reel.price());
        player.setAttached(PROGRESS, progress.unlockReel(reel));
        return "Разблокирована катушка «" + reel.displayName() + "». Выбрать: /castaway reel equip " + reel.id() + ".";
    }

    public static String equipReel(ServerPlayer player, String id) {
        ReelType reel = ReelType.find(id).orElse(null);
        if (reel == null) return "Неизвестная катушка. Список: /castaway reels.";
        FishingProgress progress = get(player);
        if (!progress.ownedReelIds().contains(reel.id())) return "Катушка закрыта. Купить: /castaway reel buy " + reel.id() + ".";
        player.setAttached(PROGRESS, progress.equipReel(reel));
        return "Выбрана катушка «" + reel.displayName() + "». " + reel.description();
    }

    public static String buyLine(ServerPlayer player, String id) {
        LineType line = LineType.find(id).orElse(null);
        if (line == null) return "Неизвестная леска. Список: /castaway lines.";
        FishingProgress progress = get(player);
        if (progress.ownedLineIds().contains(line.id())) return "Эта леска уже разблокирована.";
        if (countEmeralds(player) < line.price()) return "Не хватает изумрудов. Нужно: " + line.price() + ".";
        removeEmeralds(player, line.price());
        player.setAttached(PROGRESS, progress.unlockLine(line));
        return "Разблокирована леска «" + line.displayName() + "». Выбрать: /castaway line equip " + line.id() + ".";
    }

    public static String equipLine(ServerPlayer player, String id) {
        LineType line = LineType.find(id).orElse(null);
        if (line == null) return "Неизвестная леска. Список: /castaway lines.";
        FishingProgress progress = get(player);
        if (!progress.ownedLineIds().contains(line.id())) return "Леска закрыта. Купить: /castaway line buy " + line.id() + ".";
        player.setAttached(PROGRESS, progress.equipLine(line));
        return "Выбрана леска «" + line.displayName() + "». " + line.description();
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

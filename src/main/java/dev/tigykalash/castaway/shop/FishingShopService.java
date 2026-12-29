package dev.tigykalash.castaway.shop;

import dev.tigykalash.castaway.fishing.BaitKind;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Server-authoritative fishing supply shop.
 *
 * <p>The shop logic is command-accessible now. Physical island traders and
 * graphical trading screens will be connected when the adventure map is built.</p>
 */
public final class FishingShopService {
    private static final int MAX_BUNDLES_PER_PURCHASE = 8;

    private FishingShopService() {
    }

    public static String catalog(ServerPlayer player) {
        StringBuilder message = new StringBuilder("Лавка рыбака\n")
                .append("Баланс изумрудов: ").append(countEmeralds(player)).append("\n")
                .append("Наживка продаётся упаковками:");
        for (BaitKind bait : BaitKind.values()) {
            if (bait == BaitKind.NONE) continue;
            message.append("\n")
                    .append(bait.id()).append(" — ").append(bait.displayName())
                    .append(": ").append(bait.packSize()).append(" шт. за ")
                    .append(bait.packPrice()).append(" изумруда.");
        }
        message.append("\nПокупка: /castaway shop buy <id> [упаковки 1-8].")
                .append("\nСнасти: /castaway rods, /castaway reels, /castaway lines.")
                .append("\nУлучшения: /castaway upgrades.");
        return message.toString();
    }

    public static String buyBait(ServerPlayer player, String id, int bundles) {
        if (bundles < 1 || bundles > MAX_BUNDLES_PER_PURCHASE) {
            return "За один раз можно купить от 1 до " + MAX_BUNDLES_PER_PURCHASE + " упаковок.";
        }

        BaitKind bait = BaitKind.find(id).orElse(null);
        if (bait == null || bait == BaitKind.NONE || bait.item() == null) {
            return "Такой наживки нет в продаже. Используй /castaway shop.";
        }

        int cost = Math.multiplyExact(bait.packPrice(), bundles);
        int balance = countEmeralds(player);
        if (balance < cost) {
            return "Не хватает изумрудов. Нужно: " + cost + ", у тебя: " + balance + ".";
        }

        int itemCount = Math.multiplyExact(bait.packSize(), bundles);
        removeEmeralds(player, cost);
        player.getInventory().placeItemBackInInventory(
                new ItemStack(bait.item(), itemCount),
                Prediction.SERVER_ONLY
        );
        return "Куплено: " + bait.displayName() + " × " + itemCount
                + ". Потрачено изумрудов: " + cost + ".";
    }

    private static int countEmeralds(ServerPlayer player) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(Items.EMERALD)) total += stack.getCount();
        }
        return total;
    }

    private static void removeEmeralds(ServerPlayer player, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(Items.EMERALD)) continue;
            int removed = Math.min(stack.getCount(), remaining);
            stack.shrink(removed);
            remaining -= removed;
        }
        if (remaining != 0) {
            throw new IllegalStateException("Inventory changed while purchasing bait.");
        }
    }
}

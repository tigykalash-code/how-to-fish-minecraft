package dev.tigykalash.castaway.quest;

import com.mojang.serialization.Codec;
import dev.tigykalash.castaway.CastawayFishingMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

/** One-time exploration rewards, persisted per player and copied on death. */
public final class IslandDiscoveryService {
    private static final AttachmentType<Set<String>> DISCOVERED = AttachmentRegistry.create(
            CastawayFishingMod.id("discovered_islands"),
            builder -> builder.initializer(Set::of)
                    .persistent(Codec.STRING.listOf().xmap(Set::copyOf, set -> set.stream().sorted().toList()))
                    .copyOnDeath()
    );

    private IslandDiscoveryService() {}

    public static String discover(ServerPlayer player, String islandId) {
        int reward = switch (islandId) {
            case "harbour" -> 2;
            case "riverwood", "coral" -> 3;
            case "deepwatch", "lighthouse" -> 4;
            case "wreck", "mangrove" -> 5;
            default -> 0;
        };
        if (reward == 0) return "Неизвестный остров. Используй: harbour, riverwood, coral, deepwatch, lighthouse, wreck, mangrove.";
        Set<String> current = player.getAttachedOrCreate(DISCOVERED);
        if (current.contains(islandId)) return "Остров уже отмечен в журнале исследований. Награда за повторное посещение не выдаётся.";
        Set<String> updated = new java.util.HashSet<>(current);
        updated.add(islandId);
        player.setAttached(DISCOVERED, Set.copyOf(updated));
        player.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, reward), Prediction.SERVER_ONLY);
        return "Новое открытие записано в журнал! Награда за исследование: " + reward + " изумруд(а).";
    }
}

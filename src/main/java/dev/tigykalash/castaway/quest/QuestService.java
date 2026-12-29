package dev.tigykalash.castaway.quest;

import dev.tigykalash.castaway.CastawayFishingMod;
import dev.tigykalash.castaway.progress.FishingProgress;
import dev.tigykalash.castaway.progress.FishingProgressService;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class QuestService {
    public static final AttachmentType<QuestState> QUEST_STATE = AttachmentRegistry.create(
            CastawayFishingMod.id("quest_state"),
            builder -> builder
                    .initializer(QuestState::empty)
                    .persistent(QuestState.CODEC)
                    .copyOnDeath()
    );

    private QuestService() {
    }

    public static String list(ServerPlayer player) {
        FishingProgress progress = FishingProgressService.get(player);
        QuestState state = player.getAttachedOrCreate(QUEST_STATE);
        StringBuilder message = new StringBuilder("Контракты рыбака:");

        for (FishermanQuest quest : FishermanQuest.values()) {
            message.append("\n")
                    .append(quest.title())
                    .append(" — ")
                    .append(quest.description())
                    .append(" [")
                    .append(quest.progressText(progress))
                    .append("]");

            if (state.hasClaimed(quest.id())) {
                message.append(" — награда получена");
            } else if (quest.isComplete(progress)) {
                message.append(" — ГОТОВО! /castaway quest claim ")
                        .append(quest.id());
            } else {
                message.append(" — награда: ")
                        .append(quest.emeraldReward())
                        .append(" изумрудов");
            }
        }

        return message.toString();
    }

    public static String claim(ServerPlayer player, String questId) {
        FishermanQuest quest = FishermanQuest.find(questId).orElse(null);
        if (quest == null) {
            return "Неизвестное задание. Посмотри список: /castaway quests.";
        }

        QuestState state = player.getAttachedOrCreate(QUEST_STATE);
        if (state.hasClaimed(quest.id())) {
            return "Награда за задание «" + quest.title() + "» уже была получена.";
        }

        FishingProgress progress = FishingProgressService.get(player);
        if (!quest.isComplete(progress)) {
            return "Задание ещё не выполнено: " + quest.progressText(progress) + ".";
        }

        // Persist the claim before granting items so the reward cannot be duplicated.
        player.setAttached(QUEST_STATE, state.claim(quest.id()));
        player.getInventory().placeItemBackInInventory(
                new ItemStack(Items.EMERALD, quest.emeraldReward()),
                Prediction.SERVER_ONLY
        );

        return "Задание «" + quest.title() + "» выполнено! Получено изумрудов: "
                + quest.emeraldReward() + ".";
    }
}

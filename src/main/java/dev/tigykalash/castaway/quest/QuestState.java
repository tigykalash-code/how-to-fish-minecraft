package dev.tigykalash.castaway.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Tracks which one-time quest rewards a player has already claimed.
 */
public record QuestState(Set<String> claimedQuestIds) {
    private static final Codec<Set<String>> STRING_SET_CODEC = Codec.STRING.listOf()
            .xmap(ids -> Set.copyOf(ids), ids -> ids.stream().sorted().toList());

    public static final Codec<QuestState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            STRING_SET_CODEC.optionalFieldOf("claimed_quest_ids", Set.of())
                    .forGetter(QuestState::claimedQuestIds)
    ).apply(instance, QuestState::new));

    public QuestState {
        claimedQuestIds = Set.copyOf(Objects.requireNonNull(claimedQuestIds, "claimedQuestIds"));
        if (claimedQuestIds.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("Claimed quest IDs cannot be blank.");
        }
    }

    public static QuestState empty() {
        return new QuestState(Set.of());
    }

    public boolean hasClaimed(String questId) {
        return claimedQuestIds.contains(questId);
    }

    public QuestState claim(String questId) {
        Objects.requireNonNull(questId, "questId");
        if (questId.isBlank()) {
            throw new IllegalArgumentException("Quest ID cannot be blank.");
        }
        if (hasClaimed(questId)) {
            throw new IllegalStateException("This quest reward has already been claimed.");
        }

        Set<String> updated = new HashSet<>(claimedQuestIds);
        updated.add(questId);
        return new QuestState(updated);
    }
}

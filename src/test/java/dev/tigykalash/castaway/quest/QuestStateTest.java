package dev.tigykalash.castaway.quest;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestStateTest {
    @Test
    void claimingAQuestReturnsANewImmutableState() {
        QuestState empty = QuestState.empty();
        QuestState claimed = empty.claim("first_catches");

        assertFalse(empty.hasClaimed("first_catches"));
        assertTrue(claimed.hasClaimed("first_catches"));
        assertEquals(1, claimed.claimedQuestIds().size());
        assertThrows(UnsupportedOperationException.class,
                () -> claimed.claimedQuestIds().add("another_quest"));
    }

    @Test
    void duplicateClaimsAreRejected() {
        QuestState claimed = QuestState.empty().claim("first_catches");
        assertThrows(IllegalStateException.class, () -> claimed.claim("first_catches"));
    }

    @Test
    void inputSetIsDefensivelyCopied() {
        HashSet<String> ids = new HashSet<>();
        ids.add("first_catches");
        QuestState state = new QuestState(ids);
        ids.add("heavy_trophy");

        assertEquals(1, state.claimedQuestIds().size());
    }
}

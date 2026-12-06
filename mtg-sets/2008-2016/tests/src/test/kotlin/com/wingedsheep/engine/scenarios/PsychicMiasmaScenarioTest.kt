package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Psychic Miasma (SOM #76) — {1}{B} sorcery.
 *
 * "Target player discards a card. If a land card is discarded this way, return Psychic Miasma to
 * its owner's hand."
 *
 * Covers what the snapshot can't see: the target player (not the caster) picks the discard, the
 * land check reads the card actually discarded, and a land discard pulls the resolving spell off
 * the stack back to its owner's hand instead of the graveyard (ruling).
 */
class PsychicMiasmaScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Psychic Miasma")
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withCardInHand(2, "Forest")
        .withCardInHand(2, "Grizzly Bears")
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.castAndDiscard(cardName: String) {
        castSpellTargetingPlayer(1, "Psychic Miasma", 2).error shouldBe null
        resolveStack()
        val decision = getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        withClue("the target player chooses the discard") {
            decision.playerId shouldBe player2Id
        }
        selectCards(listOf(findCardsInHand(2, cardName).single())).error shouldBe null
    }

    init {
        test("discarding a land returns Psychic Miasma to its owner's hand") {
            val game = board()
            game.castAndDiscard("Forest")

            game.isInGraveyard(2, "Forest") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe true
            withClue("Psychic Miasma goes back to hand, not to the graveyard") {
                game.isInHand(1, "Psychic Miasma") shouldBe true
                game.isInGraveyard(1, "Psychic Miasma") shouldBe false
            }
            game.state.stack.size shouldBe 0
        }

        test("discarding a nonland card puts Psychic Miasma into the graveyard") {
            val game = board()
            game.castAndDiscard("Grizzly Bears")

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Forest") shouldBe true
            withClue("no land was discarded, so the spell resolves into the graveyard") {
                game.isInGraveyard(1, "Psychic Miasma") shouldBe true
                game.isInHand(1, "Psychic Miasma") shouldBe false
            }
        }

        test("a target player with an empty hand discards nothing and the spell isn't returned") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Psychic Miasma")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Psychic Miasma", 2).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Psychic Miasma") shouldBe true
            game.isInHand(1, "Psychic Miasma") shouldBe false
        }
    }
}

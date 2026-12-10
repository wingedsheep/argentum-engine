package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Advice from the Fae (SHM #28) — {2/U}{2/U}{2/U} Sorcery.
 *
 *   Look at the top five cards of your library. If you control more creatures than each other
 *   player, put two of those cards into your hand. Otherwise, put one of them into your hand. Then
 *   put the rest on the bottom of your library in any order.
 *
 * The keep count is a conditional amount read on resolution: strictly more creatures than every
 * other player keeps two; a tie keeps one (2008-05-01 ruling).
 */
class AdviceFromTheFaeScenarioTest : ScenarioTestBase() {
    init {
        fun board(myCreatures: Int, theirCreatures: Int): TestGame {
            val builder = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Advice from the Fae")
                .withLandsOnBattlefield(1, "Island", 6)
            repeat(myCreatures) { builder.withCardOnBattlefield(1, "Grizzly Bears") }
            repeat(theirCreatures) { builder.withCardOnBattlefield(2, "Grizzly Bears") }
            repeat(6) { builder.withCardInLibrary(1, "Island") }
            builder.withCardInLibrary(2, "Island")
            return builder
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
        }

        fun TestGame.castAndKeep(expectedKeep: Int) {
            val handBefore = handSize(1)
            withClue("cast should succeed") { castSpell(1, "Advice from the Fae").error shouldBe null }
            if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay()
            resolveStack()

            val look = getPendingDecision()
            withClue("a choice among the top five cards, keeping exactly $expectedKeep") {
                (look is SelectCardsDecision) shouldBe true
                look as SelectCardsDecision
                look.options.size shouldBe 5
                look.minSelections shouldBe expectedKeep
                look.maxSelections shouldBe expectedKeep
            }
            selectCards((look as SelectCardsDecision).options.take(expectedKeep)).error shouldBe null

            val order = getPendingDecision()
            if (order is ReorderLibraryDecision) {
                submitDecision(OrderedResponse(order.id, order.cards)).error shouldBe null
            }
            resolveStack()

            withClue("kept cards go to hand (the spell itself left hand)") {
                handSize(1) shouldBe handBefore - 1 + expectedKeep
                librarySize(1) shouldBe 6 - expectedKeep
            }
        }

        test("controlling more creatures than each other player keeps two") {
            board(myCreatures = 2, theirCreatures = 1).castAndKeep(2)
        }

        test("a tie in creature count keeps only one") {
            board(myCreatures = 1, theirCreatures = 1).castAndKeep(1)
        }
    }
}

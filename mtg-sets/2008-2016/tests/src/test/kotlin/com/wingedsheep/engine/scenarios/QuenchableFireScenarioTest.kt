package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.StopDelayedTrigger
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * Quenchable Fire (CON #70) — {3}{R} Sorcery. "Quenchable Fire deals 3 damage to target player or
 * planeswalker. It deals an additional 3 damage to that player or planeswalker at the beginning of
 * your next upkeep step unless that player or that planeswalker's controller pays {U} before that
 * step."
 */
class QuenchableFireScenarioTest : ScenarioTestBase() {

    private fun game() = scenario()
        .withPlayers()
        .withCardInHand(1, "Quenchable Fire")
        .withLandsOnBattlefield(1, "Mountain", 4)
        .withLandsOnBattlefield(2, "Island", 1)
        .withCardInLibrary(1, "Mountain").withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Island").withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** From player 1's first main phase to the upkeep of their next turn, past player 2's turn. */
    private fun TestGame.toCastersNextUpkeep() {
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        state.activePlayerId shouldBe player1Id
        resolveStack()
    }

    init {
        test("unpaid, it deals 3 now and 3 more at the caster's next upkeep") {
            val game = game()
            game.castSpellTargetingPlayer(1, "Quenchable Fire", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17

            game.toCastersNextUpkeep()
            game.getLifeTotal(2) shouldBe 14
        }

        test("the targeted player pays {U} as a special action and takes no more damage") {
            val game = game()
            game.castSpellTargetingPlayer(1, "Quenchable Fire", 2).error shouldBe null
            game.resolveStack()
            game.passPriority()

            val offer = game.getLegalActions(2).single { it.action is StopDelayedTrigger }
            offer.description shouldBe "Pay {U}: stop Quenchable Fire's delayed trigger"
            game.execute(offer.action).error shouldBe null
            game.state.stack.shouldBeEmpty()
            game.state.priorityPlayerId shouldBe game.player2Id

            game.toCastersNextUpkeep()
            game.getLifeTotal(2) shouldBe 17
        }
    }
}

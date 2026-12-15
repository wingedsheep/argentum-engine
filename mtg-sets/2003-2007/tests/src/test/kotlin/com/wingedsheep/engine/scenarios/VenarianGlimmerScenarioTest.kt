package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Venarian Glimmer (PLC #52) — {X}{U} instant: target player reveals their hand; you choose a
 * nonland card with mana value X or less from it; that player discards it. The X cap is read
 * at resolution inside the hand pick's filter.
 */
class VenarianGlimmerScenarioTest : ScenarioTestBase() {

    init {
        fun board() = scenario()
            .withPlayers("Caster", "Victim")
            .withCardInHand(1, "Venarian Glimmer")
            .withLandsOnBattlefield(1, "Island", 3)
            .withCardInHand(2, "Grizzly Bears") // MV 2
            .withCardInHand(2, "Hill Giant")    // MV 4
            .withCardInHand(2, "Forest")        // land
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.castGlimmer(x: Int): ExecutionResult {
            val glimmer = findCardsInHand(1, "Venarian Glimmer").single()
            val result = execute(CastSpell(player1Id, glimmer, listOf(ChosenTarget.Player(player2Id)), x))
            if (result.error == null && hasPendingDecision()) submitManaSourcesAutoPay()
            return result
        }

        test("only nonland cards with mana value X or less can be chosen; the chosen one is discarded") {
            val game = board()
            game.castGlimmer(2).error shouldBe null
            game.resolveStack()

            val decision = game.state.pendingDecision as SelectCardsDecision
            decision.playerId shouldBe game.player1Id
            val bears = game.findCardsInHand(2, "Grizzly Bears").single()
            withClue("Grizzly Bears (MV 2 = X) is the only legal pick") {
                decision.options shouldContainExactly listOf(bears)
            }
            withClue("Hill Giant (MV 4) and Forest are shown but not selectable") {
                decision.nonSelectableOptions shouldContainExactlyInAnyOrder listOf(
                    game.findCardsInHand(2, "Hill Giant").single(),
                    game.findCardsInHand(2, "Forest").single(),
                )
            }

            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Hill Giant") shouldBe true
            game.isInHand(2, "Forest") shouldBe true
        }

        test("with no nonland card at mana value X or less, nothing is discarded") {
            val game = board()
            game.castGlimmer(1).error shouldBe null
            game.resolveStack()

            game.state.pendingDecision shouldBe null
            game.isInHand(2, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Hill Giant") shouldBe true
            game.isInHand(2, "Forest") shouldBe true
            game.isInGraveyard(1, "Venarian Glimmer") shouldBe true
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Goblin Guide (ZEN #126) — {R} Creature — Goblin Scout 2/2.
 *
 * "Haste. Whenever this creature attacks, defending player reveals the top card of their library.
 * If it's a land card, that player puts it into their hand."
 *
 * Pins that the reveal reads the *defending* player's library, that a land goes to that player's
 * hand, and that a nonland card stays on top of their library.
 */
class GoblinGuideScenarioTest : ScenarioTestBase() {

    private fun TestGame.attackWithGuide() {
        advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Goblin Guide" to 2)).error shouldBe null
        resolveStack()
    }

    init {
        test("a land on top of the defending player's library goes to their hand") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Goblin Guide", summoningSickness = false)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.attackWithGuide()

            withClue("the Forest moves to the defending player's hand") {
                game.isInHand(2, "Forest") shouldBe true
                game.handSize(2) shouldBe 1
                game.librarySize(2) shouldBe 1
            }
            withClue("the attacker's library and hand are untouched") {
                game.librarySize(1) shouldBe 1
                game.handSize(1) shouldBe 0
            }
        }

        test("a nonland card stays on top of the defending player's library") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Goblin Guide", summoningSickness = false)
                .withCardInLibrary(2, "Hill Giant")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.attackWithGuide()

            game.handSize(2) shouldBe 0
            game.librarySize(2) shouldBe 2
            game.isInGraveyard(2, "Hill Giant") shouldBe false
            game.state.getEntity(game.state.getLibrary(game.state.turnOrder[1]).first())
                ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.name shouldBe "Hill Giant"
        }
    }
}

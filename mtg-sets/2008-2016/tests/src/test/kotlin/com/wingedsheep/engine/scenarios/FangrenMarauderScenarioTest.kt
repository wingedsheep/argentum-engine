package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Fangren Marauder (MBS #79) — {5}{G} Creature — Beast, 5/5.
 *
 * "Whenever an artifact is put into a graveyard from the battlefield, you may gain 5 life."
 *
 * Any artifact counts, including an opponent's.
 */
class FangrenMarauderScenarioTest : ScenarioTestBase() {

    private fun shatterGame(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Fangren Marauder")
        .withCardInHand(1, "Shatter")
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withCardOnBattlefield(2, "Ornithopter")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Fangren Marauder") {
            test("an opponent's artifact going to the graveyard lets you gain 5 life") {
                val game = shatterGame()
                game.castSpell(1, "Shatter", game.findPermanent("Ornithopter")!!).error shouldBe null
                game.resolveStack()

                withClue("the may trigger asks whether to gain life") {
                    game.hasPendingDecision() shouldBe true
                }
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Ornithopter") shouldBe true
                game.getLifeTotal(1) shouldBe 25
            }

            test("declining gains no life") {
                val game = shatterGame()
                game.castSpell(1, "Shatter", game.findPermanent("Ornithopter")!!).error shouldBe null
                game.resolveStack()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 20
            }
        }
    }
}

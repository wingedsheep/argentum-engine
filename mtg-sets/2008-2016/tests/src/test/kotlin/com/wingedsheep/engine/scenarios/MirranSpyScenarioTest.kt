package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Mirran Spy (MBS #26) — {2}{U} Creature — Drone, 1/3.
 *
 * "Flying
 *  Whenever you cast an artifact spell, you may untap target creature."
 */
class MirranSpyScenarioTest : ScenarioTestBase() {

    private fun TestGame.isTapped(id: EntityId): Boolean = state.getEntity(id)?.has<TappedComponent>() == true

    init {
        context("Mirran Spy") {
            test("casting an artifact spell untaps the target creature") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Mirran Spy")
                    .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                    .withCardInHand(1, "Memnite")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Memnite").error shouldBe null
                game.selectTargets(listOf(bears)).error shouldBe null
                game.resolveStack()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                withClue("the Bears were untapped and Memnite resolved") {
                    game.isTapped(bears) shouldBe false
                    game.isOnBattlefield("Memnite") shouldBe true
                }
            }

            test("a non-artifact spell doesn't trigger it") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Mirran Spy")
                    .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                    .withCardInHand(1, "Llanowar Elves")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Llanowar Elves").error shouldBe null
                withClue("no trigger asks for a target") { game.hasPendingDecision() shouldBe false }
                game.resolveStack()
                game.isTapped(bears) shouldBe true
            }
        }
    }
}

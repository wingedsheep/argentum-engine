package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Flickerwisp (EVE #6) — {1}{W}{W} Creature — Elemental 3/1.
 *
 *   Flying
 *   When this creature enters, exile another target permanent. Return that card to the
 *   battlefield under its owner's control at the beginning of the next end step.
 *
 * Proves the timing of the return: a permanent exiled before the end step comes back at this
 * turn's end step, but one exiled *during* an end step (here by a second Flickerwisp returning
 * at that end step) misses it and comes back at the next turn's end step.
 */
class FlickerwispScenarioTest : ScenarioTestBase() {

    init {
        test("exiles another permanent and returns it under its owner's control at this turn's end step") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Flickerwisp")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Flickerwisp").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()

            withClue("the Bears are exiled until the end step") {
                game.findPermanent("Grizzly Bears") shouldBe null
                game.isInExile(2, "Grizzly Bears") shouldBe true
            }

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")
            withClue("the Bears came back at the beginning of this turn's end step") { bears shouldNotBe null }
            game.state.getEntity(bears!!)?.get<ControllerComponent>()?.playerId shouldBe game.player2Id
        }

        test("a permanent exiled during an end step returns at the next turn's end step") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Flickerwisp")
                .withCardOnBattlefield(1, "Flickerwisp")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(2, "Grizzly Bears")
                // The opponent draws on turn 2.
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            // The new Flickerwisp exiles the one already in play; it returns at this end step.
            val firstWisp = game.findPermanent("Flickerwisp")!!
            game.castSpell(1, "Flickerwisp").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(firstWisp)).error shouldBe null
            game.resolveStack()
            game.findPermanents("Flickerwisp").size shouldBe 1

            // At the end step the first Flickerwisp returns, and its enters trigger exiles the Bears.
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            withClue("the returning Flickerwisp's trigger asks for a target") {
                game.findPermanents("Flickerwisp").size shouldBe 2
                game.hasPendingDecision() shouldBe true
            }
            game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()

            withClue("this end step has already begun, so the Bears stay in exile through it") {
                game.isInExile(2, "Grizzly Bears") shouldBe true
            }

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            withClue("still exiled at the start of the next turn") {
                game.isInExile(2, "Grizzly Bears") shouldBe true
            }

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")
            withClue("the Bears return at the next turn's end step") { bears shouldNotBe null }
            game.state.getEntity(bears!!)?.get<ControllerComponent>()?.playerId shouldBe game.player2Id
        }
    }
}

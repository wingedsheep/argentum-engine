package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Predatory Advantage (ARB #58) — {3}{R}{G} Enchantment
 *
 *   At the beginning of each opponent's end step, if that player didn't cast a creature spell this
 *   turn, create a 2/2 green Lizard creature token.
 *
 * "That player" is the opponent whose end step it is, and only *creature* spells count: a
 * noncreature spell leaves the Lizard coming. Never triggers on the controller's own end step.
 */
class PredatoryAdvantageScenarioTest : ScenarioTestBase() {

    private fun build(activePlayer: Int) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Predatory Advantage")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withLandsOnBattlefield(2, "Forest", 3)
        .withCardInHand(2, "Grizzly Bears")
        .withCardInHand(2, "Giant Growth")
        .apply { repeat(5) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Island") } }
        .withActivePlayer(activePlayer)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Predatory Advantage") {

            test("an opponent who cast no spell gives you a Lizard") {
                val game = build(activePlayer = 2)
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                val lizards = game.findPermanents("Lizard Token")
                lizards shouldHaveSize 1
                game.state.projectedState.getController(lizards.single()) shouldBe game.player1Id
            }

            test("an opponent who cast only a noncreature spell still gives you a Lizard") {
                val game = build(activePlayer = 2)
                val bears = game.findPermanents("Grizzly Bears").single()
                game.castSpell(2, "Giant Growth", bears).error shouldBe null
                game.resolveStack()

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                game.findPermanents("Lizard Token") shouldHaveSize 1
            }

            test("an opponent who cast a creature spell gives you nothing") {
                val game = build(activePlayer = 2)
                game.castSpell(2, "Grizzly Bears").error shouldBe null
                game.resolveStack()

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                withClue("the opponent cast a creature spell this turn") {
                    game.findPermanents("Lizard Token").shouldBeEmpty()
                }
            }

            test("your own end step makes no Lizard") {
                val game = build(activePlayer = 1)
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                game.findPermanents("Lizard Token").shouldBeEmpty()
            }
        }
    }
}

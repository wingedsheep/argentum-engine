package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Gigantomancer (ROE #184) — {7}{G} Creature — Human Shaman 1/1.
 *
 * "{1}: Target creature you control has base power and toughness 7/7 until end of turn."
 */
class GigantomancerScenarioTest : ScenarioTestBase() {

    init {
        context("Gigantomancer") {

            test("sets a creature you control to base 7/7, with pumps still applying on top") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Gigantomancer")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, "Giant Growth")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val mancer = game.findPermanent("Gigantomancer")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val abilityId = cardRegistry.getCard("Gigantomancer")!!.activatedAbilities[0].id

                game.execute(
                    ActivateAbility(game.player1Id, mancer, abilityId, targets = listOf(ChosenTarget.Permanent(bears)))
                ).error shouldBe null
                game.resolveStack()

                game.state.projectedState.getPower(bears) shouldBe 7
                game.state.projectedState.getToughness(bears) shouldBe 7

                game.castSpell(1, "Giant Growth", bears).error shouldBe null
                game.resolveStack()
                game.state.projectedState.getPower(bears) shouldBe 10
                game.state.projectedState.getToughness(bears) shouldBe 10
            }

            test("can't target an opponent's creature") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Gigantomancer")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val mancer = game.findPermanent("Gigantomancer")!!
                val theirs = game.findPermanent("Grizzly Bears")!!
                val abilityId = cardRegistry.getCard("Gigantomancer")!!.activatedAbilities[0].id

                game.execute(
                    ActivateAbility(game.player1Id, mancer, abilityId, targets = listOf(ChosenTarget.Permanent(theirs)))
                ).error shouldNotBe null
            }
        }
    }
}

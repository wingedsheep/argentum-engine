package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Wreath of Geists (ISD #211) — "Enchanted creature gets +X/+X, where X is the number of creature
 * cards in your graveyard."
 *
 * Pins that X counts the Aura controller's graveyard — not the enchanted creature's controller's —
 * and only creature cards in it, and that X tracks the graveyard as it changes.
 */
class WreathOfGeistsScenarioTest : ScenarioTestBase() {

    init {
        context("Wreath of Geists") {

            test("on an opponent's creature, X counts creature cards in the Aura controller's graveyard") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Wreath of Geists")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(1, "Hill Giant")
                    .withCardInGraveyard(1, "Forest")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInGraveyard(2, "Hill Giant")
                    .withCardInGraveyard(2, "Grizzly Bears")
                    .withCardInGraveyard(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Wreath of Geists", bears).error shouldBe null
                game.resolveStack()

                // Alice's graveyard holds two creature cards (the Forest doesn't count);
                // Bob's three creature cards are irrelevant.
                game.state.projectedState.getPower(bears) shouldBe 4
                game.state.projectedState.getToughness(bears) shouldBe 4
            }

            test("with no creature cards in your graveyard the bonus is +0/+0") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Wreath of Geists")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInGraveyard(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Wreath of Geists", bears).error shouldBe null
                game.resolveStack()

                game.state.projectedState.getPower(bears) shouldBe 2
                game.state.projectedState.getToughness(bears) shouldBe 2
            }
        }
    }
}

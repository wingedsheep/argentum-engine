package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Undying Rage (TSP #184) — {2}{R} Enchantment — Aura.
 *
 *   Enchant creature
 *   Enchanted creature gets +2/+2 and can't block.
 *   When this Aura is put into a graveyard from the battlefield, return it to its owner's hand.
 */
class UndyingRageScenarioTest : ScenarioTestBase() {

    init {
        test("enchanted creature gets +2/+2") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Undying Rage")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Undying Rage", bears).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Undying Rage") shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getToughness(bears) shouldBe 4
        }

        test("enchanted creature can't block") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(2, "Undying Rage", "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldNotBe null
        }

        test("when the enchanted creature is destroyed, Undying Rage returns to its owner's hand") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Undying Rage")
                .withCardInHand(1, "Doom Blade")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Undying Rage", bears).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Undying Rage") shouldBe true

            game.castSpell(1, "Doom Blade", bears).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Undying Rage") shouldBe false
            game.isInGraveyard(1, "Undying Rage") shouldBe false
            game.isInHand(1, "Undying Rage") shouldBe true
        }

        test("if it fizzles it goes to the graveyard from the stack and doesn't return") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Undying Rage")
                .withCardInHand(1, "Shock")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Undying Rage", bears).error shouldBe null
            // Holding priority, kill the target in response.
            game.castSpell(1, "Shock", bears).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Undying Rage") shouldBe true
            game.isInHand(1, "Undying Rage") shouldBe false
        }
    }
}

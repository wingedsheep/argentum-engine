package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Hivestone — Creatures you control are Slivers in addition to their other creature types.
 */
class HivestoneScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("First", "Second")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        test("your creatures are Slivers beside their own types, so a Sliver lord reaches them but not an opponent's") {
            val game = board()
                .withCardOnBattlefield(1, "Hivestone")
                .withCardOnBattlefield(1, "Might Sliver")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val projected = game.state.projectedState
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!

            projected.getSubtypes(bears) shouldBe setOf("Bear", "Sliver")
            projected.getPower(bears) shouldBe 4
            projected.getToughness(bears) shouldBe 4

            projected.getSubtypes(giant) shouldBe setOf("Giant")
            projected.getPower(giant) shouldBe 3

            // Already a Sliver: still just a Sliver, and its own bonus applies once.
            val might = game.findPermanent("Might Sliver")!!
            projected.getSubtypes(might) shouldBe setOf("Sliver")
            projected.getPower(might) shouldBe 4

            // Only creatures: the artifact itself doesn't become a Sliver.
            projected.hasSubtype(game.findPermanent("Hivestone")!!, "Sliver") shouldBe false
        }

        test("the type and the lord's bonus end when Hivestone leaves the battlefield") {
            val game = board()
                .withCardOnBattlefield(1, "Hivestone")
                .withCardOnBattlefield(1, "Might Sliver")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Shatter")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 4

            game.castSpell(1, "Shatter", game.findPermanent("Hivestone")).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Hivestone") shouldBe true
            game.state.projectedState.getSubtypes(bears) shouldBe setOf("Bear")
            game.state.projectedState.getPower(bears) shouldBe 2
        }

        test("a creature spell isn't a Sliver spell, so Root Sliver doesn't keep it from being countered") {
            val game = board()
                .withCardOnBattlefield(1, "Hivestone")
                .withCardOnBattlefield(1, "Root Sliver")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(2, "Counterspell")
                .withLandsOnBattlefield(2, "Island", 2)
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.passPriority()
            game.castSpellTargetingStackSpell(2, "Counterspell", "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}

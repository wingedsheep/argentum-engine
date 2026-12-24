package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Fool's Demise (TSP #64) — {4}{U} Enchantment — Aura.
 *
 * "Enchant creature
 *  When enchanted creature dies, return that card to the battlefield under your control.
 *  When this Aura is put into a graveyard from the battlefield, return it to its owner's hand."
 */
class FoolsDemiseScenarioTest : ScenarioTestBase() {

    /** Alice's Fool's Demise on Bob's Grizzly Bears; Alice holds [spells] and the mana for them. */
    private fun demiseOnBobsBears(vararg spells: String, bearsIsToken: Boolean = false): TestGame {
        val builder = scenario()
            .withPlayers("Alice", "Bob")
            .withCardOnBattlefield(2, "Grizzly Bears", isToken = bearsIsToken)
            .withCardAttachedTo(1, "Fool's Demise", "Grizzly Bears")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withLandsOnBattlefield(1, "Swamp", 1)
            .withLandsOnBattlefield(1, "Plains", 6)
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        spells.forEach { builder.withCardInHand(1, it) }
        return builder.build()
    }

    private fun TestGame.boltBears() {
        castSpell(1, "Lightning Bolt", findPermanent("Grizzly Bears")!!).error shouldBe null
    }

    init {
        test("an opponent's creature returns under your control and the Aura returns to your hand") {
            val game = demiseOnBobsBears("Lightning Bolt")

            game.boltBears()
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.isInGraveyard(2, "Grizzly Bears") shouldBe false
            game.isOnBattlefield("Fool's Demise") shouldBe false
            game.isInHand(1, "Fool's Demise") shouldBe true
        }

        test("both abilities trigger when the Aura and the creature are destroyed together (ruling)") {
            val game = demiseOnBobsBears("Planar Cleansing")

            game.castSpell(1, "Planar Cleansing").error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.isInHand(1, "Fool's Demise") shouldBe true
        }

        test("the creature goes to the Aura's controller, the Aura to its owner") {
            val game = demiseOnBobsBears("Lightning Bolt")
            val aura = game.findPermanent("Fool's Demise")!!
            game.state = game.state.updateEntity(aura) { it.with(ControllerComponent(game.player2Id)) }

            game.boltBears()
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(bears) shouldBe game.player2Id
            game.isInHand(1, "Fool's Demise") shouldBe true
            game.isInHand(2, "Fool's Demise") shouldBe false
        }

        test("a creature card exiled from the graveyard in response does not return") {
            val game = demiseOnBobsBears("Lightning Bolt", "Coffin Purge")

            game.boltBears()
            // Both players pass once: the Bolt resolves and both triggers go on the stack.
            game.passPriority().error shouldBe null
            game.passPriority().error shouldBe null
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.state.stack.size shouldBe 2

            game.castSpellTargetingGraveyardCard(1, "Coffin Purge", 2, "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Fool's Demise") shouldBe true
        }

        test("a token does not return, but the Aura still does") {
            val game = demiseOnBobsBears("Lightning Bolt", bearsIsToken = true)

            game.boltBears()
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isInHand(1, "Fool's Demise") shouldBe true
        }
    }
}

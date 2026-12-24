package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DebtOfLoyaltyScenarioTest : ScenarioTestBase() {
    init {
        test("laying the shield does not steal the creature until destruction would occur") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Debt of Loyalty")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Debt of Loyalty", bear).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(bear) shouldBe game.player2Id
            game.castSpell(1, "Lightning Bolt", bear).error shouldBe null
            game.passPriority().error shouldBe null
            game.passPriority().error shouldBe null
            game.state.stack.isEmpty() shouldBe true
            game.state.projectedState.getController(bear) shouldBe game.player1Id
            game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe true
        }

        test("a temporary controller keeps the creature after the temporary effect wears off") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ray of Command")
                .withCardInHand(1, "Debt of Loyalty")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Plains", 5)
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            for (spell in listOf("Ray of Command", "Debt of Loyalty", "Lightning Bolt")) {
                game.castSpell(1, spell, bear).error shouldBe null
                game.resolveStack()
            }
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getController(bear) shouldBe game.player1Id
        }

        test("the controller can regenerate with a static ability instead of the shield") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Debt of Loyalty")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardOnBattlefield(2, "Clergy of the Holy Nimbus")
                .build()
            val cleric = game.findPermanent("Clergy of the Holy Nimbus")!!
            game.castSpell(1, "Debt of Loyalty", cleric).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", cleric).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()?.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(cleric) shouldBe game.player2Id
            game.state.getEntity(cleric)!!.has<TappedComponent>() shouldBe true
        }

        test("the creature's controller can spend a different shield and keep this one for later") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Debt of Loyalty")
                .withCardsInHand(1, "Lightning Bolt", 2)
                .withLandsOnBattlefield(1, "Plains", 3)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Regeneration", "Grizzly Bears")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Debt of Loyalty", bear).error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Regeneration")!!,
                cardRegistry.getCard("Regeneration")!!.script.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", bear).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()?.playerId shouldBe game.player2Id
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(bear) shouldBe game.player2Id
            game.castSpell(1, "Lightning Bolt", bear).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(bear) shouldBe game.player1Id
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class MarjhanScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificing a creature untaps Marjhan only during its controller's upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marjhan", tapped = true)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            val serpent = game.findPermanent("Marjhan")!!
            val ability = cardRegistry.getCard("Marjhan")!!.script.activatedAbilities.first()
            fun untap(sacrifice: String) = ActivateAbility(
                game.player1Id, serpent, ability.id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent(sacrifice)!!))
            )
            game.execute(untap("Grizzly Bears")).error shouldBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.state.getEntity(serpent)!!.has<TappedComponent>() shouldBe true
            game.resolveStack()
            game.state.getEntity(serpent)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            (game.execute(untap("Hill Giant")).error != null) shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("it shrinks to damage an attacker without flying, and never one with flying") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marjhan")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Storm Crow")
                .withActivePlayer(2)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            val serpent = game.findPermanent("Marjhan")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Marjhan")!!.script.activatedAbilities.last()
            fun ping(target: String) = ActivateAbility(
                game.player1Id, serpent, ability.id, listOf(ChosenTarget.Permanent(game.findPermanent(target)!!))
            )
            game.declareAttackers(mapOf("Grizzly Bears" to 1, "Storm Crow" to 1)).error shouldBe null
            game.passPriority()
            (game.execute(ping("Storm Crow")).error != null) shouldBe true
            game.execute(ping("Grizzly Bears")).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(serpent) shouldBe 7
            game.state.getEntity(bears)!!.get<DamageComponent>()!!.amount shouldBe 1
        }

        test("it is sacrificed when its controller's last Island is destroyed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marjhan")
                .withCardOnBattlefield(1, "Island")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Stone Rain")
                .build()
            game.castSpell(1, "Stone Rain", game.findPermanent("Island")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Marjhan") shouldBe true
        }
    }
}

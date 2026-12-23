package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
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
    }
}

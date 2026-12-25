package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EdgarMasterMachinistScenarioTest : ScenarioTestBase() {
    init {
        test("One artifact cast from the graveyard enters tapped and spends the allowance") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Edgar, Master Machinist")
                .withCardInGraveyard(1, "Ornithopter")
                .withCardInGraveyard(1, "Sol Ring")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellFromGraveyard(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            val artifact = game.findPermanent("Ornithopter")!!
            game.state.getEntity(artifact)!!.has<TappedComponent>() shouldBe true
            val second = game.findCardsInGraveyard(1, "Sol Ring").single()
            game.getLegalActions(1).any { (it.action as? CastSpell)?.cardId == second && it.isAffordable } shouldBe false
        }
    }
}

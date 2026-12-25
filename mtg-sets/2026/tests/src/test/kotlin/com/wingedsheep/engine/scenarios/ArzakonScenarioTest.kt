package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArzakonScenarioTest : ScenarioTestBase() {

    init {
        test("minus three makes a Black Lotus artifact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Arzakon")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Arzakon")!!
            val ability = cardRegistry.getCard("Arzakon")!!.script.activatedAbilities.get(1)
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val lotus = game.findPermanents("Black Lotus").single()
            game.state.getEntity(lotus)!!.get<CardComponent>()!!.manaValue shouldBe 0
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GreensleevesScenarioTest : ScenarioTestBase() {

    init {
        test("the Badger token has the printed mana value") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Greensleeves")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Greensleeves")!!
            val ability = cardRegistry.getCard("Greensleeves")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Giant Badger")!!
            game.state.projectedState.getPower(permanent) shouldBe 2
            game.state.projectedState.getToughness(permanent) shouldBe 2

            game.state.getEntity(permanent)!!.get<CardComponent>()!!.manaValue shouldBe 3
        }
    }
}

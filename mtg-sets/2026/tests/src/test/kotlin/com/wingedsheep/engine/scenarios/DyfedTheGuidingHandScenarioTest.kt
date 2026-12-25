package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DyfedTheGuidingHandScenarioTest : ScenarioTestBase() {

    init {
        test("both Powerstones enter tapped") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dyfed, the Guiding Hand")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Dyfed, the Guiding Hand")!!
            val ability = cardRegistry.getCard("Dyfed, the Guiding Hand")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val stones = game.findPermanents("Powerstone")
            stones.size shouldBe 2
            stones.all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PearlCollectorScenarioTest : ScenarioTestBase() {

    init {
        test("the card itself acquires lifelink") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Pearl Collector")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val source = game.findPermanent("Pearl Collector")!!
            val ability = cardRegistry.getCard("Pearl Collector")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id, targets = listOf(ChosenTarget.Permanent(bear)))).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.state.getEntity(bear)!!.get<CardComponent>()!!.baseKeywords.contains(Keyword.LIFELINK) shouldBe true
            game.state.projectedState.hasKeyword(bear, Keyword.LIFELINK) shouldBe true
        }
    }
}

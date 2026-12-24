package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VulshokFactoryScenarioTest : ScenarioTestBase() {

    init {
        test("a sacrificed Factory supplies its last known charge count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Vulshok Factory")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val factory = game.findPermanent("Vulshok Factory")!!
            game.state = game.state.updateEntity(factory) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 4)))
            }
            val ability = cardRegistry.getCard("Vulshok Factory")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, factory, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Vulshok Factory") shouldBe true
            val golem = game.findPermanent("Golem Token")!!
            game.state.projectedState.getPower(golem) shouldBe 4
            game.state.projectedState.hasKeyword(golem, Keyword.HASTE) shouldBe true
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JovensFerretsScenarioTest : ScenarioTestBase() {
    init {
        test("only actual blockers tap at end of combat and miss their next untap") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Joven's Ferrets")
                .withCardOnBattlefield(2, "Wall of Stone")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val ferrets = game.findPermanent("Joven's Ferrets")!!
            val wall = game.findPermanent("Wall of Stone")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Joven's Ferrets" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.state.projectedState.getToughness(ferrets) shouldBe 3
            game.declareBlockers(mapOf("Wall of Stone" to listOf("Joven's Ferrets"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.state.getEntity(wall)!!.has<TappedComponent>() shouldBe false
            game.resolveStack()
            game.state.getEntity(wall)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getEntity(wall)!!.has<TappedComponent>() shouldBe true
        }
    }
}

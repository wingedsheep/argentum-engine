package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SawtoothOgreScenarioTest : ScenarioTestBase() {
    init {
        test("the delayed point of damage goes to the blocker after combat damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sawtooth Ogre")
                .withCardOnBattlefield(2, "Wall of Stone")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Sawtooth Ogre" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Stone" to listOf("Sawtooth Ogre"))).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()

            val wall = game.findPermanent("Wall of Stone")!!
            game.state.getEntity(wall)!!.get<DamageComponent>()!!.amount shouldBe 4
        }
    }
}

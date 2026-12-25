package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShadowPuppeteersScenarioTest : ScenarioTestBase() {

    init {
        test("a flying attacker keeps its creature types and gains Dragon for one turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Shadow Puppeteers")
                .withCardOnBattlefield(1, "Cloud Sprite")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val sprite = game.findPermanent("Cloud Sprite")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Cloud Sprite" to 2)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(sprite) shouldBe 4
            game.state.projectedState.hasSubtype(sprite, "Faerie") shouldBe true
            game.state.projectedState.hasSubtype(sprite, "Dragon") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getPower(sprite) shouldBe 1
            game.state.projectedState.hasSubtype(sprite, "Dragon") shouldBe false
        }
    }
}

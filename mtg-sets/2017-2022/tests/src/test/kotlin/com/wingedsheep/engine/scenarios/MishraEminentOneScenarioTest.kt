package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MishraEminentOneScenarioTest : ScenarioTestBase() {
    init {
        test("the Warform copy has haste and is sacrificed at the next end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mishra, Eminent One")
                .withCardOnBattlefield(1, "Mind Stone")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stone = game.findPermanent("Mind Stone")!!
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            if (game.hasPendingDecision()) game.selectTargets(listOf(stone)).error shouldBe null
            game.resolveStack()
            val copy = game.findPermanent("Mishra's Warform")!!
            game.state.projectedState.getPower(copy) shouldBe 4
            game.state.projectedState.getToughness(copy) shouldBe 4
            game.state.projectedState.hasKeyword(copy, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isOnBattlefield("Mishra's Warform") shouldBe false
            game.isOnBattlefield("Mind Stone") shouldBe true
        }
    }
}

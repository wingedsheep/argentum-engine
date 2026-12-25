package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TemptWithMayhemScenarioTest : ScenarioTestBase() {

    init {
        test("a declined offer still produces one copy for the caster") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tempt with Mayhem")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Island", 3)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .withCardInHand(1, "Divination")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Divination").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.castSpellTargetingStackSpell(1, "Tempt with Mayhem", "Divination").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 4
        }
    }
}

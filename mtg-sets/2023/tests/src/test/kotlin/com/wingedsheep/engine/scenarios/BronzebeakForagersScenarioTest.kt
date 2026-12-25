package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BronzebeakForagersScenarioTest : ScenarioTestBase() {

    init {
        test("the exiled permanent comes back as the Foragers leave") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Bronzebeak Foragers")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Bronzebeak Foragers").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
                game.resolveStack()
            }
            game.isInExile(2, "Hill Giant") shouldBe true
            game.castSpell(1, "Unsummon", game.findPermanent("Bronzebeak Foragers")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MeatsqueakHoardLordScenarioTest : ScenarioTestBase() {

    init {
        test("two deaths in separate spells still make only one Food") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Meatsqueak, Hoard Lord")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Shock")
                .withCardInHand(1, "Shock")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Shock", game.findPermanent("Walking Corpse")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.findPermanents("Food").size shouldBe 1
        }
    }
}

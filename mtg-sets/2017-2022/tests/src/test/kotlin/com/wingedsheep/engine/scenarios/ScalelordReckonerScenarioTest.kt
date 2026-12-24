package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ScalelordReckonerScenarioTest : ScenarioTestBase() {
    init {
        test("the Dragon trigger reaches only the player who targeted it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Scalelord Reckoner")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val dragon = game.findPermanent("Scalelord Reckoner")!!
            game.castSpell(1, "Lightning Bolt", dragon).error shouldBe null
            val victim = game.findPermanent("Grizzly Bears")!!
            if (game.state.pendingDecision is ChooseTargetsDecision) game.selectTargets(listOf(victim))
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Scalelord Reckoner") shouldBe true
        }
    }
}

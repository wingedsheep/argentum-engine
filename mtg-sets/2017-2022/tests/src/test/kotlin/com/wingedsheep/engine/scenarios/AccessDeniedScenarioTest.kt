package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class AccessDeniedScenarioTest : ScenarioTestBase() {

    init {
        test("the countered spell's mana value determines the number of flying Thopters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Access Denied")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInHand(2, "Centaur Courser")
                .withLandsOnBattlefield(2, "Forest", 3)
                .withActivePlayer(2)
                .build()
            game.castSpell(2, "Centaur Courser").error shouldBe null
            game.passPriority()
            game.castSpellTargetingStackSpell(1, "Access Denied", "Centaur Courser").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Centaur Courser") shouldBe true
            val thopters = game.findPermanents("Thopter Token")
            thopters.size shouldBe 3
            thopters.forEach {
                game.state.projectedState.hasType(it, "ARTIFACT") shouldBe true
                game.state.projectedState.hasKeyword(it, Keyword.FLYING) shouldBe true
            }
        }
    }
}

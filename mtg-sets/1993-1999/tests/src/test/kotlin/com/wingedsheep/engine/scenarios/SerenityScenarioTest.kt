package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SerenityScenarioTest : ScenarioTestBase() {
    init {
        test("the upkeep destroys Serenity itself and artifacts on either side") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Serenity")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(2, "Sol Ring")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(1, "Serenity") shouldBe true
            game.isInGraveyard(1, "Ornithopter") shouldBe true
            game.isInGraveyard(2, "Sol Ring") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}

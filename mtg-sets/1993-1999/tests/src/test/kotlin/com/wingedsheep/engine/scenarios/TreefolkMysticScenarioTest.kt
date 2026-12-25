package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TreefolkMysticScenarioTest : ScenarioTestBase() {
    init {
        test("blocked, it destroys the Auras on the blocker and leaves its own alone") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Treefolk Mystic")
                .withCardAttachedTo(1, "Rancor", "Treefolk Mystic")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(2, "Granite Grip", "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Treefolk Mystic" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Treefolk Mystic"))).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Granite Grip") shouldBe true
            game.isOnBattlefield("Rancor") shouldBe true
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TribbleClusterScenarioTest : ScenarioTestBase() {
    init {
        test("a counter gained at combat counts toward the dying Cluster's power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tribble Cluster")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            val cluster = game.findPermanent("Tribble Cluster")!!
            game.state.projectedState.getPower(cluster) shouldBe 2
            game.castSpell(1, "Shock", cluster).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Tribble Cluster") shouldBe true

            val tokens = game.state.getBattlefield().filter { game.state.getEntity(it)?.has<TokenComponent>() == true }
            tokens.size shouldBe 2
            val board = game.state.projectedState
            for (token in tokens) {
                ("Tribble" in board.getSubtypes(token)) shouldBe true
                board.getPower(token) shouldBe 1
                board.cantBlock(token) shouldBe true
            }
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class ThunderfootBalothScenarioTest : ScenarioTestBase() {
    init {
        test("the Baloth gets its bonus only once and grants trample to its commander") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Thunderfoot Baloth")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            val baloth = game.findPermanent("Thunderfoot Baloth")!!
            val other = game.findPermanent("Grizzly Bears")!!

            game.state.projectedState.getPower(baloth) shouldBe 5
            game.state.projectedState.hasKeyword(other, Keyword.TRAMPLE) shouldBe false
            game.state = game.state.updateEntity(other) { it.with(CommanderComponent(ownerId = game.player1Id)) }
            game.state.projectedState.getPower(baloth) shouldBe 7
            game.state.projectedState.getPower(other) shouldBe 4
            game.state.projectedState.hasKeyword(other, Keyword.TRAMPLE) shouldBe true
        }
    }
}

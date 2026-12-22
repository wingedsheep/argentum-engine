package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NestingDragonScenarioTest : ScenarioTestBase() {
    init {
        test("landfall makes a defending Egg that hatches into a firebreathing Dragon") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nesting Dragon")
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Mountain")
                .withCardInHand(1, "Shock")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val land = game.findCardsInHand(1, "Mountain").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.resolveStack()
            val egg = game.findPermanent("Dragon Egg Token")!!
            game.state.projectedState.hasKeyword(egg, Keyword.DEFENDER) shouldBe true
            game.state.projectedState.getToughness(egg) shouldBe 2

            game.castSpell(1, "Shock", egg).error shouldBe null
            game.resolveStack()
            val dragon = game.findPermanent("Dragon Token")!!
            game.state.projectedState.hasKeyword(dragon, Keyword.FLYING) shouldBe true
            game.state.projectedState.getPower(dragon) shouldBe 2

            val pump = game.getLegalActions(1).map { it.action }
                .filterIsInstance<ActivateAbility>().single { it.sourceId == dragon }
            game.execute(pump).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(dragon) shouldBe 3
            game.state.projectedState.getToughness(dragon) shouldBe 2
        }
    }
}

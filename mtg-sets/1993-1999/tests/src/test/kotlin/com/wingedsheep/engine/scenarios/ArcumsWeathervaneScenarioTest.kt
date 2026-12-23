package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ArcumsWeathervaneScenarioTest : ScenarioTestBase() {
    init {
        test("the Weathervane can grant snow and remove it from the same basic land") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Arcum's Weathervane")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardOnBattlefield(2, "Forest")
                .build()
            val artifact = game.findPermanent("Arcum's Weathervane")!!
            val forest = game.findPermanent("Forest")!!
            val abilities = cardRegistry.getCard("Arcum's Weathervane")!!.script.activatedAbilities
            fun change(i: Int) {
                game.execute(ActivateAbility(
                    game.player1Id, artifact, abilities[i].id, targets = listOf(ChosenTarget.Permanent(forest))
                )).error shouldBe null
                game.resolveStack()
            }
            change(1)
            game.state.projectedState.isSnow(forest) shouldBe true
            game.state = game.state.updateEntity(artifact) { it.without<TappedComponent>() }
            change(0)
            game.state.projectedState.isSnow(forest) shouldBe false
            game.state.projectedState.hasSubtype(forest, "Forest") shouldBe true
        }
    }
}

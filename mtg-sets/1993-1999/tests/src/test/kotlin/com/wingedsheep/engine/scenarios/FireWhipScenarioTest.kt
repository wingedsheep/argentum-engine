package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FireWhipScenarioTest : ScenarioTestBase() {
    init {
        test("only the granted ability deals damage from the creature with lifelink") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Knight of Meadowgrain", summoningSickness = false)
                .withCardAttachedTo(1, "Fire Whip", "Knight of Meadowgrain")
                .build()

            fun ping(name: String) {
                val source = game.findPermanent(name)!!
                val ability = game.getLegalActions(1).map { it.action }
                    .filterIsInstance<ActivateAbility>().first { it.sourceId == source }
                game.execute(ability.copy(targets = listOf(ChosenTarget.Player(game.player2Id)))).error shouldBe null
                game.resolveStack()
            }

            ping("Knight of Meadowgrain")
            game.getLifeTotal(1) shouldBe 21
            game.getLifeTotal(2) shouldBe 19
            ping("Fire Whip")
            game.isInGraveyard(1, "Fire Whip") shouldBe true
            game.getLifeTotal(1) shouldBe 21
            game.getLifeTotal(2) shouldBe 18
        }
    }
}

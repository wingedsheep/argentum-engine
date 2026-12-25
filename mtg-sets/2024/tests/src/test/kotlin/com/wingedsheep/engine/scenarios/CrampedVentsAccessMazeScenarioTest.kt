package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CrampedVentsAccessMazeScenarioTest : ScenarioTestBase() {
    init {
        test("Access Maze takes life only once on its controller’s turn") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Cramped Vents // Access Maze")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardsInHand(1, "Grizzly Bears", 2)
                .build()
            val room = game.findCardsInHand(1, "Cramped Vents // Access Maze").single()
            game.execute(CastSpell(game.player1Id, room, faceIndex = 1)).error shouldBe null
            game.resolveStack()
            fun grantedCast() = game.getLegalActions(1).mapNotNull { it.action as? CastSpell }.firstOrNull {
                it.alternativeCostType == AlternativeCostType.GRANTED
            }
            game.execute(grantedCast()!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            grantedCast() shouldBe null
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class AlurenScenarioTest : ScenarioTestBase() {
    init {
        test("an opponent can use the free cost at instant speed for a small creature only") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aluren")
                .withCardInHand(2, "Hill Giant")
                .withCardInHand(2, "Grizzly Bears")
                .build()
            game.passPriority().error shouldBe null
            fun play(name: String) = game.execute(CastSpell(
                game.player2Id, game.findCardsInHand(2, name).single(),
                useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED
            ))
            play("Hill Giant").error shouldNotBe null
            play("Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}

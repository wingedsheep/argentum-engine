package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class ElshaOfTheInfiniteScenarioTest : ScenarioTestBase() {
    init {
        test("the sorcery timing grant applies only to the top card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Elsha of the Infinite")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Divination")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.castSpell(1, "Divination").error shouldNotBe null
            game.execute(CastSpell(game.player1Id, game.findCardsInLibrary(1, "Divination").single())).error shouldBe null
        }
    }
}

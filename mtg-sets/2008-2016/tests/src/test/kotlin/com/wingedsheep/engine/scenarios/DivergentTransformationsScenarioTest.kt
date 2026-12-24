package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DivergentTransformationsScenarioTest : ScenarioTestBase() {
    init {
        test("two creatures controlled by one player mean two successive reveals for that player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Divergent Transformations")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardInLibrary(2, "Llanowar Elves")
                .withCardInLibrary(2, "Savannah Lions")
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Divergent Transformations").single(),
                listOf(
                    ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!),
                    ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!),
                ),
            )).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe false
            game.state.projectedState.getController(game.findPermanent("Llanowar Elves")!!) shouldBe game.player2Id
            game.state.projectedState.getController(game.findPermanent("Savannah Lions")!!) shouldBe game.player2Id
        }
    }
}

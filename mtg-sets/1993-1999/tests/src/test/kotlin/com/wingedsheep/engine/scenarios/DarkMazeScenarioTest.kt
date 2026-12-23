package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DarkMazeScenarioTest : ScenarioTestBase() {
    init {
        for (activated in listOf(true, false)) {
            test("it attacks and is exiled at the end step only if its ability was activated (activated = $activated)") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Dark Maze")
                    .build()
                if (activated) {
                    game.execute(ActivateAbility(
                        game.player1Id, game.findPermanent("Dark Maze")!!,
                        cardRegistry.getCard("Dark Maze")!!.activatedAbilities.single().id
                    )).error shouldBe null
                    game.resolveStack()
                }
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                (game.declareAttackers(mapOf("Dark Maze" to 2)).error == null) shouldBe activated
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.isInExile(1, "Dark Maze") shouldBe activated
                game.getLifeTotal(2) shouldBe if (activated) 16 else 20
            }
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GlacialChasmScenarioTest : ScenarioTestBase() {
    init {
        test("damage to its controller is prevented and their creatures cannot attack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Glacial Chasm")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Lightning Bolt").single(),
                listOf(ChosenTarget.Player(game.player1Id))
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(mapOf("Grizzly Bears" to 2)).error != null) shouldBe true
        }
    }
}

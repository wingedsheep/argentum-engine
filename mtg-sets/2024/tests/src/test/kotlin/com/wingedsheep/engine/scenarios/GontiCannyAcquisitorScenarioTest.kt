package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GontiCannyAcquisitorScenarioTest : ScenarioTestBase() {
    init {
        test("The stolen spell costs less and an identical card in hand keeps its printed cost") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Gonti, Canny Acquisitor")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(2, "Hill Giant")
                .withCardInHand(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            val stolen = game.state.getExile(game.player2Id).single()
            val own = game.findCardsInHand(1, "Hill Giant").single()
            val actions = game.getLegalActions(1)
            actions.any { (it.action as? CastSpell)?.cardId == stolen && it.isAffordable } shouldBe true
            actions.any { (it.action as? CastSpell)?.cardId == own && it.isAffordable } shouldBe false
            game.execute(CastSpell(game.player1Id, stolen)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}

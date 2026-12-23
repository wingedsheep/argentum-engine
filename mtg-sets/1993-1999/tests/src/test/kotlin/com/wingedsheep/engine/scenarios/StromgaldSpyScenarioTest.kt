package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class StromgaldSpyScenarioTest : ScenarioTestBase() {

    private fun TestGame.attackerSeesOpposingForest(): Boolean {
        val forest = findCardsInHand(2, "Forest").single()
        return forest in ClientStateTransformer(cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = null)).transform(state, player1Id).cards
    }

    private fun unblockedSpy(accept: Boolean): TestGame {
        val game = scenario().withPlayers()
            .withCardOnBattlefield(1, "Stromgald Spy")
            .withCardInHand(2, "Forest")
            .withCardInHand(1, "Swords to Plowshares")
            .withLandsOnBattlefield(1, "Plains", 1)
            .build()
        game.attackerSeesOpposingForest() shouldBe false
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Stromgald Spy" to 2)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareBlockers(emptyMap()).error shouldBe null
        game.resolveStack()
        game.answerYesNo(accept).error shouldBe null
        game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        return game
    }

    init {
        test("the revealed hand replaces the damage and is hidden again once the Spy leaves") {
            val game = unblockedSpy(accept = true)
            game.getLifeTotal(2) shouldBe 20
            game.attackerSeesOpposingForest() shouldBe true
            game.castSpell(1, "Swords to Plowshares", game.findPermanent("Stromgald Spy")!!).error shouldBe null
            game.resolveStack()
            game.attackerSeesOpposingForest() shouldBe false
        }

        test("declining deals the damage and reveals nothing") {
            val game = unblockedSpy(accept = false)
            game.getLifeTotal(2) shouldBe 18
            game.attackerSeesOpposingForest() shouldBe false
        }
    }
}

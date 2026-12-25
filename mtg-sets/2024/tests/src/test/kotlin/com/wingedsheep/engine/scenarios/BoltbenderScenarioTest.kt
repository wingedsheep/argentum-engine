package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BoltbenderScenarioTest : ScenarioTestBase() {

    init {
        test("turning a disguise face up allows retargeting a spell") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Boltbender")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Lightning Bolt")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val hidden = game.findCardsInHand(1, "Boltbender").single()
            game.execute(CastSpell(game.player1Id, hidden, castFaceDown = true)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.isFaceDown(hidden) shouldBe true

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            if (game.state.priorityPlayerId == game.player2Id) game.passPriority().error shouldBe null
            game.execute(TurnFaceUp(game.player1Id, hidden)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}

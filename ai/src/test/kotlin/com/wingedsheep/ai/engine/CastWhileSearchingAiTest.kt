package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

/** "While you're searching your library, you may cast this card from your library" (Panglacial Wurm). */
class CastWhileSearchingAiTest : ScenarioTestBase() {
    init {
        test("the permission is part of the card, not an ability left unread") {
            AiCardRating.of(cardRegistry.getCard("Panglacial Wurm")!!, listOf("CSP")).intent.unrecognised shouldBe false
        }

        test("controlling an opponent's search, it answers the offer and leaves their Wurm uncast") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Opposition Agent")
                .withCardInHand(1, "Rampant Growth")
                .withLandsOnBattlefield(1, "Forest", 9)
                .withCardInLibrary(1, "Panglacial Wurm").withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            game.castSpell(1, "Rampant Growth").error.shouldBeNull()
            game.resolveStack()
            val offer = game.getPendingDecision() as SelectCardsDecision
            offer.playerId shouldBe game.player2Id
            val ai = AIPlayer.create(cardRegistry, game.player2Id, AiProfile.LIVE)
            val answer = ai.respondToDecision(game.state, offer) as CardsSelectedResponse
            answer.selectedCards shouldBe emptyList()
            game.submitDecision(answer).error.shouldBeNull()
        }

        test("every profile casts an affordable Panglacial Wurm mid-search, then finishes the search") {
            for (profile in listOf(AiProfile.PRODUCTION, AiProfile.LIVE)) {
                val game = scenario().withPlayers()
                    .withCardInHand(1, "Rampant Growth")
                    .withLandsOnBattlefield(1, "Forest", 9)
                    .withCardInLibrary(1, "Panglacial Wurm")
                    .withCardInLibrary(1, "Forest").withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
                game.castSpell(1, "Rampant Growth").error.shouldBeNull()
                game.resolveStack()
                val ai = AIPlayer.create(cardRegistry, game.player1Id, profile)
                val offer = game.getPendingDecision() as SelectCardsDecision
                val wurm = game.findCardsInLibrary(1, "Panglacial Wurm")
                offer.options shouldBe wurm
                val answer = ai.respondToDecision(game.state, offer) as CardsSelectedResponse
                answer.selectedCards shouldBe wurm
                game.submitDecision(answer).error.shouldBeNull()
                var steps = 0
                while (!game.isOnBattlefield("Panglacial Wurm") && steps++ < 10) {
                    val decision = game.getPendingDecision()
                    if (decision != null) game.submitDecision(ai.respondToDecision(game.state, decision)).error.shouldBeNull()
                    else game.resolveStack()
                }
                game.isOnBattlefield("Panglacial Wurm") shouldBe true
            }
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FellBeastsShriekScenarioTest : ScenarioTestBase() {

    init {
        test("splice onto an instant with no subtype keeps the spliced card in hand") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Fell Beast's Shriek")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bolt = game.findCardsInHand(1, "Lightning Bolt").single()
            val splice = game.findCardsInHand(1, "Fell Beast's Shriek").single()
            game.execute(CastSpell(
                game.player1Id, bolt, targets = listOf(ChosenTarget.Player(game.player2Id)),
                splicedCardIds = listOf(splice)
            )).error shouldBe null
            game.resolveStack()
            val giant = game.findPermanent("Hill Giant")!!
            if (game.hasPendingDecision()) game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
            game.isInHand(1, "Fell Beast's Shriek") shouldBe true
        }
    }
}

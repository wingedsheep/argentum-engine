package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.CombatTaxes
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PhyrexianMarauderScenarioTest : ScenarioTestBase() {

    init {
        test("the attack cost counts the counters placed by the announced X") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Phyrexian Marauder")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .build()

            val card = game.findCardsInHand(1, "Phyrexian Marauder").single()
            game.execute(CastSpell(game.player1Id, card, xValue = 3)).error shouldBe null
            game.resolveStack()

            val marauder = game.findPermanent("Phyrexian Marauder")!!
            game.state.projectedState.getPower(marauder) shouldBe 3
            CombatTaxes.attackTax(
                game.state,
                cardRegistry,
                mapOf(marauder to game.player2Id),
                game.state.projectedState,
                PredicateEvaluator(cardRegistry = null)
            ).cmc shouldBe 3
        }
    }
}

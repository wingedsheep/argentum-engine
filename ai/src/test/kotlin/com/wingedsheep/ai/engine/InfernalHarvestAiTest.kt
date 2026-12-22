package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.shouldBe

/**
 * "As an additional cost to cast this spell, return X Swamps you control to their owner's hand"
 * (Infernal Harvest). The AI has to name X and the Swamps together, and only Swamps count.
 */
class InfernalHarvestAiTest : ScenarioTestBase() {
    init {
        test("the AI returns exactly X Swamps and the engine accepts the cast") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Infernal Harvest")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val legal = LegalActionEnumerator.create(cardRegistry).enumerate(game.state, game.player1Id)
                .single { it.action is CastSpell }
            val cast = AIPlayer.create(cardRegistry, game.player1Id).chooseFrom(game.state, listOf(legal)).action as CastSpell

            val x = cast.xValue ?: 0
            x shouldBeGreaterThanOrEqual 1
            val returned = cast.additionalCostPayment!!.let { it.bouncedPermanents + it.variableCostPermanents }
            withClue("$cast") { returned.size shouldBe x }
            returned.all { it in game.findPermanents("Swamp") } shouldBe true
            game.execute(cast).error shouldBe null
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HenzieToolboxTorreScenarioTest : ScenarioTestBase() {

    init {
        test("a four mana creature can be blitzed and sacrificed for a card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Henzie \"Toolbox\" Torre")
                .withCardInHand(1, "Hill Giant")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findCardsInHand(1, "Hill Giant").single()
            val variants = game.getLegalActions(1).filter { it.actionType == "CastWithBlitz" }
            variants.map { (it.action as CastSpell).cardId } shouldBe listOf(giant)
            game.execute(CastSpell(
                game.player1Id, giant, useAlternativeCost = true, alternativeCostType = AlternativeCostType.BLITZ
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Hill Giant")!!, Keyword.HASTE) shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInHand(1, "Forest") shouldBe true
        }
    }
}

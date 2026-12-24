package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AshlingTheLimitlessScenarioTest : ScenarioTestBase() {

    init {
        test("evoke from hand sacrifices the original and makes a hasty copy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ashling, the Limitless")
                .withCardInHand(1, "Air Elemental")
                .withLandsOnBattlefield(1, "Forest", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.findCardsInHand(1, "Air Elemental").single()
            val evoke = game.getLegalActions(1).mapNotNull { it.action as? CastSpell }
                .single { it.cardId == card && it.alternativeCostType == AlternativeCostType.GRANTED }
            game.execute(evoke).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Air Elemental") shouldBe true
            val copy = game.state.getBattlefield().single { game.state.projectedState.getPower(it) == 4 }
            game.state.projectedState.hasKeyword(copy, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            if (game.state.pendingDecision is YesNoDecision) game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.state.getBattlefield().contains(copy) shouldBe false
        }

        test("the printed pitch cost and the granted cost remain separate options") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ashling, the Limitless")
                .withCardInHand(1, "Fury")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Forest", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val fury = game.findCardsInHand(1, "Fury").single()
            val offers = game.getLegalActions(1).mapNotNull { it.action as? CastSpell }.filter { it.cardId == fury }
            offers.map { it.alternativeCostType }.toSet() shouldBe setOf(AlternativeCostType.EVOKE, AlternativeCostType.GRANTED)
        }
    }
}

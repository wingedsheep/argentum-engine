package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class DreamsOfTheDeadScenarioTest : ScenarioTestBase() {
    init {
        test("a reanimated creature gets cumulative upkeep and is exiled if it leaves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dreams of the Dead")
                .withCardInGraveyard(1, "Savannah Lions")
                .withCardInLibrary(2, "Mountain")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            val lions = game.findCardsInGraveyard(1, "Savannah Lions").single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Dreams of the Dead")!!,
                cardRegistry.getCard("Dreams of the Dead")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Card(lions, game.player1Id, Zone.GRAVEYARD))
            )).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Savannah Lions") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.stack.size shouldBe 1
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(false).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesDecision(autoPay = false).error shouldBe null
            game.isInExile(1, "Savannah Lions") shouldBe true
        }
    }
}

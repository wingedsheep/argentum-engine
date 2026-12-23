package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ThawingGlaciersScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(index: Int = 0, targets: List<ChosenTarget> = emptyList(), x: Int? = null) =
        execute(ActivateAbility(
            player1Id, findPermanent("Thawing Glaciers")!!,
            cardRegistry.getCard("Thawing Glaciers")!!.script.activatedAbilities[index].id,
            targets, xValue = x
        ))

    init {
        test("a failed search still returns the land in cleanup") {
            val game = scenario().withPlayers().withCardOnBattlefield(1, "Thawing Glaciers")
                .withCardOnBattlefield(1, "Island")
                .withCardInLibrary(1, "Hill Giant").withCardInLibrary(2, "Forest").build()
            game.activate().error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) game.selectCards(emptyList())
            game.isOnBattlefield("Thawing Glaciers") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.isInHand(1, "Thawing Glaciers") shouldBe true
        }
    }
}

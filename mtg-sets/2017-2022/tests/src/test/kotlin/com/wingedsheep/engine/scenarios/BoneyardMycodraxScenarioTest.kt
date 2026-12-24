package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BoneyardMycodraxScenarioTest : ScenarioTestBase() {
    init {
        test("counts other creature cards in the graveyard for the scavenge payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardInGraveyard(1, "Boneyard Mycodrax")
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInGraveyard(1, "Plains")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            val source = game.findCardsInGraveyard(1, "Boneyard Mycodrax").single()
            game.execute(ActivateAbility(
                game.player1Id, source,
                cardRegistry.getCard("Boneyard Mycodrax")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(bear)),
            )).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Boneyard Mycodrax") shouldBe true
            game.state.projectedState.getPower(bear) shouldBe 3
        }
    }
}

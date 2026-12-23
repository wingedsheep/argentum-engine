package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SpoilsOfWarScenarioTest : ScenarioTestBase() {
    init {
        test("X counts only opposing artifacts and creatures at announcement") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(2, "Black Lotus")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Island")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardInHand(1, "Spoils of War")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .build()
            val elves = game.findPermanent("Llanowar Elves")!!
            val spell = game.findCardsInHand(1, "Spoils of War").single()
            game.getLegalActions(1).mapNotNull { it.action as? CastSpell }
                .filter { it.cardId == spell }.map { it.xValue }.distinct() shouldBe listOf(2)
            fun cast(x: Int) = game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Spoils of War").single(),
                targets = listOf(ChosenTarget.Permanent(elves)),
                xValue = x, damageDistribution = mapOf(elves to x)
            ))
            (cast(1).error != null) shouldBe true
            (cast(3).error != null) shouldBe true
            cast(2).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(elves) shouldBe 3
        }
    }
}

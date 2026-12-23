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

        test("cast for free it still has its X and its counters to divide") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Omniscience")
                .withCardInGraveyard(2, "Black Lotus")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Gray Ogre")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(1, "Spoils of War")
                .build()
            val elves = game.findPermanent("Llanowar Elves")!!
            val giant = game.findPermanent("Hill Giant")!!
            val offer = game.getLegalActions(1).first { (it.action as? CastSpell)?.useWithoutPayingManaCost == true }
            val cast = offer.action as CastSpell
            cast.xValue shouldBe 3
            offer.requiresDamageDistribution shouldBe true
            offer.totalDamageToDistribute shouldBe 3
            game.execute(cast.copy(
                targets = listOf(ChosenTarget.Permanent(elves), ChosenTarget.Permanent(giant)),
                damageDistribution = mapOf(elves to 1, giant to 2)
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(elves) shouldBe 2
            game.state.projectedState.getPower(giant) shouldBe 5
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class InfernalHarvestScenarioTest : ScenarioTestBase() {
    private fun board() = scenario().withPlayers()
        .withCardInHand(1, "Infernal Harvest")
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withCardOnBattlefield(1, "Island")
        .withCardOnBattlefield(2, "Swamp")
        .withCardOnBattlefield(2, "Savannah Lions")
        .withCardOnBattlefield(2, "Llanowar Elves")
        .build()

    init {
        test("X is capped by your Swamps and the cost is paid before damage") {
            val game = board()
            val spell = game.findCardsInHand(1, "Infernal Harvest").single()
            val offer = game.getLegalActions(1).single { (it.action as? CastSpell)?.cardId == spell }
            offer.maxAffordableX shouldBe 2
            val info = offer.additionalCostInfo!!
            info.countIsX shouldBe true
            val swamps = info.validBounceTargets!!
            swamps.size shouldBe 2
            val victims = listOf(game.findPermanent("Savannah Lions")!!, game.findPermanent("Llanowar Elves")!!)
            val cast = CastSpell(
                game.player1Id, spell,
                targets = victims.map { ChosenTarget.Permanent(it) },
                xValue = 2,
                damageDistribution = victims.associateWith { 1 },
                additionalCostPayment = AdditionalCostPayment(bouncedPermanents = swamps)
            )
            game.execute(cast.copy(
                additionalCostPayment = AdditionalCostPayment(bouncedPermanents = swamps.take(1))
            )).error shouldNotBe null
            game.execute(cast).error shouldBe null
            game.findCardsInHand(1, "Swamp").size shouldBe 2
            game.isOnBattlefield("Savannah Lions") shouldBe true
            game.resolveStack()
            game.isInGraveyard(2, "Savannah Lions") shouldBe true
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
        }

        test("X zero requires no targets and no returns") {
            val game = board()
            val spell = game.findCardsInHand(1, "Infernal Harvest").single()
            game.execute(CastSpell(game.player1Id, spell, xValue = 0)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Infernal Harvest") shouldBe true
            game.isInHand(1, "Swamp") shouldBe false
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class SkeletalScryingScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario().withPlayers()
            .withCardInHand(1, "Skeletal Scrying")
            .withLandsOnBattlefield(1, "Swamp", 4)
            .withCardInGraveyard(1, "Grizzly Bears")
            .withCardInGraveyard(1, "Hill Giant")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(1, "Forest")
            .withCardInLibrary(1, "Plains")
            .build()

        test("the X paid in mana is the number of cards exiled, drawn and life lost") {
            val game = board()
            val fuel = game.findCardsInGraveyard(1, "Grizzly Bears") + game.findCardsInGraveyard(1, "Hill Giant")
            val spell = game.findCardsInHand(1, "Skeletal Scrying").single()
            fun cast(x: Int, exiled: List<EntityId>) = game.execute(CastSpell(
                game.player1Id, spell, xValue = x, additionalCostPayment = AdditionalCostPayment(exiledCards = exiled),
            ))
            cast(1, fuel).error shouldNotBe null
            cast(2, fuel.take(1)).error shouldNotBe null
            cast(2, fuel).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Hill Giant") shouldBe true
            game.handSize(1) shouldBe 2
            game.getLifeTotal(1) shouldBe 18
        }

        test("the offered X is capped by the graveyard, not only by mana") {
            val game = board()
            val offer = game.getLegalActions(1).single { it.description.startsWith("Cast Skeletal Scrying") }
            offer.maxAffordableX shouldBe 2
        }
    }
}

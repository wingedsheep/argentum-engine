package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class DjinnIlluminatusScenarioTest : ScenarioTestBase() {
    init {
        test("replicate copies a draw spell once per payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Djinn Illuminatus")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .build()
            game.execute(CastSpell(
                playerId = game.player1Id,
                cardId = game.findCardsInHand(1, "Divination").single(),
                declaredCostSlot = ChoiceSlot.REPLICATED,
                declaredCostTimes = 1
            )).error shouldBe null
            game.resolveStack()
            game.findCardsInHand(1, "Forest").size shouldBe 4
        }

        test("an adventure's sorcery side replicates at its own cost, and the action is offered") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Djinn Illuminatus")
                .withCardInHand(1, "Lonesome Unicorn")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            val offer = game.getLegalActions(1).map { it.action }.filterIsInstance<CastSpell>()
                .single { it.declaredCostSlot == ChoiceSlot.REPLICATED && it.declaredCostTimes == 1 }
            offer.faceIndex shouldBe 0
            game.execute(offer).error shouldBe null
            game.resolveStack()
            game.findPermanents("Knight Token").size shouldBe 2
            game.state.getBattlefield().count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 6
        }

        test("replicate is still owed when the spell itself costs no mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Djinn Illuminatus")
                .withCardOnBattlefield(1, "Omniscience")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Divination").single(),
                useWithoutPayingManaCost = true, declaredCostSlot = ChoiceSlot.REPLICATED,
            )).error shouldNotBe null
        }


    }
}

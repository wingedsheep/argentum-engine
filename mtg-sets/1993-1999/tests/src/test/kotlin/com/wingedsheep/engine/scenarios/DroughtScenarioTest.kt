package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DroughtScenarioTest : ScenarioTestBase() {
    init {
        test("spell and activation require a Swamp in addition to their black mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Drought")
                .withCardOnBattlefield(1, "Frozen Shade")
                .withCardInHand(1, "Dark Ritual")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(1, "Snow-Covered Swamp", 1)
                .build()

            (game.castSpell(1, "Dark Ritual").error != null) shouldBe true
            game.castSpellWithAdditionalSacrifice(1, "Dark Ritual", "Swamp").error shouldBe null
            game.resolveStack()
            game.findCardsInGraveyard(1, "Swamp").size shouldBe 1
            val shade = game.findPermanent("Frozen Shade")!!
            val activation = ActivateAbility(
                game.player1Id, shade, cardRegistry.getCard("Frozen Shade")!!.script.activatedAbilities.single().id
            )
            game.execute(activation).error shouldBe null
            val choice = game.getPendingDecision() as SelectCardsDecision
            choice.minSelections shouldBe 1
            val swamp = game.findPermanent("Snow-Covered Swamp")!!
            game.selectCards(listOf(swamp)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Snow-Covered Swamp") shouldBe true
            game.state.projectedState.getPower(shade) shouldBe 1
        }

        test("cycling a card with two black symbols also requires two Swamps") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Drought")
                .withCardInHand(1, "Gempalm Polluter")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .build()
            val polluter = game.findCardsInHand(1, "Gempalm Polluter").single()
            game.execute(CycleCard(game.player1Id, polluter)).error shouldBe null
            val choice = game.getPendingDecision() as SelectCardsDecision
            choice.minSelections shouldBe 2
            choice.maxSelections shouldBe 2
            game.selectCards(choice.options.take(2)).error shouldBe null
            game.findCardsInGraveyard(1, "Swamp").size shouldBe 2
        }

        test("landcycling with a black symbol also requires a Swamp") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Drought")
                .withCardInHand(1, "Absorb Vis")
                .withCardInLibrary(1, "Island")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .build()
            game.typecycleCard(1, "Absorb Vis").error shouldBe null
            val choice = game.getPendingDecision() as SelectCardsDecision
            choice.minSelections shouldBe 1
            game.isInHand(1, "Absorb Vis") shouldBe true
            game.selectCards(choice.options.take(1)).error shouldBe null
            game.isInGraveyard(1, "Absorb Vis") shouldBe true
            game.findCardsInGraveyard(1, "Swamp").size shouldBe 1
        }
    }
}

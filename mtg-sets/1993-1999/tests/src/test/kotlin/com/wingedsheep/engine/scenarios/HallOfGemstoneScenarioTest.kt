package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HallOfGemstoneScenarioTest : ScenarioTestBase() {
    init {
        test("the active player's chosen color replaces land mana for manual and automatic payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hall of Gemstone")
                .withLandsOnBattlefield(2, "Mountain", 2)
                .withCardInHand(2, "Whirling Dervish")
                .withCardInLibrary(2, "Island")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseColorDecision
            choice.playerId shouldBe game.player2Id
            game.submitDecision(ColorChosenResponse(choice.id, Color.GREEN)).error shouldBe null
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.execute(ActivateAbility(
                game.player2Id,
                game.findPermanents("Mountain").first(),
                cardRegistry.getCard("Mountain")!!.script.activatedAbilities.single().id
            )).error shouldBe null
            game.state.getEntity(game.player2Id)!!.get<ManaPoolComponent>()!!.green shouldBe 1
            game.castSpell(2, "Whirling Dervish").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Whirling Dervish") shouldBe true
        }

        test("choice lands produce the chosen color while colorless land mana is unchanged") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hall of Gemstone")
                .withCardOnBattlefield(2, "City of Brass")
                .withCardOnBattlefield(2, "Mishra's Factory")
                .withCardInLibrary(2, "Island")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(choice.id, Color.GREEN)).error shouldBe null
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.execute(ActivateAbility(
                game.player2Id,
                game.findPermanent("Mishra's Factory")!!,
                cardRegistry.getCard("Mishra's Factory")!!.script.activatedAbilities.first { it.isManaAbility }.id
            )).error shouldBe null
            game.execute(ActivateAbility(
                game.player2Id,
                game.findPermanent("City of Brass")!!,
                cardRegistry.getCard("City of Brass")!!.script.activatedAbilities.single().id,
                manaColorChoice = Color.RED
            )).error shouldBe null
            val pool = game.state.getEntity(game.player2Id)!!.get<ManaPoolComponent>()!!
            pool.colorless shouldBe 1
            pool.green shouldBe 1
            pool.red shouldBe 0
        }

        test("mana of each color among permanents becomes that much of the chosen color") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hall of Gemstone")
                .withCardOnBattlefield(2, "Tarnation Vista")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInLibrary(2, "Island")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(choice.id, Color.GREEN)).error shouldBe null
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.execute(ActivateAbility(
                game.player2Id,
                game.findPermanent("Tarnation Vista")!!,
                cardRegistry.getCard("Tarnation Vista")!!.script.activatedAbilities.last().id
            )).error shouldBe null
            val pool = game.state.getEntity(game.player2Id)!!.get<ManaPoolComponent>()!!
            pool.green shouldBe 2
            pool.white shouldBe 0
            pool.red shouldBe 0
        }
    }
}

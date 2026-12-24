package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MagusOfTheMindScenarioTest : ScenarioTestBase() {
    init {
        test("a spell cast earlier this turn adds a second free play") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Magus of the Mind")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(1, "Serra Angel")
                .withCardInLibrary(1, "Hill Giant")
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Magus of the Mind")!!,
                cardRegistry.getCard("Magus of the Mind")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            val exiled = game.state.getExile(game.player1Id)
            exiled.size shouldBe 2
            exiled.all { game.state.getEntity(it)!!.has<PlayWithoutPayingCostComponent>() } shouldBe true
        }

        test("the exiled cards are free to play this turn, and only this turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Magus of the Mind")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(2, "Island")
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Magus of the Mind")!!,
                cardRegistry.getCard("Magus of the Mind")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            // Only one land is untapped, so this cast is free.
            game.castSpellFromExile(1, "Hill Giant").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            val left = game.state.getExile(game.player1Id).single()
            game.state.getEntity(left)!!.has<PlayWithoutPayingCostComponent>() shouldBe false
        }
    }
}

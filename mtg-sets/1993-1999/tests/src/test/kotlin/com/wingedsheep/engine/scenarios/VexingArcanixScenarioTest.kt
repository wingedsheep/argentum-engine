package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class VexingArcanixScenarioTest : ScenarioTestBase() {
    init {
        test("the target names the card and a wrong guess costs two life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Vexing Arcanix")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInLibrary(2, "Island")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Vexing Arcanix")!!,
                cardRegistry.getCard("Vexing Arcanix")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseOptionDecision
            choice.playerId shouldBe game.player2Id
            game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf("Forest"))).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Island") shouldBe true
            game.getLifeTotal(2) shouldBe 18
        }

        test("a player with an empty library reveals nothing and takes no damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Vexing Arcanix")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Vexing Arcanix")!!,
                cardRegistry.getCard("Vexing Arcanix")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, 0)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20
        }
    }
}

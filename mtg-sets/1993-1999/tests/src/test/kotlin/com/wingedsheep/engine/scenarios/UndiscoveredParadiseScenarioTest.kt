package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UndiscoveredParadiseScenarioTest : ScenarioTestBase() {
    private fun board() = scenario().withPlayers()
        .withCardOnBattlefield(1, "Undiscovered Paradise")
        .withCardInLibrary(2, "Mountain")
        .withCardInLibrary(1, "Forest")

    private fun TestGame.checkReturn() {
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        isOnBattlefield("Undiscovered Paradise") shouldBe true
        passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        isInHand(1, "Undiscovered Paradise") shouldBe true
        state.stack.size shouldBe 0
    }

    init {
        test("manual production returns the land at its controller's next untap without a trigger") {
            val game = board().build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Undiscovered Paradise")!!,
                cardRegistry.getCard("Undiscovered Paradise")!!.script.activatedAbilities.single().id,
                manaColorChoice = Color.RED
            )).error shouldBe null
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.red shouldBe 1
            game.checkReturn()
        }

        test("automatic mana payment schedules the same return") {
            val game = board().withCardInHand(1, "Llanowar Elves").build()
            game.castSpell(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            game.checkReturn()
        }
    }
}

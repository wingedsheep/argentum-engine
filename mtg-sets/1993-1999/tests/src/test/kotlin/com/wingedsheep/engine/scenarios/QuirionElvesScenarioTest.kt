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

class QuirionElvesScenarioTest : ScenarioTestBase() {
    init {
        test("a color chosen as the Elves enter supplies the second mana ability") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Quirion Elves")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .build()
            game.castSpell(1, "Quirion Elves").error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(choice.id, Color.BLUE)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            val elves = game.findPermanent("Quirion Elves")!!
            val mana = cardRegistry.getCard("Quirion Elves")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, elves, mana.id)).error shouldBe null
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.blue shouldBe 1
        }
    }
}

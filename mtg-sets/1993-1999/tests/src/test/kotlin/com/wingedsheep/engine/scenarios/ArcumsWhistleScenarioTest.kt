package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArcumsWhistleScenarioTest : ScenarioTestBase() {
    init {
        test("a creature unable to attack is destroyed at the next end step after its controller cannot pay") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardOnBattlefield(2, "Arcum's Whistle")
                .withLandsOnBattlefield(2, "Island", 3)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.passPriority()
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent("Arcum's Whistle")!!,
                cardRegistry.getCard("Arcum's Whistle")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(bears))
            )).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(false).error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}

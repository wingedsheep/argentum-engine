package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NorrittScenarioTest : ScenarioTestBase() {
    init {
        test("a creature it goaded is destroyed at the end step only if it stayed home") {
            for (attacks in listOf(true, false)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Norritt")
                    .withCardOnBattlefield(2, "Grizzly Bears", tapped = !attacks)
                    .withActivePlayer(2)
                    .withPriorityPlayer(1)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.execute(ActivateAbility(
                    game.player1Id, game.findPermanent("Norritt")!!,
                    cardRegistry.getCard("Norritt")!!.activatedAbilities[1].id,
                    listOf(ChosenTarget.Permanent(bears))
                )).error shouldBe null
                game.resolveStack()
                if (attacks) {
                    game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
                }
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.isOnBattlefield("Grizzly Bears") shouldBe attacks
            }
        }
    }
}

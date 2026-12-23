package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GrizzledWolverineScenarioTest : ScenarioTestBase() {
    init {
        for (removeBlocker in listOf(true, false)) {
            test("the pump requires a creature still blocking at activation, remove blocker = $removeBlocker") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Grizzled Wolverine")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withLandsOnBattlefield(1, "Island", 1)
                    .withCardInHand(1, "Unsummon")
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()
                val wolverine = game.findPermanent("Grizzled Wolverine")!!
                game.declareAttackers(mapOf("Grizzled Wolverine" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Grizzled Wolverine"))).error shouldBe null
                if (game.state.priorityPlayerId != game.player1Id) game.passPriority()
                if (removeBlocker) {
                    game.castSpell(1, "Unsummon", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                    game.resolveStack()
                }
                val activate = ActivateAbility(
                    game.player1Id, wolverine, cardRegistry.getCard("Grizzled Wolverine")!!.script.activatedAbilities.single().id
                )
                (game.execute(activate).error != null) shouldBe removeBlocker
                game.resolveStack()
                game.state.projectedState.getPower(wolverine) shouldBe if (removeBlocker) 2 else 4
                (game.execute(activate).error != null) shouldBe true
            }
        }
    }
}

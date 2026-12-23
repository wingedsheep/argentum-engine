package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WallOfCorpsesScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificing Wall of Corpses still lets its ability destroy the opposing creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Wall of Corpses")
                .withCardOnBattlefield(2, "Swamp")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Corpses" to listOf("Hill Giant"))).error shouldBe null
            if (game.state.priorityPlayerId != game.player2Id) game.passPriority()
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent("Wall of Corpses")!!,
                cardRegistry.getCard("Wall of Corpses")!!.activatedAbilities.first().id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
            )).error shouldBe null
            game.isInGraveyard(2, "Wall of Corpses") shouldBe true
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
        }
    }
}

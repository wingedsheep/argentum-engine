package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MeleeScenarioTest : ScenarioTestBase() {
    init {
        test("the attacker chooses blocks and unblocked attackers are removed from combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Melee")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.castSpell(1, "Melee").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            val blockers = game.getLegalActions(1).single { it.action is DeclareBlockers }
            (blockers.action as DeclareBlockers).playerId shouldBe game.player2Id
            game.declareNoBlockers().error shouldBe null
            game.resolveStack()
            val id = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(id)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 20
        }
    }
}

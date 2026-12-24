package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.combat.GoadedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NellyBorcaImpulsiveAccuserScenarioTest : ScenarioTestBase() {

    init {
        test("the attack suspects and goads another creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nelly Borca, Impulsive Accuser")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Nelly Borca, Impulsive Accuser" to 2)).error shouldBe null
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val giant = game.findPermanent("Hill Giant")!!
            game.state.projectedState.hasKeyword(giant, Keyword.MENACE) shouldBe true
            game.state.getEntity(giant)!!.has<GoadedComponent>() shouldBe true
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FirefluxSquadScenarioTest : ScenarioTestBase() {
    init {
        test("exiling another attacker puts the revealed creature into combat tapped") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Fireflux Squad", summoningSickness = false)
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardInLibrary(1, "Hill Giant")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.declareAttackers(mapOf("Fireflux Squad" to 2, "Grizzly Bears" to 2)).error shouldBe null
            if (game.getPendingDecision() is ChooseTargetsDecision) game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            val giant = game.state.getEntity(game.findPermanent("Hill Giant")!!)!!
            giant.has<TappedComponent>() shouldBe true
            giant.has<AttackingComponent>() shouldBe true
        }
    }
}

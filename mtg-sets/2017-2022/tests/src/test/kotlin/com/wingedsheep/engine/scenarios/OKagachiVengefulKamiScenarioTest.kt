package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.combat.PlayerAttackersLastTurnComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OKagachiVengefulKamiScenarioTest : ScenarioTestBase() {
    init {
        test("the defending player attacked during their previous turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "O-Kagachi, Vengeful Kami")
                .withCardInLibrary(2, "Island")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getEntity(game.player1Id)!!.get<PlayerAttackersLastTurnComponent>()!!
                .defendingPlayerIds shouldBe setOf(game.player2Id)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("O-Kagachi, Vengeful Kami" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            val bear = game.findPermanent("Grizzly Bears")!!
            if (game.state.pendingDecision is ChooseTargetsDecision) game.selectTargets(listOf(bear))
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
        }
    }
}

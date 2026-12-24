package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OnakkeOathkeeperScenarioTest : ScenarioTestBase() {

    init {
        test("only the planeswalker attack owes mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Onakke Oathkeeper")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Jace Beleren")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            val walkers = mapOf("Grizzly Bears" to "Jace Beleren")
            game.declareAttackersWithPermanentTargets(permanentAttackers = walkers).error shouldBe null
            val payment = game.getPendingDecision() as SelectManaSourcesDecision
            game.submitDecision(ManaSourcesSelectedResponse(payment.id, declined = true)).error shouldBe null
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.hasPendingDecision() shouldBe false
        }
    }
}

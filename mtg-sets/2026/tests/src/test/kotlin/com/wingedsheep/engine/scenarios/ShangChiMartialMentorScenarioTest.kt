package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShangChiMartialMentorScenarioTest : ScenarioTestBase() {

    init {
        test("doubling applies to his own three counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Shang-Chi, Martial Mentor")
                .withLandsOnBattlefield(1, "Forest", 7)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Shang-Chi, Martial Mentor")!!
            val ability = cardRegistry.getCard("Shang-Chi, Martial Mentor")!!.script.activatedAbilities.single()
            val activate = ActivateAbility(game.player1Id, source, ability.id)
            game.execute(activate).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.state.projectedState.getPower(source) shouldBe 10
            game.state.projectedState.getToughness(source) shouldBe 10
        }
    }
}

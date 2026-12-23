package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WasitoraNekoruQueenScenarioTest : ScenarioTestBase() {
    init {
        test("an empty defending board gives the attacker a flying Cat Dragon") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wasitora, Nekoru Queen")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Wasitora, Nekoru Queen" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            val cat = game.findPermanent("Cat Dragon Token")!!
            game.state.projectedState.hasKeyword(cat, Keyword.FLYING) shouldBe true
            game.state.projectedState.getPower(cat) shouldBe 3
        }
    }
}

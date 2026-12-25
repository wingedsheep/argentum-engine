package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TanukiTransplanterScenarioTest : ScenarioTestBase() {

    init {
        test("the equipped attacker supplies its own power in mana through the postcombat main phase") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Centaur Courser")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Tanuki Transplanter", "Centaur Courser")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            game.declareAttackers(mapOf("Centaur Courser" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.total shouldBe 3
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.total shouldBe 3
        }
    }
}

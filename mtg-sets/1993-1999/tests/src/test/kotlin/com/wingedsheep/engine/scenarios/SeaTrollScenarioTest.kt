package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SeaTrollScenarioTest : ScenarioTestBase() {
    init {
        test("a blue blocker enables regeneration after combat ends") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sea Troll")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(2, "Giant Oyster")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            val troll = game.findPermanent("Sea Troll")!!
            val activate = ActivateAbility(
                game.player1Id, troll, cardRegistry.getCard("Sea Troll")!!.script.activatedAbilities.single().id
            )
            game.declareAttackers(mapOf("Sea Troll" to 2)).error shouldBe null
            (game.execute(activate).error != null) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Giant Oyster" to listOf("Sea Troll"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.execute(activate).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Island")!!)!!.has<TappedComponent>() shouldBe true
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.ExtraPhaseKind
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HexplateWallbreakerScenarioTest : ScenarioTestBase() {

    init {
        test("the first attack untaps both attackers and queues a combat phase") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(1, "Hexplate Wallbreaker", "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
            game.resolveStack()

            val attackers = listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Hill Giant")!!)
            attackers.forEach { game.state.getEntity(it)!!.has<TappedComponent>() shouldBe false }
            game.state.getEntity(game.player1Id)!!.get<AdditionalPhasesComponent>()!!.phases.map { it.kind } shouldBe
                listOf(ExtraPhaseKind.COMBAT)
        }
    }
}

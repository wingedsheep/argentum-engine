package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PakoArcaneRetrieverScenarioTest : ScenarioTestBase() {
    init {
        test("each library gets a fetch counter and only noncreatures grow Pako") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Pako, Arcane Retriever")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Grizzly Bears")
                .build()
            val pako = game.findPermanent("Pako, Arcane Retriever")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Pako, Arcane Retriever" to 2)).error shouldBe null
            game.resolveStack()
            for (player in listOf(game.player1Id, game.player2Id)) {
                val exiled = game.state.getExile(player).single()
                game.state.getEntity(exiled)!!.get<CountersComponent>()!!.getCount(CounterType.FETCH) shouldBe 1
            }
            game.state.projectedState.getPower(pako) shouldBe 4
        }
    }
}

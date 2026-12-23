package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.LastCombatAttacksComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TerritorialHellkiteScenarioTest : ScenarioTestBase() {
    init {
        test("after attacking the sole opponent the previous combat leaves no eligible opponent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Territorial Hellkite")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .build()
            val source = game.findPermanent("Territorial Hellkite")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Territorial Hellkite" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.state.getEntity(game.player1Id)!!.get<LastCombatAttacksComponent>()!!
                .directAttacks.single().second shouldBe game.player2Id
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.state.getEntity(source)!!.has<TappedComponent>() shouldBe true
        }
    }
}

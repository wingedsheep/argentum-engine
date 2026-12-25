package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OmnathLocusOfTheVoidScenarioTest : ScenarioTestBase() {

    init {
        test("landfall and other floating mana grow Omnath through step changes") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Omnath, Locus of the Void")
                .withCardInHand(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Forest").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.resolveStack()
            val omnath = game.findPermanent("Omnath, Locus of the Void")!!
            game.state.projectedState.getPower(omnath) shouldBe 8
            game.state = game.state.updateEntity(game.player1Id) { it.with(it.get<ManaPoolComponent>()!!.add(com.wingedsheep.sdk.core.Color.GREEN)) }
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            val mana = game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!
            mana.green shouldBe 0
            mana.colorless shouldBe 3
            game.state.projectedState.getToughness(omnath) shouldBe 9
        }
    }
}

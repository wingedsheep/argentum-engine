package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.brc.cards.UrzasWorkshop
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UrzasWorkshopScenarioTest : ScenarioTestBase() {
    init {
        test("metalcraft counts Urza's lands including the Workshop") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Urza's Workshop")
                .withCardOnBattlefield(1, "Urza's Tower")
                .withCardOnBattlefield(1, "Urza's Mine")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(1, "Mind Stone")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Urza's Workshop")!!
            game.execute(ActivateAbility(game.player1Id, source, UrzasWorkshop.activatedAbilities.last().id)).error shouldBe null
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.colorless shouldBe 3
        }
    }
}

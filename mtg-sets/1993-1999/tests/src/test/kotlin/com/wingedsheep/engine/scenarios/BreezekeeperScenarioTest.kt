package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BreezekeeperScenarioTest : ScenarioTestBase() {
    init {
        test("phasing precedes untapping and brings an opponent's Aura along in both directions") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Breezekeeper", tapped = true)
                .withCardAttachedTo(1, "Holy Strength", "Breezekeeper")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Island")
                .build()
            val djinn = game.findPermanent("Breezekeeper")!!
            val aura = game.findPermanent("Holy Strength")!!

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.state.getBattlefield().contains(djinn) shouldBe false
            game.state.getBattlefield().contains(aura) shouldBe false
            game.state.getEntity(djinn)!!.has<TappedComponent>() shouldBe true

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.state.getBattlefield().contains(aura) shouldBe false

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.findPermanent("Breezekeeper") shouldBe djinn
            game.findPermanent("Holy Strength") shouldBe aura
            game.state.getEntity(djinn)!!.has<TappedComponent>() shouldBe false
            game.state.projectedState.getPower(djinn) shouldBe 5
        }
    }
}

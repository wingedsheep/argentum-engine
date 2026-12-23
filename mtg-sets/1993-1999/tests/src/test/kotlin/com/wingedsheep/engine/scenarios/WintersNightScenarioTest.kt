package com.wingedsheep.engine.scenarios

import io.kotest.matchers.shouldNotBe
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WintersNightScenarioTest : ScenarioTestBase() {
    init {
        test("the tapped snow land adds extra mana and misses just its next untap") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Winter's Night")
                .withCardOnBattlefield(1, "Snow-Covered Forest")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
            val land = game.findPermanent("Snow-Covered Forest")!!
            val action = game.getLegalActions(1).map { it.action }.filterIsInstance<ActivateAbility>()
                .first { it.sourceId == land }
            game.execute(action).error shouldBe null
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.green shouldBe 2
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
            repeat(2) {
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            }
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe false
        }

        test("a land auto-tapped to pay for a spell misses its next untap too") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Winter's Night")
                .withCardOnBattlefield(1, "Snow-Covered Forest")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .build()
            val land = game.findPermanent("Snow-Covered Forest")!!
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.findPermanent("Grizzly Bears") shouldNotBe null
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
        }
    }
}

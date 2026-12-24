package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LavabrinkFloodgatesScenarioTest : ScenarioTestBase() {
    init {
        test("the third counter sacrifices it and deals 6 damage to each creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lavabrink Floodgates")
                .withCardOnBattlefield(1, "Serra Angel")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Mountain")
                .build()
            val gates = game.findPermanent("Lavabrink Floodgates")!!
            game.state = game.state.updateEntity(gates) { it.with(CountersComponent().withAdded(CounterType.DOOM, 2)) }
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.pendingDecision!!.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, 0)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Lavabrink Floodgates") shouldBe false
            game.isOnBattlefield("Serra Angel") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }

        test("the player whose upkeep it is puts the counter, so an opponent's Vorinclex halves it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lavabrink Floodgates")
                .withCardOnBattlefield(1, "Vorinclex, Monstrous Raider")
                .withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Mountain")
                .build()
            val gates = game.findPermanent("Lavabrink Floodgates")!!
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            (game.state.getEntity(gates)!!.get<CountersComponent>()?.getCount(CounterType.DOOM) ?: 0) shouldBe 0
        }
    }
}

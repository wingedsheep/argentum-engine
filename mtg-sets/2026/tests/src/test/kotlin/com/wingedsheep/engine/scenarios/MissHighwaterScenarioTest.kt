package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MissHighwaterScenarioTest : ScenarioTestBase() {

    init {
        test("the contract replaces the hand and expires permanently when its last counter leaves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Miss Highwater")
                .withCardInHand(2, "Forest")
                .apply { repeat(8) { withCardInLibrary(2, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Miss Highwater" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Forest") shouldBe true
            game.handSize(2) shouldBe 7
            game.state.getEntity(game.player2Id)!!.get<CountersComponent>()!!.getCount(CounterType.CONTRACT) shouldBe 1
            val contract = game.state.delayedTriggers.single { it.watchedEntityId == game.player2Id }
            fun changeCount(by: Int) {
                game.state = game.state.updateEntity(game.player2Id) { player ->
                    val counters = player.get<CountersComponent>()!!
                    player.with(if (by > 0) counters.withAdded(CounterType.CONTRACT, by)
                        else counters.withRemoved(CounterType.CONTRACT, -by))
                }
            }

            changeCount(1)
            changeCount(-1)
            game.state.delayedTriggers.contains(contract) shouldBe true
            changeCount(-1)
            changeCount(1)
            game.state.delayedTriggers.contains(contract) shouldBe false
        }
    }
}

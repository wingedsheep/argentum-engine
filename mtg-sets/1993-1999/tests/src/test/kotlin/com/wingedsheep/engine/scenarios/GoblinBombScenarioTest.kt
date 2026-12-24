package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CoinFlipEvent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GoblinBombScenarioTest : ScenarioTestBase() {
    init {
        test("five fuse counters and the bomb are both spent on the lethal activation") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Goblin Bomb")
                .withLifeTotal(2, 24)
                .build()
            val bomb = game.findPermanent("Goblin Bomb")!!
            game.state = game.state.updateEntity(bomb) {
                it.with(CountersComponent(mapOf(CounterType.FUSE to 5)))
            }
            game.execute(ActivateAbility(
                game.player1Id, bomb, cardRegistry.getCard("Goblin Bomb")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.isInGraveyard(1, "Goblin Bomb") shouldBe true
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 4
        }

        test("the upkeep flip adds a fuse counter on a win, removes one on a loss, and may be declined") {
            fun afterUpkeep(seed: Long, flip: Boolean): Int {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(2, "Goblin Bomb")
                    .withRngSeed(seed)
                    .build()
                val bomb = game.findPermanent("Goblin Bomb")!!
                game.state = game.state.updateEntity(bomb) {
                    it.with(CountersComponent(mapOf(CounterType.FUSE to 1)))
                }
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()
                val flips = game.answerYesNo(flip)
                flips.error shouldBe null
                val fuses = game.state.getEntity(bomb)!!.get<CountersComponent>()?.getCount(CounterType.FUSE) ?: 0
                flips.events.filterIsInstance<CoinFlipEvent>().singleOrNull()?.let { fuses shouldBe if (it.won) 2 else 0 }
                return fuses
            }
            afterUpkeep(1L, flip = false) shouldBe 1
            (1L..16L).map { afterUpkeep(it, flip = true) }.toSet() shouldBe setOf(0, 2)
        }
    }
}

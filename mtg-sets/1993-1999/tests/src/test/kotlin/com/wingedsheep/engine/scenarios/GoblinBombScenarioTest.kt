package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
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
    }
}

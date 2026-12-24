package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class NullRodScenarioTest : ScenarioTestBase() {
    init {
        test("the prohibition covers mana abilities for both players") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Null Rod")
                .withCardOnBattlefield(1, "Mind Stone")
                .withCardOnBattlefield(1, "Sol Ring")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Mind Stone")!!,
                cardRegistry.getCard("Mind Stone")!!.activatedAbilities[0].id
            )).error shouldNotBe null
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Sol Ring")!!,
                cardRegistry.getCard("Sol Ring")!!.activatedAbilities[0].id
            )).error shouldNotBe null
            game.state.getEntity(game.findPermanent("Sol Ring")!!)!!.has<TappedComponent>() shouldBe false
        }

        test("an opposing artifact cannot activate its mana ability") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(2, "Null Rod")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Sol Ring")!!,
                cardRegistry.getCard("Sol Ring")!!.activatedAbilities[0].id
            )).error shouldNotBe null
        }
    }
}

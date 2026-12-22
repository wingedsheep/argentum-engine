package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class LionsEyeDiamondScenarioTest : ScenarioTestBase() {
    init {
        test("the instant timing restriction prevents payment with the Diamond during casting") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lion's Eye Diamond")
                .withCardInHand(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldNotBe null
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.execute(ActivateAbility(
                game.player1Id,
                game.findPermanent("Lion's Eye Diamond")!!,
                cardRegistry.getCard("Lion's Eye Diamond")!!.script.activatedAbilities.single().id,
                manaColorChoice = Color.GREEN
            )).error shouldBe null
            game.state.stack.size shouldBe 0
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Lion's Eye Diamond") shouldBe true
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.green shouldBe 3
        }
    }
}

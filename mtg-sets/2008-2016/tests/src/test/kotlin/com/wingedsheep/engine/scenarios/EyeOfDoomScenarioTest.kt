package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class EyeOfDoomScenarioTest : ScenarioTestBase() {
    init {
        test("players may put both doom counters on one permanent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardInHand(1, "Eye of Doom")
                .withLandsOnBattlefield(1, "Forest", 6)
                .build()
            game.castSpell(1, "Eye of Doom").error shouldBe null
            game.resolveStack()
            val creature = game.findPermanent("Grizzly Bears")!!
            repeat(2) {
                game.selectCards(listOf(creature)).error shouldBe null
                game.resolveStack()
            }
            game.state.getEntity(creature)!!.get<CountersComponent>()!!.getCount(CounterType.DOOM) shouldBe 2
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Eye of Doom")!!,
                cardRegistry.getCard("Eye of Doom")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }
    }
}

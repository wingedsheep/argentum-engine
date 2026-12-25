package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.nec.cards.MyojinOfCrypticDreams
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class MyojinOfCrypticDreamsScenarioTest : ScenarioTestBase() {

    init {
        test("three permanent spell copies resolve as tokens alongside the original") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Myojin of Cryptic Dreams")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val spirit = game.findPermanent("Myojin of Cryptic Dreams")!!
            game.state = game.state.updateEntity(spirit) {
                it.with(CountersComponent().withAdded(CounterType.INDESTRUCTIBLE, 1))
            }
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            val original = game.state.stack.single()
            game.execute(ActivateAbility(
                game.player1Id, spirit, MyojinOfCrypticDreams.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Spell(original))
            )).error shouldBe null
            game.resolveStack()
            val bears = game.findPermanents("Grizzly Bears")
            bears.size shouldBe 4
            bears.count { game.state.getEntity(it)?.has<TokenComponent>() == true } shouldBe 3
        }
    }
}

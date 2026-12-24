package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class WallOfStolenIdentityScenarioTest : ScenarioTestBase() {
    init {
        test("the copy has defender and taps the original through a separate trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Wall of Stolen Identity")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            val original = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Wall of Stolen Identity").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(original)).error shouldBe null
            game.state.stack.size shouldBe 1
            game.state.getEntity(original)!!.has<TappedComponent>() shouldBe false
            game.resolveStack()
            game.state.getEntity(original)!!.has<TappedComponent>() shouldBe true
            game.state.projectedState.hasKeyword(original, AbilityFlag.DOESNT_UNTAP) shouldBe true
            val copy = game.findAllPermanents("Grizzly Bears").single { it != original }
            game.state.projectedState.hasKeyword(copy, Keyword.DEFENDER) shouldBe true
        }

        test("declining the copy keeps the original untapped") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Wall of Stolen Identity")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            val original = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Wall of Stolen Identity").error shouldBe null
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null
            game.resolveStack()
            game.state.getEntity(original)!!.has<TappedComponent>() shouldBe false
            game.isInGraveyard(1, "Wall of Stolen Identity") shouldBe true
        }
    }
}

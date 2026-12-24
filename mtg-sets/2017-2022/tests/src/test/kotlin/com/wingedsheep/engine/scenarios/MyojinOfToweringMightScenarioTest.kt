package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.nec.cards.MyojinOfToweringMight
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class MyojinOfToweringMightScenarioTest : ScenarioTestBase() {

    init {
        test("a hand cast grants the counter that buys an announced split and trample") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Myojin of Towering Might")
                .withLandsOnBattlefield(1, "Forest", 8)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Myojin of Towering Might").error shouldBe null
            game.resolveStack()
            val spirit = game.findPermanent("Myojin of Towering Might")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(spirit, Keyword.INDESTRUCTIBLE) shouldBe true

            val ability = ActivateAbility(
                game.player1Id, spirit, MyojinOfToweringMight.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(spirit), ChosenTarget.Permanent(bears)),
                damageDistribution = mapOf(spirit to 3, bears to 5)
            )
            game.execute(ability).error shouldBe null
            game.state.projectedState.hasKeyword(spirit, Keyword.INDESTRUCTIBLE) shouldBe false
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(spirit) shouldBe 11
            projected.getPower(bears) shouldBe 7
            projected.hasKeyword(spirit, Keyword.TRAMPLE) shouldBe true
            projected.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
        }

        test("entering via a reanimation spell skips the indestructible counter") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Myojin of Towering Might")
                .withCardInHand(1, "Reanimate")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .build()
            val card = game.findCardsInGraveyard(1, "Myojin of Towering Might").single()
            game.castSpellTargetingGraveyardCard(1, "Reanimate", listOf(card)).error shouldBe null
            game.resolveStack()
            val spirit = game.findPermanent("Myojin of Towering Might")!!
            game.state.projectedState.hasKeyword(spirit, Keyword.INDESTRUCTIBLE) shouldBe false
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Hellkite Hatchling (CON #111) — {2}{R}{G} 2/2 Dragon, Devour 1. This creature has flying and
 * trample if it devoured a creature.
 */
class HellkiteHatchlingScenarioTest : ScenarioTestBase() {

    init {
        fun game() = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Hellkite Hatchling")
            .withLandsOnBattlefield(1, "Mountain", 2)
            .withLandsOnBattlefield(1, "Forest", 2)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Forest")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("devouring a creature gives it a +1/+1 counter, flying and trample") {
            val game = game()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Hellkite Hatchling").error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()

            val hatchling = game.findPermanent("Hellkite Hatchling")!!
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.state.getEntity(hatchling)!!.get<CountersComponent>()!!
                .getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 1
            game.state.projectedState.hasKeyword(hatchling, Keyword.FLYING) shouldBe true
            game.state.projectedState.hasKeyword(hatchling, Keyword.TRAMPLE) shouldBe true
        }

        test("devouring nothing leaves it a 2/2 without flying or trample") {
            val game = game()
            game.castSpell(1, "Hellkite Hatchling").error shouldBe null
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null
            game.resolveStack()

            val hatchling = game.findPermanent("Hellkite Hatchling")!!
            game.state.projectedState.hasKeyword(hatchling, Keyword.FLYING) shouldBe false
            game.state.projectedState.hasKeyword(hatchling, Keyword.TRAMPLE) shouldBe false
        }
    }
}

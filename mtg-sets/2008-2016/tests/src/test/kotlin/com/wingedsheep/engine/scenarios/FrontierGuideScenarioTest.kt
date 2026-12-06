package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.zen.cards.FrontierGuide
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Frontier Guide (ZEN #161) — {1}{G} 1/1. "{3}{G}, {T}: Search your library for a basic land card, put it onto the battlefield tapped, then shuffle."
 */
class FrontierGuideScenarioTest : ScenarioTestBase() {
    init {
        test("fetches a basic land onto the battlefield tapped") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Frontier Guide")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val guide = game.findPermanent("Frontier Guide")!!

            game.execute(ActivateAbility(game.player1Id, guide, FrontierGuide.activatedAbilities.single().id))
                .error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            val mountain = game.findCardsInLibrary(1, "Mountain").single()
            decision.options.contains(game.findCardsInLibrary(1, "Grizzly Bears").single()) shouldBe false
            game.selectCards(listOf(mountain)).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            val land = game.findPermanent("Mountain")!!
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(guide)!!.has<TappedComponent>() shouldBe true
        }
    }
}

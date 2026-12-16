package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Mwonvuli Acid-Moss — destroy target land, then search your library for a Forest card and put it onto
 * the battlefield tapped.
 */
class MwonvuliAcidMossScenarioTest : ScenarioTestBase() {
    init {
        test("destroys the land and fetches a tapped Forest") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Mwonvuli Acid-Moss")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Island")
                .withCardOnBattlefield(2, "Plains")
                .withCardInLibrary(2, "Plains")
                .build()

            val targetLand = game.findPermanent("Plains")!!
            val forest = game.findCardsInLibrary(1, "Forest").single()
            game.castSpell(1, "Mwonvuli Acid-Moss", targetLand).error shouldBe null
            game.resolveStack()

            game.selectCards(listOf(forest)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Plains") shouldBe true
            game.findPermanents("Forest").contains(forest) shouldBe true
            game.state.getEntity(forest)!!.has<TappedComponent>() shouldBe true
            game.findCardsInLibrary(1, "Island").size shouldBe 1
        }
    }
}

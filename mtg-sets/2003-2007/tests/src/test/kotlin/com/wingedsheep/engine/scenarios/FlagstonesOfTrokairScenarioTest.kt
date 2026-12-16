package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Flagstones of Trokair — when it is put into a graveyard from the battlefield, you may search for a
 * Plains card and put it onto the battlefield tapped.
 */
class FlagstonesOfTrokairScenarioTest : ScenarioTestBase() {
    init {
        test("destroyed, it fetches a Plains onto the battlefield tapped") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Flagstones of Trokair")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Stone Rain")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Plains")
                .build()

            val flagstones = game.findPermanent("Flagstones of Trokair")!!
            val plains = game.findCardsInLibrary(1, "Plains").single()
            game.castSpell(1, "Stone Rain", flagstones).error shouldBe null
            game.resolveStack()

            game.answerYesNo(true).error shouldBe null
            game.selectCards(listOf(plains)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Flagstones of Trokair") shouldBe true
            game.findPermanent("Plains") shouldBe plains
            game.state.getEntity(plains)!!.has<TappedComponent>() shouldBe true
            game.findCardsInLibrary(1, "Forest").size shouldBe 1
        }
    }
}

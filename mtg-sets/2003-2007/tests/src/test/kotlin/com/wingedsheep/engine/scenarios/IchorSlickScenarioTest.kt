package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Ichor Slick — Cycling is itself a discard, so it turns on the card's own madness. */
class IchorSlickScenarioTest : ScenarioTestBase() {

    init {
        test("cast normally, it gives -3/-3") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Ichor Slick")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Ichor Slick", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }

        test("cycled, it draws a card and can be cast for its madness cost") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Ichor Slick")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.cycleCard(1, "Ichor Slick").error shouldBe null
            withClue("discarded into exile, not the graveyard") { game.isInExile(1, "Ichor Slick") shouldBe true }
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.hasPendingDecision()) game.selectTargets(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Ichor Slick") shouldBe true
            game.isInHand(1, "Island") shouldBe true
        }
    }
}

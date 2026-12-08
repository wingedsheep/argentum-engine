package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Covenant of Minds: the targeted opponent decides. Yes puts the three revealed cards into the
 * caster's hand; no sends exactly those three to the graveyard and the caster draws five.
 */
class CovenantOfMindsScenarioTest : ScenarioTestBase() {

    private fun setUp(): TestGame = scenario()
        .withPlayers()
        .withCardInHand(1, "Covenant of Minds")
        .withLandsOnBattlefield(1, "Island", 5)
        // Top three: the revealed cards.
        .withCardInLibrary(1, "Grizzly Bears")
        .withCardInLibrary(1, "Hill Giant")
        .withCardInLibrary(1, "Lightning Bolt")
        // The five a decline draws.
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Mountain")
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .withActivePlayer(1)
        .build()

    private fun castAndReachDecision(game: TestGame): YesNoDecision {
        game.castSpellTargetingPlayer(1, "Covenant of Minds", 2).error shouldBe null
        game.resolveStack()
        val decision = game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        decision.playerId shouldBe game.player2Id
        return decision
    }

    init {
        test("opponent chooses yes: the three revealed cards go to your hand, nothing is drawn") {
            val game = setUp()
            val libraryBefore = game.librarySize(1)

            val decision = castAndReachDecision(game)
            game.submitDecision(YesNoResponse(decision.id, true))
            game.resolveStack()

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Hill Giant") shouldBe true
            game.isInHand(1, "Lightning Bolt") shouldBe true
            game.isInHand(1, "Forest") shouldBe false
            game.handSize(1) shouldBe 3
            game.librarySize(1) shouldBe libraryBefore - 3
            // Only the resolved sorcery is in the graveyard.
            game.graveyardSize(1) shouldBe 1
        }

        test("opponent chooses no: the three revealed cards go to your graveyard and you draw five") {
            val game = setUp()
            val libraryBefore = game.librarySize(1)

            val decision = castAndReachDecision(game)
            game.submitDecision(YesNoResponse(decision.id, false))
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Lightning Bolt") shouldBe true
            game.isInHand(1, "Grizzly Bears") shouldBe false
            // Three revealed cards + Covenant of Minds itself.
            game.graveyardSize(1) shouldBe 4
            // Drew the five Forests beneath the revealed cards; the Mountain stays.
            game.handSize(1) shouldBe 5
            game.isInHand(1, "Mountain") shouldBe false
            game.librarySize(1) shouldBe libraryBefore - 8
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Cerebral Eruption (SOM #86) — {2}{R}{R} sorcery.
 *
 * "Target opponent reveals the top card of their library. Cerebral Eruption deals damage equal to
 * the revealed card's mana value to that player and each creature that player controls. If a land
 * card is revealed this way, return Cerebral Eruption to its owner's hand."
 *
 * Covers what the snapshot can't see: the damage reads the revealed card's mana value off the
 * pipeline (X counts as 0), only the opponent's creatures are hit, the revealed card stays on top,
 * a revealed land pulls the resolving spell back to its owner's hand, and an empty library deals
 * nothing and returns nothing.
 *
 * The scenario builder appends library cards top-down, so the first `withCardInLibrary` call is
 * the top card.
 */
class CerebralEruptionScenarioTest : ScenarioTestBase() {

    private fun board(bobTopCard: String?) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Cerebral Eruption")
        .withLandsOnBattlefield(1, "Mountain", 4)
        .withCardOnBattlefield(1, "Serra Angel")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardInLibrary(1, "Mountain")
        .let { if (bobTopCard != null) it.withCardInLibrary(2, bobTopCard) else it }
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.cast() {
        castSpellTargetingPlayer(1, "Cerebral Eruption", 2).error shouldBe null
        resolveStack()
    }

    private fun TestGame.bobTopCardName(): String? =
        state.getLibrary(player2Id).firstOrNull()?.let { state.getEntity(it)?.get<CardComponent>()?.name }

    init {
        test("a nonland reveal deals its mana value to the opponent and each creature they control") {
            val game = board("Hill Giant")
            game.cast()

            game.getLifeTotal(2) shouldBe 16
            game.getLifeTotal(1) shouldBe 20
            withClue("Hill Giant (mana value 4): Bob's 2/2 takes 4 and dies; Alice's Serra Angel is not hit") {
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                game.isOnBattlefield("Serra Angel") shouldBe true
            }
            withClue("the revealed card stays on top of Bob's library") {
                game.bobTopCardName() shouldBe "Hill Giant"
            }
            withClue("no land was revealed, so the spell resolves into the graveyard") {
                game.isInGraveyard(1, "Cerebral Eruption") shouldBe true
                game.isInHand(1, "Cerebral Eruption") shouldBe false
            }
        }

        test("an X in the revealed card's mana cost counts as zero") {
            val game = board("Blaze")
            game.cast()

            game.getLifeTotal(2) shouldBe 19
            game.isInGraveyard(2, "Grizzly Bears") shouldBe false
            game.isInGraveyard(1, "Cerebral Eruption") shouldBe true
        }

        test("a land reveal deals no damage and returns Cerebral Eruption to its owner's hand") {
            val game = board("Mountain")
            game.cast()

            game.getLifeTotal(2) shouldBe 20
            game.isInGraveyard(2, "Grizzly Bears") shouldBe false
            withClue("Cerebral Eruption goes back to hand, not to the graveyard") {
                game.isInHand(1, "Cerebral Eruption") shouldBe true
                game.isInGraveyard(1, "Cerebral Eruption") shouldBe false
            }
            game.state.stack.size shouldBe 0
        }

        test("an empty library reveals nothing: no damage and the spell isn't returned") {
            val game = board(null)
            game.cast()

            game.getLifeTotal(2) shouldBe 20
            game.isInGraveyard(2, "Grizzly Bears") shouldBe false
            game.isInGraveyard(1, "Cerebral Eruption") shouldBe true
            game.isInHand(1, "Cerebral Eruption") shouldBe false
        }
    }
}

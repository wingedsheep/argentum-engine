package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Vengevine (ROE #212) — {2}{G}{G} 4/3 Haste.
 *
 *   Whenever you cast a spell, if it's the second creature spell you cast this turn, you may
 *   return this card from your graveyard to the battlefield.
 *
 * The ability works from the graveyard and counts only creature spells: a noncreature spell in
 * between neither triggers it nor moves the count, and a third creature spell doesn't trigger it.
 */
class VengevineScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInGraveyard(1, "Vengevine")
        .withCardInHand(1, "Grizzly Bears")
        .withCardInHand(1, "Grizzly Bears")
        .withCardInHand(1, "Grizzly Bears")
        .withCardInHand(1, "Giant Growth")
        .withLandsOnBattlefield(1, "Forest", 7)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("the second creature spell returns it from the graveyard; a noncreature spell in between doesn't count") {
            val game = board()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            withClue("the first creature spell doesn't trigger it") { game.state.stack.size shouldBe 1 }
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Giant Growth", bears).error shouldBe null
            withClue("a noncreature spell doesn't trigger it") { game.state.stack.size shouldBe 1 }
            game.resolveStack()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            withClue("the second creature spell plus Vengevine's trigger") { game.state.stack.size shouldBe 2 }
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Vengevine") shouldBe true
            game.isInGraveyard(1, "Vengevine") shouldBe false
        }

        test("declined on the second creature spell, the third creature spell doesn't trigger it again") {
            val game = board()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Vengevine") shouldBe true

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            withClue("the third creature spell doesn't trigger it") { game.state.stack.size shouldBe 1 }
            game.resolveStack()

            game.getPendingDecision() shouldBe null
            game.isInGraveyard(1, "Vengevine") shouldBe true
        }
    }
}

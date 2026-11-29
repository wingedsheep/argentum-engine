package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Bitterheart Witch (ISD #88) — {4}{B} Creature — Human Shaman 1/2.
 *
 * "Deathtouch. When this creature dies, you may search your library for a Curse card, put it onto
 * the battlefield attached to target player, then shuffle."
 *
 * Pins the dies trigger's player target flowing into the move's attach host: the found Curse
 * enters attached to the *targeted* player under the Witch controller's control, only Curse cards
 * are offered, and declining the "may" searches nothing.
 */
class BitterheartWitchScenarioTest : ScenarioTestBase() {

    private fun killWitch(): TestGame {
        val game = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Bitterheart Witch")
            .withCardInHand(1, "Murder")
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withCardInLibrary(1, "Curse of Opulence")
            .withCardInLibrary(1, "Grizzly Bears")
            .apply { repeat(3) { withCardInLibrary(1, "Swamp") } }
            .withCardInLibrary(2, "Swamp")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val witch = game.findPermanent("Bitterheart Witch")!!
        game.castSpell(1, "Murder", witch).error shouldBe null
        game.resolveStack()
        game.isInGraveyard(1, "Bitterheart Witch") shouldBe true

        val targets = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        targets.legalTargets[0]!! shouldContain game.player2Id
        game.selectTargets(listOf(game.player2Id)).error shouldBe null
        game.resolveStack()
        return game
    }

    init {
        test("dying fetches a Curse onto the battlefield attached to the targeted player") {
            val game = killWitch()
            val opulence = game.findCardsInLibrary(1, "Curse of Opulence").single()

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("Grizzly Bears and Swamps aren't Curses") {
                decision.options shouldContainExactlyInAnyOrder listOf(opulence)
            }
            game.selectCards(listOf(opulence)).error shouldBe null
            game.resolveStack()

            val onBattlefield = game.findPermanent("Curse of Opulence")!!
            game.state.getEntity(onBattlefield)!!.get<AttachedToComponent>()?.targetId shouldBe game.player2Id
            game.state.projectedState.getController(onBattlefield) shouldBe game.player1Id
            game.state.getEntity(game.player2Id)!!.get<AttachmentsComponent>()!!.attachedIds shouldContain onBattlefield
            game.findCardsInLibrary(1, "Curse of Opulence").size shouldBe 0
        }

        test("declining the search leaves the Curse in the library") {
            val game = killWitch()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.findPermanent("Curse of Opulence") shouldBe null
            game.findCardsInLibrary(1, "Curse of Opulence").size shouldBe 1
        }
    }
}

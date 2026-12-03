package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mbs.cards.DistantMemories
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Distant Memories (MBS) — search your library for a card, exile it, then shuffle. Any opponent may
 * have you put that card into your hand. If no player does, you draw three cards.
 *
 * The exiled card has to stay tracked across two pauses: the search pick and the opponent's prompt.
 */
class DistantMemoriesScenarioTest : FunSpec({

    data class Setup(
        val driver: GameTestDriver,
        val me: EntityId,
        val opp: EntityId,
        val sought: EntityId,
        val handAfterCast: Int,
    )

    /** Cast Distant Memories, let it resolve, and pick the Centaur Courser on top of the library. */
    fun castAndSearch(): Setup {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.registerCard(DistantMemories)
        d.initMirrorMatch(deck = Deck.of("Island" to 30))
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val sought = d.putCardOnTopOfLibrary(me, "Centaur Courser")
        val spell = d.putCardInHand(me, "Distant Memories")
        d.giveMana(me, Color.BLUE, 4)
        d.castSpell(me, spell).error shouldBe null
        val handAfterCast = d.getHandSize(me)
        d.bothPass()

        d.pendingDecision shouldNotBe null
        d.submitCardSelection(me, listOf(sought)).error shouldBe null
        d.getExile(me) shouldContain sought

        return Setup(d, me, opp, sought, handAfterCast)
    }

    test("an opponent agrees: the exiled card goes to my hand and I draw nothing") {
        val (d, me, opp, sought, handAfterCast) = castAndSearch()

        val ask = d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        ask.playerId shouldBe opp
        d.submitYesNo(opp, true)

        d.pendingDecision shouldBe null
        d.getHand(me) shouldContain sought
        d.getExile(me) shouldNotContain sought
        d.getHandSize(me) shouldBe handAfterCast + 1
    }

    test("nobody agrees: the card stays exiled and I draw three") {
        val (d, me, opp, sought, handAfterCast) = castAndSearch()

        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(opp, false)

        d.pendingDecision shouldBe null
        d.getExile(me) shouldContain sought
        d.getHand(me) shouldNotContain sought
        d.getHandSize(me) shouldBe handAfterCast + 3
    }
})

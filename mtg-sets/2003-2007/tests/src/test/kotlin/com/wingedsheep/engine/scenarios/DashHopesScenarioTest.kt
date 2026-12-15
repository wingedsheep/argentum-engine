package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.DashHopes
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Dash Hopes — "When you cast this spell, any player may pay 5 life. If a player does, counter
 * Dash Hopes. Counter target spell."
 *
 * Pins the life-payment side of the "any player may" punisher shape: the life comes from the player
 * being asked (not Dash Hopes' controller), the other players are still asked after someone pays
 * (2007-02-01), and a player with less than 5 life isn't offered the option (2013-07-01).
 */
class DashHopesScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(DashHopes))
        initMirrorMatch(Deck.of("Island" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Player 1 (active) casts Grizzly Bears; player 2 answers with Dash Hopes targeting it. */
    fun GameTestDriver.bearsMetByDashHopes(): EntityId {
        val bears = putCardInHand(player1, "Grizzly Bears")
        giveMana(player1, Color.GREEN, 2)
        castSpell(player1, bears).error shouldBe null
        passPriority(player1).error shouldBe null

        val hopes = putCardInHand(player2, "Dash Hopes")
        giveMana(player2, Color.BLACK, 2)
        castSpellWithTargets(player2, hopes, listOf(ChosenTarget.Spell(bears))).error shouldBe null
        bothPass().error shouldBe null // resolve the cast trigger
        return bears
    }

    test("the active player pays 5 life to counter Dash Hopes; the opponent is still asked") {
        val d = driver()
        d.bearsMetByDashHopes()

        withClue("the active player is asked first") {
            d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe d.player1
        }
        d.submitYesNo(d.player1, true).error shouldBe null
        d.getLifeTotal(d.player1) shouldBe 15
        withClue("Dash Hopes was countered") {
            d.getGraveyardCardNames(d.player2) shouldContain "Dash Hopes"
        }

        withClue("the remaining player still gets the option") {
            d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe d.player2
        }
        d.submitYesNo(d.player2, false).error shouldBe null
        d.getLifeTotal(d.player2) shouldBe 20

        d.bothPass().error shouldBe null
        d.findPermanent(d.player1, "Grizzly Bears").shouldNotBeNull()
    }

    test("a player with less than 5 life isn't offered the payment; if all decline, the counter resolves") {
        val d = driver()
        d.setLifeTotal(d.player1, 4)
        d.bearsMetByDashHopes()

        withClue("player 1 can't pay 5 life, so only player 2 is asked") {
            d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe d.player2
        }
        d.submitYesNo(d.player2, false).error shouldBe null
        d.pendingDecision shouldBe null
        d.getLifeTotal(d.player1) shouldBe 4

        d.bothPass().error shouldBe null
        d.getGraveyardCardNames(d.player1) shouldContain "Grizzly Bears"
        d.getGraveyardCardNames(d.player2) shouldContain "Dash Hopes"
    }
})

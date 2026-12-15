package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Treacherous Urge (PLC #82) — "Target opponent reveals their hand. You may put a creature card from
 * it onto the battlefield under your control. That creature gains haste. Sacrifice it at the
 * beginning of the next end step."
 *
 * The creature comes from the *opponent's* hand, so it is owned by them and controlled by the caster:
 * the test pins the control, the permanent haste, the delayed sacrifice into its owner's graveyard,
 * the "may" decline, and the ruling that a creature the caster no longer controls at the end step
 * isn't sacrificed.
 */
class TreacherousUrgeScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    /** Cast Treacherous Urge at [opponent] and let it resolve up to its "you may put" choice. */
    fun GameTestDriver.castUrge(me: EntityId, opponent: EntityId) {
        val urge = putCardInHand(me, "Treacherous Urge")
        giveMana(me, Color.BLACK, 5)
        castSpell(me, urge, listOf(opponent)).error shouldBe null
        bothPass()
    }

    test("the chosen creature enters under your control with haste and is sacrificed at the next end step") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val angler = d.putCardInHand(opponent, "Gurmag Angler")

        d.castUrge(me, opponent)
        d.submitCardSelection(me, listOf(angler))

        withClue("the creature card is put onto the battlefield under the caster's control") {
            d.state.getBattlefield() shouldContain angler
            d.state.projectedState.getController(angler) shouldBe me
        }
        withClue("it gains haste") {
            d.state.projectedState.hasKeyword(angler, Keyword.HASTE) shouldBe true
        }

        d.passPriorityUntil(Step.END)
        d.bothPass()

        withClue("the delayed trigger sacrifices it into its owner's graveyard") {
            d.state.getBattlefield() shouldNotContain angler
            d.getGraveyardCardNames(opponent) shouldContain "Gurmag Angler"
        }
    }

    test("declining the optional put leaves the creature card in the opponent's hand") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val angler = d.putCardInHand(opponent, "Gurmag Angler")

        d.castUrge(me, opponent)
        d.submitCardSelection(me, emptyList())

        d.getHand(opponent) shouldContain angler
        d.state.getBattlefield() shouldNotContain angler
        d.getGraveyardCardNames(me) shouldContain "Treacherous Urge"
    }

    test("a hand with no creature card puts nothing onto the battlefield") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val battlefieldBefore = d.state.getBattlefield().toSet()

        d.castUrge(me, opponent)
        // With no creature card to pick, any selection offered can only be declined.
        if (d.state.pendingDecision != null) d.submitCardSelection(me, emptyList())

        d.state.getBattlefield().toSet() shouldBe battlefieldBefore
        d.getGraveyardCardNames(me) shouldContain "Treacherous Urge"
    }

    test("a creature you no longer control at the end step isn't sacrificed and keeps haste") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val angler = d.putCardInHand(opponent, "Gurmag Angler")
        val bears = d.putPermanentOnBattlefield(opponent, "Grizzly Bears")

        d.castUrge(me, opponent)
        d.submitCardSelection(me, listOf(angler))
        d.state.projectedState.getController(angler) shouldBe me

        // Switcheroo hands the stolen creature back before the end step.
        val switcheroo = d.putCardInHand(me, "Switcheroo")
        d.giveMana(me, Color.BLUE, 5)
        d.castSpell(me, switcheroo, listOf(angler, bears)).error shouldBe null
        d.bothPass()
        d.state.projectedState.getController(angler) shouldBe opponent

        d.passPriorityUntil(Step.END)
        d.bothPass()

        withClue("the delayed sacrifice can't make the caster sacrifice a creature they don't control") {
            d.state.getBattlefield() shouldContain angler
            d.state.projectedState.getController(angler) shouldBe opponent
        }
        withClue("it keeps haste permanently") {
            d.state.projectedState.hasKeyword(angler, Keyword.HASTE) shouldBe true
        }
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.isd.cards.PurifyTheGrave
import com.wingedsheep.mtg.sets.definitions.plc.cards.MoltenFirebird
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Molten Firebird (PLC #117) — {4}{R} 2/2 Creature — Phoenix.
 *
 * "Flying / When this creature dies, return it to the battlefield under its owner's control at the
 *  beginning of the next end step and you skip your next draw step. / {4}{R}: Exile this creature."
 *
 * Only the return is delayed; the draw-step skip is armed when the dies trigger resolves, for the
 * player who controlled the Firebird when it died, and holds even if it never returns (ruling).
 */
class MoltenFirebirdScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + MoltenFirebird + PurifyTheGrave)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** [caster] bolts [victim]; the death and the dies trigger both resolve. */
    fun GameTestDriver.bolt(caster: EntityId, victim: EntityId) {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        giveMana(caster, Color.RED, 1)
        castSpell(caster, bolt, listOf(victim)).outcome shouldBe Outcome.Done
        bothPass() // Bolt resolves; the Firebird dies and its trigger goes on the stack
        bothPass() // the dies trigger resolves: return scheduled, draw skip armed
    }

    test("returns at the beginning of the next end step, and you skip only your next draw step") {
        val d = driver()
        val you = d.player1
        val opponent = d.player2
        val firebird = d.putCreatureOnBattlefield(you, "Molten Firebird")

        d.bolt(you, firebird)
        d.getGraveyard(you) shouldContain firebird
        val yourHand = d.getHandSize(you)
        val opponentHand = d.getHandSize(opponent)

        d.passPriorityUntil(Step.END)
        d.bothPass() // the delayed return resolves this turn's end step
        withClue("the Firebird is back at this turn's end step, under its owner") {
            d.getCreatures(you) shouldContain firebird
            d.getGraveyard(you) shouldNotContain firebird
            d.state.projectedState.getController(firebird) shouldBe you
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        withClue("the opponent draws as normal") {
            d.getHandSize(opponent) shouldBe opponentHand + 1
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, you)
        withClue("your next draw step is skipped") {
            d.getHandSize(you) shouldBe yourHand
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, you)
        withClue("only the next draw step — the one after it draws again") {
            d.getHandSize(you) shouldBe yourHand + 1
        }
    }

    test("exiled from the graveyard before the end step: it stays exiled, and the draw is still skipped") {
        val d = driver()
        val you = d.player1
        val firebird = d.putCreatureOnBattlefield(you, "Molten Firebird")

        d.bolt(you, firebird)

        val purify = d.putCardInHand(you, "Purify the Grave")
        d.giveMana(you, Color.WHITE, 1)
        d.castSpellWithTargets(you, purify, listOf(ChosenTarget.Card(firebird, you, Zone.GRAVEYARD)))
            .outcome shouldBe Outcome.Done
        d.bothPass()
        d.getExile(you) shouldContain firebird
        val yourHand = d.getHandSize(you)

        d.passPriorityUntil(Step.END)
        d.bothPass()
        d.getExile(you) shouldContain firebird
        d.getCreatures(you) shouldNotContain firebird

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, you)
        withClue("the skip doesn't depend on the Firebird returning") {
            d.getHandSize(you) shouldBe yourHand
        }
    }

    test("dying while stolen: returns under its owner's control, and the thief skips their draw") {
        val d = driver()
        val owner = d.player1
        val thief = d.player2
        val firebird = d.putCreatureOnBattlefield(owner, "Molten Firebird")

        // Simulate a control-changing effect: the thief controls it, the owner still owns it.
        d.replaceState(d.state.updateEntity(firebird) { it.with(ControllerComponent(thief)) })
        d.state.projectedState.getController(firebird) shouldBe thief

        d.bolt(owner, firebird)
        d.getGraveyard(owner) shouldContain firebird
        val ownerHand = d.getHandSize(owner)
        val thiefHand = d.getHandSize(thief)

        d.passPriorityUntil(Step.END)
        d.bothPass()
        withClue("it returns under its owner's control") {
            d.getCreatures(owner) shouldContain firebird
            d.state.projectedState.getController(firebird) shouldBe owner
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, thief)
        withClue("the player who controlled it when it died skips their next draw step") {
            d.getHandSize(thief) shouldBe thiefHand
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, owner)
        withClue("the owner draws as normal") {
            d.getHandSize(owner) shouldBe ownerHand + 1
        }
    }
})

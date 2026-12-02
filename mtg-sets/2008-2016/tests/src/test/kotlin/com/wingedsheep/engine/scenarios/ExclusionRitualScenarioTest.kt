package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.ExclusionRitual
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Exclusion Ritual (NPH #10) — "Imprint — When this enchantment enters, exile target nonland
 * permanent. Players can't cast spells with the same name as the exiled card."
 *
 * What the script alone can't show:
 * - the imprint links a card exiled *from the battlefield* to the Ritual, so the name lock finds it;
 * - the lock binds **every** player, the Ritual's controller included (unlike Circu's opponents-only
 *   static that shares its predicate);
 * - the ruling "if the exiled card somehow leaves exile, the last ability will no longer have any
 *   effect".
 */
class ExclusionRitualScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + ExclusionRitual)
        d.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.canCast(player: EntityId, cardId: EntityId): Boolean =
        legalActions(player).any { (it.action as? CastSpell)?.cardId == cardId }

    /** Casts Exclusion Ritual and points its imprint trigger at [victim], draining the stack. */
    fun GameTestDriver.castRitualExiling(caster: EntityId, victim: EntityId) {
        val ritual = putCardInHand(caster, "Exclusion Ritual")
        giveMana(caster, Color.WHITE, 2)
        giveColorlessMana(caster, 4)
        castSpell(caster, ritual).error shouldBe null

        var guard = 0
        while (guard++ < 20) {
            val decision = pendingDecision
            if (decision is ChooseTargetsDecision) {
                submitTargetSelection(decision.playerId, listOf(victim))
                continue
            }
            if (decision != null) error("unexpected decision: $decision")
            if (stackSize == 0) break
            bothPass()
        }
    }

    test("exiles the target and stops every player — its controller too — casting that name") {
        val d = driver()
        val me = d.player1
        val opp = d.player2

        val courser = d.putPermanentOnBattlefield(opp, "Centaur Courser")
        d.castRitualExiling(me, courser)

        withClue("the opponent's Centaur Courser was exiled") {
            d.getExileCardNames(opp) shouldBe listOf("Centaur Courser")
        }

        val myCourser = d.putCardInHand(me, "Centaur Courser")
        val myWarrior = d.putCardInHand(me, "Phantom Warrior")
        d.giveColorlessMana(me, 3)
        d.giveMana(me, Color.GREEN, 1)
        d.giveMana(me, Color.BLUE, 2)
        withClue("the Ritual's controller can't cast a same-named spell") {
            d.canCast(me, myCourser) shouldBe false
        }
        withClue("a differently-named spell is untouched") {
            d.canCast(me, myWarrior) shouldBe true
        }

        // Keep the hand at seven so cleanup raises no discard on the way to the opponent's turn.
        d.moveToGraveyard(myCourser)
        d.moveToGraveyard(myWarrior)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, activePlayer = opp)
        val oppCourser = d.putCardInHand(opp, "Centaur Courser")
        d.giveColorlessMana(opp, 2)
        d.giveMana(opp, Color.GREEN, 1)
        withClue("the opponent can't cast it either") {
            d.canCast(opp, oppCourser) shouldBe false
        }
    }

    test("the lock lifts once the exiled card leaves exile") {
        val d = driver()
        val me = d.player1
        val opp = d.player2

        val courser = d.putPermanentOnBattlefield(opp, "Centaur Courser")
        d.castRitualExiling(me, courser)
        val exiled = d.getExile(opp).single()

        val myCourser = d.putCardInHand(me, "Centaur Courser")
        d.giveColorlessMana(me, 2)
        d.giveMana(me, Color.GREEN, 1)
        withClue("locked while the card is exiled") { d.canCast(me, myCourser) shouldBe false }

        d.moveToGraveyard(exiled)

        withClue("the exiled card left exile, so the last ability no longer has any effect") {
            d.canCast(me, myCourser) shouldBe true
        }
    }
})

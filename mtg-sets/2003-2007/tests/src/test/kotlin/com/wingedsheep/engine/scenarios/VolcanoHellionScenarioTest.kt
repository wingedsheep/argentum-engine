package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m10.cards.SafePassage
import com.wingedsheep.mtg.sets.definitions.plc.cards.VolcanoHellion
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Volcano Hellion (PLC #111) — "This creature has echo {X}, where X is your life total. When this
 * creature enters, it deals an amount of damage of your choice to you and target creature. The
 * damage can't be prevented."
 *
 * Pins the chosen-number split (the same amount to you and to the target) and the hand-written
 * echo: its cost is your life total as the trigger resolves (ruling — not locked in on entering),
 * paying keeps it, declining sacrifices it.
 */
class VolcanoHellionScenarioTest : FunSpec({

    fun driver(startingLife: Int = 20): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(VolcanoHellion, SafePassage))
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = startingLife, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Casts the Hellion, aims its enters trigger at [target], and chooses [amount]. */
    fun GameTestDriver.castHellion(me: EntityId, target: EntityId, amount: Int): EntityId {
        val hellion = putCardInHand(me, "Volcano Hellion")
        giveMana(me, Color.RED, 4)
        castSpell(me, hellion).error shouldBe null
        bothPass() // the creature spell resolves; its enters trigger asks for a target
        submitTargetSelection(me, listOf(target)).error shouldBe null
        bothPass() // the trigger resolves and asks for the number
        val decision = pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
        decision.minValue shouldBe 0
        submitDecision(me, NumberChosenResponse(decision.id, amount)).error shouldBe null
        return hellion
    }

    test("enters: the chosen amount is dealt to you and to the target creature") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        d.castHellion(me, bears, 3)

        d.getLifeTotal(me) shouldBe 17
        (bears in d.state.getBattlefield()) shouldBe false
        (bears in d.getGraveyard(opp)) shouldBe true
    }

    test("the damage can't be prevented: Safe Passage doesn't save you or your creature") {
        val d = driver()
        val me = d.activePlayer!!
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val passage = d.putCardInHand(me, "Safe Passage")
        d.giveMana(me, Color.WHITE, 3)
        d.castSpell(me, passage).error shouldBe null
        d.bothPass() // Safe Passage resolves: prevent all damage to you and creatures you control this turn

        d.castHellion(me, bears, 3)

        d.getLifeTotal(me) shouldBe 17
        (bears in d.getGraveyard(me)) shouldBe true
    }

    test("choosing 0 deals no damage to either") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        d.castHellion(me, bears, 0)

        d.getLifeTotal(me) shouldBe 20
        (bears in d.state.getBattlefield()) shouldBe true
    }

    test("echo costs your life total as it resolves; paying it keeps the Hellion") {
        val d = driver(startingLife = 5)
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val hellion = d.castHellion(me, bears, 2)
        d.getLifeTotal(me) shouldBe 3

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.passPriorityUntil(Step.UPKEEP, me)
        d.giveColorlessMana(me, 4)
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(me, true).error shouldBe null

        (hellion in d.state.getBattlefield()) shouldBe true
        // X is 3 (life now), not the 5 it was when the Hellion entered: one of four left over.
        d.state.getEntity(me)!!.get<ManaPoolComponent>()!!.colorless shouldBe 1

        // Echo is owed only once.
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.passPriorityUntil(Step.UPKEEP, me)
        d.stackSize shouldBe 0
    }

    test("declining the echo sacrifices it") {
        val d = driver(startingLife = 5)
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val hellion = d.castHellion(me, bears, 0)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.passPriorityUntil(Step.UPKEEP, me)
        d.giveColorlessMana(me, 5)
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(me, false).error shouldBe null

        (hellion in d.state.getBattlefield()) shouldBe false
        (hellion in d.getGraveyard(me)) shouldBe true
    }
})

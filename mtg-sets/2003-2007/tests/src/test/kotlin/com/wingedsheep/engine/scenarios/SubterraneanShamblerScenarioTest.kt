package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.SubterraneanShambler
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Subterranean Shambler (TSP #178) — "Echo {3}{R}. When this creature enters or leaves the
 * battlefield, it deals 1 damage to each creature without flying."
 *
 * Echo itself is proved in `EchoTest`; this pins the two sweeps: entering, the Shambler pings every
 * ground creature including itself; leaving — removal or the unpaid-echo sacrifice — it pings what's
 * left, from last-known information. Fliers are never touched.
 */
class SubterraneanShamblerScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(SubterraneanShambler))
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.damageOn(id: EntityId): Int = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    fun GameTestDriver.castShambler(me: EntityId): EntityId {
        val shambler = putCardInHand(me, "Subterranean Shambler")
        giveMana(me, Color.RED, 4)
        castSpell(me, shambler)
        bothPass() // the spell
        bothPass() // its enters trigger
        return shambler
    }

    test("enters and leaves each ping every creature without flying") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val drake = d.putCreatureOnBattlefield(opp, "Wind Drake")

        val shambler = d.castShambler(me)
        d.damageOn(shambler) shouldBe 1
        d.damageOn(bears) shouldBe 1
        d.damageOn(drake) shouldBe 0

        val bolt = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, listOf(shambler))
        d.bothPass() // the bolt; the Shambler dies
        d.getGraveyard(me) shouldContain shambler
        d.bothPass() // its leaves trigger: the 2/2 takes its second point
        d.getGraveyard(opp) shouldContain bears
        d.damageOn(drake) shouldBe 0
    }

    test("skipping the echo sacrifices it, and the leave sweep still fires") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)

        val shambler = d.castShambler(me)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        d.passPriorityUntil(Step.UPKEEP, me)
        d.giveMana(me, Color.RED, 4)
        d.bothPass() // the echo trigger
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(me, false)
        (shambler in d.state.getBattlefield()) shouldBe false
        d.bothPass() // the leaves trigger
        d.damageOn(bears) shouldBe 1
    }
})

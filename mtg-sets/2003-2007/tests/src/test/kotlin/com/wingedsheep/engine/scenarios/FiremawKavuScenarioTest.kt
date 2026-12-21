package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.FiremawKavu
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Firemaw Kavu (TSP #153) — "Echo {5}{R}. When this creature enters, it deals 2 damage to target
 * creature. When this creature leaves the battlefield, it deals 4 damage to target creature."
 *
 * Echo itself is proved in `EchoTest`; this pins the two triggers: 2 on the way in, and 4 on the
 * way out however it leaves — the unpaid-echo sacrifice the card is built around, or plain removal —
 * dealt by the Kavu off last-known information after it is gone.
 */
class FiremawKavuScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(FiremawKavu))
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Casts the Kavu and resolves its enters trigger onto [victim]. */
    fun GameTestDriver.castKavuShooting(me: EntityId, victim: EntityId): EntityId {
        val kavu = putCardInHand(me, "Firemaw Kavu")
        giveMana(me, Color.RED, 6)
        castSpell(me, kavu)
        bothPass() // the spell; its enters trigger wants a target
        pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        submitTargetSelection(me, listOf(victim))
        bothPass() // the enters trigger
        return kavu
    }

    test("enters for 2; skipping the echo sacrifices it for 4 more") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val giant = d.putCreatureOnBattlefield(opp, "Hill Giant")

        val kavu = d.castKavuShooting(me, bears)
        d.getGraveyard(opp) shouldContain bears

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.passPriorityUntil(Step.UPKEEP, me)
        d.giveMana(me, Color.RED, 6)
        d.bothPass() // the echo trigger
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(me, false)
        (kavu in d.state.getBattlefield()) shouldBe false

        d.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        d.submitTargetSelection(me, listOf(giant))
        d.bothPass() // the leaves trigger
        d.getGraveyard(opp) shouldContain giant
    }

    test("leaving to removal deals the 4 as well") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val wurm = d.putCreatureOnBattlefield(opp, "Craw Wurm")

        val kavu = d.castKavuShooting(me, bears)

        val bolt = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, listOf(kavu))
        d.bothPass() // the bolt; the 4/2 Kavu dies
        d.getGraveyard(me) shouldContain kavu

        d.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        d.submitTargetSelection(me, listOf(wurm))
        d.bothPass() // the leaves trigger: 4 damage kills the 6/4
        d.getGraveyard(opp) shouldContain wurm
    }
})

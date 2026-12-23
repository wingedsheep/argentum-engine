package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.FuryCharm
import com.wingedsheep.mtg.sets.definitions.tsp.cards.PardicDragon
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pardic Dragon (TSP #173): "Whenever an opponent casts a spell, if this card is suspended, that
 * player may put a time counter on this card."
 */
class PardicDragonScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(PardicDragon, FuryCharm))
        initMirrorMatch(deck = Deck.of("Mountain" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.timeCounters(card: EntityId): Int =
        state.getEntity(card)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun GameTestDriver.suspendDragon(me: EntityId): EntityId {
        val dragon = putCardInHand(me, "Pardic Dragon")
        giveMana(me, Color.RED, 2)
        submitSuccess(SuspendCardFromHand(me, dragon))
        timeCounters(dragon) shouldBe 2
        return dragon
    }

    fun GameTestDriver.bolt(caster: EntityId, target: EntityId): EntityId {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        giveMana(caster, Color.RED, 1)
        castSpell(caster, bolt, listOf(target)).error shouldBe null
        return bolt
    }

    fun GameTestDriver.decidingPlayer(): EntityId =
        pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId

    test("the opponent who cast the spell may add a time counter") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val dragon = d.suspendDragon(me)

        d.passPriority(me)
        d.bolt(opponent, me)
        d.stackSize shouldBe 2
        d.bothPass()

        d.decidingPlayer() shouldBe opponent
        d.submitYesNo(opponent, true)
        d.timeCounters(dragon) shouldBe 3
        withClue("the Bolt is still waiting to resolve") { d.stackSize shouldBe 1 }
    }

    test("the opponent may decline") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val dragon = d.suspendDragon(me)

        d.passPriority(me)
        d.bolt(opponent, me)
        d.bothPass()
        d.submitYesNo(opponent, false)

        d.timeCounters(dragon) shouldBe 2
    }

    test("with several opponents, only the caster is asked") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(PardicDragon))
        val players = d.initMultiplayer(List(3) { Deck.of("Mountain" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val (me, second, third) = players
        val dragon = d.suspendDragon(me)

        d.passPriority(me)
        d.passPriority(second)
        d.bolt(third, me)
        repeat(3) { d.passPriority(d.state.priorityPlayerId!!) }

        d.decidingPlayer() shouldBe third
        d.submitYesNo(third, true)
        d.timeCounters(dragon) shouldBe 3
    }

    test("your own spells don't trigger it, nor does an opponent's spell while it isn't suspended") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        d.putCardInHand(me, "Pardic Dragon")
        d.putCardInExile(me, "Pardic Dragon")

        d.passPriority(me)
        d.bolt(opponent, me)
        withClue("a Dragon in hand and one merely exiled") { d.stackSize shouldBe 1 }
        d.bothPass()

        d.suspendDragon(me)
        d.bolt(me, opponent)
        d.stackSize shouldBe 1
    }

    test("losing its last counter in response leaves nothing to decide") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val dragon = d.suspendDragon(me)

        d.passPriority(me)
        d.bolt(opponent, me)
        d.passPriority(opponent)

        val charm = d.putCardInHand(me, "Fury Charm")
        d.giveMana(me, Color.RED, 2)
        val targets = listOf(ChosenTarget.Card(dragon, me, Zone.EXILE))
        d.submitSuccess(
            CastSpell(
                me, charm, targets,
                paymentStrategy = PaymentStrategy.FromPool,
                chosenModes = listOf(2),
                modeTargetsOrdered = listOf(targets),
            )
        )
        d.bothPass() // Fury Charm takes both counters off
        d.timeCounters(dragon) shouldBe 0

        d.bothPass() // suspend's cast trigger
        d.decidingPlayer() shouldBe me
        d.submitYesNo(me, false)

        d.bothPass() // the Dragon's own trigger: no longer suspended
        d.pendingDecision shouldBe null
        d.timeCounters(dragon) shouldBe 0
        withClue("only the Bolt is left") { d.stackSize shouldBe 1 }
    }
})

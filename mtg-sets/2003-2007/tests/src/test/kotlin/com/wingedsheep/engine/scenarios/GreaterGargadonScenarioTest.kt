package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.GreaterGargadon
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Greater Gargadon (TSP #161): "Suspend 10—{R}. Sacrifice an artifact, creature, or land: Remove a
 * time counter from this card. Activate only if this card is suspended."
 */
class GreaterGargadonScenarioTest : FunSpec({

    val abilityId = GreaterGargadon.activatedAbilities.single().id

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(GreaterGargadon))
        initMirrorMatch(deck = Deck.of("Mountain" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.timeCounters(card: EntityId): Int =
        state.getEntity(card)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun GameTestDriver.suspendGargadon(me: EntityId): EntityId {
        val gargadon = putCardInHand(me, "Greater Gargadon")
        giveMana(me, Color.RED, 1)
        submitSuccess(SuspendCardFromHand(me, gargadon))
        timeCounters(gargadon) shouldBe 10
        return gargadon
    }

    fun sacrifice(me: EntityId, gargadon: EntityId, fodder: EntityId) = ActivateAbility(
        me, gargadon, abilityId,
        costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(fodder)),
    )

    fun GameTestDriver.isOffered(me: EntityId): Boolean =
        legalActions(me).any { (it.action as? ActivateAbility)?.abilityId == abilityId }

    test("an artifact, a creature, or a land each pays for one time counter") {
        val d = driver()
        val me = d.activePlayer!!
        val gargadon = d.suspendGargadon(me)
        val fodder = listOf(
            d.putPermanentOnBattlefield(me, "Legend Rule Waiver"),
            d.putCreatureOnBattlefield(me, "Centaur Courser"),
            d.putLandOnBattlefield(me, "Mountain"),
        )

        d.isOffered(me) shouldBe true
        fodder.forEachIndexed { i, permanent ->
            d.submitSuccess(sacrifice(me, gargadon, permanent))
            withClue("the sacrifice is the cost, the removal waits for resolution") {
                d.getGraveyard(me).contains(permanent) shouldBe true
                d.timeCounters(gargadon) shouldBe 10 - i
            }
            d.bothPass()
            d.timeCounters(gargadon) shouldBe 9 - i
        }
    }

    test("an enchantment or an opponent's permanent can't be sacrificed for it") {
        val d = driver()
        val me = d.activePlayer!!
        val gargadon = d.suspendGargadon(me)
        val enchantment = d.putPermanentOnBattlefield(me, "Test Enchantment")
        val theirCreature = d.putCreatureOnBattlefield(d.getOpponent(me), "Centaur Courser")

        d.isOffered(me) shouldBe false
        d.submitExpectFailure(sacrifice(me, gargadon, enchantment))
        d.submitExpectFailure(sacrifice(me, gargadon, theirCreature))
        d.timeCounters(gargadon) shouldBe 10
    }

    test("sacrificing down to the last counter lets you cast it free with haste, there and then") {
        val d = driver()
        val me = d.activePlayer!!
        val gargadon = d.suspendGargadon(me)
        val lands = List(11) { d.putLandOnBattlefield(me, "Mountain") }

        lands.take(10).forEach {
            d.submitSuccess(sacrifice(me, gargadon, it))
            d.bothPass()
        }
        d.timeCounters(gargadon) shouldBe 0
        withClue("suspend's cast trigger is on the stack, and the card is no longer suspended") {
            d.stackSize shouldBe 1
            d.isOffered(me) shouldBe false
            d.submitExpectFailure(sacrifice(me, gargadon, lands.last()))
        }

        d.bothPass() // the cast trigger
        d.submitYesNo(me, true)
        d.bothPass() // the creature spell

        d.findPermanent(me, "Greater Gargadon") shouldBe gargadon
        d.state.projectedState.hasKeyword(gargadon, Keyword.HASTE) shouldBe true
        withClue("the ability doesn't function on the battlefield") {
            d.isOffered(me) shouldBe false
            d.submitExpectFailure(sacrifice(me, gargadon, lands.last()))
        }
    }

    test("declining the cast leaves it exiled and no longer suspended") {
        val d = driver()
        val me = d.activePlayer!!
        val gargadon = d.suspendGargadon(me)
        val lands = List(11) { d.putLandOnBattlefield(me, "Mountain") }

        lands.take(10).forEach {
            d.submitSuccess(sacrifice(me, gargadon, it))
            d.bothPass()
        }
        d.bothPass() // the cast trigger
        d.submitYesNo(me, false)

        d.getExile(me).contains(gargadon) shouldBe true
        d.isOffered(me) shouldBe false
        d.submitExpectFailure(sacrifice(me, gargadon, lands.last()))
    }

    test("it can't be activated from hand, or from exile when the card isn't suspended") {
        val d = driver()
        val me = d.activePlayer!!
        val land = d.putLandOnBattlefield(me, "Mountain")
        val inHand = d.putCardInHand(me, "Greater Gargadon")
        val merelyExiled = d.putCardInExile(me, "Greater Gargadon")

        d.isOffered(me) shouldBe false
        d.submitExpectFailure(sacrifice(me, inHand, land))
        d.submitExpectFailure(sacrifice(me, merelyExiled, land))
        d.findPermanent(me, "Mountain") shouldBe land
    }
})

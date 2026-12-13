package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.RiftElemental
import com.wingedsheep.mtg.sets.definitions.trk.cards.LieutenantCommanderData
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.mtg.sets.definitions.tsp.cards.CorpulentCorpse
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ErrantEphemeron
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * "Remove three counters from among creatures you control" (Lieutenant Commander Data) is a
 * selection cost the AI must fill itself — the engine refuses an activation that names no
 * counters. -1/-1 counters go first (shedding them is a gain); the rest come off the least
 * valuable creature. A time counter on a suspended card is a gain too: its free cast comes sooner.
 */
class FixedCounterRemovalCostAiTest : FunSpec({

    fun GameTestDriver.addCounters(id: EntityId, type: CounterType, count: Int) {
        replaceState(state.updateEntity(id) { container ->
            val existing = container.get<CountersComponent>() ?: CountersComponent()
            container.with(existing.withAdded(type, count))
        })
    }

    test("the AI pays Data's counter cost with the -1/-1 counter first, and the activation resolves") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + LieutenantCommanderData)
            initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val data = d.putCreatureOnBattlefield(d.player1, "Lieutenant Commander Data")
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.addCounters(data, CounterType.PLUS_ONE_PLUS_ONE, 4)
        d.addCounters(bears, CounterType.MINUS_ONE_MINUS_ONE, 1)
        d.giveMana(d.player1, Color.BLUE, 1)

        val offer = d.legalActions(d.player1)
            .first { it.actionType == "ActivateAbility" && it.additionalCostInfo?.costType == "RemoveCounters" }
        val paid = SelectionCostPayment.withPlainCosts(
            d.state, offer, offer.action, IntentCatalog.of(d.cardRegistry),
        ) as ActivateAbility

        paid.costPayment!!.distributedCounterRemovals shouldContainExactlyInAnyOrder listOf(
            DistributedCounterRemoval(bears, CounterType.MINUS_ONE_MINUS_ONE.printed, 1),
            DistributedCounterRemoval(data, CounterType.PLUS_ONE_PLUS_ONE.printed, 2),
        )
        val result = d.submit(paid)
        withClue("activation failed: ${result.error}") { result.outcome shouldBe Outcome.Done }
    }

    test("the AI takes Rift Elemental's time counter off its suspended card, not off a permanent") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(RiftElemental, AncestralVision))
            initMirrorMatch(Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        d.putCreatureOnBattlefield(d.player1, "Rift Elemental")
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.addCounters(bears, CounterType.TIME, 3)
        val vision = d.putCardInHand(d.player1, "Ancestral Vision")
        d.giveMana(d.player1, Color.BLUE, 1)
        d.submitSuccess(SuspendCardFromHand(d.player1, vision))
        d.giveMana(d.player1, Color.RED, 2)

        val offer = d.legalActions(d.player1)
            .first { it.actionType == "ActivateAbility" && it.additionalCostInfo?.costType == "RemoveCounters" }
        val paid = SelectionCostPayment.withPlainCosts(
            d.state, offer, offer.action, IntentCatalog.of(d.cardRegistry),
        ) as ActivateAbility

        paid.costPayment!!.distributedCounterRemovals shouldBe
            listOf(DistributedCounterRemoval(vision, CounterType.TIME.printed, 1))
        val result = d.submit(paid)
        withClue("activation failed: ${result.error}") { result.outcome shouldBe Outcome.Done }
    }

    test("of several suspended cards, the AI speeds up the one that gains most by it") {
        fun pick(first: Pair<String, Int>, second: Pair<String, Int>): String {
            val d = GameTestDriver().apply {
                registerCards(TestCards.all + listOf(RiftElemental, CorpulentCorpse, ErrantEphemeron))
                initMirrorMatch(Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
                passPriorityUntil(Step.PRECOMBAT_MAIN)
            }
            d.putCreatureOnBattlefield(d.player1, "Rift Elemental")
            val suspended = listOf(first, second).associateBy { (name, counters) ->
                val id = d.putCardInExile(d.player1, name)
                d.replaceState(d.state.updateEntity(id) { it.with(SuspendedComponent) })
                d.addCounters(id, CounterType.TIME, counters)
                id
            }
            d.giveMana(d.player1, Color.RED, 2)
            val offer = d.legalActions(d.player1)
                .first { it.actionType == "ActivateAbility" && it.additionalCostInfo?.costType == "RemoveCounters" }
            val paid = SelectionCostPayment.withPlainCosts(
                d.state, offer, offer.action, IntentCatalog.of(d.cardRegistry),
            ) as ActivateAbility
            val removal = paid.costPayment!!.distributedCounterRemovals.single()
            return suspended.getValue(removal.entityId).let { (name, counters) -> "$name with $counters" }
        }

        // The 4/4 flier over the 3/3, whichever was suspended first.
        pick("Corpulent Corpse" to 3, "Errant Ephemeron" to 3) shouldBe "Errant Ephemeron with 3"
        pick("Errant Ephemeron" to 3, "Corpulent Corpse" to 3) shouldBe "Errant Ephemeron with 3"
        // The last counter is the cast itself, worth more than shortening a longer wait.
        pick("Errant Ephemeron" to 4, "Errant Ephemeron" to 1) shouldBe "Errant Ephemeron with 1"
    }
})

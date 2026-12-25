package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.CoinFlipEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.csp.cards.KarplusanMinotaur
import com.wingedsheep.mtg.sets.definitions.mrd.cards.KrarksThumb
import com.wingedsheep.mtg.sets.definitions.rav.cards.MoltenSentry
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.model.GameRng
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class KarplusanMinotaurScenarioTest : FunSpec({

    class Table(seed: Long, age: Int, thumb: Boolean = false) {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(KarplusanMinotaur, KrarksThumb, MoltenSentry))
            initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 1)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = d.player1
        val opponent = d.player2
        val minotaur = d.putCreatureOnBattlefield(me, "Karplusan Minotaur")
        val events = mutableListOf<GameEvent>()
        /** Who picked a target for a trigger, in order. */
        val choosers = mutableListOf<EntityId>()

        init {
            d.addComponent(minotaur, CountersComponent(mapOf(CounterType.AGE to age)))
            if (thumb) d.putPermanentOnBattlefield(me, "Krark's Thumb")
            d.replaceState(d.state.copy(rng = GameRng.seeded(seed)))
        }

        /** Resolve everything, paying or not. Whoever is asked for a target points it at the other player. */
        fun settle(pay: Boolean) {
            var steps = 0
            while ((d.stackSize > 0 || d.pendingDecision != null) && steps++ < 80) {
                when (val decision = d.pendingDecision) {
                    null -> events += d.bothPass().events
                    is YesNoDecision -> events += d.submitYesNo(decision.playerId, pay).also { it.error shouldBe null }.events
                    is ChooseTargetsDecision -> {
                        withClue("the triggers wait until every coin is flipped") { flips.size shouldBe ages }
                        choosers += decision.playerId
                        val other = if (decision.playerId == me) opponent else me
                        events += d.submitTargetSelection(decision.playerId, listOf(other)).also { it.error shouldBe null }.events
                    }
                    else -> d.autoResolveDecision()
                }
            }
        }

        val ages get() = d.state.getEntity(minotaur)!!.get<CountersComponent>()!!.counters[CounterType.AGE] ?: 0
        val flips get() = events.filterIsInstance<CoinFlipEvent>().filterNot { it.ignored }
        fun damageTo(player: EntityId) = 20 - d.getLifeTotal(player)
    }

    test("one flip per age counter; you aim the wins and an opponent aims the losses") {
        val mixes = (1L..8L).map { seed ->
            val t = Table(seed, age = 2)
            t.d.passPriorityUntil(Step.UPKEEP, t.me)
            t.settle(pay = true)

            val wins = t.flips.count { it.won }
            val losses = t.flips.count { it.lost }
            withClue("seed $seed") {
                wins + losses shouldBe 3
                t.choosers.count { it == t.me } shouldBe wins
                t.choosers.count { it == t.opponent } shouldBe losses
                t.damageTo(t.opponent) shouldBe wins
                t.damageTo(t.me) shouldBe losses
                t.d.state.getBattlefield() shouldContain t.minotaur
            }
            wins
        }
        withClue("the seeds must cover both outcomes") { (mixes.any { it > 0 } && mixes.any { it < 3 }) shouldBe true }
    }

    test("not paying flips nothing and sacrifices the Minotaur") {
        val t = Table(seed = 1, age = 1)
        t.d.passPriorityUntil(Step.UPKEEP, t.me)
        t.settle(pay = false)
        t.flips.size shouldBe 0
        t.d.state.getBattlefield() shouldNotContain t.minotaur
        t.damageTo(t.me) + t.damageTo(t.opponent) shouldBe 0
    }

    test("Krark's Thumb: every coin of the cost is still flipped and only the kept ones trigger") {
        (1L..6L).forEach { seed ->
            val t = Table(seed, age = 2, thumb = true)
            t.d.passPriorityUntil(Step.UPKEEP, t.me)
            t.settle(pay = true)
            withClue("seed $seed") {
                t.events.filterIsInstance<CoinFlipEvent>().size shouldBe 6
                t.damageTo(t.opponent) shouldBe t.flips.count { it.won }
                t.damageTo(t.me) shouldBe t.flips.count { it.lost }
            }
        }
    }

    test("a heads-or-tails flip has no winner, so Molten Sentry triggers nothing") {
        (1L..4L).forEach { seed ->
            val t = Table(seed, age = 0)
            t.d.passPriorityUntil(Step.UPKEEP, t.me)
            t.settle(pay = true)
            t.d.passPriorityUntil(Step.PRECOMBAT_MAIN, t.me)
            val before = t.damageTo(t.me) + t.damageTo(t.opponent)
            t.events.clear()

            t.d.giveMana(t.me, Color.RED, 4)
            t.d.castSpell(t.me, t.d.putCardInHand(t.me, "Molten Sentry")).error shouldBe null
            t.settle(pay = true)
            t.flips.size shouldBe 1
            t.damageTo(t.me) + t.damageTo(t.opponent) shouldBe before
        }
    }

    test("an opponent's flips don't trigger it") {
        val t = Table(seed = 1, age = 0)
        val theirs = t.d.putCreatureOnBattlefield(t.opponent, "Karplusan Minotaur")
        t.d.passPriorityUntil(Step.UPKEEP, t.me)
        t.settle(pay = true)
        t.choosers.size shouldBe 1
        t.d.state.getBattlefield() shouldContain theirs
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * A state trigger triggers as soon as the game state matches, even partway through a resolution
 * that changes it back (CR 603.8, whose example is the first test).
 */
class StateTriggerDuringResolutionTest : ScenarioTestBase() {
    private val watcher = card("Empty Hand Watcher") {
        typeLine = "Enchantment"
        stateTriggeredAbility {
            condition = Conditions.EmptyHand
            effect = Effects.GainLife(1)
        }
    }
    private val refill = card("Test Refill") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Patterns.Hand.discardHand() then Effects.DrawCards(2) }
    }
    private val pausingRefill = card("Test Pausing Refill") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Patterns.Hand.discardHand() then Effects.May(Effects.GainLife(5)) then Effects.DrawCards(2)
        }
    }
    private val selfRefiller = card("Self Refilling Watcher") {
        typeLine = "Enchantment"
        stateTriggeredAbility {
            condition = Conditions.EmptyHand
            effect = Effects.GainLife(1) then Effects.DrawCards(1)
        }
    }
    private val chargedLand = card("Test Charged Land") {
        typeLine = "Land"
        replacementEffect(
            OnEnterRun(Effects.GainLife(1) then Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self))
        )
        stateTriggeredAbility {
            condition = Conditions.SourceCounterCountAtMost(CounterType.CHARGE, 0)
            effect = Effects.SacrificeTarget(EffectTarget.Self)
        }
    }

    init {
        listOf(watcher, refill, pausingRefill, selfRefiller, chargedLand).forEach { cardRegistry.register(it) }

        fun board(enchantment: String?, vararg hand: String): TestGame {
            var builder = scenario().withPlayers()
            if (enchantment != null) builder = builder.withCardOnBattlefield(1, enchantment)
            hand.forEach { builder = builder.withCardInHand(1, it) }
            repeat(5) { builder = builder.withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Mountain") }
            return builder.withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
        }

        test("a hand emptied and refilled by one spell triggers once") {
            val game = board(watcher.name, refill.name, "Forest")
            game.castSpell(1, refill.name).error shouldBe null
            repeat(2) { game.passPriority().error shouldBe null }

            game.handSize(1) shouldBe 2
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 21
            game.state.stack.shouldBeEmpty()
        }

        test("the trigger waits across a question asked later in the same resolution") {
            val game = board(watcher.name, pausingRefill.name, "Forest")
            game.castSpell(1, pausingRefill.name).error shouldBe null
            repeat(2) { game.passPriority().error shouldBe null }

            game.state.pendingDecision shouldNotBe null
            game.state.pendingTriggers.size shouldBe 1
            game.answerYesNo(false).error shouldBe null

            game.handSize(1) shouldBe 2
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 21
            game.state.stack.shouldBeEmpty()
        }

        test("a state trigger doesn't trigger again during its own resolution") {
            val game = board(selfRefiller.name, refill.name, "Forest")
            // Take the hand away outright: the condition still holds while the ability resolves.
            game.state.getHand(game.player1Id).toList().forEach {
                game.state = game.zones.moveToZone(game.state, it, com.wingedsheep.sdk.core.Zone.GRAVEYARD).state
            }
            game.state = cardServices().stateTriggerPoller.queueTriggered(game.state)
            game.state.pendingTriggers.size shouldBe 1
            game.passPriority().error shouldBe null
            game.state.stack.size shouldBe 1
            repeat(2) { game.passPriority().error shouldBe null }

            game.handSize(1) shouldBe 1
            game.getLifeTotal(1) shouldBe 21
            game.state.stack.shouldBeEmpty()
        }

        test("the steps of an as-enters replacement are part of the entry, not game states") {
            val game = board(null, chargedLand.name)
            val land = game.state.getHand(game.player1Id).single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null

            game.getLifeTotal(1) shouldBe 21
            game.state.stack.shouldBeEmpty()
            game.isOnBattlefield(chargedLand.name) shouldBe true
        }
    }

    private fun cardServices() = com.wingedsheep.engine.core.EngineServices(cardRegistry)
}

package com.wingedsheep.rules.triggers

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Triggers an effect sets up for later: when they go off, and how long they wait. */
class DelayedTriggersTest : RulesTest({

    section("How long they wait") {
        fun waiting(expiry: DelayedTriggerExpiry) =
            Effects.CreateDelayedTrigger(trigger = Triggers.you.casts(), effect = gainLife(), expiry = expiry)
        fun Game.cast() = you.resolves(instant { effect = Effects.Nothing })

        fact("a delayed discard trigger returns just the cards an opponent made you discard each time") {
            you.does(Effects.CreateDelayedTrigger(
                trigger = Triggers.you.discards(batch = true, cause = ZoneChangeCause.DiscardedByOpponentEffect),
                effect = Effects.Pipeline {
                    toHand(filter(triggerCaptured, Filter.Any.currentlyIn(Zone.GRAVEYARD)))
                }
            ))
            val other = you.holds(land())
            you.does(Patterns.Hand.discardHand())
            val pair = List(2) { you.holds(creature(1, 1)) }
            repeat(2) {
                opponent.does(you) { Effects.Discard(2, it) }
                you.hand shouldContainExactlyInAnyOrder pair
                other.zone shouldBe Zone.GRAVEYARD
            }
        }
        rule("603.7b", "once, whenever that is") {
            you.does(Effects.CreateDelayedTrigger(trigger = Triggers.you.casts(), effect = gainLife(), expiry = DelayedTriggerExpiry.Never, fireOnce = true))
            advanceToNextTurn()
            cast()
            cast()
            you.life shouldBe 21
        }
        rule("603.7c", "until the end of combat") {
            attack(you.controls(creature(1, 1)))
            you.does(waiting(DelayedTriggerExpiry.EndOfCombat))
            cast()
            you.life shouldBe 21
            advanceTo(Step.POSTCOMBAT_MAIN)
            cast()
            you.life shouldBe 21
        }
        rule("603.7c", "until your next turn") {
            you.does(waiting(DelayedTriggerExpiry.UntilControllersNextTurn))
            advanceToNextTurn()
            cast()
            you.life shouldBe 21
            advanceToNextTurn()
            cast()
            you.life shouldBe 21
        }
        rule("603.7c", "until the end of a player's next turn") {
            you.does(opponent) { waiting(DelayedTriggerExpiry.EndOfPlayersNextTurn(it)) }
            advanceToNextTurn()
            cast()
            you.life shouldBe 21
            advanceToNextTurn()
            cast()
            you.life shouldBe 21
        }
        rule("603.7c", "for as long as their source stays tapped") {
            val oyster = you.controls(artifact {
                activatedAbility { cost = Costs.Tap; effect = waiting(DelayedTriggerExpiry.WhileSourceTapped) }
            })
            you.activates(oyster)
            resolve()
            cast()
            you.life shouldBe 21
            opponent.does(oyster) { Effects.Untap(it) }
            cast()
            you.life shouldBe 21
        }
    }

    section("Watching one creature") {
        rule("603.7a", "for what it blocks or is blocked by") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) {
                Effects.CreateDelayedTrigger(
                    trigger = Triggers.self.blocksOrBecomesBlocked(Filter.Creature), watchedTarget = it,
                    effect = Effects.Destroy(EffectTarget.TriggeringEntity),
                )
            }
            val blockers = List(2) { opponent.controls(creature(0, 9)) }
            attack(bear)
            advanceTo(Step.DECLARE_BLOCKERS)
            block(blockers[0] to bear, blockers[1] to bear)
            resolve()
            blockers.map { it.inGraveyard } shouldBe listOf(true, true)
        }
    }
})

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

    section("Returning a dead creature under the control of a chosen opponent") {
        val grant = enchantment {
            staticAbility {
                ability = GrantTriggeredAbility(
                    grantedTriggeredAbility {
                        trigger = Triggers.self.dies()
                        val recipient = target(Targets.Opponent)
                        effect = Effects.CreateDelayedTrigger(
                            step = Step.END,
                            effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD,
                                fromZone = Zone.GRAVEYARD, controllerOverride = recipient)
                        )
                    },
                    Group.AllCreatures
                )
            }
        }

        fact("the creature's controller chooses the opponent as the death trigger goes on the stack", players = 3) {
            val source = you.controls(grant)
            val bear = opponent.controls(creature(2, 2))
            you.does(bear) { Effects.Destroy(it) }
            pending<ChooseTargetsDecision>().playerId shouldBe opponent.id
            chooseTargets(thirdPlayer)
            resolve()
            you.does(source) { Effects.Destroy(it) }
            bear.inGraveyard shouldBe true
            advanceTo(Step.END)
            resolve()
            bear.controller shouldBe thirdPlayer
            bear.owner shouldBe opponent
        }
        rule("603.7c", "a later visit to the same graveyard is a different object") {
            val source = you.controls(grant)
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.Destroy(it) }
            if (decision != null) chooseTargets(opponent)
            resolve()
            you.does(source) { Effects.Destroy(it) }
            you.does(bear) { Effects.PutOntoBattlefieldFromGraveyard(it) }
            bear.onBattlefield shouldBe true
            you.does(bear) { Effects.Destroy(it) }
            advanceTo(Step.END)
            resolve()
            bear.inGraveyard shouldBe true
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

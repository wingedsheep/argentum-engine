package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion.Action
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

/** "If you do": what counts as having done it, for each kind of thing an effect can ask for. */
class IfYouDoTest : RulesTest({

    fun Game.bear() = you.controls(creature(2, 2))

    /** "[action]. If you do, you gain 1 life" works on what [done] sets up and not on what [undone] does. */
    fun Section.judged(words: String, by: SuccessCriterion, action: (EffectTarget) -> Effect, done: Game.() -> Obj, undone: Game.() -> Obj) =
        rule("608.2c", words) {
            fun attempt(on: Obj) = you.does(on) { Effects.IfYouDo(action(it), gainLife(), successCriterion = by) }
            attempt(done())
            you.life shouldBe 21
            attempt(undone())
            you.life shouldBe 21
        }

    section("If you do") {
        judged("counters were put on it", SuccessCriterion.CountersAdded, { Effects.AddCounters(CounterType.CHARGE, 1, it) },
            done = { bear() }, undone = { you.controls(creature(2, 2) { staticAbility { ability = CantReceiveCounters(filter = Group.source()) } }) })
        judged("counters were removed from it", SuccessCriterion.CountersRemoved, { Effects.RemoveCounters(CounterType.CHARGE, 1, it) },
            done = { bear().withCounters(CounterType.CHARGE, 1) }, undone = { bear() })
        judged("it was sacrificed", SuccessCriterion.PermanentsSacrificed, { Effects.SacrificeTarget(it) },
            done = { bear() }, undone = { opponent.controls(creature(2, 2)) })
        judged("it dealt damage to you", SuccessCriterion.DamageDealt(), { Effects.DealDamage(DynamicAmounts.targetPower(0), EffectTarget.Controller) then gainLife(2) },
            done = { bear() }, undone = { you.controls(creature(0, 2)).also { you.does(Effects.LoseLife(2, EffectTarget.Controller)) } })
        judged("it was turned face up", SuccessCriterion.TurnedFaceUp, { Effects.TurnFaceUp(it) },
            done = { bear().also { bear -> you.does(bear) { Effects.TurnFaceDown(it) } } }, undone = { bear() })
        judged("it transformed", SuccessCriterion.Transformed, { Effects.Transform(it) },
            done = { you.controls(CardDefinition.doubleFacedCreature(creature(1, 1), creature(3, 3, cost = ""))) }, undone = { bear() })
        judged("it was destroyed", SuccessCriterion.Performed(Action.DESTROYED), { Effects.Destroy(it) },
            done = { bear() }, undone = { you.controls(creature(2, 2, Keyword.INDESTRUCTIBLE)) })
        /** [action] happens only to a creature, so with an artifact as the target nothing is done. */
        fun Section.happened(words: String, what: Action, action: (EffectTarget) -> Effect) =
            judged(words, SuccessCriterion.Performed(what), { Effects.If(Conditions.TargetMatchesFilter(Filter.Creature), action(it)) },
                done = { bear() }, undone = { you.controls(artifact()) })
        happened("it was exiled", Action.EXILED) { Effects.Exile(it) }
        happened("it was returned to a hand", Action.RETURNED_TO_HAND) { Effects.ReturnToHand(it) }
        happened("it went into a library", Action.MOVED_TO_LIBRARY) { Effects.Move(it, Zone.LIBRARY) }
        happened("a card was drawn", Action.DREW_CARD) { Effects.DrawCards(1) }
        happened("it fought", Action.FOUGHT) { Effects.Fight(it, it) }
        rule("701.12b", "control was exchanged") {
            fun swap(a: Obj, b: Obj) = you.does(a, b) { one, other ->
                Effects.IfYouDo(Effects.ExchangeControl(one, other), gainLife(), successCriterion = SuccessCriterion.ControlChanged)
            }
            swap(bear(), opponent.controls(creature(1, 1)))
            you.life shouldBe 21
            swap(bear(), bear())
            you.life shouldBe 21
        }
        rule("608.2h", "a source that sacrificed itself deals the damage, as it last was; one already gone does nothing") {
            fun scout() = you.controls(creature(2, 4, Keyword.LIFELINK) {
                triggeredAbility {
                    trigger = Triggers.another(Filter.Creature).enters()
                    effect = Effects.IfYouDo(
                        Effects.SacrificeTarget(EffectTarget.Self), Effects.DealDamage(4, EffectTarget.TriggeringEntity),
                        successCriterion = SuccessCriterion.PermanentsSacrificed
                    )
                }
            })
            val scout = scout()
            val burnt = you.resolves(creature(0, 9))
            listOf(scout.zone, burnt.damage, you.life) shouldBe listOf(Zone.GRAVEYARD, 4, 24)
            val gone = scout()
            val spared = you.casts(creature(0, 9))
            resolveTop()
            you.casts(destroySpell, gone)
            resolve()
            listOf(gone.zone, spared.damage, you.life) shouldBe listOf(Zone.GRAVEYARD, 0, 24)
        }
        fact("or whatever happened") {
            for ((by, life) in listOf(SuccessCriterion.Auto to 20, SuccessCriterion.Always to 21)) {
                you.does(Effects.IfYouDo(Patterns.Hand.discardHand(), gainLife(), successCriterion = by))
                you.life shouldBe life
            }
        }
        rule("701.6a", "an ability was countered") {
            for ((counters, gained) in listOf(true to 0, false to 5)) {
                val before = you.life
                you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife(5) } }))
                you.resolves(instant {
                    target(TargetFilter.SpellOrAbilityOnStack)
                    effect = Effects.IfYouDo(
                        Effects.If(Conditions.YouControl(if (counters) Filter.Artifact else Filter.Land), Effects.CounterAbility()),
                        Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)),
                        successCriterion = SuccessCriterion.Performed(Action.COUNTERED_ABILITY),
                    )
                }, obj(state.stack.last()))
                you.life - before shouldBe gained
                opponent.life shouldBe 19
            }
        }
    }
})

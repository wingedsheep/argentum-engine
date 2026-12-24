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
        rule("701.12b", "control was exchanged") {
            fun swap(a: Obj, b: Obj) = you.does(a, b) { one, other ->
                Effects.IfYouDo(Effects.ExchangeControl(one, other), gainLife(), successCriterion = SuccessCriterion.ControlChanged)
            }
            swap(bear(), opponent.controls(creature(1, 1)))
            you.life shouldBe 21
            swap(bear(), bear())
            you.life shouldBe 21
        }
        fact("or whatever happened") {
            for ((by, life) in listOf(SuccessCriterion.Auto to 20, SuccessCriterion.Always to 21)) {
                you.does(Effects.IfYouDo(Patterns.Hand.discardHand(), gainLife(), successCriterion = by))
                you.life shouldBe life
            }
        }
    }
})

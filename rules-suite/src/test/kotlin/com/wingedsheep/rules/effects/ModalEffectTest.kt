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
/** Modes chosen as something resolves, and copies of spells whose modes were chosen as they were cast. */
class ModalEffectTest : RulesTest({

    fun gain(amount: Int) = Mode(gainLife(amount), description = "Gain $amount")
    val destroy = Mode.withTarget(Effects.Destroy(EffectTarget.ContextTarget(0)), TargetObject(filter = TargetFilter.Creature), "Destroy")

    section("Choosing as it resolves") {
        fact("one mode, after something else has happened") {
            you.casts(spell(Effects.LoseLife(5, EffectTarget.Controller) then ModalEffect(listOf(gain(1), gain(2)))))
            resolveTop()
            you.life shouldBe 15
            chooseOption("Gain 2")
            you.life shouldBe 17
        }
        fact("two different modes, done in the order chosen") {
            you.casts(spell(Effects.LoseLife(5, EffectTarget.Controller) then ModalEffect(listOf(gain(1), gain(2), gain(4)), chooseCount = 2)))
            resolveTop()
            chooseOption("Gain 4")
            pending<ChooseOptionDecision>().options shouldBe listOf("Gain 1", "Gain 2")
            chooseOption("Gain 1")
            you.life shouldBe 20
        }
        fact("up to two modes, stopping early, or the same one twice") {
            you.casts(spell(Effects.LoseLife(5, EffectTarget.Controller) then ModalEffect(listOf(gain(1), gain(2)), chooseCount = 2, minChooseCount = 1)))
            resolveTop()
            chooseOption(0)
            chooseOption(pending<ChooseOptionDecision>().options.lastIndex)
            you.life shouldBe 16
            you.casts(spell(Effects.LoseLife(5, EffectTarget.Controller) then ModalEffect(listOf(gain(1), gain(2)), chooseCount = 2, allowRepeat = true)))
            resolveTop()
            repeat(2) { chooseOption("Gain 2") }
            you.life shouldBe 15
        }
        fact("a target for the mode, chosen after it") {
            val (bear, wolf) = List(2) { opponent.controls(creature(2, 2)) }
            you.casts(spell(gainLife() then ModalEffect(listOf(gain(1), destroy))))
            resolveTop()
            chooseOption("Destroy")
            chooseTargets(wolf)
            listOf(bear, wolf).map { it.onBattlefield } shouldBe listOf(true, false)
        }
        rule("700.2a", "two modes need two that can be chosen") {
            val command = instant { modal(chooseCount = 2) {
                mode("Gain") { effect = gainLife() }
                mode("Destroy") { val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) }
            } }
            val card = you.holds(command)
            you.canCast(card) shouldBe false
            illegal { you.casts(card) }
            opponent.controls(creature(1, 1))
            you.canCast(card) shouldBe true
        }
    }

    section("Copies of a modal spell") {
        val charm = instant("{1}") {
            modal(chooseCount = 2) {
                mode("Gain") { effect = gainLife() }
                mode("Destroy") { val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) }
                mode("Shrink") { val t = target(TargetFilter.Creature); effect = Effects.ModifyStats(-1, -1, t) }
            }
        }
        rule("707.10", "have the same modes, and may get new targets for each") {
            val (first, second, third, fourth) = List(4) { opponent.controls(creature(1, 1)) }
            val spell = you.casts(charm, paying = "{1}") {
                copy(chosenModes = listOf(1, 2), modeTargetsOrdered = listOf(listOf(chosenTarget(first)), listOf(chosenTarget(second))), targets = listOf(chosenTarget(first), chosenTarget(second)))
            }
            you.does(spell) { Effects.CopyTargetSpell(it) }
            chooseTargets(third)
            chooseTargets(fourth)
            resolve()
            opponent.creatures.shouldBeEmpty()
        }
        rule("702.40a", "made by storm, one for each earlier spell") {
            val bears = List(3) { opponent.controls(creature(1, 1)) }
            repeat(2) { you.does(gainLife()) }
            val storm = instant(text = { keywords(Keyword.STORM) }) {
                modal(chooseCount = 1) {
                    mode("Gain") { effect = gainLife() }
                    mode("Destroy") { val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) }
                }
            }
            you.casts(storm) { copy(chosenModes = listOf(1), modeTargetsOrdered = listOf(listOf(chosenTarget(bears[0]))), targets = listOf(chosenTarget(bears[0]))) }
            resolveTop()
            chooseTargets(bears[1])
            chooseTargets(bears[2])
            resolve()
            opponent.creatures.shouldBeEmpty()
        }
        rule("702.40a", "made by storm without a target among them") {
            repeat(2) { you.does(gainLife()) }
            you.casts(instant(text = { keywords(Keyword.STORM) }) {
                modal(chooseCount = 1) { mode("Gain") { effect = gainLife(10) }; mode("Lose") { effect = Effects.LoseLife(1) } }
            }) { copy(chosenModes = listOf(0)) }
            resolve()
            you.life shouldBe 52
        }
        rule("702.40a", "storm of a targeted spell, twice") {
            val bears = List(3) { opponent.controls(creature(1, 1)) }
            repeat(2) { you.does(gainLife()) }
            you.casts(instant(text = { keywords(Keyword.STORM) }) { val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) }, bears[0])
            resolveTop()
            chooseTargets(bears[1])
            chooseTargets(bears[2])
            resolve()
            opponent.creatures.shouldBeEmpty()
        }
        fact("of each of several targeted spells") {
            val walls = List(4) { opponent.controls(creature(0, 9)) }
            val bolts = walls.take(2).map { you.casts(damageSpell(1), it) }
            you.casts(instant { targets(TargetFilter.SpellOnStack, count = 2, minCount = 1); effect = Effects.CopyEachTargetSpell() }, *bolts.toTypedArray())
            resolveTop()
            chooseTargets(walls[2])
            chooseTargets(walls[3])
            resolve()
            walls.map { it.damage } shouldBe listOf(1, 1, 1, 1)
        }
    }
})

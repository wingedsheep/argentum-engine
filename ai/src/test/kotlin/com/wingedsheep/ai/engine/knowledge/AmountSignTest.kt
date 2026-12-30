package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.ContextPropertyKey
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AmountSignTest : FunSpec({
    val count = DynamicAmount.AggregateZone(Player.You, Zone.GRAVEYARD)

    test("fixed amounts read by their value") {
        AmountSign.of(DynamicAmount.Fixed(3)) shouldBe AmountSign.GAIN
        AmountSign.of(DynamicAmount.Fixed(-2)) shouldBe AmountSign.LOSS
        AmountSign.of(DynamicAmount.Fixed(0)) shouldBe AmountSign.ZERO
    }

    test("a count is a gain, and its negation a loss") {
        AmountSign.of(count) shouldBe AmountSign.GAIN
        AmountSign.of(DynamicAmount.Multiply(count, -1)) shouldBe AmountSign.LOSS
        AmountSign.of(DynamicAmount.Subtract(DynamicAmount.Fixed(0), count)) shouldBe AmountSign.LOSS
    }

    test("a difference of two counts could go either way") {
        AmountSign.of(DynamicAmount.Subtract(count, count)) shouldBe AmountSign.UNKNOWN
        AmountSign.of(DynamicAmounts.nonNegative(DynamicAmount.Subtract(count, count))) shouldBe AmountSign.GAIN
    }

    test("a count of permanents less one is 'for each other', a gain") {
        val attackers = DynamicAmount.AggregateBattlefield(Player.Each, GameObjectFilter.Creature.attacking())
        AmountSign.of(DynamicAmount.Subtract(attackers, DynamicAmount.Fixed(1))) shouldBe AmountSign.GAIN
        AmountSign.of(DynamicAmount.Subtract(attackers, DynamicAmount.Fixed(2))) shouldBe AmountSign.UNKNOWN
    }

    test("zero floors an unknown value in either order and a loss becomes exactly zero") {
        val life = DynamicAmounts.lifeTotal(Player.You)
        val zero = DynamicAmounts.fixed(0)
        AmountSign.of(DynamicAmounts.nonNegative(life)) shouldBe AmountSign.GAIN
        AmountSign.of(DynamicAmounts.max(life, zero)) shouldBe AmountSign.GAIN
        AmountSign.of(DynamicAmounts.nonNegative(DynamicAmounts.fixed(-1))) shouldBe AmountSign.ZERO
        AmountSign.of(DynamicAmounts.max(life, DynamicAmounts.fixed(-1))) shouldBe AmountSign.UNKNOWN
    }

    test("a power is floored at zero (CR 107.1b): a gain, its negation a loss, a difference unknown") {
        val power = DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.Power)
        AmountSign.of(power) shouldBe AmountSign.GAIN
        AmountSign.of(DynamicAmount.Multiply(power, -1)) shouldBe AmountSign.LOSS
        AmountSign.of(DynamicAmount.Subtract(DynamicAmount.Fixed(5), power)) shouldBe AmountSign.UNKNOWN
    }

    test("a life total or a pipeline variable is not assumed non-negative") {
        AmountSign.of(DynamicAmount.LifeTotal(Player.You)) shouldBe AmountSign.UNKNOWN
        AmountSign.of(DynamicAmount.VariableReference("x")) shouldBe AmountSign.UNKNOWN
    }

    test("a group of attackers may have negative power even at its greatest") {
        AmountSign.of(DynamicAmounts.triggeringAttackersTotalPower()) shouldBe AmountSign.UNKNOWN
        AmountSign.of(DynamicAmounts.triggeringAttackersGreatestPower()) shouldBe AmountSign.UNKNOWN
    }

    test("a trigger-context amount is a magnitude, so +X/+X off it is a gain") {
        // Hurska Sweet-Tooth: "target creature gets +X/+X …, where X is the amount of life you gained".
        AmountSign.of(DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_LIFE_GAINED)) shouldBe AmountSign.GAIN
        AmountSign.of(DynamicAmount.Multiply(DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_DAMAGE_AMOUNT), -1)) shouldBe AmountSign.LOSS
    }

    test("a modifier pair is a gain only when neither side can lower a stat") {
        statsSign(count, count) shouldBe AmountSign.GAIN
        statsSign(count, DynamicAmount.Fixed(0)) shouldBe AmountSign.GAIN
        statsSign(DynamicAmount.Fixed(2), DynamicAmount.Fixed(-2)) shouldBe AmountSign.UNKNOWN
        statsSign(DynamicAmount.Multiply(count, -1), DynamicAmount.Multiply(count, -1)) shouldBe AmountSign.LOSS
    }
    test("the distance between two values, max(a - b, b - a), is never negative") {
        val power = DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.Power)
        val toughness = DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.Toughness)
        AmountSign.of(DynamicAmount.Max(DynamicAmount.Subtract(toughness, power), DynamicAmount.Subtract(power, toughness))) shouldBe AmountSign.GAIN
        AmountSign.of(DynamicAmount.Max(DynamicAmount.Subtract(toughness, power), DynamicAmount.Subtract(power, count))) shouldBe AmountSign.UNKNOWN
    }
})

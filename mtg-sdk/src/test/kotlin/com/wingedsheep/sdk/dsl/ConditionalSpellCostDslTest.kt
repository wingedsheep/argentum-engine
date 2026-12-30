package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.AllConditions
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** A condition on a cost modifier has one spelling, the one cost calculation reads: its own gate. */
class ConditionalSpellCostDslTest : FunSpec({
    val discount = ModifySpellCost(SpellCostTarget.YouCast(GameObjectFilter.Creature), CostModification.ReduceGeneric(1))

    test("staticAbility's condition becomes the modifier's gate") {
        StaticAbilityBuilder().apply { ability = discount; condition = Conditions.IsYourTurn }.build() shouldBe
            listOf(discount.copy(gating = CostGating.OnlyIf(Conditions.IsYourTurn)))
    }

    test("a second condition joins the first") {
        discount.onlyIf(Conditions.IsYourTurn).onlyIf(Conditions.EmptyHand).gating shouldBe
            CostGating.OnlyIf(AllConditions(listOf(Conditions.IsYourTurn, Conditions.EmptyHand)))
    }

    test("a gate the condition can't join is refused, not dropped") {
        shouldThrow<IllegalArgumentException> {
            discount.copy(gating = CostGating.NthOfTypePerTurn(1)).onlyIf(Conditions.IsYourTurn)
        }
        shouldThrow<IllegalArgumentException> {
            discount.copy(gating = CostGating.OnlyIf(Conditions.IsYourTurn, conditionFromCaster = true)).onlyIf(Conditions.EmptyHand)
        }
    }

    test("a wrapper that would hide the modifier is refused") {
        shouldThrow<IllegalArgumentException> { ConditionalStaticAbility(discount, Conditions.IsYourTurn) }
    }
})

package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class GroupPatternTest : FunSpec({
    val creatures = GroupFilter.AllCreaturesYouControl

    test("the group parameter names the current member while Self remains the source") {
        val loop = Effects.ForEachInGroup(creatures, noRegenerate = true) { member ->
            Effects.Tap(member) then Effects.Untap(EffectTarget.Self)
        }
        loop shouldBe Effects.ForEachInGroup(
            creatures,
            Effects.Tap(EffectTarget.IterationEntity) then Effects.Untap(EffectTarget.Self),
            noRegenerate = true
        )
    }

    test("a dynamic pump and keyword grant share a single group and duration") {
        val x = DynamicAmount.XValue
        val one = DynamicAmount.Fixed(1)
        val loop = Patterns.Group.pumpAndGrantToAll(x, one, Keyword.TRAMPLE, creatures, Duration.Permanent)
        loop.space shouldBe IterationSpace.Group(creatures)
        loop.body.shouldBeInstanceOf<CompositeEffect>().effects shouldBe listOf(
            Effects.ModifyStats(x, one, EffectTarget.IterationEntity, Duration.Permanent),
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity, Duration.Permanent)
        )
    }

    test("a creature type choice feeds both changes without a second selection") {
        val x = DynamicAmount.XValue
        val pattern = Patterns.CreatureType.chooseCreatureTypeModifyStats(x, x, grantKeyword = Keyword.TRAMPLE)
        pattern.effects.size shouldBe 2
        pattern.effects.last() shouldBe Patterns.Group.pumpAndGrantToAll(
            x, x, Keyword.TRAMPLE, GroupFilter.ChosenSubtypeCreatures()
        )
    }
})

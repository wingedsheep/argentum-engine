package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.scripting.predicates.CombatDeed
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith

/** Generated text that points at an object reads the way a card would say it. */
class ReferenceDescriptionTest : FunSpec({
    test("counters are on their permanent, which needn't be a creature") {
        DynamicAmounts.countersOnSelf(CounterType.AGE).description shouldBe
            "the number of age counters on this permanent"
    }

    test("a filter without a noun is something the object has") {
        val sameName = GameObjectFilter.Any.sharingNameWith(EffectTarget.PutIntoGraveyardAsCost())
        Conditions.TargetMatchesFilter(sameName).description shouldEndWith "has the same name as that card"
    }

    test("a filter about what the object did is a verb, not something done to it") {
        val fought = GameObjectFilter.Any.didSinceYourLastUpkeep(CombatDeed.ATTACKED, CombatDeed.BLOCKED)
        Conditions.EnchantedPermanentMatches(fought).description shouldEndWith
            "enchanted permanent attacked or blocked since your last upkeep"
        Conditions.TargetMatchesFilter(fought).description shouldEndWith "target attacked or blocked since your last upkeep"
    }

    test("a card exiled with the source isn't also 'from exile'") {
        Costs.PutFromExileIntoGraveyard(filter = GameObjectFilter.Any.exiledWithSource()).description
            .lowercase() shouldEndWith "exiled with this permanent into its owner's graveyard"
    }
})

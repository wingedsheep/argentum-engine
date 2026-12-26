package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.scripting.effects.ForceSacrificeEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** The stack shows a chosen X in "each player sacrifices X lands", as it does for damage. */
class ForceSacrificeDescriptionTest : FunSpec({

    val eachPlayer = EffectTarget.PlayerRef(Player.Each)
    val lands = ForceSacrificeEffect(GameObjectFilter.Land, target = eachPlayer, dynamicCount = DynamicAmounts.xValue())

    test("a known count replaces the amount's wording") {
        lands.runtimeDescription { 2 } shouldBe "each player sacrifices 2 lands"
        lands.runtimeDescription { 1 } shouldBe "each player sacrifices a land"
    }

    test("an unknown or per-player count keeps it") {
        lands.runtimeDescription { null } shouldBe lands.description
        lands.copy(countPerPlayer = true).let { it.runtimeDescription { 2 } shouldBe it.description }
    }
})

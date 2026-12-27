package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json

class ChosenSourceDamageRedirectionSerializationTest : FunSpec({
    test("source-choice redirection roundtrips with any recipients and duration") {
        val effect = Effects.RedirectDamageFromChosenSource(
            EffectTarget.ContextTarget(1), EffectTarget.ContextTarget(0), Duration.EndOfCombat)
        Json.decodeFromString<Effect>(Json.encodeToString<Effect>(effect)) shouldBe effect
    }
    test("capped, filtered source-choice redirection roundtrips and reads like Harm's Way") {
        val effect = Effects.RedirectDamageFromChosenSource(EffectTarget.Controller, EffectTarget.ContextTarget(0),
            amount = DynamicAmounts.fixed(2), protectedFilter = com.wingedsheep.sdk.scripting.GameObjectFilter.Permanent.youControl())
        Json.decodeFromString<Effect>(Json.encodeToString<Effect>(effect)) shouldBe effect
        effect.description shouldBe "The next 2 damage that a source of your choice would deal to you and/or " +
            "permanents you control this turn is dealt to target instead"
    }
    test("continuous source-choice redirection roundtrips and reads like Kor Dirge") {
        val effect = Effects.RedirectDamageFromChosenSource(EffectTarget.Controller, EffectTarget.ContextTarget(0),
            scope = RedirectScope.CONTINUOUS)
        Json.decodeFromString<Effect>(Json.encodeToString<Effect>(effect)) shouldBe effect
        effect.description shouldBe "All damage that would be dealt this turn to you by a source of your choice " +
            "is dealt to target instead"
    }
    test("a capped shield takes no scope") {
        shouldThrow<IllegalArgumentException> {
            Effects.RedirectDamageFromChosenSource(EffectTarget.Controller, EffectTarget.ContextTarget(0),
                amount = DynamicAmounts.fixed(2), scope = RedirectScope.CONTINUOUS)
        }
    }
})

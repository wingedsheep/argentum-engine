package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** How [CreateTokenCopyOfTargetEffect] words what it copies and how the copy differs. */
class CreateTokenCopyDescriptionTest : FunSpec({

    test("names what is copied, and how many copies") {
        Effects.CreateTokenCopyOfSelf().description shouldBe "Create a token that's a copy of this permanent"
        Effects.CreateTokenCopyOfSelf(count = 2).description shouldBe "Create 2 tokens that are copies of this permanent"
        Effects.CreateTokenCopyOfTarget(EffectTarget.ContextTarget(0)).description shouldBe
            "Create a token that's a copy of target permanent"
        Effects.CreateTokenCopyOfTarget(EffectTarget.EquippedCreature).description shouldBe
            "Create a token that's a copy of ${EffectTarget.EquippedCreature.description}"
    }

    test("adds the \"except\" clauses") {
        Effects.CreateTokenCopyOfSelf(overridePower = 1, overrideToughness = 1, addCardTypes = setOf("ARTIFACT"))
            .description shouldBe "Create a token that's a copy of this permanent, except it's 1/1, " +
            "except it's an artifact in addition to its other types"
    }
})

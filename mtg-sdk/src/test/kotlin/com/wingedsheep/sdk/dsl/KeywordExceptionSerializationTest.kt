package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.effects.Effect
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json

class KeywordExceptionSerializationTest : FunSpec({
    test("a madness cost can include a life payment") {
        val cost = KeywordAbility.madness("{2}{B}", payLife = 8)
        val encoded = Json.encodeToString(KeywordAbility.serializer(), cost)
        Json.decodeFromString(KeywordAbility.serializer(), encoded) shouldBe cost
    }

    test("a keyword removal overrides a keyword added by an earlier copy effect") {
        val earlier = CopyExceptions(addedKeywords = setOf(Keyword.SOULBOND))
        val exceptions = CopyExceptions(
            removedKeywords = setOf(Keyword.SOULBOND),
            addedKeywords = setOf(Keyword.HASTE)
        )
        exceptions.over(earlier) shouldBe exceptions
        val effect = Effects.CreateTokenCopyOfSelf(exceptions = exceptions)
        val encoded = Json.encodeToString(Effect.serializer(), effect)
        Json.decodeFromString(Effect.serializer(), encoded) shouldBe effect
    }
})

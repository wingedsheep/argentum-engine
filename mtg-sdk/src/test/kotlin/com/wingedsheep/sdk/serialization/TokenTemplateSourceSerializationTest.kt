package com.wingedsheep.sdk.serialization

import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.TokenTemplateSource
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

/** Saved games and replays store a keyword's token effect with the template source "KEYWORD". */
class TokenTemplateSourceSerializationTest : FunSpec({
    test("a template source that isn't printed is stored as KEYWORD") {
        val effect: Effect = CreateTokenEffect(
            power = 1, toughness = 1, colors = emptySet(), creatureTypes = setOf("Warrior"),
            templateSource = TokenTemplateSource.NOT_PRINTED,
        )
        val stored = CardSerialization.json.encodeToString(effect)
        stored shouldContain "\"KEYWORD\""
        CardSerialization.json.decodeFromString<Effect>(stored) shouldBe effect
    }
})

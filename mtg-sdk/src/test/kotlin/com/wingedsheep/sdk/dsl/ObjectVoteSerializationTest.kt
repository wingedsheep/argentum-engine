package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.VoteEffect
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json

class ObjectVoteSerializationTest : FunSpec({
    test("public object ballots retain the source and result collections") {
        val effect = Effects.Pipeline {
            toHand(vote(gather(Zone.GRAVEYARD)))
        }
        val encoded = Json.encodeToString(Effect.serializer(), effect)
        Json.decodeFromString(Effect.serializer(), encoded) shouldBe effect
    }

    test("a ballot cannot combine fixed options with a collection") {
        shouldThrow<IllegalArgumentException> {
            VoteEffect(listOf("wild", "free"), from = "pool", storeWinnersAs = "winners")
        }
    }
})

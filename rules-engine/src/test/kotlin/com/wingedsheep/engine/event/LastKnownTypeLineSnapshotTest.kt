package com.wingedsheep.engine.event

import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [TriggerContext.lastKnownTypeLineSnapshot] carries the departed permanent's supertypes, so a
 * `TriggeringEntityWas` filter reads a basic or legendary permanent that left the battlefield as
 * such instead of as nonbasic / nonlegendary.
 */
class LastKnownTypeLineSnapshotTest : FunSpec({

    val id = EntityId("departed")

    test("a departed basic land is still a basic land") {
        val snapshot = TriggerContext(
            triggeringEntityId = id,
            lastKnownCardTypes = setOf("LAND"),
            lastKnownSubtypes = setOf("Forest"),
            lastKnownSupertypes = setOf("BASIC"),
        ).lastKnownTypeLineSnapshot()!!
        snapshot.typeLine!!.isBasicLand shouldBe true
        snapshot.supertypes shouldBe setOf("BASIC")
    }

    test("a departed land with no supertypes is nonbasic") {
        val snapshot = TriggerContext(triggeringEntityId = id, lastKnownCardTypes = setOf("LAND"))
            .lastKnownTypeLineSnapshot()!!
        snapshot.typeLine!!.isBasicLand shouldBe false
    }
})

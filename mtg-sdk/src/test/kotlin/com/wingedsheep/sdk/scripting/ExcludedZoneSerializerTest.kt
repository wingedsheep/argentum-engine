package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Zone
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ExcludedZoneSerializerTest : FunSpec({
    fun read(excluded: String) = Json.decodeFromString<EventPattern.ZoneChangeEvent>("""{"excludeFrom":$excluded}""")

    test("scripts and saves from before exclusions were sets still load") {
        read("null") shouldBe EventPattern.ZoneChangeEvent()
        read("\"Hand\"") shouldBe EventPattern.ZoneChangeEvent(excludeFrom = setOf(Zone.HAND))
    }
    test("one zone keeps the scalar form and several round trip as a list") {
        val one = EventPattern.ZoneChangeEvent(excludeFrom = setOf(Zone.HAND))
        Json.encodeToString(one) shouldContain "\"excludeFrom\":\"Hand\""
        for (event in listOf(one, one.copy(excludeFrom = setOf(Zone.HAND, Zone.GRAVEYARD)))) {
            Json.decodeFromString<EventPattern.ZoneChangeEvent>(Json.encodeToString(event)) shouldBe event
        }
    }
})

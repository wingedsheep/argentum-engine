package com.wingedsheep.engine.core

import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Every [GameAction] can be sent by a client as it is, so one that needs no permission is a way to cheat. */
class ClientActionSurfaceTest : FunSpec({
    val json = Json { serializersModule = engineSerializersModule }

    test("no action hands a player mana") {
        val pass: GameAction = PassPriority(EntityId.of("player"))
        val sent = json.encodeToString(GameAction.serializer(), pass)
        json.decodeFromString(GameAction.serializer(), sent) shouldBe pass

        val mana = sent.replace("PassPriority", "ChooseManaColor").removeSuffix("}") + ""","color":"BLUE"}"""
        shouldThrow<SerializationException> { json.decodeFromString(GameAction.serializer(), mana) }
    }
})

package com.wingedsheep.engine.state

import com.wingedsheep.engine.core.engineSerializersModule
import com.wingedsheep.engine.handlers.MulliganHandler
import com.wingedsheep.engine.state.components.player.MulliganStateComponent
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

/** Games persisted with the old `freeMulligan` flag must still load with their opening hands settled. */
class FreeMulligansLiftTest : FunSpec({
    val json = Json {
        serializersModule = engineSerializersModule
        allowStructuredMapKeys = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }
    val player = EntityId("player-1")
    val componentKey = MulliganStateComponent::class.java.name

    fun stateWith(component: MulliganStateComponent) =
        GameState(turnOrder = listOf(player)).withEntity(player, ComponentContainer.of(component))

    fun loadLegacy(component: MulliganStateComponent, freeMulligan: Boolean): GameState {
        val encoded = json.parseToJsonElement(json.encodeToString(stateWith(component))).jsonObject
        val entities = encoded.getValue("entities").jsonObject
        val container = entities.getValue(player.value).jsonObject
        val old = JsonObject(
            container.getValue(componentKey).jsonObject - "freeMulligans" + ("freeMulligan" to JsonPrimitive(freeMulligan)),
        )
        return json.decodeFromString(
            JsonObject(encoded + ("entities" to JsonObject(entities + (player.value to JsonObject(container + (componentKey to old)))))).toString(),
        )
    }

    test("a kept hand that used the multiplayer free mulligan owes no card after loading") {
        val loaded = loadLegacy(MulliganStateComponent(mulligansTaken = 1, hasKept = true), freeMulligan = true)
        loaded.getEntity(player)?.get<MulliganStateComponent>()?.freeMulligans shouldBe 1
        MulliganHandler.openingHandsPending(loaded) shouldBe false
    }

    test("a duel's hand still owes the card it owed") {
        val loaded = loadLegacy(MulliganStateComponent(mulligansTaken = 1, hasKept = true), freeMulligan = false)
        loaded.getEntity(player)?.get<MulliganStateComponent>()?.cardsToBottom shouldBe 1
    }

    test("current-format allowances round-trip untouched") {
        val current = MulliganStateComponent(freeMulligans = Format.UNLIMITED_MULLIGANS)
        json.decodeFromString<GameState>(json.encodeToString(stateWith(current)))
            .getEntity(player)?.get<MulliganStateComponent>() shouldBe current
    }
})

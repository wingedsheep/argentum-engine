package com.wingedsheep.gameserver.replay

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.gameserver.persistence.persistenceJson
import com.wingedsheep.sdk.core.AttackMode
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

/**
 * Recorded actions whose shape has changed since still decode.
 *
 * A kicked cast still replays kicked after the `wasKicked` → `declaredCostSlot` rename. Bargain (CR 702.166) put a second mechanic on the optional-additional-cost rail, so `CastSpell`'s
 * boolean became a `ChoiceSlot`. `persistenceJson` ignores unknown keys, so without a migration the
 * legacy key would be dropped and the slot would default to `null` — the cast re-simulates unkicked
 * and the whole rest of the replay is a game nobody played. That failure is silent by construction,
 * which is why it gets a test rather than a comment.
 */
class ReplayLegacyDecodeTest : FunSpec({

    /** A record of one [action], whose JSON [legacy] turns into what an older build wrote. */
    fun legacyRecord(action: GameAction, legacy: (JsonObject) -> JsonObject): String {
        val template = CompactReplay(
            gameId = "legacy-game",
            players = listOf(ReplayPlayerInfo("p1", "A"), ReplayPlayerInfo("p2", "B")),
            startedAt = "2024-01-01T00:00:00Z",
            endedAt = "2024-01-01T00:10:00Z",
            winnerName = "A",
            setup = ReplaySetup(
                seed = 7L,
                format = Format.Standard,
                attackMode = AttackMode.MULTIPLE,
                players = listOf(
                    ReplayPlayerSetup(playerId = "p1", name = "A", deck = Deck(cards = listOf("Forest"))),
                    ReplayPlayerSetup(playerId = "p2", name = "B", deck = Deck(cards = listOf("Forest"))),
                ),
                seatRoster = emptyList(),
            ),
            actions = listOf(action),
        )

        val root = persistenceJson.encodeToString(CompactReplay.serializer(), template)
            .let { persistenceJson.parseToJsonElement(it).jsonObject }
        val legacyAction = legacy(root["actions"]!!.jsonArray.single().jsonObject)
        val legacyRoot = JsonObject(root + ("actions" to buildJsonArray { add(legacyAction) }))
        return ReplayCodec.encodeText(
            persistenceJson.encodeToString(kotlinx.serialization.json.JsonElement.serializer(), legacyRoot)
        )
    }

    /** The pre-rename boolean. */
    fun legacyCast(wasKicked: Boolean) = legacyRecord(CastSpell(playerId = EntityId("p1"), cardId = EntityId("e12"))) { action ->
        JsonObject(action.filterKeys { it != "declaredCostSlot" } + ("wasKicked" to JsonPrimitive(wasKicked)))
    }

    test("a legacy wasKicked=true cast decodes as a KICKED declaration") {
        val decoded = ReplayCodec.decode(legacyCast(wasKicked = true))
        (decoded.actions.single() as CastSpell).declaredCostSlot shouldBe ChoiceSlot.KICKED
    }

    test("a legacy wasKicked=false cast decodes as no declaration") {
        val decoded = ReplayCodec.decode(legacyCast(wasKicked = false))
        (decoded.actions.single() as CastSpell).declaredCostSlot shouldBe null
    }

    test("the retired answer to a batch of identical triggers decodes as a plain yes or no") {
        val answer = SubmitDecision(EntityId("p1"), YesNoResponse("d1", choice = true))
        val record = legacyRecord(answer) { action ->
            val response = action["response"]!!.jsonObject +
                mapOf("type" to JsonPrimitive("BatchYesNoResponse"), "applyToAll" to JsonPrimitive(true))
            JsonObject(action + ("response" to JsonObject(response)))
        }
        ReplayCodec.decode(record).actions.single() shouldBe answer
    }

    test("a current record round-trips untouched") {
        val replay = CompactReplay(
            gameId = "current-game",
            players = listOf(ReplayPlayerInfo("p1", "A")),
            startedAt = "2024-01-01T00:00:00Z",
            endedAt = "2024-01-01T00:10:00Z",
            winnerName = null,
            setup = ReplaySetup(
                seed = 7L,
                format = Format.Standard,
                attackMode = AttackMode.MULTIPLE,
                players = listOf(
                    ReplayPlayerSetup(playerId = "p1", name = "A", deck = Deck(cards = listOf("Forest"))),
                ),
                seatRoster = emptyList(),
            ),
            actions = listOf(
                CastSpell(playerId = EntityId("p1"), cardId = EntityId("e12"), declaredCostSlot = ChoiceSlot.BARGAINED),
            ),
        )

        val decoded = ReplayCodec.decode(ReplayCodec.encode(replay))
        (decoded.actions.single() as CastSpell).declaredCostSlot shouldBe ChoiceSlot.BARGAINED
    }
})

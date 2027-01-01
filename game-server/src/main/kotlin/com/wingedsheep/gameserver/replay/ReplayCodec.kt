package com.wingedsheep.gameserver.replay

import com.wingedsheep.gameserver.persistence.persistenceJson
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * Encodes replay payloads for durable storage as compactly as possible: gzip, then base64.
 *
 * Both stored payloads are JSON and both are highly repetitive — the input stream repeats `"type"`
 * discriminators and entity-id strings, the archived presentation stream repeats whole card objects
 * frame after frame — so gzip typically shaves 80–95%. base64 keeps them portable TEXT columns
 * across databases (no `bytea` round-tripping in Spring Data JDBC).
 *
 * Decoding is deliberately tolerant: [persistenceJson] ignores unknown keys and every field added to
 * [CompactReplay] since v1 has a default, so a record written by a newer build stays readable by an
 * older one — the situation you are in for the minutes a rolling deploy takes.
 */
object ReplayCodec {

    fun encode(replay: CompactReplay): String = encodeText(encodeJson(replay))

    fun decode(encoded: String): CompactReplay = decodeJson(decodeText(encoded))

    /** The plain-JSON form of [replay] — what a replay *file* holds (see [ReplayFile]). */
    fun encodeJson(replay: CompactReplay): String =
        persistenceJson.encodeToString(CompactReplay.serializer(), replay)

    /** Inverse of [encodeJson], with the same legacy migrations a stored record gets. */
    fun decodeJson(json: String): CompactReplay =
        persistenceJson.decodeFromString(CompactReplay.serializer(), migrateActions(json))

    /**
     * Rewrite recorded actions whose shape has changed since into the one the engine reads today.
     * Gated on a substring test so the untouched majority of replays skip the extra parse entirely.
     */
    private fun migrateActions(json: String): String {
        if (!json.contains("\"wasKicked\"") && !json.contains(RETIRED_BATCH_ANSWER)) return json
        val root = persistenceJson.parseToJsonElement(json).jsonObject
        val actions = root["actions"] as? JsonArray ?: return json
        val migrated = JsonArray(actions.map { (it as? JsonObject)?.let(::migrateKickerFlag)?.let(::migrateBatchAnswer) ?: it })
        return persistenceJson.encodeToString(
            JsonElement.serializer(),
            JsonObject(root + ("actions" to migrated)),
        )
    }

    /**
     * The pre-Bargain `CastSpell.wasKicked: Boolean` became `declaredCostSlot: ChoiceSlot?`.
     * Bargain (CR 702.166) rides the same optional-additional-cost rail as kicker, so the flag had to
     * become *which* mechanic declared — and a rename is not something [persistenceJson] can bridge on
     * its own.
     *
     * This has to happen or old records decode wrong rather than fail: `ignoreUnknownKeys` silently
     * drops the legacy key and `declaredCostSlot` falls back to its `null` default, so every recorded
     * kicked cast re-simulates *unkicked* — a different game from the one that was played, which is
     * precisely the silent drift the checkpoint fingerprints exist to catch.
     */
    private fun migrateKickerFlag(action: JsonObject): JsonObject {
        val kicked = (action["wasKicked"] as? JsonPrimitive)?.booleanOrNull ?: return action
        val rest = action.filterKeys { it != "wasKicked" }
        return JsonObject(if (kicked) rest + ("declaredCostSlot" to JsonPrimitive("KICKED")) else rest)
    }

    /**
     * One answer for a run of identical "you may" triggers, which the engine no longer asks for: each
     * asks its own yes or no as it resolves. Read as that, so that a game recorded with one still
     * opens, rather than failing to decode as a whole.
     */
    private fun migrateBatchAnswer(action: JsonObject): JsonObject {
        val response = action["response"] as? JsonObject ?: return action
        if (response["type"] != JsonPrimitive(RETIRED_BATCH_ANSWER)) return action
        val answer = response.filterKeys { it != "applyToAll" } + ("type" to JsonPrimitive("YesNoResponse"))
        return JsonObject(action + ("response" to JsonObject(answer)))
    }

    private const val RETIRED_BATCH_ANSWER = "BatchYesNoResponse"

    /** gzip + base64 an arbitrary JSON payload (used for the archived presentation stream). */
    fun encodeText(text: String): String {
        val gzipped = ByteArrayOutputStream().also { out ->
            GZIPOutputStream(out).use { it.write(text.toByteArray(Charsets.UTF_8)) }
        }.toByteArray()
        return Base64.getEncoder().encodeToString(gzipped)
    }

    fun decodeText(encoded: String): String =
        GZIPInputStream(ByteArrayInputStream(Base64.getDecoder().decode(encoded))).use {
            it.readBytes().toString(Charsets.UTF_8)
        }

    /**
     * The pinned card definitions, encoded for their own write-once column rather than folded into
     * [encode]'s blob — they are the largest part of a record and the only part that never changes,
     * so keeping them out of the per-flush payload is what stops a long game rewriting them a few
     * hundred times. Null for a record with no pins, so the column stays honestly empty.
     */
    fun encodePins(pins: List<String>): String? =
        if (pins.isEmpty()) null
        else encodeText(persistenceJson.encodeToString(ListSerializer(String.serializer()), pins))

    fun decodePins(encoded: String?): List<String> =
        encoded?.let { persistenceJson.decodeFromString(ListSerializer(String.serializer()), decodeText(it)) }
            ?: emptyList()
}

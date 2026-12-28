package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Zone
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.SetSerializer
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonNull

/** Keep the original nullable-scalar JSON form for exclusions in existing scripts, saves and replays. */
internal object ExcludedZoneSerializer : KSerializer<Set<Zone>> {
    private val zones = SetSerializer(Zone.serializer())
    override val descriptor = zones.descriptor

    override fun serialize(encoder: Encoder, value: Set<Zone>) {
        if (encoder is JsonEncoder && value.size == 1) Zone.serializer().serialize(encoder, value.single())
        else zones.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): Set<Zone> {
        if (decoder !is JsonDecoder) return zones.deserialize(decoder)
        val value = decoder.decodeJsonElement()
        if (value is JsonNull) return emptySet()
        return decoder.json.decodeFromJsonElement(zones, if (value is JsonArray) value else JsonArray(listOf(value)))
    }
}

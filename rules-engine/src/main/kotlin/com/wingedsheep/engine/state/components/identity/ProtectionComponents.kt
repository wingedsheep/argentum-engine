package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.state.Component
import com.wingedsheep.sdk.core.Color
import kotlinx.serialization.Serializable

/**
 * Static protection from one or more qualities (Rule 702.16) printed on the card itself.
 * Attached to permanents/cards that have innate protection (e.g., Disciple of Grace).
 * Dynamic protection granted by spells (e.g., Akroma's Blessing) uses floating effects instead.
 *
 * Each quality is projected as its own keyword — `PROTECTION_FROM_<COLOR>`,
 * `PROTECTION_FROM_SUBTYPE_<X>`, `PROTECTION_FROM_SUPERTYPE_<X>`,
 * `PROTECTION_FROM_CARDTYPE_<TYPE>`, `PROTECTION_FROM_MONOCOLORED`, `PROTECTION_FROM_MULTICOLORED`,
 * `PROTECTION_FROM_MANAVALUE_<OP>_<N>` — which is what the targeting, damage-prevention, and
 * block-evasion checks consult. A quality that lands in no field here is silently unenforced,
 * so every [com.wingedsheep.sdk.scripting.ProtectionScope] the engine honors needs a home.
 *
 * @property subtypes Subtype qualities in [com.wingedsheep.engine.mechanics.targeting.TypeQualityProtection.quality]
 *   form — `GOBLIN`, or `GOD@CREATURE` for "protection from God creatures".
 * @property supertypes Supertype qualities in the same form — `LEGENDARY@CREATURE`.
 * @property cardTypes Uppercase card type names, e.g. `INSTANT` for "protection from instants".
 */
@Serializable
data class ProtectionComponent(
    val colors: Set<Color>,
    val subtypes: Set<String> = emptySet(),
    val supertypes: Set<String> = emptySet(),
    val cardTypes: Set<String> = emptySet(),
    /** Source-kind qualities — "protection from spells" (`PROTECTION_FROM_SOURCEKIND_<KIND>`). */
    val sourceKinds: Set<com.wingedsheep.engine.mechanics.targeting.SourceKind> = emptySet(),
    /** "Protection from multicolored" (`PROTECTION_FROM_MULTICOLORED`) — Argentum Masticore. */
    val multicolored: Boolean = false,
    /**
     * Mana-value qualities — "protection from mana value 3 or greater" (Mistmeadow Skulk), each
     * projected as its `PROTECTION_FROM_MANAVALUE_<OP>_<N>` keyword.
     */
    val manaValues: Set<com.wingedsheep.sdk.scripting.ProtectionScope.ManaValue> = emptySet(),
    /** "Protection from everything" (`PROTECTION_FROM_EVERYTHING`) — Progenitus. */
    val everything: Boolean = false,
    /** "Protection from monocolored" (`PROTECTION_FROM_MONOCOLORED`) — Guardian of the Guildpact. */
    val monocolored: Boolean = false,
    /** "Protection from permanents with corruption counters on them" — Geyadrone Dihada. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val withCounters: Set<com.wingedsheep.sdk.scripting.ProtectionScope.WithCounter> = emptySet(),
) : Component

package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.state.Component
import com.wingedsheep.sdk.model.Sticker
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.model.StickerSheets
import kotlinx.serialization.Serializable

/** [sheetIndex] distinguishes even two copies of the same sheet in Limited. */
@Serializable
data class PlacedSticker(
    val number: Int, val sheetIndex: Int, val slot: Int, val timestamp: Long, val position: Int = 0,
) {
    val sticker: Sticker get() = StickerSheets.all.getValue(number).stickers[slot]
    val kind: StickerKind get() = sticker.kind
}

@Serializable
data class StickersComponent(
    val placed: List<PlacedSticker>,
    /** The parts of a separated permanent, until the owner chooses one to keep the stickers. */
    val pendingParts: List<com.wingedsheep.sdk.model.EntityId> = emptyList(),
) : Component {
    /** The totals printed on every power and toughness sticker here, not just the latest that applies. */
    val totalPower: Int get() = placed.sumOf { it.sticker.power }
    val totalToughness: Int get() = placed.sumOf { it.sticker.toughness }

    fun has(kind: StickerKind?) = placed.any { kind == null || it.kind == kind }

    fun countNames(rule: com.wingedsheep.sdk.scripting.values.EntityNumericProperty.NameStickers): Int {
        var count = 0
        for (item in placed) {
            if (item.kind != StickerKind.NAME) continue
            val name = item.sticker.text
            if (rule.initial?.let { !name.startsWith(it, ignoreCase = true) } == true) continue
            if (name.count(Char::isLetter) !in rule.minLetters..(rule.maxLetters ?: Int.MAX_VALUE)) continue
            count += rule.countLetter?.let { letter -> name.count { it.toString().equals(letter, ignoreCase = true) } } ?: 1
        }
        return count
    }

    fun nameOf(base: String?): String? {
        var name = base
        for (item in placed) {
            if (item.kind == StickerKind.NAME) name = insertName(name, item.sticker.text, item.position)
        }
        return name
    }
}

internal fun wordsOf(name: String?) = name.orEmpty().split(' ').filterNot { it.isBlank() || it.all { c -> c == '_' } }

internal fun insertName(base: String?, word: String, position: Int): String {
    val words = wordsOf(base)
    val slot = position.coerceIn(0, words.size)
    return (words.take(slot) + word + words.drop(slot)).joinToString(" ")
}

/** An intrinsic continuous ability that borrows the abilities of stickered objects. */
@Serializable
data class StickerSharingComponent(val equippedCreature: Boolean) : Component

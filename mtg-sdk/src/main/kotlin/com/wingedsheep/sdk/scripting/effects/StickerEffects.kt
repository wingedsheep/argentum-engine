package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Put one unused sticker from a revealed sheet onto an owned object.
 * [recipient] is the already determined object, or null to pick one matching [filter].
 * [sheetIndex] and [slot] are the resolving choice, indexed by copy even for duplicate sheets.
 * [position] records the controller's insertion point for a name.
 */
@Serializable
@SerialName("PutSticker")
data class PutStickerEffect(
    val kind: StickerKind? = null,
    val recipient: EffectTarget? = null,
    val filter: GameObjectFilter = GameObjectFilter.NonlandPermanent,
    val zone: Zone = Zone.BATTLEFIELD,
    val freeUpTo: DynamicAmount? = null,
    val storeVowelsAs: String? = null,
    /** Further instructions that require a successful placement (including "when you do"). */
    val whenPlaced: Effect? = null,
    val sheetIndex: Int? = null,
    val slot: Int? = null,
    val position: Int? = null,
) : Effect {
    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newLimit = freeUpTo?.applyTextReplacement(replacer)
        val newEffect = whenPlaced?.applyTextReplacement(replacer)
        return if (newFilter === filter && newLimit === freeUpTo && newEffect === whenPlaced) this
        else copy(filter = newFilter, freeUpTo = newLimit, whenPlaced = newEffect)
    }

    override val description: String get() {
        val type = kind?.let { "${it.label} " }.orEmpty()
        val article = if (kind == StickerKind.ART || kind == StickerKind.ABILITY) "an" else "a"
        val where = if (recipient == null) "${filter.description} you own" else recipient.description
        return "You may put $article ${type}sticker on $where"
    }
}

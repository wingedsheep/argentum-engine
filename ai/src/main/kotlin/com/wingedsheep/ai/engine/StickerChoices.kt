package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ChooseActionContinuation
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.StickersComponent
import com.wingedsheep.sdk.model.Sticker
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.model.StickerSheets
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.PutStickerEffect
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/** Score the structured options on the revealed sheets. Never parse choice labels or
 * assume a sheet is available just because a player brought it to the table. */
internal object StickerChoices {
    fun choose(state: GameState, decision: ChooseOptionDecision): Int? {
        val pending = state.peekContinuation() as? Suspension ?: return null
        if (pending.question.id != decision.id) return null
        val frame = pending.answer as? ChooseActionContinuation ?: return null
        val first = frame.choices.firstOrNull()?.effect
        if (first is ModifyStatsEffect) {
            val stickers = frame.context.sourceId?.let { state.getEntity(it)?.get<StickersComponent>() }
                ?: return null
            val letters = frame.choices.map {
                val boost = it.effect as? ModifyStatsEffect ?: return null
                val amount = boost.powerModifier as? DynamicAmount.EntityProperty ?: return null
                (amount.numericProperty as? EntityNumericProperty.NameStickers)?.takeIf { it.initial != null }
                    ?: return null
            }
            return letters.indices.maxByOrNull { stickers.countNames(letters[it]) }
        }
        if (first !is PutStickerEffect) return null
        if (first.position != null) return 0
        val sheets = state.stickerSheets[decision.playerId] ?: return null
        val recipient = first.recipient?.let { frame.context.resolveTarget(it, state) } ?: return null
        val projected = state.projectedState
        // A spell or a graveyard card isn't projected, but will have its printed stats.
        val printed = state.getEntity(recipient)?.get<CardComponent>()?.baseStats
        val power = projected.getPower(recipient) ?: printed?.basePower ?: 0
        val toughness = projected.getToughness(recipient) ?: printed?.baseToughness ?: 0
        val usesStats = printed != null || projected.isCreature(recipient)
        return frame.choices.indices.maxByOrNull { i ->
            val choice = frame.choices[i].effect as? PutStickerEffect ?: return@maxByOrNull 0
            val number = sheets.getOrNull(choice.sheetIndex ?: -1) ?: return@maxByOrNull 0
            val sticker = StickerSheets.all.getValue(number).stickers[requireNotNull(choice.slot)]
            score(sticker, power, toughness, choice.storeVowelsAs != null, usesStats)
        }
    }

    /** Skipping scores 0, so a sticker that would do nothing for its recipient scores less. */
    internal fun score(
        sticker: Sticker, power: Int, toughness: Int, vowels: Boolean, usesStats: Boolean = true,
    ): Int =
        when (sticker.kind) {
            StickerKind.NAME -> if (vowels) 1 + sticker.text.uppercase().filter { it in "AEIOUY" }.toSet().size else 1
            StickerKind.ART -> 1
            StickerKind.ABILITY -> 2 + sticker.cost
            // Tickets are better kept than spent on the stats of something that never fights.
            StickerKind.POWER_TOUGHNESS -> if (!usesStats) -1 else (sticker.power - power) * 2 + sticker.toughness - toughness
        }
}

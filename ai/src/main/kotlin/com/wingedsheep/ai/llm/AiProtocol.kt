package com.wingedsheep.ai.llm

import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.model.EntityId

data class MulliganInfo(
    val hand: List<EntityId>,
    val mulliganCount: Int,
    val cardsToPutOnBottom: Int,
    val cards: Map<EntityId, CardSummary> = emptyMap(),
    val isOnThePlay: Boolean = false,
    /** Redraws left that cost no card, or [Format.UNLIMITED_MULLIGANS]. */
    val freeMulligansRemaining: Int = 0,
) {
    /**
     * Another redraw costs nothing. Stops at [MAX_FREE_REDRAWS] so a large or unlimited allowance
     * can't have an AI reshuffle a deck that never deals the hand it wants.
     */
    val canRedrawForFree: Boolean get() = freeMulligansRemaining != 0 && mulliganCount < MAX_FREE_REDRAWS

    companion object {
        const val MAX_FREE_REDRAWS = 6
    }
}

data class BottomCardsInfo(
    val hand: List<EntityId>,
    val cardsToPutOnBottom: Int,
    val cards: Map<EntityId, CardSummary> = emptyMap()
)

data class CardSummary(
    val name: String,
    val manaCost: String? = null,
    val typeLine: String? = null,
    val rarity: String? = null,
    val imageUri: String? = null,
    val power: Int? = null,
    val toughness: Int? = null,
    val oracleText: String? = null,
    val rulings: List<CardRuling> = emptyList(),
    /** Set the card was opened from, when known (draft packs) — picks which set's ratings apply. */
    val setCode: String? = null,
)

data class CardRuling(val date: String, val text: String)

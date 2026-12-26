package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.ResolutionControl
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import kotlinx.serialization.Serializable

/**
 * [searcher] picks a card to cast from the library they are searching ("While you're searching your
 * library, you may cast this card from your library"), or none to go on with the search.
 * A [PrivateQuestion]: it is only asked because that library holds such a card.
 *
 * @property gather The search gather that was interrupted before it looked anything up.
 * @property context The context [gather] runs with once the casting is over.
 * @property control The control over [searcher] taken for these choices (Opposition Agent), if any.
 */
@Serializable
data class CastWhileSearchingContinuation(
    val gather: GatherCardsEffect,
    val context: EffectContext,
    val searcher: EntityId,
    val options: List<EntityId>,
    val control: ResolutionControl? = null,
) : AnswerContinuation, PrivateQuestion

/**
 * Picks the search up where it left off once the cast of [cardId] is over: [gather] runs again,
 * which offers any other such card first.
 */
@Serializable
data class ResumeSearchAfterCastContinuation(
    val gather: GatherCardsEffect,
    val context: EffectContext,
    val searcher: EntityId,
    val cardId: EntityId,
    val control: ResolutionControl? = null,
) : AutomaticContinuation

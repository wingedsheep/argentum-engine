package com.wingedsheep.engine.core

import com.wingedsheep.engine.mechanics.mana.ReplicateSource
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.AbilityCost
import kotlinx.serialization.Serializable

/** Mana production before any cost of the announced action is paid. Prices stay locked across it. */
@Serializable
data class ManaActionPaymentContinuation(
    val action: GameAction,
    val cost: ManaCost,
    val lockedCastCost: ManaCost? = null,
    val lockedAdditionalCosts: List<com.wingedsheep.sdk.scripting.AdditionalCost>? = null,
    val lockedAbilityCost: AbilityCost? = null,
    val lockedAbilityX: Int? = null,
    val excludedSources: Set<com.wingedsheep.sdk.model.EntityId> = emptySet(),
    /** Another player's agreed part of the cast, already taken off the locked price. */
    val assist: com.wingedsheep.engine.handlers.actions.spell.Assist.Share? = null,
    val paymentContext: com.wingedsheep.engine.mechanics.mana.SpellPaymentContext? = null,
    /** The becomes-target self-grants as targets were chosen: mana made since doesn't count (CR 601.2c, 601.2g). */
    val selfGrantsAsTargeted: Map<com.wingedsheep.sdk.model.EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null,
    /** The source of each replicate instance in the order its payment was announced. */
    val lockedReplicateSources: List<ReplicateSource?>? = null,
) : AnswerContinuation

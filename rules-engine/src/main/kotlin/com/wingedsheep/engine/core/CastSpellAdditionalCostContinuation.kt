package com.wingedsheep.engine.core

import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * The selection-requiring additional-cost atoms a server-initiated free cast must still let the
 * caster pay. "Cast without paying its mana cost" waives only the *mana* cost (CR 601.2f /
 * 118.9); printed additional costs are paid as normal. Each kind maps 1:1 to a field of
 * [com.wingedsheep.sdk.scripting.AdditionalCostPayment].
 */
@Serializable
enum class AdditionalCostSelectionKind { SACRIFICE, DISCARD, EXILE, TAP, RETURN_TO_HAND, PUT_COUNTERS, BLIGHT, VARIABLE_PERMANENTS, REMOVE_COUNTERS }

/**
 * Pause/resume frame for choosing how to pay one selection-requiring additional cost during a
 * free cast (Roving Actuator / Shiko / Cascade copy-and-cast pipelines call
 * [com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler.execute] directly with no
 * [com.wingedsheep.sdk.scripting.AdditionalCostPayment], so the selection isn't supplied by the
 * client the way a normal cast supplies it).
 *
 * On resume the chosen entities are merged into [baseCastAction]'s payment for [costKind], and
 * `execute()` is re-entered. The re-entry re-derives the unpaid costs and either pauses for the
 * next one or proceeds to pay — exactly mirroring the modal cast-time re-entry pattern
 * ([CastModalTargetSelectionContinuation]). The pause sits before any cost is paid, so it carries
 * no partial side effects.
 */
@Serializable
data class CastSpellAdditionalCostContinuation(
    val cardId: EntityId,
    val casterId: EntityId,
    val baseCastAction: CastSpell,
    val costKind: AdditionalCostSelectionKind,
    /** For [AdditionalCostSelectionKind.REMOVE_COUNTERS]: the counters each option can give up, by kind. */
    val counters: Map<EntityId, Map<com.wingedsheep.sdk.core.CounterType, Int>> = emptyMap(),
) : AnswerContinuation

/**
 * Announcement of X (CR 601.2b) for a cast made while an ability resolves, where no client action
 * carried it — the miracle cast of an `{X}` miracle cost (Entreat the Angels). Resumed by
 * re-entering the cast with [baseCastAction]'s `xValue` bound; the pause precedes every payment.
 */
@Serializable
data class CastChooseXContinuation(
    val baseCastAction: CastSpell,
) : AnswerContinuation

/**
 * The division of damage (CR 601.2d) a synthesized cast still owes — Avacyn's Judgment cast for
 * its madness cost. Answered with a [DistributionResponse]; the cast re-enters with it announced.
 */
@Serializable
data class CastDivideDamageContinuation(
    val baseCastAction: CastSpell,
) : AnswerContinuation

/** Announcement of a named additional-cost branch, before any payment is made. */
@Serializable
data class CastCostChoiceContinuation(
    val baseCastAction: CastSpell,
    val slot: com.wingedsheep.sdk.scripting.ChoiceSlot,
    val offeredIndices: List<Int>,
) : AnswerContinuation

/**
 * The way of paying an either/or additional cost ([CastSpell.costLeg]) a cast made while an effect
 * resolves still has to announce (CR 601.2b). [offeredLegs] are the leg indices behind the
 * decision's options, in order; the pause precedes every payment.
 */
@Serializable
data class CastCostLegContinuation(
    val baseCastAction: CastSpell,
    val offeredLegs: List<Int>,
) : AnswerContinuation

/** The promised mode is fixed. Bind a non-target recipient before paying for the spell. */
@Serializable
data class CastGiftRecipientContinuation(
    val baseCastAction: CastSpell,
    val opponents: List<EntityId>,
    val choosingMode: Boolean = false,
) : AnswerContinuation

/** Both assist decisions precede payment. The helper and amount never come from the cast action. */
@Serializable
data class CastAssistContinuation(
    val action: CastSpell,
    val cost: com.wingedsheep.sdk.core.ManaCost,
    val candidates: List<EntityId>,
    val sourceName: String,
    val helper: EntityId? = null,
    val amounts: List<Int> = emptyList(),
    /** The becomes-target self-grants as targets were chosen: mana made since doesn't count (CR 601.2c, 601.2g). */
    val selfGrantsAsTargeted: Map<com.wingedsheep.sdk.model.EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null,
) : AnswerContinuation

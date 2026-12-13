package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.Effect
import kotlinx.serialization.Serializable

@Serializable
data class EffectCopyAuraEntryContinuation(
    val effect: Effect,
    val context: EffectContext,
    val entityId: EntityId,
) : AnswerContinuation

@Serializable
data class CloneAuraEntryContinuation(
    val clone: CloneEntersContinuation,
    val copiedEntityId: EntityId,
) : AnswerContinuation

/**
 * Resume after the controller chose what the next creature token put onto the battlefield
 * attacking is attacking (CR 508.4) — see
 * [com.wingedsheep.engine.handlers.effects.token.EnteringAttackDefenderChooser].
 *
 * Nothing has been created yet: the answer is appended to [EffectContext.entryAttackDefenders] and
 * [effect] is executed again from the top, asking for the next token or, once every token has its
 * defender, creating them all at once. [context] is the full resolution context, so targets and
 * pipeline collections survive the pause.
 */
@Serializable
data class EnteringAttackDefenderContinuation(
    val effect: Effect,
    val context: EffectContext,
) : AnswerContinuation

/**
 * Resume after the controller chose what the next token created with devour
 * ([com.wingedsheep.sdk.scripting.effects.CreateTokenEffect.devour], CR 702.82) sacrifices as it
 * enters — see [com.wingedsheep.engine.handlers.effects.token.DevourTokenChooser].
 *
 * The token does not exist yet: the resumer appends the picks to [EffectContext.entryDevourPicks]
 * and executes [effect] again from the top, asking for the next token or, once every token has
 * its answer, creating them all — each token's picks sacrificed as it enters, and the token
 * entering with its devour counters.
 */
@Serializable
data class DevourEnteringTokenContinuation(
    val effect: Effect,
    val context: EffectContext,
    val controllerId: EntityId,
) : AnswerContinuation

/**
 * Resume after the controller chose what a creature that entered **tapped and attacking** through a
 * global replacement (`PermanentsEnterTapped.attackDefender` — Kira Nerys, Firebrand) is attacking
 * (CR 508.4). Raised by [com.wingedsheep.engine.handlers.effects.EnteringAttackChoice] from the
 * replacement-rider drain, right after the creature arrived and before trigger detection or priority.
 */
@Serializable
data class EnteringAttackChoiceContinuation(
    val entrantId: EntityId,
    val controllerId: EntityId,
) : AnswerContinuation

/**
 * Resume after a permanent's controller made the choice its card asks for as it's turned face up
 * ("As this creature enters or is turned face up, it becomes your choice of …" — Aquamorph Entity).
 * Raised by [com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice] from the replacement-rider
 * drain, right after the permanent turned face up and before state-based actions or priority.
 *
 * @property modeOptionIds the option ids offered, in the order of the question's options
 */
@Serializable
data class TurnedFaceUpChoiceContinuation(
    val entityId: EntityId,
    val modeOptionIds: List<String>,
) : AnswerContinuation

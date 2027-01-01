package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.replacement.ActiveReplacement
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CreateAdditionalToken
import com.wingedsheep.sdk.scripting.effects.Effect
import kotlinx.serialization.Serializable

/**
 * Resume token creation after the player answers a "may" question for
 * ReplaceTokenCreationWithCopy (Mirrormind Crown, Moonlit Meditation).
 *
 * If yes: create [tokenCount] token copies of the attached permanent.
 * If no: execute the original [originalEffect] normally — this can be any
 * token-creating effect (e.g. CreateTokenEffect, CreateTokenCopyOfTargetEffect).
 *
 * @property sourceId The Equipment / Aura / other permanent with the replacement effect
 * @property attachedPermanentId The permanent attached at the time the decision was posed
 * @property originalEffect The original token creation effect (used if player declines)
 * @property tokenCount The evaluated number of tokens to create
 * @property effectContext The execution context from the original effect
 */
@Serializable
data class TokenCreationReplacementContinuation(
    val sourceId: EntityId,
    val attachedPermanentId: EntityId?,
    val originalEffect: Effect,
    val tokenCount: Int,
    val effectContext: EffectContext,
    /**
     * The player the copies are created under — the token creator after any controller redirect
     * (Crafty Cutpurse), which needn't be [effectContext]'s controller. Null on frames paused
     * before this field existed, which fall back to the context's controller.
     */
    val tokenControllerId: EntityId? = null,
    /**
     * The "twice that many" replacements [tokenCount] already includes; each applies once (CR 614.5).
     * Null on frames paused before this field existed, whose count includes every one in force.
     */
    val multiplied: Set<ActiveReplacement>? = null,
) : AnswerContinuation

/**
 * Resume a token-creating effect after the player answers which substitute tokens a
 * `ReplaceTokenCreationWithToken` creates instead (Jinnie Fay, Jetmir's Second: Cats or Dogs) —
 * or, when it's optional, that they keep the original tokens.
 *
 * Option `i < substituteCount` picks substitute `i`; any later option declines. The answer is
 * written into [effectContext]'s chosen values under [choiceKey] and [originalEffect] runs again
 * from the top: nothing was created before the question, so the re-run meets the same event and
 * reads the answer.
 */
@Serializable
data class TokenSubstitutionChoiceContinuation(
    val originalEffect: Effect,
    val effectContext: EffectContext,
    val choiceKey: String,
    val substituteCount: Int
) : AnswerContinuation

/**
 * Lies beneath a token-creation event while it is open, however many questions the creation of its
 * tokens asks: it keeps the board the event happens to, and once every token exists it adds the
 * additional ones ("those tokens plus an additional Map token") and asks what they choose as they enter — see
 * [com.wingedsheep.engine.handlers.effects.token.TokenCreationEvent].
 *
 * @property group the event's entry group
 * @property firstEntity the number of the first entity made since the event began
 * @property riders the replacements in force before the event; a later one can't modify it (CR 614.4)
 * @property tapped the instruction creates its tokens tapped
 * @property before the board as the event began; null in a game saved before it was kept
 * @property heldEntries the entries of tokens that already entered. The tokens enter at once and see
 *   each other enter (CR 603.6a), so abilities trigger on the first only when the last is there.
 * @property choosing the tokens that entered and still have a choice to make as they do
 * @property published the tokens created were already handed to the steps after the event
 */
@Serializable
data class AdditionalTokensContinuation(
    val group: String,
    val firstEntity: Long,
    val riders: List<AdditionalTokenRider>,
    val tapped: Boolean,
    val before: com.wingedsheep.engine.handlers.effects.token.BoardBeforeTokens? = null,
    val heldEntries: List<GameEvent> = emptyList(),
    val choosing: List<EntityId> = emptyList(),
    val published: Boolean = false,
) : AutomaticContinuation

/** A [CreateAdditionalToken] of [sourceId] in force as an event began, for tokens [creators] create. */
@Serializable
data class AdditionalTokenRider(
    val sourceId: EntityId,
    val effect: CreateAdditionalToken,
    val creators: Set<EntityId>,
)

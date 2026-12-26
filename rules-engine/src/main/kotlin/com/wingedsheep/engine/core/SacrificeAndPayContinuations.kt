package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.ChooseOnePerCategoryEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import kotlinx.serialization.Serializable

/**
 * Resume after player selects cards for sacrifice.
 *
 * @property playerId The player who is sacrificing
 * @property sourceId The spell/ability that caused the sacrifice
 * @property sourceName Name of the source for event messages
 * @property remainingPlayers Players still to process for "each opponent" sacrifice effects
 * @property filter Filter for valid sacrifice targets (needed to chain remaining players)
 * @property count Number of permanents each player must sacrifice
 * @property chosen Edict choices already made by earlier players in APNAP order. Nothing is
 *   sacrificed until the last player has chosen; then every choice is sacrificed at once
 *   (CR 101.4).
 * @property perPlayerCounts Each remaining player's own count when the edict reads it per player
 *   ("half the creatures they control"); a player missing from it sacrifices [count].
 */
@Serializable
data class SacrificeContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val remainingPlayers: List<EntityId> = emptyList(),
    val filter: GameObjectFilter? = null,
    val count: Int = 1,
    val chosen: List<SacrificeChoice> = emptyList(),
    val perPlayerCounts: Map<EntityId, Int> = emptyMap(),
    /** Resolves the edict's filter, including pipeline choices and departed triggering objects. */
    val filterContext: com.wingedsheep.engine.handlers.EffectContext? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/** The permanents [playerId] chose for a multi-player edict, held until every player has chosen. */
@Serializable
data class SacrificeChoice(
    val playerId: EntityId,
    val permanentIds: List<EntityId>,
)

/**
 * Resume after a player picked the one permanent they keep for a single category of a
 * [ChooseOnePerCategoryEffect] — "chooses a permanent they control of each permanent type".
 *
 * The step publishes nothing until every chooser has answered every category (CR 101.4), so the
 * frame carries the whole in-progress tally.
 *
 * @property storedCollections The resolving pipeline's collections, re-published on completion so
 *   the downstream "…the rest" steps see both the pool and the picks.
 * @property pendingPlayers The choosers that still have picks to make, the current one first.
 * @property categoryIndex Index into `effect.categories` that the pending decision answers.
 * @property picks Every pick made so far, across all choosers.
 */
@Serializable
data class ChooseOnePerCategoryContinuation(
    val effect: ChooseOnePerCategoryEffect,
    val sourceId: EntityId?,
    val sourceName: String?,
    val storedCollections: Map<String, List<EntityId>>,
    val pendingPlayers: List<EntityId>,
    val categoryIndex: Int,
    val picks: List<EntityId>,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after player selects cards for multi-zone exile.
 * Used for Lich's Mastery: "exile a permanent you control or a card from your hand or graveyard."
 *
 * @property playerId The player who must exile
 * @property sourceId The spell/ability that caused the exile
 * @property sourceName Name of the source for event messages
 */
@Serializable
data class ExileMultiZoneContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    /** Who controls the effect doing the exiling — not always [playerId], who chooses. */
    val exiledBy: EntityId? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after player selects cards/permanents for a generic "pay or suffer" effect.
 *
 * Used for unified "unless" mechanics like PayOrSufferEffect.
 *
 * @property playerId The player who must make the choice
 * @property sourceId The source that triggered this effect
 * @property sourceName Name of the source for event messages
 * @property costType The type of cost being paid (for dispatch to appropriate handler)
 * @property sufferEffect The effect to execute if the player doesn't pay
 * @property requiredCount Number of items required (cards to discard, permanents to sacrifice)
 * @property filter The filter for valid selections
 * @property random Whether the selection should be random (for Discard costs)
 */
@Serializable
data class PayOrSufferContinuation(
    val playerId: EntityId,
    val sourceId: EntityId,
    val sourceName: String,
    val costType: PayOrSufferCostType,
    val sufferEffect: Effect,
    val requiredCount: Int,
    val filter: GameObjectFilter,
    val random: Boolean = false,
    val targets: List<ChosenTarget> = emptyList(),
    val namedTargets: Map<String, ChosenTarget> = emptyMap(),
    val manaCost: ManaCost? = null,
    /** Captured before the offer, for later offers and the consequence of declining. */
    val xValue: Int? = null,
    val chosenColor: com.wingedsheep.sdk.core.Color? = null,
    val zone: Zone? = null,
    val counterType: CounterType? = null,
    /**
     * How many counters of [counterType] the payment places, for
     * [PayOrSufferCostType.PUT_COUNTERS]. Distinct from [requiredCount], which is how many
     * *permanents* the player must select — one, for every printed use.
     */
    val requiredCounters: Int = 1,
    val self: Boolean = false,
    /** [com.wingedsheep.sdk.scripting.costs.CostAtom.TapPermanents.sharedCreatureType], for [PayOrSufferCostType.TAP]. */
    val sharedCreatureType: Boolean = false,
    /**
     * Trigger context from the original PayOrSufferEffect execution, preserved so the
     * suffer effect can still resolve [com.wingedsheep.sdk.scripting.references.Player.TriggeringPlayer]
     * after the player explicitly declined to pay ("that player loses 1 life unless they
     * pay {1}"). The auto-suffer path runs synchronously with the original
     * context; the via-decision path goes through this continuation, so we have to thread
     * the triggering player through too — otherwise the suffer's target resolves to null
     * and the effect silently fizzles.
     */
    val triggeringEntityId: EntityId? = null,
    val triggeringPlayerId: EntityId? = null,
    /**
     * The triggered/activated ability's controller — distinct from [playerId], which is the player
     * who must *pay* the cost (the two diverge when the cost is routed to a non-controller via
     * `PayOrSufferEffect.player`, e.g. Meathook Massacre II's "a creature an opponent controls dies,
     * they may pay 3 life"). The suffer effect is part of that ability, so it resolves under the
     * ability's controller: `EffectTarget.Controller` inside the consequence means the ability's
     * controller (you steal the card), not the player who declined to pay. Falls back to [playerId]
     * for the common case where the payer *is* the controller.
     */
    val abilityControllerId: EntityId? = null,
    /** Original controller before a player loop rebound "you" to the payer. */
    val effectControllerId: EntityId? = null,
    /**
     * The resolving pipeline's collections, carried across the pay-or-decline pause so a suffer
     * effect can still name them. Wand of Ith's suffer is "discard the card revealed this way" — a
     * `MoveCollection` over a collection built earlier in the same resolution — and without this it
     * resumes against an empty pipeline and silently discards nothing.
     *
     * Mirrors the same field on [AnyPlayerMayPayContinuation], for the same reason.
     */
    val storedCollections: Map<String, List<EntityId>> = emptyMap(),
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    /** The label the creating effect ran under; the program its resume runs keeps it. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val programOrigin: com.wingedsheep.engine.core.ProgramOrigin? = null,
) : AnswerContinuation

/**
 * Discriminator for the cost type in PayOrSufferContinuation.
 */
@Serializable
enum class PayOrSufferCostType {
    DISCARD,
    SACRIFICE,
    PAY_LIFE,
    MANA,
    EXILE,
    CHOICE,
    TAP,
    REMOVE_COUNTERS,
    PUT_COUNTERS,
    MILL,
    RETURN_TO_HAND,

    /**
     * Discard your entire hand (Perplex). A yes/no rather than a card selection: the payer picks
     * nothing, so the only decision is whether to pay at all.
     */
    DISCARD_HAND
}

/**
 * Resume after player picks which cost option to pay for a multi-option "pay or suffer" effect.
 *
 * Used when PayCost.Choice gives the player multiple avoidance options.
 * The player chooses via ChooseOptionDecision, then we delegate to the chosen sub-cost.
 *
 * @property options The available cost options (same order as the ChooseOptionDecision)
 * @property sufferEffect The effect to execute if the player declines all options
 */
@Serializable
data class PayOrSufferChoiceContinuation(
    val playerId: EntityId,
    val sourceId: EntityId,
    val sourceName: String,
    val options: List<PayCost>,
    val sufferEffect: Effect,
    val targets: List<ChosenTarget> = emptyList(),
    val namedTargets: Map<String, ChosenTarget> = emptyMap(),
    /** Mirror of [PayOrSufferContinuation.triggeringEntityId] for the multi-option path. */
    val triggeringEntityId: EntityId? = null,
    /** Mirror of [PayOrSufferContinuation.triggeringPlayerId] for the multi-option path. */
    val triggeringPlayerId: EntityId? = null,
    /** Mirror of [PayOrSufferContinuation.abilityControllerId] for the multi-option path. */
    val abilityControllerId: EntityId? = null,
    /** Original controller before a player loop rebound "you" to the payer. */
    val effectControllerId: EntityId? = null,
    /**
     * The effect's authored consequence clause, carried so the second prompt — the one for the
     * cost option the player picked — asks in the same words as the first. Rebuilding a
     * single-cost effect without it would silently fall back to the generated description.
     */
    val consequenceDescription: String? = null,
    /** Mirrors of [PayOrSufferContinuation.xValue] and its color for the multi-option path. */
    val xValue: Int? = null,
    val chosenColor: com.wingedsheep.sdk.core.Color? = null,
    /** Mirror of [PayOrSufferContinuation.storedCollections] for the multi-option path. */
    val storedCollections: Map<String, List<EntityId>> = emptyMap(),
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
) : AnswerContinuation

/**
 * Resume after a player decides whether to pay a cost for "any player may [cost]" effects.
 *
 * Each player in APNAP order gets the chance to pay. If the current player pays,
 * the consequence is executed immediately. If they decline, we move to the next player.
 *
 * @property currentPlayerId The player currently being asked
 * @property remainingPlayers Players still to be asked after the current one
 * @property sourceId The source permanent
 * @property sourceName Name of the source for display
 * @property controllerId The controller of the source permanent
 * @property cost The cost being offered
 * @property consequence The effect to execute if any player pays (null = nothing)
 * @property consequenceIfNonePaid The effect to execute if no player pays (null = nothing)
 * @property requiredCount Number of items required (for sacrifice costs)
 * @property filter The filter for valid selections (for sacrifice costs)
 * @property storedCollections Pipeline collections carried into whichever consequence fires, so a
 *   consequence can reference cards gathered earlier in the same resolution ("…this way").
 * @property triggeringEntityId Trigger context from the original effect, preserved so a consequence
 *   referencing [com.wingedsheep.sdk.scripting.references.Player.TriggeringPlayer] still resolves
 *   after the async pay-or-decline round-trip (mirrors [PayOrSufferContinuation]).
 * @property triggeringPlayerId See [triggeringEntityId].
 * @property objectReferences The resolution's object identities — among them the permanent an
 *   enclosing `ForEachInGroup` / `ForEachInCollection` loop is on, so a consequence written as
 *   `EffectTarget.IterationEntity` still means *that* permanent after the pay-or-decline
 *   round-trip (Cleansing: "for each land, destroy that land unless any player pays 1 life").
 */
@Serializable
data class AnyPlayerMayPayContinuation(
    val currentPlayerId: EntityId,
    val remainingPlayers: List<EntityId>,
    val sourceId: EntityId,
    val sourceName: String,
    val controllerId: EntityId,
    /** Null for a free choice — the asked player answers [prompt] yes or no. */
    val cost: PayCost?,
    val consequence: Effect? = null,
    val consequenceIfNonePaid: Effect? = null,
    /** The yes/no question of a free choice (null [cost]) or a life payment that words its own. */
    val prompt: String? = null,
    /** Pipeline collection the consequence reads the paying player from (`PipelineTarget`). */
    val storePayerAs: String? = null,
    val requiredCount: Int,
    val filter: GameObjectFilter,
    val storedCollections: Map<String, List<EntityId>> = emptyMap(),
    val triggeringEntityId: EntityId? = null,
    val triggeringPlayerId: EntityId? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    /** The label the creating effect ran under; the program its resume runs keeps it. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val programOrigin: com.wingedsheep.engine.core.ProgramOrigin? = null,
) : AnswerContinuation

/**
 * Resume after player selects which permanents to keep tapped during untap step.
 *
 * Used for permanents with "You may choose not to untap" keyword (MAY_NOT_UNTAP) and for
 * untap-count restrictions such as Damping Field ("can't untap more than one artifact"). The
 * player selects which permanents to keep tapped; everything else untaps normally.
 *
 * @property playerId The active player making the choice
 * @property allPermanentsToUntap All permanents that would normally untap
 * @property untapLimits Active untap-count caps (Damping Field). Each pair is the set of would-untap
 *   permanents matching the restriction's filter and the maximum of them allowed to untap. The
 *   resumer enforces that no more than `max` of each set untaps (defence in depth — the raised
 *   decision's `minSelections` already prevents an under-keep when the matching pool is homogeneous).
 */
@Serializable
data class UntapChoiceContinuation(
    val playerId: EntityId,
    val allPermanentsToUntap: List<EntityId>,
    val untapLimits: List<UntapLimitChoice> = emptyList(),
    val untappingTeam: Set<EntityId> = setOf(playerId)
) : AnswerContinuation

/**
 * One active untap-count cap during a player's untap step: at most [max] of [matchingPermanents]
 * (the would-untap permanents matching the restriction's filter) may untap.
 */
@Serializable
data class UntapLimitChoice(
    val matchingPermanents: List<EntityId>,
    val max: Int
)

/**
 * Resume after player selects a card from their graveyard.
 *
 * Used for spells like Elven Cache and Déjà Vu that let the player
 * choose a card from their graveyard to return to hand/battlefield.
 *
 * @property playerId The player who is searching their graveyard
 * @property sourceId The spell/ability that caused the search
 * @property sourceName Name of the source for event messages
 * @property destination Where to put the selected card (HAND or BATTLEFIELD)
 */
@Serializable
data class ReturnFromGraveyardContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val destination: SearchDestination,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after the payer picks mana sources for a "pay {N} or suffer" cost they already agreed to.
 *
 * Same second step [CostPaymentManaSelectionContinuation] adds, for the [PayOrSufferEffect] path:
 * answering "yes" used to hand the cost straight to the auto-tap solver, so the payer couldn't
 * choose their sources and couldn't activate a mana ability to cover it (CR 605.3a). Declining at
 * this step is the same outcome as answering "no" — the suffer effect runs.
 */
@Serializable
data class PayOrSufferManaSelectionContinuation(
    val inner: PayOrSufferContinuation,
    val manaCost: ManaCost,
    val availableSources: List<ManaSourceOption>
) : AnswerContinuation

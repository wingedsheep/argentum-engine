package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import kotlinx.serialization.Serializable

/**
 * Resume after player chooses a color for a [com.wingedsheep.sdk.scripting.effects.ChooseColorThenEffect].
 *
 * The resumer stamps the chosen color onto [baseContext] and dispatches [then]
 * through the standard effect runner, so any composition of atomic effects can
 * read the chosen color from `EffectContext.chosenColor`.
 *
 * [controllerId] is the player **choosing** the color (`ChooseColorThenEffect.chooser`), who need
 * not control the resolving ability; `then` resolves under [baseContext]'s controller.
 */
@Serializable
data class ChooseColorThenContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val then: Effect,
    val baseContext: EffectContext
) : AnswerContinuation

/**
 * Resume after the controller chooses a number for a
 * [com.wingedsheep.sdk.scripting.effects.ChooseNumberThenEffect].
 *
 * The resumer stamps the chosen number onto [baseContext] as the X value and dispatches
 * [then] through the standard effect runner, so any composition of atomic effects and
 * filters can read it via `EffectContext.xValue` /
 * `manaValueEqualsX()` (Void).
 */
@Serializable
data class ChooseNumberThenContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val then: Effect,
    val baseContext: EffectContext
) : AnswerContinuation

/**
 * Resume after the controller of an [com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect]
 * picks the mana color. The resumer re-runs the effect via the executor registry with
 * `manaColorChoice` populated on [baseContext], so dynamic amounts evaluate consistently.
 */
@Serializable
data class ChooseManaColorContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val effect: Effect,
    val baseContext: EffectContext
) : AnswerContinuation

/**
 * One pending tap bonus, including a choice among the types a source produced.
 * [amount] counts units still to be chosen. [controllerId] receives the mana and chooses
 * each unit independently. [auraId] identifies the bonus source for events and messages.
 */
@Serializable
data class AnyColorTapBonus(
    val auraId: EntityId,
    val controllerId: EntityId,
    val amount: Int,
    /** The bonus's full size at tap time, so a multi-unit prompt can say which unit it is asking for. */
    val total: Int = amount,
    /** With a fixed color the controller chooses whether to add the mana instead of its color. */
    val fixedColor: com.wingedsheep.sdk.core.Color? = null,
    val restriction: com.wingedsheep.sdk.scripting.effects.ManaRestriction? = null,
    /** A mirror can copy only a type this activation produced. Null represents colorless. */
    val producedTypes: List<com.wingedsheep.sdk.core.Color?> = emptyList()
)

/**
 * Resume after the controller picks the color for an "additional one mana of any color" bonus that
 * fires when a land they control is tapped for mana (Fertile Ground). These bonuses resolve as
 * triggered mana abilities (off-stack) but still require a per-tap color choice; this continuation
 * adds the chosen-color mana for [current], then drives the [remaining] bonuses (which may pause
 * again for their own color choice). A multi-unit [current] adds one unit per answer and asks again
 * for the rest ("two mana in any combination of colors").
 */
@Serializable
data class ChooseAnyColorTapBonusContinuation(
    val current: AnyColorTapBonus,
    val remaining: List<AnyColorTapBonus>
) : AnswerContinuation

/**
 * Resume after a player chooses a color to store on a permanent.
 */
@Serializable
data class ChooseColorForTargetContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val targetEntityId: EntityId,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Which text-changing family a [ChooseReplacementContinuation] belongs to, so the resumer knows the
 * replacement category. [WORD] (Crystal Spray) infers color-word vs basic-land-type per chosen word;
 * [CREATURE_TYPE] (Artificial Evolution) is always a creature-type replacement.
 */
@Serializable
enum class ReplacementMode { WORD, CREATURE_TYPE }

/**
 * Resume after the player picks both halves of a text change in one [ChooseReplacementDecision]
 * (Crystal Spray, Artificial Evolution). The resumer maps the chosen indices back to words and
 * attaches the [com.wingedsheep.engine.state.components.identity.TextReplacementComponent].
 *
 * @property targetId The spell or permanent whose text is being changed
 * @property fromOptions / toOptions the option lists, so the response indices resolve to words
 * @property mode whether this is a color/land word change or a creature-type change
 * @property duration how long the resulting text change lasts
 */
@Serializable
data class ChooseReplacementContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val targetId: EntityId,
    val fromOptions: List<String>,
    val toOptions: List<String>,
    val mode: ReplacementMode,
    val duration: Duration,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after player chooses a creature type for a "becomes the creature type
 * of your choice" effect.
 *
 * @property controllerId The player who controls the spell/ability
 * @property sourceId The spell/ability that caused this effect
 * @property sourceName Name of the source for event messages
 * @property targetId The creature whose type will change
 * @property creatureTypes The creature type options (indexed by OptionChosenResponse.optionIndex)
 * @property duration How long the type change lasts
 */
@Serializable
data class BecomeCreatureTypeContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val targetId: EntityId,
    val creatureTypes: List<String>,
    val duration: Duration,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after the controller chooses a card type for
 * [com.wingedsheep.sdk.scripting.effects.GrantProtectionFromChosenCardTypeEffect]
 * (Pippin, Guard of the Citadel). The resumer grants the target a floating
 * `PROTECTION_FROM_CARDTYPE_<TYPE>` keyword for [duration].
 *
 * @property controllerId The player who controls the ability
 * @property sourceId The ability source (for event messages)
 * @property sourceName Name of the source for event messages
 * @property targetId The creature gaining protection
 * @property cardTypes The card-type options (indexed by OptionChosenResponse.optionIndex)
 * @property duration How long the protection lasts
 */
@Serializable
data class ChooseCardTypeForProtectionContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val targetId: EntityId,
    val cardTypes: List<String>,
    val duration: Duration,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after the controller chooses colorless or a color for
 * [com.wingedsheep.sdk.scripting.effects.GrantProtectionFromColorlessOrChosenColorEffect]
 * (Angelic Intervention). The resumer grants the target a floating `PROTECTION_FROM_<QUALITY>`
 * keyword for [duration].
 *
 * @property qualities The option qualities (`COLORLESS`, `WHITE`, …) indexed by OptionChosenResponse.optionIndex
 */
@Serializable
data class ChooseColorOrColorlessForProtectionContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val targetId: EntityId,
    val qualities: List<String>,
    val duration: Duration,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after a player chose a creature type for "each player chooses a creature type" effects.
 *
 * Each player (in APNAP order) chooses a creature type. After all players have chosen,
 * the accumulated chosen types are stored in the EffectProgram below via storedStringLists[storeAs].
 *
 * @property sourceId The spell that created this effect
 * @property sourceName Name of the source for display
 * @property controllerId The controller of the spell
 * @property currentPlayerId The player whose choice we are waiting for
 * @property remainingPlayers Players who still need to choose (APNAP order)
 * @property chosenTypes Creature types chosen so far by each player
 * @property creatureTypes The creature type options list
 * @property storeAs Key under which the chosen types are stored in storedStringLists
 */
@Serializable
data class EachPlayerChoosesCreatureTypeContinuation(
    val sourceId: EntityId?,
    val sourceName: String?,
    val controllerId: EntityId,
    val currentPlayerId: EntityId,
    val remainingPlayers: List<EntityId>,
    val chosenTypes: List<String>,
    val creatureTypes: List<String>,
    val storeAs: String,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume casting a spell after the player chooses a creature type during casting.
 *
 * Used for spells like Aphetto Dredging where the creature type choice is part of
 * casting (not resolution), so the opponent can see the chosen type on the stack.
 *
 * @property cardId The card being cast
 * @property casterId The player casting the spell
 * @property targets The chosen targets
 * @property xValue The X value if applicable
 * @property sacrificedPermanents Snapshots of permanents sacrificed as additional costs
 * @property targetRequirements The target requirements for resolution-time re-validation
 * @property count Legacy field, unused by pipeline effects
 * @property creatureTypes The creature type options (indexed by OptionChosenResponse.optionIndex)
 */
@Serializable
data class CastWithCreatureTypeContinuation(
    val cardId: EntityId,
    val casterId: EntityId,
    val targets: List<ChosenTarget> = emptyList(),
    val xValue: Int? = null,
    val sacrificedPermanents: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
    val targetRequirements: List<TargetRequirement> = emptyList(),
    val count: Int,
    val creatureTypes: List<String>,
    /** The becomes-target self-grants as targets were chosen: the costs are paid by now (CR 601.2c, 601.2h). */
    val selfGrantsAsTargeted: Map<com.wingedsheep.sdk.model.EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null,
) : AnswerContinuation

/**
 * Resume a [com.wingedsheep.sdk.scripting.effects.VoteEffect] after [currentPlayerId] voted.
 *
 * @property choices The vote's choices, in printed order — the decision's options
 * @property remainingVoters Players still to vote, in turn order
 * @property tallies Votes cast so far, per choice
 * @property voteCounts Pipeline number name → the choice it tallies
 */
@Serializable
data class VoteContinuation(
    val sourceId: EntityId?,
    val sourceName: String?,
    val currentPlayerId: EntityId,
    val remainingVoters: List<EntityId>,
    val optionalVotesRemaining: Int = 0,
    val choices: List<String>,
    val tallies: Map<String, Int>,
    val voteCounts: Map<String, String>,
    val candidates: List<EntityId> = emptyList(),
    val storeWinnersAs: String? = null,
    val secret: Boolean = false,
    val ballots: List<VoteCastEvent> = emptyList(),
    val storeBallotsAs: String? = null,
    val storeVoters: Map<String, String> = emptyMap(),
    val excludeVoter: Boolean = false,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

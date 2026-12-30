package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.BudgetMode
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.Serializable

/**
 * Resume after player chooses a mode for a modal spell/ability.
 *
 * When a modal effect (e.g., "Choose one —") is executed, the player is presented
 * with a list of modes. After they choose, we need to execute the chosen mode's
 * effect, potentially after target selection.
 *
 * For "Choose N" modal spells (Commands), the player iteratively picks modes one
 * at a time. [selectedModeIndices] accumulates the picks (in order) and
 * [availableIndices] narrows the options each step. Once
 * `selectedModeIndices.size == chooseCount`, the chosen modes are executed in
 * the order they were selected.
 *
 * @property controllerId The player who controls the spell/ability
 * @property sourceId The spell/ability that has the modal effect
 * @property sourceName Name of the source for event messages
 * @property modes The full list of modes (indexed by original position)
 * @property xValue The X value if applicable
 * @property chooseCount Total modes to pick (1 for classic modal, 2+ for Commands)
 * @property selectedModeIndices Original mode indices already picked, in order
 * @property availableIndices Original mode indices still offered; null = all
 * @property outerTargets Targets from the enclosing spell/ability (e.g., the
 *   target chosen by a triggered ability whose effect is a ModalEffect). These
 *   are propagated into each no-target mode's EffectContext so inner effects
 *   can resolve `EffectTarget.ContextTarget(n)` references to the outer scope.
 * @property outerNamedTargets Named targets from the enclosing pipeline state.
 */
@Serializable
data class ModalContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val modes: List<@Serializable Mode>,
    val xValue: Int? = null,
    val triggeringEntityId: EntityId? = null,
    val chooseCount: Int = 1,
    /**
     * Minimum modes the player must pick (rule 700.2). When < [chooseCount], the
     * player may decline subsequent picks once this threshold is met — supports
     * "choose up to one" / "choose one or more" patterns.
     */
    val minChooseCount: Int = chooseCount,
    val selectedModeIndices: List<Int> = emptyList(),
    val availableIndices: List<Int>? = null,
    /**
     * Whether the same mode may be chosen more than once ([ModalEffect.allowRepeat]). The cast-time
     * path has always honoured it; the resolution-time path used to narrow the option list after
     * every pick regardless, which silently turned "choose X, you may repeat" into "choose X
     * different" — and, once the caller ran out of distinct modes, dropped picks entirely
     * (Frankenstein's Monster: X counters, each independently one of the same three).
     */
    val allowRepeat: Boolean = false,
    val outerTargets: List<ChosenTarget> = emptyList(),
    val outerNamedTargets: Map<String, ChosenTarget> = emptyMap(),
    val pipeline: com.wingedsheep.engine.handlers.PipelineState = com.wingedsheep.engine.handlers.PipelineState.EMPTY,
    /**
     * "Choose one that hasn't been chosen" (Gandalf the Grey): when true, each chosen
     * mode index is recorded in the source's
     * [com.wingedsheep.engine.state.components.battlefield.ChosenModesEverComponent] so
     * later triggers exclude it.
     */
    val recordChosenModesOnSource: Boolean = false,
    /**
     * "Choose one that hasn't been chosen this turn" (Breeches, Eager Pillager): when true, each
     * chosen mode index is recorded in the source's
     * [com.wingedsheep.engine.state.components.battlefield.ChosenModesThisTurnComponent] so later
     * triggers *this turn* exclude it. Cleared at end of turn. Turn-scoped sibling of
     * [recordChosenModesOnSource].
     */
    val recordChosenModesThisTurn: Boolean = false,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    /**
     * True when this mode menu was re-offered by cancelling back out of a mode's target picker:
     * the first pick already recorded the dilemma (and fired its triggers), so re-picking is the
     * same choice, not a second dilemma.
     */
    val dilemmaAlreadyFaced: Boolean = false,
) : AnswerContinuation

/**
 * One queued (effect, targets, requirements) triple: an effect whose targets were already chosen, to
 * be executed with a context scoped to *its own* target slice — so its `ContextTarget(0)` means its
 * first target, not some enclosing spell's.
 *
 * Drained in order by
 * [com.wingedsheep.engine.handlers.effects.composite.processPreTargetedEffectQueue], which two
 * mechanics feed:
 *  - a **choose-N modal spell** whose modes and per-mode targets were picked at cast time
 *    (CR 700.2 / 601.2b–c) — see [ModalPreChosenContinuation]; and
 *  - the **splice tail** of a spell with cards spliced onto it (CR 702.47b — the spliced cards' text
 *    happens in the chosen order after the main spell's own effects) — see [SpliceTailContinuation].
 */
@Serializable
data class PreTargetedEffectEntry(
    val effect: @Serializable Effect,
    val targets: List<ChosenTarget>,
    val targetRequirements: List<@Serializable TargetRequirement>,
    /** Null means the queue must validate; otherwise these are the resolution-validated slots. */
    val alignedTargets: List<ChosenTarget?>? = null
)

/**
 * Auto-resumed continuation that drains the remaining modes of a choose-N modal
 * spell whose modes and targets were picked at cast time (rules 700.2, 601.2b–c).
 *
 * [com.wingedsheep.engine.handlers.effects.composite.ModalEffectExecutor] iterates
 * the pre-chosen modes synchronously, but when a mode's effect pauses for a nested
 * decision (e.g., a reflexive trigger or ChooseAction inside the mode), it pushes
 * this frame BELOW the nested decision's continuation so that once the inner chain
 * resolves, the remaining mode queue resumes automatically via
 * [com.wingedsheep.engine.handlers.continuations.CoreAutoResumerModule].
 *
 * Carrying [remainingEntries] in the frame keeps the queue independent of the
 * spell's ModalEffect — remove-by-effect avoids any dependency on mode list
 * ordering, which matters for `allowRepeat` where the same mode index can appear
 * twice with different targets.
 */
@Serializable
data class ModalPreChosenContinuation(
    val baseContext: com.wingedsheep.engine.handlers.EffectContext? = null,
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val xValue: Int? = null,
    val triggeringEntityId: EntityId? = null,
    val triggerContext: com.wingedsheep.engine.event.TriggerContext? = null,
    /**
     * The enclosing resolution's pipeline, so the modes still queued behind a paused one read the
     * same stored collections/numbers the modes before them did. Without it a choose-two modal
     * whose first mode pauses would run its second mode against an empty pipeline.
     */
    val pipeline: com.wingedsheep.engine.handlers.PipelineState =
        com.wingedsheep.engine.handlers.PipelineState.EMPTY,
    val remainingEntries: List<PreTargetedEffectEntry>,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
) : AutomaticContinuation

/**
 * Auto-resumed continuation that runs the **spliced text** of a spell with cards spliced onto it
 * (CR 702.47b — "The effects of the main spell must happen first", then each spliced card's text in
 * the order the caster chose).
 *
 * [com.wingedsheep.engine.mechanics.stack.StackResolver] pushes this frame BELOW the main spell's own
 * effect before executing it, so the splice tail runs whether the main effect completes synchronously
 * or pauses for a decision of its own (Through the Breach's "put a creature card from your hand onto
 * the battlefield" is exactly such a pause). Each entry carries its own target slice, so a spliced
 * card's `ContextTarget(0)` resolves to its own first target.
 *
 * [sourceId] is the *spell's* entity, never the spliced card's: the spell gained only the card's rules
 * text, not its characteristics (CR 702.47c), so spliced damage is dealt by the spell — which is why a
 * red splice card's damage on a blue Arcane spell can still hit a creature with protection from red.
 */
@Serializable
data class SpliceTailContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val remainingEntries: List<PreTargetedEffectEntry>,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AutomaticContinuation

/**
 * Auto-resumed continuation that drains the remaining chosen modes of a
 * resolution-time modal ability (rule 603.3c — modal triggered/activated abilities
 * that pick modes as they resolve, e.g. Bumi's "choose up to X" ETB).
 *
 * The resolution-time path
 * ([com.wingedsheep.engine.handlers.continuations.ModalAndCloneContinuationResumer.processChosenModeQueue])
 * executes each chosen mode in pick order. A mode's own effect can itself pause for a
 * nested decision (a targeted [com.wingedsheep.sdk.dsl.Effects.Scry]'s reorder prompt,
 * a ChooseAction, a reflexive trigger, …). Before executing each mode this frame is
 * pushed BELOW that mode's nested decision so, once the inner chain resolves, the
 * remaining modes resume automatically via
 * [com.wingedsheep.engine.handlers.continuations.CoreAutoResumerModule] — the
 * resolution-time twin of [ModalPreChosenContinuation].
 *
 * Without it, a nested pause mid-mode drops every not-yet-executed mode (Bumi:
 * choosing "scry 3" then "earthbend 3" never reached the earthbend land target).
 */
@Serializable
data class ModalChosenModeTailContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val xValue: Int? = null,
    val triggeringEntityId: EntityId? = null,
    val remainingChosenModes: List<@Serializable Mode>,
    /** Outer-scope targets propagated to any remaining no-target modes. See
     *  [ModalContinuation.outerTargets]. */
    val outerTargets: List<ChosenTarget> = emptyList(),
    val outerNamedTargets: Map<String, ChosenTarget> = emptyMap(),
    val pipeline: com.wingedsheep.engine.handlers.PipelineState = com.wingedsheep.engine.handlers.PipelineState.EMPTY,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
) : AutomaticContinuation

/**
 * Resume after player selects targets for a chosen mode of a modal spell.
 *
 * After mode selection, if the chosen mode requires targets, this continuation
 * is pushed while the player selects targets.
 *
 * @property controllerId The player who controls the spell/ability
 * @property sourceId The spell/ability that has the modal effect
 * @property sourceName Name of the source for event messages
 * @property effect The chosen mode's effect to execute
 * @property xValue The X value if applicable
 */
@Serializable
data class ModalTargetContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val effect: Effect,
    val xValue: Int? = null,
    val targetRequirements: List<TargetRequirement> = emptyList(),
    /** Original modes list for cancelling back to mode selection */
    val modes: List<@Serializable Mode>? = null,
    val triggeringEntityId: EntityId? = null,
    /** For "Choose N" modal spells: modes still queued to execute after this one. */
    val remainingChosenModes: List<@Serializable Mode> = emptyList(),
    /** Outer-scope targets from the enclosing spell/ability, propagated to any
     *  remaining no-target modes. See [ModalContinuation.outerTargets]. */
    val outerTargets: List<ChosenTarget> = emptyList(),
    val outerNamedTargets: Map<String, ChosenTarget> = emptyMap(),
    val pipeline: com.wingedsheep.engine.handlers.PipelineState = com.wingedsheep.engine.handlers.PipelineState.EMPTY,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
) : AnswerContinuation

/**
 * Resume after player selects a creature to copy for Clone-style effects.
 *
 * When a permanent with EntersAsCopy resolves, the player is asked to choose
 * a creature on the battlefield. This continuation handles the response
 * and completes the permanent's entry to the battlefield.
 *
 * @property spellId The spell entity being resolved
 * @property controllerId The player who cast the spell
 * @property ownerId The owner of the card
 * @property castFaceDown Whether the spell was cast face-down
 * @property optional Whether the copy is optional (Clone is optional)
 * @property additionalSubtypes Subtypes to add to the copy (e.g., "Bird" for Mockingbird)
 * @property additionalColors Colors added to the copy's colors (Lazotep Convert: black)
 * @property additionalKeywords Keywords to grant to the copy (e.g., FLYING for Mockingbird)
 * @property nameOverride When non-null, the copy keeps this name instead of the copied object's
 *   name (Superior Spider-Man: "except his name is Superior Spider-Man")
 * @property powerOverride When non-null, overrides the copy's base power (Superior Spider-Man: 4)
 * @property toughnessOverride When non-null, overrides the copy's base toughness (Superior Spider-Man: 4)
 * @property exileCopiedCard When true, exile the copied card after copying it (Superior Spider-Man:
 *   "When you do, exile that card"). Used for graveyard copies.
 * @property entersWithCounters The counter riders the copy enters with (Altered Ego's
 *   "except it enters with X additional +1/+1 counters on it", Undercover Operative's conditional
 *   shield counter). Applied only when a copy was actually made — declining the copy declines the
 *   counters too.
 */
/**
 * Resume a resolving mutating creature spell once its controller has chosen over or under
 * (CR 702.140c): the yes answer puts [spellId] on top of [targetId], no puts it under.
 */
@Serializable
data class MutateMergeContinuation(
    val spellId: EntityId,
    val targetId: EntityId,
    val controllerId: EntityId,
) : AnswerContinuation

@Serializable
data class CloneEntersContinuation(
    val spellId: EntityId,
    val controllerId: EntityId,
    val ownerId: EntityId,
    val castFaceDown: Boolean,
    val additionalSubtypes: List<String> = emptyList(),
    val additionalColors: Set<Color> = emptySet(),
    val additionalKeywords: List<Keyword> = emptyList(),
    val grantedUntilEndOfTurn: List<Keyword> = emptyList(),
    val exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions =
        com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
    val nameOverride: String? = null,
    val powerOverride: Int? = null,
    val toughnessOverride: Int? = null,
    val exileCopiedCard: Boolean = false,
    val whenCopied: com.wingedsheep.sdk.scripting.effects.Effect? = null,
    val exilePair: CopyExilePair? = null,
    val entersWithCounters: List<com.wingedsheep.sdk.scripting.CopyEntryCounters> = emptyList(),
    /** [com.wingedsheep.sdk.scripting.EntersAsCopy.duration] — `EndOfTurn` tags the copy to revert at cleanup. */
    val duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.Permanent
) : AnswerContinuation

/**
 * Resume after a player chooses (or declines) a card/permanent to copy for an
 * [com.wingedsheep.sdk.scripting.EntersAsCopy] replacement on a permanent that has *already* been
 * placed on the battlefield **directly** — a land played (Echoing Deeps / Vesuva / Thespian's Stage)
 * or a token/put-onto-battlefield permanent — rather than a spell resolving off the stack (which uses
 * [CloneEntersContinuation]).
 *
 * The resumer copies the chosen object's copiable characteristics (CR 707.2) onto the entity, adds
 * any [additionalSubtypes] / [additionalColors] / [additionalKeywords] and overrides, taps the entity if
 * [tappedIfCopied] and a copy was actually made, optionally exiles the copied card, then fires the
 * entry's ETB triggers off a synthesized [ZoneChangeEvent] (so the copied identity's landfall /
 * "when ~ enters" triggers see the final characteristics). Declining leaves the permanent as its
 * printed self, untapped.
 *
 * @property entityId The permanent already on the battlefield.
 * @property controllerId Its controller (also the copy chooser).
 * @property fromZone The zone the permanent came from, used to synthesize the entry event.
 * @property tappedIfCopied Tap the permanent iff it entered as a copy ("enter tapped as a copy").
 * @property entersWithCounters Counters the permanent enters with iff it entered as a copy. See
 *   [CloneEntersContinuation.entersWithCounters].
 */
@Serializable
data class CloneEntersOnBattlefieldContinuation(
    val entityId: EntityId,
    val controllerId: EntityId,
    val fromZone: Zone? = null,
    val additionalSubtypes: List<String> = emptyList(),
    val additionalColors: Set<Color> = emptySet(),
    val additionalKeywords: List<Keyword> = emptyList(),
    val grantedUntilEndOfTurn: List<Keyword> = emptyList(),
    val exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions =
        com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
    val nameOverride: String? = null,
    val powerOverride: Int? = null,
    val toughnessOverride: Int? = null,
    val exileCopiedCard: Boolean = false,
    val whenCopied: com.wingedsheep.sdk.scripting.effects.Effect? = null,
    val exilePair: CopyExilePair? = null,
    val tappedIfCopied: Boolean = false,
    val entersWithCounters: List<com.wingedsheep.sdk.scripting.CopyEntryCounters> = emptyList(),
    /** See [CloneEntersContinuation.duration]. */
    val duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.Permanent,
    /** Actual entry refs, retained across every as-enters decision. */
    val entryOldObject: com.wingedsheep.engine.state.ObjectRef? = null,
    val entryNewObject: com.wingedsheep.engine.state.ObjectRef? = null
) : AnswerContinuation

/**
 * Resume after player makes an "as enters" choice for a spell being resolved.
 *
 * Handles all choice types (color, creature type, creature on battlefield) via
 * the [choiceType] discriminator. For creature type choices, [creatureTypes] holds
 * the options presented. After storing the chosen value, checks for chained choices
 * (e.g., Riptide Replicator needs both color AND creature type).
 *
 * @property spellId The spell entity being resolved
 * @property controllerId The player who cast the spell
 * @property ownerId The owner of the card
 * @property choiceType What kind of choice was presented
 * @property creatureTypes For CREATURE_TYPE choices, the list of options presented
 */
@Serializable
data class EntersWithChoiceSpellContinuation(
    val spellId: EntityId,
    val controllerId: EntityId,
    val ownerId: EntityId,
    val choiceType: com.wingedsheep.sdk.scripting.ChoiceType,
    val creatureTypes: List<String> = emptyList(),
    /**
     * For [com.wingedsheep.sdk.scripting.ChoiceType.PLANESWALKER_TYPE] choices, the positionally
     * aligned list of planeswalker type options presented (Deification).
     */
    val planeswalkerTypes: List<String> = emptyList(),
    /**
     * For [com.wingedsheep.sdk.scripting.ChoiceType.MODE] choices, the
     * positionally aligned list of mode ids. The response's chosen index
     * indexes into this list to recover the stable mode id stored on the
     * resulting [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent].
     */
    val modeOptionIds: List<String> = emptyList(),
    val playerModes: EntryModeChoices? = null,
    /**
     * For [com.wingedsheep.sdk.scripting.ChoiceType.BASIC_LAND_TYPE] choices, the
     * positionally aligned list of basic land type options presented. The response's
     * chosen index indexes into this list.
     */
    val landTypes: List<String> = emptyList(),
    /**
     * For [com.wingedsheep.sdk.scripting.ChoiceType.OPPONENT] and
     * [com.wingedsheep.sdk.scripting.ChoiceType.PLAYER] choices, the positionally aligned list of
     * candidate player entity ids presented in the decision (opponents only, or every player).
     * The response's chosen index indexes into this list to recover the player id stored on the
     * resulting `CastChoicesComponent` under [com.wingedsheep.sdk.scripting.ChoiceSlot.OPPONENT] /
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.PLAYER].
     */
    val playerIds: List<EntityId> = emptyList(),
    val playerPairs: List<List<EntityId>> = emptyList(),
    /**
     * Set on an [com.wingedsheep.sdk.scripting.ChoiceType.OPPONENT] question that is not itself a
     * printed choice but the controller picking *which* opponent makes this [forChoice] choice — "an
     * opponent of your choice" (Tribute, CR 702.104a) in a game with more than one opponent. The
     * pick is recorded under [com.wingedsheep.sdk.scripting.ChoiceSlot.OPPONENT], and the resumer
     * then asks [forChoice] of that opponent instead of moving past it.
     */
    val forChoice: com.wingedsheep.sdk.scripting.ChoiceType? = null,
    /**
     * For [com.wingedsheep.sdk.scripting.ChoiceType.CARD_NAME] choices, the positionally
     * aligned list of land card names presented. The response's chosen index indexes into
     * this list to recover the name stored under
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.CARD_NAME].
     */
    val cardNames: List<String> = emptyList(),
    /**
     * True when this MODE choice is a **synthesized Riot** choice granted to the entity (not printed
     * on its card). The resumer then applies the chosen branch (a +1/+1 counter or a haste grant)
     * directly, because a granted permanent has no printed `EntersWithCounters`/haste static.
     */
    val syntheticRiot: Boolean = false,
    /**
     * The number of *further* synthesized Riot choices to present after this one (CR 702.136b — each
     * granted riot instance is a separate choice). The resumer re-pauses that many more times.
     */
    val syntheticRiotRemaining: Int = 0
) : AnswerContinuation

/**
 * Resume after a player makes an "as enters" choice for a permanent put **directly** onto the
 * battlefield (not cast as a spell) — a land played, or a token minted from a card definition
 * (e.g. the Momir Basic avatar's random creature). Set up via
 * [com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.pauseForEntersWithChoice].
 *
 * Unlike [EntersWithChoiceSpellContinuation] (used for spells), the permanent is already on the
 * battlefield when this continuation fires — it just needs the chosen value stored. After storing,
 * checks for chained choices (e.g. both color and creature type), and once the final choice
 * resolves, fires the entry's ETB triggers off a synthesized [com.wingedsheep.engine.core.ZoneChangeEvent]
 * (landfall, "when ~ enters", …).
 *
 * @property entityId The permanent already on the battlefield
 * @property controllerId The player who controls it
 * @property choiceType What kind of choice was presented
 * @property creatureTypes For CREATURE_TYPE choices, the list of options presented
 * @property fromZone The zone the permanent came from (used to synthesize the entry event after
 *   the final choice resolves); `null` for a freshly-minted token with no prior zone.
 */
@Serializable
data class EntersWithChoiceOnBattlefieldContinuation(
    val entityId: EntityId,
    val controllerId: EntityId,
    val choiceType: com.wingedsheep.sdk.scripting.ChoiceType,
    val creatureTypes: List<String> = emptyList(),
    /** For [com.wingedsheep.sdk.scripting.ChoiceType.PLANESWALKER_TYPE] choices, see
     *  [EntersWithChoiceSpellContinuation.planeswalkerTypes]. */
    val planeswalkerTypes: List<String> = emptyList(),
    /** For [com.wingedsheep.sdk.scripting.ChoiceType.MODE] choices, see
     *  [EntersWithChoiceSpellContinuation.modeOptionIds]. */
    val modeOptionIds: List<String> = emptyList(),
    val playerModes: EntryModeChoices? = null,
    /** For [com.wingedsheep.sdk.scripting.ChoiceType.BASIC_LAND_TYPE] choices, see
     *  [EntersWithChoiceSpellContinuation.landTypes]. */
    val landTypes: List<String> = emptyList(),
    /** For [com.wingedsheep.sdk.scripting.ChoiceType.OPPONENT] / [com.wingedsheep.sdk.scripting.ChoiceType.PLAYER]
     *  choices, see [EntersWithChoiceSpellContinuation.playerIds]. */
    val playerIds: List<EntityId> = emptyList(),
    val playerPairs: List<List<EntityId>> = emptyList(),
    /** See [EntersWithChoiceSpellContinuation.forChoice]. */
    val forChoice: com.wingedsheep.sdk.scripting.ChoiceType? = null,
    /** For [com.wingedsheep.sdk.scripting.ChoiceType.CARD_NAME] choices, the land card names
     *  presented (the resumer stores the chosen name by index). */
    val cardNames: List<String> = emptyList(),
    val fromZone: Zone? = null,
    /** See [EntersWithChoiceSpellContinuation.syntheticRiot]. */
    val syntheticRiot: Boolean = false,
    /** See [EntersWithChoiceSpellContinuation.syntheticRiotRemaining]. */
    val syntheticRiotRemaining: Int = 0,
    /** Actual entry refs, retained across every as-enters decision. */
    val entryOldObject: com.wingedsheep.engine.state.ObjectRef? = null,
    val entryNewObject: com.wingedsheep.engine.state.ObjectRef? = null,
    /** The printed name of a permanent that entered as a copy, for the entry event. */
    val copyOfOriginalName: String? = null,
    /** Token instruction identity retained across chained as-enters choices. */
    val simultaneousEntryGroup: String? = null
) : AnswerContinuation

/**
 * Resume after player answers yes/no to "pay life or enter tapped" for a land played directly.
 *
 * Used for shock lands like Steam Vents. The land is already on the battlefield when this
 * continuation fires — if the player pays life, the land stays untapped; if not, it gets tapped.
 *
 * @property landId The land entity already on the battlefield
 * @property controllerId The player who played the land
 * @property lifeCost The amount of life to pay if they choose yes
 * @property fromZone The zone the land was played from (for the ZoneChangeEvent)
 */
@Serializable
data class PayLifeOrEnterTappedLandContinuation(
    val landId: EntityId,
    val controllerId: EntityId,
    val lifeCost: Int,
    val fromZone: Zone,
    /** Actual entry refs, retained across every as-enters decision. */
    val entryOldObject: com.wingedsheep.engine.state.ObjectRef? = null,
    val entryNewObject: com.wingedsheep.engine.state.ObjectRef? = null
) : AnswerContinuation

/**
 * Resume after player answers yes/no to "pay life or enter tapped" for a spell resolving.
 *
 * Used for shock lands entering via effects (e.g., fetched onto the battlefield).
 * The spell is still being resolved — if the player pays life, the permanent enters untapped;
 * if not, it gets tapped.
 *
 * @property spellId The spell entity being resolved
 * @property controllerId The player who controls the spell
 * @property ownerId The owner of the card
 * @property lifeCost The amount of life to pay if they choose yes
 */
@Serializable
data class PayLifeOrEnterTappedSpellContinuation(
    val spellId: EntityId,
    val controllerId: EntityId,
    val ownerId: EntityId,
    val lifeCost: Int
) : AnswerContinuation

/**
 * Resume after player reveals cards for enters-with-reveal-counters (Amplify mechanic).
 *
 * When a creature with this replacement effect enters, the controller may reveal
 * cards matching a filter. For each revealed card, N counters are placed on the
 * creature as it enters.
 *
 * @property spellId The spell entity being resolved
 * @property controllerId The player who cast the spell
 * @property ownerId The card's owner
 * @property counterType The kind of counter to place
 * @property countersPerReveal Number of counters per revealed card
 */
@Serializable
data class RevealCountersContinuation(
    val spellId: EntityId,
    val controllerId: EntityId,
    val ownerId: EntityId,
    val counterType: CounterType,
    val countersPerReveal: Int
) : AnswerContinuation

/**
 * Resume an as-enters [com.wingedsheep.sdk.scripting.EntersWithExileCounters] choice before the
 * permanent enters the battlefield. Answered by a card selection (move those cards), or — for the
 * all-or-none form, where [exactCount] is set — first by a yes/no, after which the resumer asks for
 * exactly [exactCount] of [candidates] (or moves them all when there are just that many).
 */
@Serializable
data class ExileCountersContinuation(
    val spellId: EntityId,
    val controllerId: EntityId,
    val ownerId: EntityId,
    val counterType: CounterType,
    val countersPerCard: Int,
    val destination: Zone = Zone.EXILE,
    val exactCount: Int? = null,
    val candidates: List<EntityId> = emptyList(),
    val selectPrompt: String = ""
) : AnswerContinuation

/**
 * Resume after player selects permanents to sacrifice for Devour (CR 702.82).
 *
 * When a permanent with [com.wingedsheep.sdk.scripting.EntersWithDevour] is resolving
 * from the stack, the controller is prompted to pick any number of own permanents
 * matching the devour sacrifice filter, once for each instance of devour. After the last
 * choice, this resumer sacrifices those permanents, places each instance's `multiplier × count`
 * counters on the entering spell entity, then completes the permanent entry to the battlefield.
 *
 * @property spellId The spell entity being resolved
 * @property controllerId The player who cast the spell
 * @property ownerId The card's owner
 * @property instances The instances of devour still to choose for, the one being asked about first
 * @property chosen What was chosen for the earlier instances
 */
@Serializable
data class DevourEntersContinuation(
    val spellId: EntityId,
    val controllerId: EntityId,
    val ownerId: EntityId,
    val instances: List<com.wingedsheep.sdk.scripting.EntersWithDevour>,
    val chosen: List<DevourChoice> = emptyList()
) : AnswerContinuation

/** The [permanents] sacrificed to one instance of [devour]. */
@Serializable
data class DevourChoice(val devour: com.wingedsheep.sdk.scripting.EntersWithDevour, val permanents: List<EntityId>)

/**
 * Resume after the player selects permanents to sacrifice for Devour on a token minted from a
 * bare card definition (CR 702.82) — the Momir Basic avatar's random-creature token.
 *
 * The sibling of [DevourEntersContinuation] for the path where nothing was ever cast. There is no
 * entity to hang the pause on: the token does not exist yet, because devour is an as-enters
 * replacement (CR 614) and a devour creature is typically a 0/0 that state-based actions would bin
 * on arrival if it were placed first and counted afterwards. So the decision is raised *before*
 * the mint, keyed by the chosen [cardDefinitionId], and the resumer re-enters
 * [com.wingedsheep.engine.handlers.effects.token.TokenFromDefinition.mint] with the resulting
 * counter count so the token enters already carrying it.
 *
 * @property cardDefinitionId Name of the definition the token will copy
 * @property controllerId The player creating (and controlling) the token
 * @property multiplier Counters placed per sacrificed permanent
 * @property counterType The kind of counter devour places
 * @property entryGroup The creation event the token belongs to, shared by all its tokens
 */
@Serializable
data class DevourMintedTokenContinuation(
    val cardDefinitionId: String,
    val controllerId: EntityId,
    val multiplier: Int?,
    val counterType: CounterType,
    val entryGroup: String? = null
) : AnswerContinuation

/**
 * Resume after player chooses a budget modal combination (e.g., Season cycle pawprint modes).
 *
 * The executor pre-computes all valid combinations of modes that fit within the budget
 * Iterative mode selection: each step the player picks one mode (or "Done"),
 * deducting from the remaining budget. Modes execute in the order chosen,
 * giving the player control over sequencing.
 *
 * @property controllerId The player who controls the spell
 * @property sourceId The spell entity
 * @property sourceName Name of the source for event messages
 * @property modes The budget modes (cost + effect)
 * @property remainingBudget How many pawprints are left to spend
 * @property selectedModeIndices Mode indices selected so far, in order of selection
 */
@Serializable
data class BudgetModalContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val modes: List<@Serializable BudgetMode>,
    val remainingBudget: Int,
    val selectedModeIndices: List<Int> = emptyList(),
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    /** The label the creating effect ran under; the program its resume runs keeps it. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val programOrigin: com.wingedsheep.engine.core.ProgramOrigin? = null,
) : AnswerContinuation

/**
 * Resume after player chooses a permanent to create a token copy of.
 *
 * Used by CreateTokenCopyOfChosenPermanentEffect — the player selects one
 * artifact/creature/permanent they control, and a token copy is created.
 *
 * @property controllerId The player who controls the effect
 * @property sourceId The spell/ability source
 * @property sourceName Name of the source for display
 */
@Serializable
data class CreateTokenCopyOfChosenContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    /** The resolving effect and its context, re-run if a token substitution asks a question. */
    val effect: com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfChosenPermanentEffect,
    val effectContext: com.wingedsheep.engine.handlers.EffectContext,
) : AnswerContinuation

/**
 * Resume after the controller chooses what an Aura token copy will enchant (CR 303.4h).
 *
 * A token copy of an Aura is created on the battlefield rather than cast, so its controller
 * picks a host instead of targeting one. The pick is raised *before* the token exists so it can
 * enter already attached — see
 * [com.wingedsheep.engine.handlers.effects.token.AuraTokenHostChooser].
 *
 * @property effect The original create-token-copy effect, re-executed for one token per pick
 * @property context The resolution context, so the effect's target still resolves on resume
 * @property controllerId The player creating (and choosing for) the token
 * @property remaining How many Aura tokens are still owed, including the one this pick creates
 */
@Serializable
data class CreateTokenCopyAuraHostContinuation(
    val effect: com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect,
    val context: com.wingedsheep.engine.handlers.EffectContext,
    val controllerId: EntityId,
    val remaining: Int
) : AnswerContinuation

/**
 * Auto-resumed continuation that creates the **remaining** token copies of a multi-token
 * create-token-copy effect after one token paused for an "as-enters" choice (a printed
 * [com.wingedsheep.sdk.scripting.EntersWithChoice] or a synthesized granted-riot choice — CR 614.12 /
 * 702.136).
 *
 * A create-token-copy effect makes N tokens in a loop; each token must resolve its own as-enters
 * choice (CR 707.2 — the copy has the copied card's abilities). When a token pauses, this frame is
 * pushed **below** the choice's
 * [EntersWithChoiceOnBattlefieldContinuation] so that, once that token's choice (and every granted-riot
 * instance / chained printed choice) has resolved and its ETB triggers fired, the batch resumes here
 * and creates the next token — which may pause again, pushing a fresh frame with a smaller [remaining].
 * The resolution-time twin of [ModalPreChosenContinuation] / [ModalChosenModeTailContinuation]'s
 * "push a tail frame below the nested decision" pattern; the copy analogue of
 * [CreateTokenCopyAuraHostContinuation]'s per-token re-entry.
 *
 * [effect] is the original create-token-copy effect (of a target, the source, the equipped creature,
 * a chosen permanent or a randomly picked creature card) and [context] the resolution
 * context, both re-used so the copy's source/target still resolves on resume — mirroring
 * [CreateTokenCopyAuraHostContinuation].
 *
 * @property remaining how many more token copies are owed (always > 0 while this frame is live).
 */
@Serializable
data class CreateTokenCopyRemainingContinuation(
    val effect: @Serializable Effect,
    val context: com.wingedsheep.engine.handlers.EffectContext,
    val controllerId: EntityId,
    val remaining: Int,
    /**
     * The creation-order index of the first remaining token, so the per-token answers prepared on
     * [context] before any token existed (entry copies, CR 508.4 defenders) stay with their token.
     */
    val firstIndex: Int = 0,
) : AutomaticContinuation

/**
 * Resume after a player chooses an action from a list of labeled options.
 *
 * Used by [ChooseActionEffect] — the player is presented with feasible options
 * and picks one. This continuation stores the choices and original context
 * so the chosen effect can be executed with the correct targets.
 *
 * @property choosingPlayerId The player who is making the choice
 * @property sourceName Name of the source for display
 * @property choices The feasible choices presented to the player (indices match the decision options)
 * @property context The whole effect context at the choice — targets, X, triggering entity and
 *   player, pipeline state (stored collections and numbers), the counter kind an enclosing loop is
 *   visiting — so the chosen effect resolves exactly as it would have without the pause (Finale of
 *   Devastation's "mana value X or less" after its zone choice).
 */
@Serializable
data class ChooseActionContinuation(
    val choosingPlayerId: EntityId,
    val sourceName: String?,
    val choices: List<@Serializable EffectChoice>,
    val context: com.wingedsheep.engine.handlers.EffectContext,
) : AnswerContinuation

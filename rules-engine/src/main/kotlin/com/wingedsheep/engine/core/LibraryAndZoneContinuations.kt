package com.wingedsheep.engine.core

import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import kotlinx.serialization.Serializable

/**
 * Resume after player selects cards from a named pipeline collection.
 *
 * Used by SelectFromCollectionEffect: the player has chosen cards from a gathered
 * collection. The selected cards are stored under [storeSelected] and the remainder
 * (if [storeRemainder] is non-null) is stored under that name. Both collections are
 * injected into the next EffectProgram's storedCollections.
 *
 * @property playerId The player who made the selection
 * @property sourceId The spell/ability that caused this effect
 * @property sourceName Name of the source for event messages
 * @property allCards All the cards in the collection being selected from
 * @property storeSelected Name to store the selected cards under
 * @property storeRemainder Name to store non-selected cards under (null = discard)
 * @property storedCollections Snapshot of pipeline collections at time of pause
 */
@Serializable
data class SelectFromCollectionContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val allCards: List<EntityId>,
    val storeSelected: String,
    val storeRemainder: String?,
    /** The reference collection, so discard knowledge follows aliases without tainting a new gather. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sourceCollection: String? = null,
    val storedCollections: Map<String, List<EntityId>> = emptyMap(),
    /** Castable face indices (-1 is primary, -2 is a modal permanent back) for a spell selection. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val spellFaces: Map<EntityId, List<Int>>? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val selectedSpellCard: EntityId? = null,
    /**
     * Restrictions that tightened the selection bounds. The resumer uses these
     * to normalize the player's response: e.g. [SelectionRestriction.OnePerCardType]
     * drops any extra cards that share a card type with an already-kept selection,
     * routing them into the remainder collection.
     */
    val restrictions: List<SelectionRestriction> = emptyList(),
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    /**
     * Every card the decision displayed to [playerId] — selectable or not. The resumer publishes
     * the shown part of the remainder under [com.wingedsheep.engine.handlers.PipelineState.shownKey].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val shownCards: List<EntityId>? = null,
    /**
     * The players whose hidden cards decided which cards were eligible (#3340). The resumer marks
     * the selected and remainder collections with them under
     * [com.wingedsheep.engine.handlers.PipelineState.hiddenPoolKey], so later steps over those
     * collections keep asking. Empty when the eligible set was public.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val hiddenPoolDeciders: List<EntityId> = emptyList(),
) : AnswerContinuation

/**
 * Resume after player reorders cards for a MoveCollection with ControllerChooses order.
 *
 * When MoveCollectionEffect has order = CardOrder.ControllerChooses and there are
 * multiple cards going to the top of a library, we pause for the player to choose
 * the order. The response contains the card IDs in the new order (first = new top).
 *
 * @property playerId The player who is reordering
 * @property sourceId The spell/ability that caused this effect
 * @property sourceName Name of the source for event messages
 * @property cards The cards being reordered
 * @property destinationZone The zone the cards are going to
 * @property destinationPlayerId The player whose zone the cards go to
 * @property revealed Whether the move was public (MoveCollectionEffect.revealed), which decides
 *   who keeps knowing the cards once they are in the library
 * @property storeMovedAs The move's `MoveCollectionEffect.storeMovedAs`: the ordered cards are
 *   handed to the frame beneath under this name once placed, as the unpaused move would store them
 * @property effectContext What the paused move ran in: whose effect it is, and what the permanents
 *   among [cards] were before the event they leave in (CR 603.10a). Its references are superseded by
 *   [objectReferences], which follows moves made meanwhile.
 */
@Serializable
data class MoveCollectionOrderContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val cards: List<EntityId>,
    val destinationZone: com.wingedsheep.sdk.core.Zone,
    val destinationPlayerId: EntityId,
    val placement: com.wingedsheep.sdk.scripting.effects.ZonePlacement = com.wingedsheep.sdk.scripting.effects.ZonePlacement.Top,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val revealed: Boolean = false,
    val storeMovedAs: String? = null,
    val effectContext: com.wingedsheep.engine.handlers.EffectContext? = null,
) : AnswerContinuation

/**
 * Resume after player selects a target during a pipeline effect (mid-resolution targeting).
 *
 * Used by SelectTargetPipelineExecutor: the player has chosen a target from the
 * legal targets list. The selected target IDs are stored under [storeAs] and
 * injected into the next EffectProgram's storedCollections.
 *
 * @property playerId The player who made the selection
 * @property sourceId The spell/ability that caused this effect
 * @property sourceName Name of the source for event messages
 * @property storeAs Name to store the selected target IDs under
 * @property storedCollections Snapshot of pipeline collections at time of pause
 */
@Serializable
data class SelectTargetPipelineContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val storeAs: String,
    val storedCollections: Map<String, List<EntityId>> = emptyMap(),
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val damageSources: List<com.wingedsheep.engine.handlers.effects.combat.ChosenDamageSource> = emptyList(),
) : AnswerContinuation

/**
 * Resume after player chooses an option in a generic pipeline context.
 *
 * Stores the chosen value into the EffectProgram below on the stack
 * (via chosenValues map) so subsequent pipeline effects can access it
 * via EffectContext.chosenValues[storeAs].
 *
 * @property controllerId The player choosing
 * @property sourceId The ability source
 * @property sourceName Name of the source for display
 * @property storeAs Key under which to store the chosen value
 * @property options The option strings (indexed by OptionChosenResponse.optionIndex)
 * @property recordSlot When set ([com.wingedsheep.sdk.scripting.effects.ChooseOptionEffect.recordOnSource]),
 *   the chosen value is also written durably to the source permanent's cast-choices bag under this slot.
 */
@Serializable
data class ChooseOptionPipelineContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val storeAs: String,
    val options: List<String>,
    val recordSlot: com.wingedsheep.sdk.scripting.ChoiceSlot? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val noteCardName: Boolean = false,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after the player picks a creature type for a [com.wingedsheep.sdk.scripting.effects.NoteCreatureTypeEffect].
 * Identical decision shape to [ChooseOptionPipelineContinuation] (the client sees the same
 * `ChooseOptionDecision`), but on resume the chosen type is written to BOTH:
 *  - the source's `NotedCreatureTypesComponent` (creating it if absent), so future activations
 *    on the same source exclude the now-noted type from their option list; AND
 *  - `EffectContext.chosenValues[storeAs]` so a downstream pipeline step can read it.
 *
 * The `sourceId` is mandatory — there is no meaningful "note this on the source" if there is no
 * source. `NoteCreatureTypePipelineExecutor` rejects activations with a null source up front.
 *
 * @property storeAs Key under which the chosen value is stored in `chosenValues`.
 * @property options The option strings, indexed by `OptionChosenResponse.optionIndex`.
 * @property secret Whether the note is hidden information — see
 *   `NotedCreatureTypesComponent.secretTo`, which the resumer stamps with [controllerId].
 */
@Serializable
data class NoteCreatureTypePipelineContinuation(
    val controllerId: EntityId,
    val sourceId: EntityId,
    val sourceName: String?,
    val storeAs: String,
    val options: List<String>,
    val secret: Boolean = false,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after the chooser picks one of two pre-existing pipeline collections
 * (a "pile"). Option index n = pile n of [pileIds]. Used by [ChoosePileEffect]
 * (Fact or Fiction's "you choose which pile is which" step).
 *
 * @property playerId The chooser
 * @property pileIds The cards of each pile, in option order
 * @property storeChosenAs Collection name where the picked pile's cards land
 * @property storeOtherAs Collection name where the non-picked pile's cards land
 * @property storedCollections Snapshot of pipeline collections at pause time
 */
@Serializable
data class ChoosePileContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val pileIds: List<List<EntityId>>,
    val storeChosenAs: String,
    val storeOtherAs: String,
    val storedCollections: Map<String, List<EntityId>> = emptyMap(),
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after the controller chooses a target for an Aura being moved to the battlefield
 * via MoveCollectionEffect (atomic pipeline path).
 *
 * Per Rule 303.4f, when an Aura enters the battlefield without being cast, its controller
 * chooses what it enchants. Targeting restrictions (hexproof, shroud) do not apply.
 *
 * @property auraId The entity ID of the aura being placed
 * @property controllerId The player placing the aura (chooses target)
 * @property destPlayerId The player on whose battlefield the aura enters
 * @property remainingAuras More auras that need target selection
 * @property sourceId The source of the effect (for display)
 * @property sourceName Name of the source for display
 */
@Serializable
data class MoveCollectionAuraTargetContinuation(
    val auraId: EntityId,
    val controllerId: EntityId,
    val destPlayerId: EntityId,
    val remainingAuras: List<EntityId>,
    val sourceId: EntityId?,
    val sourceName: String?,
    /** True when the auras are returning under their owner's control (e.g. Seam Rip's LTB trigger). */
    val underOwnersControl: Boolean = false,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    /**
     * Every card of the batch entering the battlefield together with these Auras. An Aura can't
     * enchant an object entering at the same time as it (CR 303.4f names only objects already
     * there — Warp World's ruling), so these are never offered as hosts.
     */
    val excludedHosts: List<EntityId> = emptyList(),
    /** The move puts its cards onto the battlefield tapped ("return them to the battlefield tapped"). */
    val tapped: Boolean = false,
    /** The batch's simultaneous entry group, which these Auras enter with too; null for a lone card. */
    val entryGroup: String? = null,
) : AnswerContinuation

/**
 * Resume after the controller chooses a host for a card put onto the battlefield attached to a
 * chosen permanent (PutOntoBattlefieldAttachedToChosenEffect — One Last Job mode 3).
 *
 * The card ([cardId], an Aura or Equipment) is moved to the battlefield under [controllerId]'s
 * control and attached to the chosen host. Reuses
 * [com.wingedsheep.engine.handlers.effects.library.MoveCollectionExecutor.moveAuraToBattlefield],
 * which is permanent-agnostic (works for both Auras and Equipment).
 *
 * @property cardId The Aura/Equipment card being put onto the battlefield
 * @property controllerId The player putting it onto the battlefield (chooses the host)
 */
@Serializable
data class PutOntoBattlefieldAttachedToChosenContinuation(
    val cardId: EntityId,
    val controllerId: EntityId,
    /** The card's EntersOnlyIfPaid cost was paid before the host was chosen. */
    val paidToEnter: Boolean = false,
) : AnswerContinuation

/**
 * Resume after the controller chooses the new host for an Aura/Equipment already on the battlefield
 * (AttachToChosenHostEffect — Autumn-Tail, Kitsune Sage). The move is re-checked for legality at
 * resume and does nothing if the attachment or host can no longer be attached (CR 701.3b).
 *
 * @property attachmentIds The Auras/Equipment being moved — one, or every attachment of the effect's
 *   `from` collection, all onto the same host. Any that left the battlefield meanwhile are skipped;
 *   the rest move only if every one of them can still go there (the Glamer Spinners ruling)
 * @property controllerId The player who chose the host
 */
@Serializable
data class AttachToChosenHostContinuation(
    val attachmentIds: List<EntityId>,
    val controllerId: EntityId
) : AnswerContinuation

/**
 * Resume after player reorders revealed cards to put on the bottom of their library.
 *
 * Used for effects like Erratic Explosion that reveal cards and then put them
 * on the bottom of the library in any order.
 *
 * @property playerId The player whose library is being manipulated
 * @property sourceId The spell/ability that caused this
 * @property sourceName Name of the source for event messages
 */
@Serializable
data class PutOnBottomOfLibraryContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after a card's owner chooses one of the offered library positions.
 *
 * Used by PutOnLibraryPositionOfChoiceEffect: the owner has chosen where to put
 * the card. The continuation moves the card to the chosen position. The
 * [positions] list mirrors [options] one-to-one and is the canonical source for
 * mapping a chosen index to its [LibraryChoicePosition].
 *
 * @property ownerId The owner making the choice
 * @property cardId The card being put into the library
 * @property sourceId The spell/ability that caused this effect
 * @property sourceName Name of the source for event messages
 * @property options The option strings shown to the player
 * @property positions The library positions corresponding to each option, by index
 */
@Serializable
data class PutOnTopOrBottomContinuation(
    val ownerId: EntityId,
    val cardId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val options: List<String>,
    val positions: List<com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition> = emptyList(),
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after a counter's controller chose where in its owner's library the countered spell
 * goes — Hinder's "your choice of the top or bottom" ([com.wingedsheep.sdk.scripting.effects.CounterDestination.Library]
 * with several positions). The spell is still on the stack; the resumer counters it into the
 * chosen position.
 *
 * @property spellId The spell being countered
 * @property countererId The controller of the countering spell or ability — the one choosing
 * @property sourceId The countering spell or ability
 * @property positions The offered positions, one per option index
 * @property storeCounteredAs The counter's "countered this way" collection
 *   ([com.wingedsheep.sdk.scripting.effects.CounterEffect.storeCounteredAs]), published to the frame
 *   beneath once the spell is countered
 */
@Serializable
data class CounterToLibraryPositionContinuation(
    val spellId: EntityId,
    val countererId: EntityId,
    val sourceId: EntityId?,
    val positions: List<com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition>,
    val storeCounteredAs: String? = null,
) : AnswerContinuation

/**
 * Resume after player chooses a card to return from a linked exile.
 *
 * Used for effects like Dimensional Breach's upkeep trigger: the active player
 * chooses one of their owned exiled cards to return to the battlefield.
 * The exiled cards are tracked via LinkedExileComponent on the source entity.
 *
 * @property playerId The player making the choice
 * @property sourceId The entity whose LinkedExileComponent tracks the exiled cards
 * @property eligibleCards All cards this player could choose from
 */
@Serializable
data class ReturnFromLinkedExileContinuation(
    val playerId: EntityId,
    val sourceId: EntityId,
    val eligibleCards: List<EntityId>,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume after the controller answers "cast this card without paying its mana cost?"
 * during the resolution of a cascade trigger (CR 702.85a).
 *
 * The cascade executor has already exiled cards from the top of the controller's
 * library and found a nonland card with lower mana value (the cascade hit). The
 * pause asks the controller whether to cast it for free. The resumer then:
 *
 * - **Yes**: bottom-randomize every *other* exiled card, grant the cascade card a
 *   free-cast permission + [com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent],
 *   and synthesize a [CastSpell] action so normal cast machinery (targets, modes,
 *   additional costs) flows through [com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler].
 *   If the cast fails to initiate, the cascade card is bottomed too (it wasn't cast).
 * - **No**: bottom-randomize **all** exiled cards (the lands and the cascade card)
 *   in a random order — per the second sentence of CR 702.85a.
 *
 * @property playerId The cascade controller (also the decision-maker)
 * @property sourceId The cascading permanent (Wildsear, etc.); null only for synthetic sources
 * @property exiledCards Every card exiled by the cascade walk, in exile order
 * @property cascadeCardId The nonland card with mana value strictly less than the
 *   triggering spell's — the one offered for free cast
 * @property halves Non-null once the controller said yes to a split card with several castable
 *   halves: the faces now offered, which the pending option answers
 */
@Serializable
data class CascadeMayCastContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val exiledCards: List<EntityId>,
    val cascadeCardId: EntityId,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val halves: List<Int>? = null,
    /** The greatest mana value the resulting spell may have (CR 702.85a). */
    val maxManaValue: Int? = null,
) : AnswerContinuation

/**
 * One standing "as you cascade, you may put a … card from among the exiled cards onto the
 * battlefield" rider ([com.wingedsheep.sdk.scripting.CascadeMayPutOntoBattlefield]) and the
 * permanent it sits on, which names the prompt.
 */
@Serializable
data class CascadeRider(
    val ability: com.wingedsheep.sdk.scripting.CascadeMayPutOntoBattlefield,
    val sourceId: EntityId,
)

/**
 * Resume cascade resolution after the controller picks (or declines) a card for a
 * [CascadeRider] — Averna, the Chaos Bloom's "you may put a land card from among the exiled
 * cards onto the battlefield tapped". The pick enters, leaves [exiledCards], and the walk
 * continues with the next rider in [remainingRiders], then the cast offer for
 * [cascadeCardId] (null when the walk found no card to cast — everything left is bottomed).
 *
 * @property rider The rider this answer is for
 * @property remainingRiders Riders still to ask after this one, in order
 */
@Serializable
data class CascadePutOntoBattlefieldContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val exiledCards: List<EntityId>,
    val cascadeCardId: EntityId?,
    val rider: CascadeRider,
    val remainingRiders: List<CascadeRider>,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val maxManaValue: Int? = null,
) : AnswerContinuation

/**
 * Resume after the controller answers "cast the discovered card for free, or put it
 * into your hand?" during the resolution of a [com.wingedsheep.sdk.scripting.effects.DiscoverEffect]
 * (CR 701.57a).
 *
 * The discover executor has already exiled cards from the top of the controller's
 * library and found a nonland card with mana value ≤ N (the discovered card). The
 * resumer then, per CR 701.57a:
 *
 *  - bottom-randomizes every *other* exiled card;
 *  - **Cast**: grants the discovered card a free cast (reusing
 *    [com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect])
 *    so target / X / mode prompts flow through the normal cast machinery. If the cast
 *    can't initiate, the card falls back to the controller's hand ("if you don't cast it,
 *    put that card into your hand").
 *  - **Hand**: moves the discovered card to the controller's hand;
 *  - then runs [thenEffect] (if any), with the discovered card published to
 *    [storeDiscoveredAs] so the follow-up can read it (Hit the Mother Lode's Treasures).
 *
 * @property playerId The discovering player (also the decision-maker)
 * @property sourceId The discovering source; null only for synthetic sources
 * @property exiledCards Every card exiled by the discover walk, in exile order
 * @property discoveredCardId The nonland card with mana value ≤ N
 * @property storeDiscoveredAs Pipeline collection to publish [discoveredCardId] to before [thenEffect]
 * @property thenEffect Follow-up effect resolved after the discover completes
 * @property halves Non-null once the controller said yes to a split card with several castable
 *   halves: the faces now offered, which the pending option answers
 */
@Serializable
data class DiscoverMayCastContinuation(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val exiledCards: List<EntityId>,
    val discoveredCardId: EntityId,
    val storeDiscoveredAs: String? = null,
    val thenEffect: com.wingedsheep.sdk.scripting.effects.Effect? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    /** The label the discover ran under; the follow-up program keeps it, whichever path runs it. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val programOrigin: ProgramOrigin? = null,
    val halves: List<Int>? = null,
    /** The greatest mana value the resulting spell may have (CR 701.57a). */
    val maxManaValue: Int? = null,
) : AnswerContinuation

/**
 * Resume after the caster says which half of a split card (CR 709.3) an effect's cast makes.
 * The resumer records the answer as the selected spell face of [effect]'s collection and runs
 * [effect] again, exactly as if an earlier spell selection had chosen that face.
 *
 * @property halves The castable faces offered, aligned with the decision's options
 */
@Serializable
data class CastFromCollectionHalfContinuation(
    val effect: com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect,
    val effectContext: com.wingedsheep.engine.handlers.EffectContext,
    val halves: List<Int>,
) : AnswerContinuation

/**
 * Resume after the controller picks targets for a spell being cast for free by
 * [com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect].
 *
 * Synthesised free casts (Sunbird's Invocation, Cascade, etc.) can't carry their
 * targets through the original `CastSpell` action — there's nothing on the client to
 * pick them up front. The executor therefore detects spells with non-empty
 * `script.targetRequirements`, pauses with a `ChooseTargetsDecision`, and pushes this
 * continuation. The resumer reads the player's [TargetsResponse], turns the picks
 * into [com.wingedsheep.engine.state.components.stack.ChosenTarget] values via
 * [com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget], builds a
 * `CastSpell(targets = chosen)`, and invokes the normal cast machinery.
 *
 * @property cardId The card being cast for free
 * @property casterId The controller of the effect (also the decision-maker)
 * @property storeCastTo When set, the cast card's id is published to this pipeline collection
 *   once the card is cast, so an enclosing `Effects.IfYouDo` can gate a follow-up.
 * @property grantedPermissionId The [com.wingedsheep.engine.state.permissions.MayPlayPermission]
 *   created for this synthesized cast, so a failed cast can revoke exactly that grant (a blanket
 *   per-card removal could clobber an unrelated permission covering the same card).
 * @property onCastFailure Where the card goes if the cast still can't initiate with the chosen
 *   targets. The free-cast grant is revoked either way.
 */
@Serializable
data class CastFromCollectionTargetsContinuation(
    val cardId: EntityId,
    val casterId: EntityId,
    val storeCastTo: String? = null,
    val grantedPermissionId: EntityId? = null,
    val onCastFailure: FreeCastFallback = FreeCastFallback.LEAVE,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val faceIndex: Int? = null,
    val castFused: Boolean = false,
    /** The alternative cost the cast announces once targets are chosen (the miracle cast), or null. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val alternativeCostType: AlternativeCostType? = null,
    /** The grant stamped a fixed alternative mana cost (Jadzi's {1}) to strip if the cast fails. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val stampedAlternativeManaCost: Boolean = false,
    /** The X announced before these targets (CR 601.2b) — a madness or miracle `{X}`, an additional cost's ("pay X life") — or null. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val xValue: Int? = null,
) : AnswerContinuation

/**
 * X announced (CR 601.2b) for a synthesized cast whose cost has an X no client announced — a
 * madness or miracle `{X}`, or an additional cost's ("discard X cards") however the spell is cast — *before* its targets
 * are chosen (601.2c), because the target count may read X (Avacyn's Judgment: up to X targets when
 * cast for madness; Firestorm: X targets). Resumed by building the
 * target question with that X and suspending on [pending] with it bound.
 */
@Serializable
data class CastFromCollectionAnnounceXContinuation(
    val pending: CastFromCollectionTargetsContinuation,
    val castTransformed: Boolean = false,
) : AnswerContinuation

/**
 * Finishes a synthesized cast that paused after it was started (a mode, X, an opponent's target).
 * Sits beneath the cast's own questions: with the card on the stack it publishes
 * [CastFromCollectionTargetsContinuation.storeCastTo]; if the cast was cancelled or couldn't be
 * paid, it revokes the grant and sends the card where [cast] says an uncast card goes.
 */
@Serializable
data class FinishFreeCastContinuation(
    val cast: CastFromCollectionTargetsContinuation,
) : AutomaticContinuation

/**
 * Disposition of the card when a synthesized free cast fails to initiate after target
 * selection ([CastFromCollectionTargetsContinuation.onCastFailure]).
 */
@Serializable
enum class FreeCastFallback {
    /** The card stays where it is (CastFromCollection effects — the card simply stays put). */
    LEAVE,

    /** Discover (CR 701.57a) — "If you don't cast it, put that card into your hand." */
    HAND,

    /** Cascade (CR 702.85a) — uncast exiled cards go to the bottom of the library. */
    BOTTOM_OF_LIBRARY,
}

/**
 * Resume after the controller picks (or declines) the next card to cast for free during a
 * [com.wingedsheep.sdk.scripting.effects.CastAnyNumberFromCollectionWithoutPayingCostEffect]
 * loop (Kotis, the Fangkeeper; Villainous-Wealth-shaped "cast any number of spells … from
 * among them" cards).
 *
 * The executor pauses with a 0..1 `SelectCardsDecision` over the cards in [from] still in
 * exile. On resume:
 *  - **0 cards** → the controller is done; the rest stay where they are (no lingering
 *    "you may cast it later" permission — per the rulings the casts can't wait).
 *  - **1 card** → it is cast for free by re-running, through
 *    [com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter], the two-step
 *    chain `CastFromCollectionWithoutPayingCostEffect(thisCard)` then the loop effect over the
 *    remaining cards. Because the interpreter pushes an `EffectProgram` beneath the cast while
 *    the trailing loop step is still to come, a cast that pauses for targets / X / modes auto-resumes straight
 *    back into the next loop iteration.
 *
 * @property from The collection name the loop draws from.
 * @property effectContext The effect context captured when the loop paused — carries the
 *   controller, source, and pipeline collections (including [from]). Re-injected verbatim so
 *   the synthesized casts see the same context as the resolving ability (Rule: continuations
 *   carry targets).
 */
@Serializable
data class CastAnyNumberFromCollectionContinuation(
    val from: String,
    val effectContext: com.wingedsheep.engine.handlers.EffectContext,
    /** When true, each chosen card is cast paying its normal mana cost rather than for free. */
    val payManaCost: Boolean = false,
    /** Offered allowances. The next iteration deducts the single spell's reported cast. */
    val maxCasts: Int? = null,
    val maxTotalManaValue: Int? = null,
    /** "Play lands and cast spells from among them": a chosen land is played, not cast. */
    val playLands: Boolean = false,
    /** Where each spell cast by the loop goes instead of its owner's graveyard ("exile them instead"). */
    val insteadOfGraveyard: com.wingedsheep.sdk.scripting.effects.AfterResolveDestination? = null,
    /**
     * Collection the loop records every cast card under, or `null`. The record so far sits in
     * [effectContext]'s pipeline under the executor's private `castSoFarKey`; a decline publishes
     * it under this name to the next frame.
     */
    val storeCastTo: String? = null,
    /** Cards still in their owner's library may be cast from there (ripple). */
    val fromLibrary: Boolean = false,
) : AnswerContinuation


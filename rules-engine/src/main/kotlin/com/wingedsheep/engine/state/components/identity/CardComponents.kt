package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.components.battlefield.ManaSpendingGrant
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.Effect
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * Core identity of a card - links to its definition.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class CardComponent(
    val cardDefinitionId: String,
    val name: String,
    val manaCost: ManaCost,
    val typeLine: TypeLine,
    val oracleText: String = "",
    val baseStats: CreatureStats? = null,
    val baseKeywords: Set<Keyword> = emptySet(),
    val baseFlags: Set<AbilityFlag> = emptySet(),
    val colors: Set<Color> = emptySet(),
    val ownerId: EntityId? = null,
    val spellEffect: Effect? = null,
    val imageUri: String? = null,
    val backFaceImageUri: String? = null,
    /**
     * Set code of the printing this entity actually presents — the reprint the deck pinned when it
     * pinned one, otherwise the canonical printing's set. Distinct from [originalSetCode], which is
     * always the canonical set and is a *rules* characteristic ("originally printed in X"); this one
     * is presentation, and is the set whose token art the card should mint.
     *
     * It can't be read back off [cardDefinitionId]: that id deliberately keeps the oracle
     * definition's coordinates so ability lookups resolve, so a Garruk from an Innistrad Remastered
     * pool is still keyed `Garruk Relentless#ISD-181`. Null only for entities minted outside
     * `CardEntityFactory` (tokens, scenario builders).
     */
    val printingSetCode: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val attractionLights: Set<Int> = emptySet(),
    /**
     * Precomputed from the card definition: does this card have at least one intrinsic
     * activated ability that isn't a mana ability (and isn't a loyalty ability)? Used by
     * static filters such as Tsabo's Web ("each land with an activated ability that isn't
     * a mana ability"). This reflects the card's printed abilities only — abilities granted
     * by other continuous effects are not counted here.
     */
    val hasNonManaActivatedAbility: Boolean = false,
    /**
     * Precomputed from the card definition: does this card have at least one intrinsic activated
     * ability of any kind (mana, loyalty, or otherwise) activatable from the battlefield? Used by
     * `CardPredicate.HasActivatedAbility`. Unlike [hasNonManaActivatedAbility] this counts
     * mana abilities. Printed abilities only — granted abilities are not counted.
     */
    val hasActivatedAbility: Boolean = false,
    /**
     * Precomputed from the card definition: does this card have a cycling ability (plain or
     * typecycling)? Read by `CardPredicate.HasCycling` (Rooting Moloch). Printed abilities only.
     */
    val hasCycling: Boolean = false,
    /**
     * Precomputed from the card definition: does this card have a kicker ability (kicker or
     * multikicker)? Read by `CardPredicate.HasKicker` (Murasa Sproutling). Printed abilities only.
     */
    val hasKicker: Boolean = false,
    val hasDoctorsCompanion: Boolean = false,
    /**
     * The set this card was *originally printed* in (the canonical [CardDefinition.setCode], not the
     * specific printing the player owns). Read by `CardPredicate.OriginallyPrintedInSet` to model
     * "permanent with a name originally printed in [set]" (Golgothian Sylex, ARN City in a Bottle).
     * Null for tokens and any card whose definition carries no set code.
     */
    val originalSetCode: String? = null,
    /**
     * Precomputed from the card definition: does this card have an Adventure
     * ([com.wingedsheep.sdk.model.CardLayout.ADVENTURE])? A static, copyable-independent
     * characteristic of the whole card in any zone — read by `CardPredicate.HasAdventure`
     * (Frantic Firebolt tallies adventurer cards in the graveyard). False for tokens.
     */
    val hasAdventure: Boolean = false,
    /**
     * Precomputed from the card definition: is this a double-faced card (CR 712.1)? Like
     * [hasAdventure] this is a printed layout characteristic of the whole card in any zone — read by
     * `CardPredicate.IsDoubleFaced` for "If it's a double-faced card, you may transform it" (Nick
     * Fury, Agent of S.H.I.E.L.D.). False for tokens — including a token *copy* of a double-faced
     * permanent, which is a double-faced token but not a double-faced card (CR 111.1 / 707.8a), and
     * kept at the copier's own value when a non-token permanent becomes a copy (CR 707.2: layout is
     * not a copiable value).
     *
     * Distinct from [DoubleFacedComponent], which is *face-tracking state* — which side of a
     * double-faced **permanent** is currently up. This flag is the static characteristic and stays
     * true on both faces, which is why [com.wingedsheep.engine.handlers.effects.permanent.types
     * .buildCardComponentForDfcFace] carries it across a flip rather than re-deriving it from the
     * destination face (a back face's own definition has no back face of its own).
     */
    val isDoubleFaced: Boolean = false,
    /**
     * Mana value that stands in for the one [manaCost] would give. Set **only** while a *nonmodal*
     * double-faced object has its back face up: CR 712.8c (on the stack, a disturb cast) and
     * CR 712.8e (on the battlefield, after a transform) both calculate such an object's mana value
     * from the *front* face's mana cost, even though every other characteristic is the back's. The
     * back face of a transform card prints no mana cost at all, so without this it would read 0 —
     * a transformed Delver of Secrets would be mana value 0 rather than 1.
     *
     * Null everywhere else, including for a **modal** DFC: CR 712.8f gives one "only the
     * characteristics of the face that's up" with no mana-value exception, so The Sensational
     * She-Hulk keeps her own 6. Also null once the object flips back to its front face, whose own
     * cost is the answer again.
     *
     * Set through [com.wingedsheep.engine.handlers.effects.permanent.types.dfcBackFaceManaValue],
     * which is the one place the modal/nonmodal split is decided.
     */
    val manaValueOverride: Int? = null,
    /** The alternative copiable flip half, frozen with any copy exceptions on both halves. */
    val flipSide: CardComponent? = null,
    /** Numeric abilities added as copiable text, retained across flip-half selection and expiry. */
    val copyNumericKeywords: List<com.wingedsheep.sdk.scripting.KeywordAbility.Numeric> = emptyList(),
    /** Intrinsic static text on inline tokens without a registered definition. */
    val copyStaticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
    /** Rules text added by copy effects; copied and restored with the identity, not a layer-six grant. */
    val copyTriggeredAbilities: List<com.wingedsheep.sdk.scripting.TriggeredAbility> = emptyList(),
    /** An intrinsic "if this would leave the battlefield, exile it instead" ability. */
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val exileOnLeave: Boolean = false,
    /**
     * Activated abilities added by a copy exception (Gigantoplasm's "{X}: … X/X"). Copiable like
     * [copyTriggeredAbilities]; read through [ownActivatedAbilities] alongside the definition's own.
     */
    val copyActivatedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
    /** Intrinsic ward costs carried by a copy whose values have no printed card definition. */
    val copyWardCosts: List<com.wingedsheep.sdk.scripting.effects.WardCost> = emptyList(),
    /** Copiable spending-rule abilities, baked from the active printed statics on entry/unlock. */
    val manaSpendingGrants: List<ManaSpendingGrant> = emptyList(),
    /**
     * A copy exception's "its starting loyalty is N" (Jace, Mirror Mage). Copiable, so it rides
     * along when this component is copied; read in place of the definition's printed loyalty when
     * the permanent enters (`ZoneMovementUtils.applyIntrinsicEntryCountersIfNeeded`).
     */
    val startingLoyaltyOverride: Int? = null,
    val creatureOutsideBattlefield: com.wingedsheep.sdk.model.CreatureOutsideBattlefield? = null,
) : Component {
    @kotlinx.serialization.Transient
    private var cachedPrintedNames: PrintedNames? = null

    /**
     * This card's printed characteristics spelled the way projection spells them. Kept with the
     * card because it is the starting point of every projection of every state the card is in; the
     * race between two threads computing it first is harmless, both get equal immutable sets.
     */
    internal val printedNames: PrintedNames
        get() = cachedPrintedNames ?: PrintedNames(this).also { cachedPrintedNames = it }

    // Convenience accessors
    val isCreature: Boolean get() = typeLine.isCreature
    val isLand: Boolean get() = typeLine.isLand
    val isPermanent: Boolean get() = typeLine.isPermanent
    val isAura: Boolean get() = typeLine.isAura
    val isPlaneswalker: Boolean get() = CardType.PLANESWALKER in typeLine.cardTypes
    val isBattle: Boolean get() = typeLine.isBattle
    val manaValue: Int get() = manaValueOverride ?: manaCost.cmc
}

/**
 * Marks an entity as a token (not a real card).
 */
@Serializable
data object TokenComponent : Component

/**
 * Provenance record stamped on a token created by a [CreateTokenEffect] with `stampCreator = true`:
 * the entity id of the permanent that created it. Lets later abilities recognize "tokens created
 * with this [permanent]" (CR 111 — a token's creator), read by the
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.CreatedBySource] filter against the
 * effect's source. Tetravus uses it to reabsorb only the Tetravite tokens it minted.
 *
 * Also read by [com.wingedsheep.sdk.scripting.targets.EffectTarget.TokenCreator] — the token's own
 * abilities naming "the permanent that created it" (Gutter Grime's Oozes).
 *
 * @property creatorId The entity id of the permanent that created this token.
 * @property creatorGeneration The creator's object generation when it made the token, so a creator
 *   that left the battlefield (and maybe came back as a new object, CR 400.7) no longer counts.
 */
@Serializable
data class CreatedByComponent(
    val creatorId: com.wingedsheep.sdk.model.EntityId,
    val creatorGeneration: Long? = null,
) : Component

/**
 * Marks a token as **embalmed** — created by a resolving embalm ability (CR 702.128b). Stamped by
 * a `CreateTokenCopyOfTargetEffect` with `embalmed = true` and read by
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEmbalmed]. Provenance, not a copiable
 * value: a copy of an embalmed token isn't embalmed, and the mark stays on the token when it enters
 * as a copy of something else (Vizier of Many Faces).
 */
@Serializable
data object EmbalmedComponent : Component

/**
 * Tracks that an entity is a copy of another card.
 * The originalCardDefinitionId preserves what the card originally was (e.g., Clone),
 * while copiedCardDefinitionId tracks what it's currently copying.
 *
 * [originalCardComponent] is the pre-copy [CardComponent] snapshot. Permanent-level
 * copy effects (Clone, Mockingbird, "X becomes a copy of Y") populate it so the
 * card can revert to its printed identity when it leaves the battlefield (CR 400.7
 * — moving zones makes a new object with no memory of the prior copy). Stack-only
 * copies (Storm and friends) leave it null.
 */
@Serializable
data class CopyOfComponent(
    val originalCardDefinitionId: String,
    val copiedCardDefinitionId: String,
    val originalCardComponent: CardComponent? = null
) : Component

/** Whether this is a copy of a spell or card rather than a card (CR 707.10a, 707.12), on the stack or waiting to be cast. */
fun ComponentContainer.isCopyOfSpell(): Boolean =
    get<CopyOfComponent>()?.let { it.originalCardComponent == null } == true ||
        has<com.wingedsheep.engine.state.components.battlefield.PreparedSpellCopyComponent>()

/**
 * Marks a permanent whose current copy identity is temporary and must revert to its
 * pre-copy [CardComponent] at the next end-of-turn cleanup.
 *
 * Set by "becomes a copy of … until end of turn" group-copy effects (Naga Fleshcrafter's
 * renew). The pre-copy snapshot lives on the entity's [CopyOfComponent.originalCardComponent];
 * cleanup restores it and drops both this marker and the `CopyOfComponent`. Permanent copies
 * (Mirrorform, Clone) never carry this marker, so they are unaffected by cleanup.
 */
@Serializable
data object RevertCopyAtEndOfTurnComponent : Component

/**
 * Marks a permanent whose current copy identity is temporary and must revert to its pre-copy
 * [CardComponent] at the beginning of the *next end step* — one step earlier than
 * [RevertCopyAtEndOfTurnComponent] (which waits for cleanup).
 *
 * Set by "becomes a copy of … until the next end step" group-copy effects (Niko, Light of Hope:
 * "Shards you control become copies of it until the next end step"). The revert is timed to
 * coincide with the paired "return it at the beginning of the next end step" delayed trigger, so
 * the source creature comes back and the copies wear off in the same step.
 * `CleanupPhaseManager.performNextEndStepExpiry` (invoked on entry to the end step) restores the
 * snapshot from [CopyOfComponent.originalCardComponent] and drops both this marker and the
 * `CopyOfComponent`.
 */
@Serializable
data object RevertCopyAtNextEndStepComponent : Component

/**
 * Marks a permanent whose current copy identity lasts "until this creature is turned face down"
 * (`Duration.UntilTurnedFaceDown` — Vesuvan Shapeshifter). `TurnFaceDownExecutor` expires that
 * copy layer as the permanent turns face down, before it reads the turn-up data, and drops the
 * marker.
 */
@Serializable
data object RevertCopyWhenTurnedFaceDownComponent : Component

/**
 * Marks a permanent whose current copy identity lasts "until your next turn" — reverted to its
 * pre-copy [CardComponent] after the untap step of [playerId]'s next turn, the same hook every
 * other `Duration.UntilYourNextTurn` effect expires on
 * (`CleanupPhaseManager.expireUntilYourNextTurnEffects`).
 *
 * Set by "until your next turn, this becomes a copy of …" effects (Absorbing Man, Taskmaster,
 * Volrath, the Shapestealer). Unlike its end-of-turn siblings the marker has to remember *whose*
 * next turn ends it, since the window spans at least one opponent's turn.
 *
 * The revert deliberately lands before the copying permanent's own "at the beginning of your first
 * main phase" trigger would fire again, which is what lets a permanent whose only ability is the
 * copy trigger keep re-copying: the printed ability is gone while the copy is up (the copy replaced
 * the card component wholesale) and back by the time the next trigger would check.
 *
 * @property playerId The player whose next untap step ends the copy — the copy effect's controller.
 */
@Serializable
data class RevertCopyAtYourNextTurnComponent(
    val playerId: com.wingedsheep.sdk.model.EntityId
) : Component

/**
 * Marks a permanent whose current copy identity lasts only "for as long as [attachmentId] remains
 * attached to it" (Assimilation Aegis: "for as long as this Equipment remains attached to it, that
 * creature becomes a copy …"). The pre-copy snapshot lives on the entity's
 * [CopyOfComponent.originalCardComponent].
 *
 * A state-based check ([com.wingedsheep.engine.mechanics.sba.permanent.AttachedCopyExpiryCheck])
 * reverts the copy — restoring the snapshot and dropping both this marker and the
 * `CopyOfComponent` — the moment the [attachmentId] permanent is no longer attached to this entity
 * (the Equipment detached, moved to another creature, or left the battlefield) (CR 611.2b).
 */
@Serializable
data class CopyWhileAttachedComponent(
    val attachmentId: com.wingedsheep.sdk.model.EntityId
) : Component

/**
 * Marks a spell as uncounterable.
 * Applied to entities whose card definition has cantBeCountered = true,
 * or granted by permanents like Root Sliver.
 */
@Serializable
data object CantBeCounteredComponent : Component

/**
 * Marks a spell as uncopiable (CR 707.10).
 * Applied to entities whose card definition has cantBeCopied = true. Any effect that
 * would copy this spell on the stack creates no copy (e.g., Display of Power).
 */
@Serializable
data object CantBeCopiedComponent : Component

/**
 * Marker: this card was drawn (CR 121.1) during the current turn, pinned to the object it became
 * in its owner's hand — [generation] is the hand entry's `ObjectIdentity` generation. Backs
 * `StatePredicate.DrawnThisTurn` (Sylvan Library).
 *
 * Stamped by `DrawLoop` on every drawn card. A card that later leaves the hand gets a new
 * generation on its next zone entry (CR 400.7 — it is a new object), so the stamp stops matching
 * without any strip on the way out; `TurnManager.startTurn` wipes the stamps at every turn start
 * so the "this turn" window follows MTG turn boundaries.
 */
@Serializable
data class DrawnThisTurnComponent(val generation: Long) : Component

/** An actual change of status, including changes made by a resolving spell. */
@Serializable
data object TurnedFaceUpThisTurnComponent : Component

/**
 * Marker: this card entered a graveyard during the current turn, recording whether it came
 * from the battlefield.
 *
 * "Current turn" follows MTG turn boundaries — a new turn begins whenever a player starts
 * their turn (BeginningPhaseManager wipes the marker from every entity at the untap step
 * of every turn). The marker is set by `ZoneTransitionService` on every arrival in a
 * graveyard, and stripped when the card leaves the graveyard so a later arrival via a
 * different path does not carry the earlier claim.
 *
 * Backs two predicates, so the "from battlefield" refinement stays a flag on one stamp
 * rather than two markers that can drift apart:
 *  - `StatePredicate.PutIntoGraveyardThisTurn` — marker present, [fromBattlefield] ignored
 *    (FDN — Abyssal Harvester's "creature card from a graveyard that was put there this turn").
 *  - `StatePredicate.PutIntoGraveyardThisCombat` — marker present *and* [duringCombat]
 *    (WAR — Storrev, Devkarin Lich's "wasn't put there this combat", negated).
 *  - `StatePredicate.MilledThisTurn` — marker present *and* [milled] (PIP — Raul, Trouble
 *    Shooter; Tato Farmer).
 *  - `StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn` — marker present *and*
 *    [fromBattlefield] (LTR — Samwise the Stouthearted's "permanent card in your graveyard
 *    that was put there from the battlefield this turn" and Lobelia Sackville-Baggins's
 *    analogous exile target).
 *
 * @property fromBattlefield true when the graveyard arrival was a battlefield → graveyard
 *   move; false for mill, discard, a countered or resolved spell, or exile → graveyard.
 */
@Serializable
data class PutIntoGraveyardThisTurnComponent(
    val fromBattlefield: Boolean,
    val fromLibrary: Boolean = false,
    /**
     * True when this arrival was a mill (CR 701.17) — set after the move by
     * `ZoneTransitionService.trackMill`. Backs `StatePredicate.MilledThisTurn`.
     */
    val milled: Boolean = false,
    val surveilledBy: EntityId? = null,
    /**
     * True when the arrival happened during the combat phase that is still in progress (CR 506.1)
     * — set by `ZoneTransitionService.recordGraveyardArrival`, cleared by `CombatManager.endCombat`
     * when that combat phase ends. Backs `StatePredicate.PutIntoGraveyardThisCombat`.
     */
    val duringCombat: Boolean = false
) : Component

/** See [CardComponent.printedNames]. The sets are shared between projections: never cast and change them. */
internal class PrintedNames(card: CardComponent) {
    val keywords: Set<String> = LinkedHashSet<String>().apply {
        card.baseKeywords.forEach { add(it.name) }
        card.baseFlags.forEach { add(it.name) }
    }
    val colors: Set<String> = card.colors.mapTo(LinkedHashSet()) { it.name }
    val subtypes: Set<String> = card.typeLine.subtypes.mapTo(LinkedHashSet()) { it.value }

    /** [subtypes], and every creature type if the card has changeling (CR 702.73a). */
    val subtypesWithChangeling: Set<String> =
        if (Keyword.CHANGELING in card.baseKeywords) subtypes + Subtype.ALL_CREATURE_TYPES else subtypes

    /** Supertypes, card types and subtypes together. */
    val types: Set<String> = LinkedHashSet<String>().apply {
        card.typeLine.supertypes.forEach { add(it.name) }
        card.typeLine.cardTypes.forEach { add(it.name) }
        addAll(subtypes)
    }
}

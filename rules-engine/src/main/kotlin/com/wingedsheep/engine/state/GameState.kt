package com.wingedsheep.engine.state

import com.wingedsheep.sdk.scripting.effects.TargetingKind
import com.wingedsheep.engine.core.ContinuationFrame
import com.wingedsheep.engine.core.AutomaticContinuation
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.event.GlobalGrantedTriggeredAbility
import com.wingedsheep.engine.event.GrantedActivatedAbility
import com.wingedsheep.engine.event.GrantedKeywordAbility
import com.wingedsheep.engine.event.GrantedReplacementEffect
import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.event.GrantedStateTriggeredAbility
import com.wingedsheep.engine.event.GrantedTriggeredAbility
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.ZoneStaticEffectsComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.battlefield.GraveyardEntryTurnComponent
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.TimestampComponent
import com.wingedsheep.engine.state.components.battlefield.grantedKeyword
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.StickersComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.ProjectionReuse
import com.wingedsheep.engine.replacement.ReplacementEffectIdentity
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.model.GameRng
import com.wingedsheep.sdk.scripting.AbilityIdentity
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.Serializable
import com.wingedsheep.engine.state.permissions.removeMayPlayPermissionsForCard
import kotlinx.serialization.KeepGeneratedSerializer
import kotlinx.serialization.ExperimentalSerializationApi

/**
 * Immutable snapshot of the entire game state.
 *
 * The GameState is the single source of truth for the game.
 * All game operations are pure functions: (GameState, Action) -> (GameState, Events)
 */
@OptIn(ExperimentalSerializationApi::class)
@KeepGeneratedSerializer
@Serializable(with = LegacyGameStateSerializer::class)
data class GameState(
    /** Fixed at setup; false is a deterministic-order mode for fixtures and legacy replays. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val preserveGraveyardOrder: Boolean = false,

    /**
     * Fixed at setup: this game is played for ante (CR 407). Each player anted a random card of
     * their deck before the opening draw, and whoever wins becomes the owner of everything in the
     * ante — [com.wingedsheep.engine.mechanics.ante.AnteSettlement] reads the result off the
     * finished state.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val playingForAnte: Boolean = false,

    /** All entities in the game, keyed by their ID */
    val entities: Map<EntityId, ComponentContainer> = emptyMap(),

    /** Zone contents - maps zone keys to lists of entity IDs */
    val zones: Map<ZoneKey, List<EntityId>> = emptyMap(),

    /** Exile piles of departed battlefield visits, keyed by their unique entry timestamp. */
    val departedLinkedExile: Map<Long, List<EntityId>> = emptyMap(),

    /** Source-visit histories survive their source leaving or ceasing to exist. String keys keep JSON portable. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sourceObjectRecords: Map<String, SourceObjectRecord> = emptyMap(),

    /**
     * The players targeted by abilities another ability refers back to
     * ([com.wingedsheep.sdk.scripting.TriggeredAbility.linksTargetedPlayer]), keyed by the targeting
     * ability's id on the stack. Kept after it and its source are gone.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val linkedTargetPlayers: Map<EntityId, LinkedTargetPlayers> = emptyMap(),

    /** Captured stack-object control windows, inactive until that object resolves. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val resolutionControls: List<ResolutionControl> = emptyList(),

    /** Outstanding zone-return one-shot effects, independent of the source's current abilities. */
    val zoneReturns: List<ZoneReturn> = emptyList(),

    /**
     * Current turn number, counting **player turns** — every turn the game begins gets its own
     * number, including extra turns (CR 500.7) and every seat's turn in a multiplayer pod. Starts
     * at 0 and becomes 1 when the first player's turn starts, so in a four-player pod the opening
     * round is turns 1, 2, 3, 4 and the second round is 5, 6, 7, 8.
     *
     * This is deliberately *not* a round counter. `turnNumber + 1` is read across the engine as
     * "the next turn" (delayed triggers, rebound, may-play expiries) and `stamp == turnNumber` as
     * "this turn" (graveyard/exile entry stamps) — both of which are only true of a per-turn count.
     * A round counter also stops advancing entirely once the first seat is eliminated, because the
     * seat that used to mark the round boundary never takes another turn.
     */
    val turnNumber: Int = 0,

    /**
     * Display-only round counter: advances once the turn passes back around the table, so both
     * players' turns in a duel — or every seat's in a pod — share one number. Extra turns (CR 500.7)
     * stay in the current round. Nothing in the rules reads this; use [turnNumber] for that.
     * Starts at 0 and becomes 1 with the first turn, like [turnNumber].
     */
    val roundNumber: Int = 0,

    /** ID of the player whose turn it is */
    val activePlayerId: EntityId? = null,

    /** Uninterrupted battlefield visits from the start of this turn; null for a fresh imported board. */
    val controlAtTurnStart: Map<EntityId, TurnStartControl>? = null,

    /**
     * The permanents that were on the battlefield untapped (and phased in) when this turn began,
     * as rules objects — `StatePredicate.StartedTurnUntapped`. Captured with [controlAtTurnStart]
     * by [com.wingedsheep.engine.core.ControlHistory], before the untap step; null like it for a
     * fresh imported board.
     */
    val untappedAtTurnStart: Set<ObjectRef>? = null,

    /**
     * Per player, the permanents they have controlled without interruption since the beginning of
     * their upkeeps — `StatePredicate.ControlledContinuouslySince(ControlMark.YOUR_LAST_UPKEEP)`,
     * which echo's "came under your control since the beginning of your last upkeep" (CR 702.30a)
     * negates. Maintained by
     * [com.wingedsheep.engine.core.ControlHistory]; a player with no upkeep yet has no entry.
     */
    val controlAtUpkeepStart: Map<EntityId, UpkeepControl> = emptyMap(),
    /**
     * Per player, what each battlefield visit did in combat since that player's last upkeep ended —
     * `StatePredicate.CombatSinceYourLastUpkeep`. Maintained by [com.wingedsheep.engine.core.ControlHistory].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val combatSinceUpkeep: Map<EntityId, Map<EntityId, CombatDeeds>> = emptyMap(),

    /** Current phase */
    val phase: Phase = Phase.BEGINNING,

    /** Current step */
    val step: Step = Step.UNTAP,

    /** ID of the player who currently has priority */
    val priorityPlayerId: EntityId? = null,

    /** The stack (spells and abilities waiting to resolve) */
    val stack: List<EntityId> = emptyList(),

    /**
     * Current visits, independent of components. Defaults initialize fresh raw fixtures/imports
     * exactly once; copy() and serialized stamped states preserve their recorded identities.
     */
    val objectIdentities: Map<EntityId, ObjectIdentity> = initialObjectIdentities(entities, zones, stack),

    /** Monotonic allocator, independent of continuous-effect timestamps. */
    val nextObjectGeneration: Long = (objectIdentities.values.maxOfOrNull { it.generation } ?: 0) + 1,

    /** Players who have passed priority in sequence */
    val priorityPassedBy: Set<EntityId> = emptySet(),

    /** Timestamp counter for ordering effects */
    val timestamp: Long = 0,

    /** Player IDs in turn order */
    val turnOrder: List<EntityId> = emptyList(),

    /** Whether the next player in turn order is seated to the right. */
    val turnOrderReversed: Boolean = false,

    /** ID of the player who won (null if game ongoing) */
    val winnerId: EntityId? = null,

    /** Whether the game has ended */
    val gameOver: Boolean = false,

    /** Active floating effects (temporary effects from spells like Giant Growth) */
    val floatingEffects: List<ActiveFloatingEffect> = emptyList(),

    /** Delayed triggers waiting to fire at specific steps */
    val delayedTriggers: List<DelayedTriggeredAbility> = emptyList(),

    /** Triggered abilities granted to entities temporarily (e.g., Commando Raid) */
    val grantedTriggeredAbilities: List<GrantedTriggeredAbility> = emptyList(),

    /** State-triggered abilities (CR 603.8) granted to entities (e.g., Olivia, Crimson Bride) */
    val grantedStateTriggeredAbilities: List<GrantedStateTriggeredAbility> = emptyList(),

    /** Activated abilities granted to entities temporarily (e.g., Run Wild) */
    val grantedActivatedAbilities: List<GrantedActivatedAbility> = emptyList(),

    /** Repeatable special actions created by resolved effects, retaining captured references. */
    val playerActionPermissions: List<com.wingedsheep.engine.event.PlayerActionPermission> = emptyList(),

    /** Static abilities granted to entities temporarily (e.g., Full Steam Ahead) */
    val grantedStaticAbilities: List<GrantedStaticAbility> = emptyList(),

    /** Replacement effects granted to entities temporarily (e.g., Forgotten Cellar's "exile instead of graveyard this turn") */
    val grantedReplacementEffects: List<GrantedReplacementEffect> = emptyList(),

    /**
     * The optional replacements ("you may … instead") the action being processed has asked about
     * and the answers given — see [com.wingedsheep.engine.replacement.OptionalReplacements]. Empty
     * between actions.
     */
    val replacementChoices: com.wingedsheep.engine.replacement.ReplacementChoices =
        com.wingedsheep.engine.replacement.ReplacementChoices.NONE,

    /** Cast-keyword abilities granted to card entities temporarily (e.g., Songcrafter Mage grants Harmonize) */
    val grantedKeywordAbilities: List<GrantedKeywordAbility> = emptyList(),

    /** Global triggered abilities not attached to any permanent (e.g., False Cure) */
    val globalGrantedTriggeredAbilities: List<GlobalGrantedTriggeredAbility> = emptyList(),

    /** Continuation stack for resuming after player decisions */
    val continuationStack: List<ContinuationFrame> = emptyList(),

    /**
     * Triggered abilities that have triggered but are not on the stack yet (CR 603.3): they wait
     * until the next time a player would receive priority. Only [com.wingedsheep.engine.core.Settler]
     * drains this. It detects triggers once per action at the engine boundary, parks them
     * here while a decision is pending, and puts them on the stack when the game settles. Nothing
     * else detects triggers from events, so no trigger is detected twice. State triggers (CR 603.8)
     * also join between the instructions of a resolution, from
     * [com.wingedsheep.engine.event.StateTriggerPoller].
     */
    val pendingTriggers: List<com.wingedsheep.engine.event.PendingTrigger> = emptyList(),

    /**
     * The rest of the wave the settle boundary was putting on the stack when one of its triggers
     * stopped for a choice (targets, modes). They have already been ordered (CR 603.3b) and go on
     * the stack, in this order, as soon as the choice is answered — before anything in
     * [pendingTriggers]. Kept apart from [pendingTriggers] because an ability that triggers while
     * the choice is answered (ward, on becoming a target) belongs to the next wave, not this one.
     * Only [com.wingedsheep.engine.core.Settler] and the trigger placement it drives write this.
     */
    val triggersBeingPlaced: List<com.wingedsheep.engine.event.PendingTrigger> = emptyList(),

    /** Number of spells cast this turn (by all players), used for Storm count */
    val spellsCastThisTurn: Int = 0,

    /** Per-player spell count this turn, used for Damping Sphere-style tax effects */
    val playerSpellsCastThisTurn: Map<EntityId, Int> = emptyMap(),

    /** Final results in order, excluding ignored dice. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val dieResultsThisTurn: Map<EntityId, List<Int>> = emptyMap(),

    /** Symbolic rolls count for die ordinals but can never match a numeric result. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val planarRollsThisTurn: Map<EntityId, Int> = emptyMap(),
    /** Once-per-turn die adjustments are used by the permanent, including after a control change. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val usedDieModifiers: Set<ObjectRef> = emptySet(),

    /** Face-down supplementary decks, top first. Cards get entity ids as they are opened. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val attractionDecks: Map<EntityId, List<com.wingedsheep.sdk.model.CardEntry>> = emptyMap(),
    /** The Attractions each player has visited: one visited twice in a turn is still one Attraction. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val attractionsVisitedThisTurn: Map<EntityId, Set<ObjectRef>> = emptyMap(),
    /** Resolution keys, not source ids. The same source can resolve more than once. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val guessesOrPilesThisTurn: Set<String> = emptySet(),

    /** Each source and target is a battlefield object. Neither history follows a blink. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val phasingHistory: List<Pair<ObjectRef, ObjectRef>> = emptyList(),

    /** Per-player spell records cast this turn, for conditional evasion and "first of type" triggers */
    val spellsCastThisTurnByPlayer: Map<EntityId, List<CastSpellRecord>> = emptyMap(),

    /**
     * The game's **day/night** designation (CR 731, "Day and Night"). `null` models the CR 731.1
     * "neither day nor night" state the game starts in; once it has become day or night it is always
     * exactly one of the two thereafter. All writes go through
     * [com.wingedsheep.engine.mechanics.daynight.DayNightService] (the single writer, mirroring
     * `SpeedService`), which also cascades the daybound/nightbound transforms (CR 702.145b/c/e/f) that
     * "become day"/"become night" entails. Read directly by the `IsDay`/`IsNight` conditions and by
     * the untap-step turn-based action (CR 502.2 / 731.2).
     */
    val dayNight: com.wingedsheep.sdk.core.DayNight? = null,

    /**
     * The player who is **the monarch** (CR 725), or `null` while the game has none — there is no
     * monarch until an effect makes one (CR 725.1), and CR 725.4 can leave the game without one.
     * A single field rather than a per-player marker because only one player can be the monarch at a
     * time (CR 725.3). All writes go through [com.wingedsheep.engine.mechanics.monarch.MonarchService].
     */
    val monarch: EntityId? = null,
    /** Designations as the current turn began, unchanged by later transfers. */
    val monarchAtTurnStart: EntityId? = null,
    val initiativeAtTurnStart: EntityId? = null,
    val barredFromMonarchThisTurn: Set<EntityId> = emptySet(),
    val notedExileManaValues: Map<EntityId, Int> = emptyMap(),

    /**
     * The player who has **the initiative** (CR 726), or `null` while nobody has taken it yet (CR
     * 726.1). Like [monarch], a single field because only one player can have it at a time (CR
     * 726.3); the two designations are independent and can sit with different players or the same
     * one. All writes go through [com.wingedsheep.engine.mechanics.initiative.InitiativeService].
     */
    val initiative: EntityId? = null,

    /**
     * Entity id of the **previous turn's active player**, snapshotted by
     * [com.wingedsheep.engine.core.TurnManager.startTurn] the instant a new turn begins — before the
     * per-turn spell counters are zeroed. `null` on the game's first turn (there is no previous turn).
     * Read together with [previousTurnActiveTeamSpellCounts] by the untap-step day/night check
     * (CR 502.2 / 731.2), which must know how many spells the active player—or each player on the
     * active team in a shared-team-turns game—cast during that turn even though the counters for the
     * new turn have already reset.
     */
    val previousTurnActivePlayerId: EntityId? = null,

    /**
     * Per-player spell counts for the previous turn's active side, snapshotted in
     * [com.wingedsheep.engine.core.TurnManager.startTurn] before the counters reset. This is a
     * singleton map in ordinary games and contains every member of the previous active team when
     * the format uses shared team turns. The untap-step day/night action becomes night if none of
     * those players cast a spell, and becomes day if any one of them cast two or more.
     */
    val previousTurnActiveTeamSpellCounts: Map<EntityId, Int> = emptyMap(),

    /**
     * Every player's spell count for the previous turn — the spells each of them cast during that
     * turn, whoever was active — snapshotted in [com.wingedsheep.engine.core.TurnManager.startTurn]
     * beside [previousTurnActiveTeamSpellCounts]. A player who cast nothing may be absent (read as 0).
     * Backs `DynamicAmount.SpellsCastLastTurn`: the original werewolves' "if no spells were cast last
     * turn" counts an opponent's instants too, which the day/night check (active side only) must not.
     */
    val previousTurnSpellCountsByPlayer: Map<EntityId, Int> = emptyMap(),

    /** Pending spell copies — copy the next instant/sorcery spell cast by a player (e.g., Howl of the Horde) */
    val pendingSpellCopies: List<PendingSpellCopy> = emptyList(),

    /** Pending "the next spell you cast this turn gets <rider>" grants (Mistrise Village, Savage Summoning) */
    val pendingNextSpellRiders: List<PendingNextSpellRider> = emptyList(),
    val pendingNextSpellAffinities: List<PendingNextSpellAffinity> = emptyList(),

    /**
     * Pending "the next matching spell you cast this turn has [keyword]" riders (Archway of
     * Innovation's improvise). Read by
     * [com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver] and consumed by the next
     * matching cast.
     */
    val pendingNextSpellKeywords: List<PendingNextSpellKeyword> = emptyList(),

    /**
     * Pending "the next matching spell you cast this turn can be cast without paying its mana cost"
     * riders (World War Hulk I). Read by
     * [com.wingedsheep.engine.mechanics.mana.CostCalculator.hasFreeCastPermission] and consumed by
     * the next matching cast, whether or not the free cast was taken.
     */
    val pendingFreeCastSpells: List<PendingFreeCastSpell> = emptyList(),

    /**
     * Pending "the next time you cast a matching spell this turn, put that card into your hand
     * instead of into your graveyard as it resolves" riders (Soulfire Grand Master). Consumed by the
     * next matching cast, which is stamped with an `AfterResolveDestinationComponent`.
     */
    val pendingNextSpellResolveDestinations: List<PendingNextSpellResolveDestination> = emptyList(),

    /**
     * Pending "for one spell this turn, you may spend mana as though it were mana of any type"
     * riders (North Star). Read as a may-spend-any-type grant by the cast enumerators and spent by
     * [com.wingedsheep.engine.handlers.actions.spell.CastCostPayer] on the first matching spell
     * whose payment needs it.
     */
    val pendingAnyManaTypeSpells: List<PendingOneSpellAnyManaType> = emptyList(),

    /**
     * Duration-bounded "spells you cast [this turn | until your next turn] that match … cost {N}
     * less" discounts (the Scion cycle; Ral, Leyline Prodigy). Unlike [pendingNextSpellAffinities]
     * these are not consumed by the spell they discount — they apply to every matching spell until
     * their [SpellCostModifier.duration] ends — except a [SpellCostModifier.nextSpellOnly] entry
     * ("the next spell you cast this turn costs {N} less"), which the next matching cast spends.
     * Serialized under its pre-duration name so recorded
     * states keep decoding.
     */
    @kotlinx.serialization.SerialName("turnSpellCostReductions")
    val spellCostModifiers: List<SpellCostModifier> = emptyList(),

    /** Whether a spell was warped this turn (for Void condition: "a spell was warped this turn") */
    val spellWarpedThisTurn: Boolean = false,

    /**
     * Whether damage can't be prevented for the rest of this turn (CR 615.12 — prevention shields
     * aren't reduced and prevent nothing). Set by the
     * [com.wingedsheep.sdk.scripting.effects.DamageCantBePreventedThisTurnEffect] one-shot (Fear,
     * Fire, Foes!) and read by [com.wingedsheep.engine.handlers.effects.DamageUtils.isDamagePreventionDisabled].
     * Reset to false at every turn boundary.
     */
    val damageCantBePreventedThisTurn: Boolean = false,
    /** Space sculptor (CR 702.158b) follows the permanent through changes of controller and type. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sectors: Map<EntityId, SectorDesignation> = emptyMap(),
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val restrictBlockingToSectorThisTurn: Boolean = false,
    /**
     * The kinds of targeting ruled out for players and permanents, each with the last turn it covers
     * ([com.wingedsheep.sdk.scripting.effects.ProhibitTargetingEffect]). Pruned as each turn begins.
     */
    val untargetableThroughTurn: Map<TargetingKind, Int> = emptyMap(),

    /**
     * Whether this turn's untap step is skipped for the whole active team — the "skip the untap step
     * of that turn" rider of an extra turn (Savor the Moment), set by `TurnManager` as that turn
     * begins, before its untap step. Read by `skipsUntapStep` as a standing skip for this turn only:
     * a pending "skip your next untap step" applying too is the player's choice (CR 616.1), and a
     * kept one waits for the next untap step that isn't skipped (CR 614.10a). Reset to false at
     * every turn boundary.
     */
    val untapStepSkippedThisTurn: Boolean = false,

    /**
     * Whether the current turn began as an extra turn (CR 500.7). Set by `TurnManager` as a turn
     * that spends one of the active player's pending extra turns begins, and reset to false at
     * every turn boundary. Read by [com.wingedsheep.sdk.scripting.conditions.IsExtraTurn].
     */
    val isExtraTurn: Boolean = false,

    /** During extra turns, the seat after which regular turns resume, even if the order reverses. */
    val lastRegularTurnPlayerId: EntityId? = null,

    /**
     * Turn numbers during which **no player** may activate a power-up ability (CR 702.193). Written
     * by [com.wingedsheep.engine.handlers.effects.player.TakeExtraTurnExecutor] when the resolving
     * [com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect] carries
     * `powerUpAbilitiesCantBeActivated` — Kang the Conqueror's "Take an extra turn after this one.
     * During that turn, power-up abilities can't be activated."
     *
     * The stamp is `turnNumber + 1`, the number of the next turn to actually *begin*: [turnNumber]
     * counts turns that begin, and a turn skipped via
     * [com.wingedsheep.engine.state.components.player.SkipNextTurnComponent] never reaches
     * `TurnManager.startTurn`, so the skips that model the extra turn consume no numbers. That is
     * the extra turn **in a two-player game**. With three or more players it may not be:
     * `TurnManager.endTurn` consumes at most one pending skip per turn boundary, so a second
     * skipped opponent takes `turnNumber + 1` anyway and the lockout lands on their ordinary turn.
     * The limitation is in the pre-existing skip-based extra-turn model, not here.
     *
     * Recorded against the turn rather than against a player or the source permanent because the
     * prohibition is global, applies on a turn that has not started yet (so it must *not* bind for
     * the rest of the current turn), and survives the source leaving the battlefield. A set, so two
     * riders in the same turn are idempotent; entries earlier than the current turn are pruned at
     * each turn boundary. Read through
     * [com.wingedsheep.engine.legalactions.utils.CastPermissionUtils.isPowerUpActivationRestricted].
     */
    val powerUpRestrictedTurns: Set<Int> = emptySet(),

    /** Whether a nonland permanent left the battlefield this turn (for the Void ability word). */
    val nonlandPermanentLeftBattlefieldThisTurn: Boolean = false,

    /**
     * Active temporary counter-placement *modifiers* — the duration-scoped, controller-scoped
     * analogue of a battlefield [com.wingedsheep.sdk.scripting.ModifyCounterPlacement] replacement
     * (Hardened Scales). Installed by
     * [com.wingedsheep.sdk.scripting.effects.GrantCounterPlacementModifierEffect] (e.g. Prairie
     * Dog's "{4}{W}: Until end of turn, if you would put one or more +1/+1 counters on a creature
     * you control, put that many plus one instead"). Consulted from the single counter-placement
     * chokepoint
     * ([com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils.applyCounterPlacementModifiers])
     * and expired per-entry by `CleanupPhaseManager.cleanupEndOfTurn` (and re-cleared at each turn
     * boundary as a safety net). See [ActiveCounterPlacementModifier].
     */
    val activeCounterPlacementModifiers: List<ActiveCounterPlacementModifier> = emptyList(),

    /**
     * Number of permanents sacrificed this turn by all players (not controller-scoped),
     * for cost reductions like The Balrog, Durin's Bane ("costs {1} less for each permanent
     * sacrificed this turn"). Incremented by the central sacrifice hook
     * (`ZoneTransitionService.trackPermanentSacrifice`) and reset to 0 each turn.
     */
    val permanentsSacrificedThisTurn: Int = 0,

    /**
     * Permanents currently being sacrificed (CR 701.21), recorded by the central sacrifice hook
     * (`ZoneTransitionService.trackPermanentSacrifice`) just before they are moved to the graveyard.
     * `ZoneTransitionService.moveToZone` reads this set to stamp [com.wingedsheep.engine.core.
     * ZoneChangeEvent.wasSacrificed] (and removes each id as it processes it), so leaves/dies
     * triggers can distinguish a sacrifice from any other death (e.g. Urza's Miter — "if it wasn't
     * sacrificed") without every one of the dozen sacrifice call sites passing an explicit flag.
     * Transient: it only holds ids between the sacrifice hook and the matching zone move.
     */
    val pendingSacrificeIds: Set<EntityId> = emptySet(),

    /** One entry per paid enlist instance; object identity keeps departed visits distinct. Cleared at end of combat. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val enlistmentsThisCombat: List<ObjectRef> = emptyList(),

    /** One object reference per regeneration replacement actually applied, including departed objects. */
    val regenerationsThisTurn: List<ObjectRef> = emptyList(),

    /**
     * Cards currently being discarded *by a spell or ability*, mapped to that spell/ability's
     * controller. Recorded by the discard sites (`ZoneTransitionService.discardCards` and the
     * `MoveType.Discard` pipeline step) just before the cards move, and consumed by
     * `ZoneMovementUtils.checkZoneChangeRedirect` so a replacement can key off *why* the card is
     * going to the graveyard — Wilt-Leaf Liege's "if a spell or ability an opponent controls causes
     * you to discard this card". `moveToZone` removes each id as it processes it.
     *
     * A discard with no entry here has no spell/ability cause: discarding down to hand size in the
     * cleanup step (CR 514.1, a turn-based action) and discards made to pay a cost. Same transient
     * lifetime and motivation as [pendingSacrificeIds] — it saves every discard call site from
     * threading an explicit cause through the zone-move signature.
     */
    val pendingDiscardCauseControllers: Map<EntityId, EntityId> = emptyMap(),

    /**
     * Cards currently being discarded to pay a cycling or typecycling cost — being *cycled*
     * (CR 702.29c, 702.29f). Stamped by `ZoneTransitionService.discardCards(asCyclingCost = true)`
     * just before the move and consumed by `moveToZone` like [pendingDiscardCauseControllers], so
     * `ZoneChangeCause.NotCycled` can tell the cycled card apart from every other graveyard move
     * (Abandoned Sarcophagus). Transient: it never outlives the single zone move.
     */
    val pendingCyclingDiscardIds: Set<EntityId> = emptySet(),

    /**
     * Players (by entity id) who have committed a crime this turn (CR 700-level Outlaws of Thunder
     * Junction rule). Populated wherever a [com.wingedsheep.engine.core.CommitCrimeEvent] is emitted
     * (spell cast, activated ability, triggered ability), and cleared at every turn boundary. Read by
     * the `PlayerCommittedCrimeThisTurn` condition (e.g. Seize the Secrets' cost reduction).
     */
    val playersWhoCommittedCrimeThisTurn: Set<EntityId> = emptySet(),

    /** First-use discounts count the action even if no discount was active when it was taken. */
    val specialActionsThisTurn: Map<com.wingedsheep.sdk.scripting.SpecialActionKind, Set<EntityId>> = emptyMap(),
    /**
     * Players (by entity id) who were dealt noncombat damage this turn — more than zero damage
     * after prevention, from any source. Populated in `DamageUtils.dealDamageToTarget` and cleared
     * at every turn boundary. Backs `TurnTracker.DEALT_NONCOMBAT_DAMAGE`.
     */
    val playersDealtNoncombatDamageThisTurn: Set<EntityId> = emptySet(),
    /**
     * [playersDealtNoncombatDamageThisTurn] as it stood when the previous turn ended, rolled over by
     * `TurnManager.startTurn`. "Last turn" is the previous turn in the game, not the reader's own
     * last turn. Backs `TurnTracker.DEALT_NONCOMBAT_DAMAGE_LAST_TURN` (Command the Stage).
     */
    val playersDealtNoncombatDamageLastTurn: Set<EntityId> = emptySet(),
    /**
     * Players (by entity id) who controlled a creature or planeswalker that was dealt excess damage
     * (CR 120.4a) this turn, keyed on the recipient's controller as the damage was dealt. Populated
     * by `DamageUtils.trackExcessDamageToPermanent` and cleared at every turn boundary. Backs
     * `TurnTracker.PERMANENT_DEALT_EXCESS_DAMAGE`.
     */
    val playersWithPermanentDealtExcessDamageThisTurn: Set<EntityId> = emptySet(),
    /**
     * Players (by entity id) who lost life during the previous turn, whoever's turn it was.
     * Snapshotted from each player's `LifeLostThisTurnComponent` by
     * `CleanupPhaseManager.cleanupEndOfTurn` just before that marker is cleared. Backs
     * `TurnTracker.LIFE_LOST_LAST_TURN` (Feast on the Fallen).
     */
    val playersWhoLostLifeLastTurn: Set<EntityId> = emptySet(),
    /**
     * Players (by entity id) who have been dealt combat damage since their own last turn ended.
     * Populated at the combat-damage-to-a-player sites in `CombatDamageManager`; a player leaves
     * the set only when their own turn ends (`TurnManager.startTurn` drops the outgoing turn's
     * active player, or the whole team on a shared team turn). Backs
     * `TurnTracker.DEALT_COMBAT_DAMAGE_SINCE_YOUR_LAST_TURN` (Marchesa, Resolute Monarch).
     */
    val playersDealtCombatDamageSinceTheirLastTurn: Set<EntityId> = emptySet(),

    /**
     * Colors of the spell most recently cast this turn (by any player), or null if no spell has
     * been cast yet this turn. Used by Mana Maze's "can't cast a spell that shares a color with
     * the spell most recently cast this turn" restriction. Cleared at the start of each turn.
     */
    val lastCastSpellColors: Set<Color>? = null,

    /**
     * Per-player entity id of the card most recently drawn this turn (CR 121 draws), or
     * absent if that player has not drawn a card this turn. Updated at every
     * [com.wingedsheep.engine.core.CardsDrawnEvent] emit site during a turn (the *last*
     * id in a multi-card batch wins, per Scryfall ruling) and cleared at every turn
     * boundary. Read by the `DiscardLastDrawnThisTurn` ability cost (Jandor's Ring).
     */
    val lastCardDrawnThisTurnByPlayer: Map<EntityId, EntityId> = emptyMap(),

    /**
     * Per-player snapshot of [com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent]'s
     * count captured at the start of that player's most recent draw step (set by
     * [com.wingedsheep.engine.core.DrawPhaseManager.performDrawStep]). Used to identify the
     * *first* card a player draws in their own draw step (CR 504.1) — the card exempted by the
     * "except the first card they draw in each of their draw steps" clause (Orcish Bowmasters)
     * and the only one "whenever you draw your first card during each of your draw steps" sees
     * (Wiretapping). A draw in this draw step is that card iff the player's cards-drawn-this-turn
     * count just before it equals this snapshot. Cleared at every turn boundary.
     */
    val drawStepStartDrawCountByPlayer: Map<EntityId, Int> = emptyMap(),

    /**
     * Last-known information of spells that left the stack without resolving — countered, bounced,
     * exiled — as each object last existed on the stack (CR 608.2h), captured by [removeFromStack].
     * An effect that still refers to such a spell reads it through [spellOrLastKnown]: "copy that
     * spell" makes its copy even after the spell was countered (Jin-Gitaxias, Progress Tyrant's
     * ruling). Cleared at every turn boundary; the stack is empty by then, so nothing can still
     * refer to one of these spells.
     */
    val departedSpells: Map<EntityId, DepartedSpell> = emptyMap(),

    /** Older departures of recast cards this turn, reachable only by the original stack object. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val priorDepartedSpells: Map<Long, DepartedSpell> = emptyMap(),

    /**
     * Spells a delayed trigger copies for the rest of the game (epic). Each snapshot has a
     * private id, independent of the card and its subsequent zone changes. It never occupies
     * a zone or a stack slot. Like [departedSpells], it is read only through [spellOrLastKnown].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val spellCopyTemplates: Map<EntityId, ComponentContainer> = emptyMap(),

    /**
     * Last-known information of abilities countered on the stack, the ability counterpart of
     * [departedSpells]: "copy that spell or ability" still copies a countered loyalty ability
     * (Repeated Reverberation's ruling). Read through [departedAbility]; cleared at every turn
     * boundary.
     */
    val departedAbilities: Map<EntityId, DepartedAbility> = emptyMap(),

    /**
     * Game-mode configuration the engine reads for format-dependent behaviour (commander damage
     * threshold, command-zone redirect, etc.). Defaults to [Format.Standard] so existing
     * persisted states / tests need no migration.
     */
    val format: Format = Format.Standard,

    /**
     * Which opponents a creature may attack in this game (CR 802 / 803). Chosen in the lobby for
     * Free-for-All games (CR 806.2b requires exactly one of the three). Defaults to
     * [AttackMode.MULTIPLE] so two-player games and existing callers are unaffected — in a
     * two-player game all three modes behave identically.
     */
    val attackMode: com.wingedsheep.sdk.core.AttackMode = com.wingedsheep.sdk.core.AttackMode.MULTIPLE,

    /**
     * Cumulative combat damage dealt by each commander to each player, keyed by
     * `(commanderEntityId, defendingPlayerId)`. Populated by `CombatDamageManager` at the
     * `DamageDealtEvent` emission sites for combat damage to a player. Read by the
     * `CommanderDamageLossCheck` SBA against [Format.commanderDamageThreshold].
     */
    val commanderDamage: List<CommanderDamageEntry> = emptyList(),

    /**
     * "You may play this card" permissions for cards in exile or other non-hand zones.
     * Lifecycle is owned by GameState (not the card) so granting permanents leaving play
     * does not invalidate a permission whose condition is still satisfied (Possibility
     * Technician). See [com.wingedsheep.engine.state.permissions.MayPlayPermission] for
     * field semantics.
     */
    val mayPlayPermissions: List<com.wingedsheep.engine.state.permissions.MayPlayPermission> = emptyList(),

    /**
     * Deterministic RNG state for every random game event (shuffles, coin flips, "at random"
     * choices). Threaded purely: a draw returns a value plus the advanced generator, which the
     * caller writes back via [nextRandom]. Two games seeded identically and fed the same actions
     * therefore reproduce byte-identically — see [GameRng]. Defaults to a fixed seed so existing
     * tests/persisted states are unaffected; [com.wingedsheep.engine.core.GameInitializer] reseeds
     * it from [com.wingedsheep.engine.core.GameConfig.seed] (or fresh entropy) at game start.
     */
    val rng: GameRng = GameRng(0L),

    /**
     * Monotonic counter backing deterministic entity-id minting via [newEntity]. Kept in state (not
     * a process-global) so id generation is a pure function of the game — a prerequisite for
     * byte-identical replays/parity. Live IDs look like `e0`, `e1`, … See [EntityId].
     */
    val nextEntityId: Long = 0L,

    /**
     * Game-local correlation IDs for decisions, continuations, delayed triggers, and combat bands.
     * Independent of entity allocation and gameplay RNG; persisted so restore and replay resume
     * the same sequence. Older snapshots omit this field and start the new sequence at zero;
     * their existing UUID routing IDs remain valid and cannot collide with the `r` namespace.
     */
    val nextRoutingId: Long = 0L,

    /**
     * Per-player persistent "yield" preferences keyed by [com.wingedsheep.sdk.scripting.AbilityIdentity]
     * (MTGO right-click yields — see `backlog/archived/stack-collapse-and-batch-decisions.md` §C). Lives on
     * [GameState] (not the server session) so it survives serialization, replays deterministically,
     * and is naturally per-player-maskable. The `untilEndOfTurn` slice is cleared at every cleanup
     * step (CR 514); `wholeGame` / `autoAnswer` persist for the whole game. Read by
     * [com.wingedsheep.gameserver.priority.AutoPassManager] (auto-pass) and the may-question paths
     * (auto-answer). Empty entries are pruned, so an absent key means "no yields".
     */
    val yieldsByPlayer: Map<EntityId, PlayerYields> = emptyMap(),

    /**
     * Players who put their own simultaneous triggered abilities on the stack in an order they
     * choose (CR 603.3b), instead of the order the abilities triggered in. A client preference
     * ("order my triggers automatically", on by default), so an absent player keeps the automatic
     * order and is never asked. Read by [com.wingedsheep.engine.mechanics.TriggerOrdering].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val manualTriggerOrdering: Set<EntityId> = emptySet(),

    /**
     * Active replacement-effect chain (CR 614.5 — each effect applies at most once).
     *
     * Set by the [com.wingedsheep.engine.replacement.ReplacementEffectProcessor] when a [com.wingedsheep.engine.handlers.effects.drawing.DrawReplacementDispatcher.DispatchResult.Replaced]
     * outcome is produced, and cleared after the replacement effect finishes executing.
     * Prevents already-applied effects from re-triggering when a replacement effect
     * (e.g. Phial of Galadriel's "draw two cards instead") contains sub-effects that
     * would be independently checked against the processor.
     */
    val activeReplacementChain: Set<ReplacementEffectIdentity>? = null,

    /**
     * Results of prevention effects that are still owed — Purity's "You gain life equal to the
     * damage prevented this way", Vigor's counters, Hostility's tokens. The prevention itself
     * happens inside the damage arithmetic, which can't run an [com.wingedsheep.sdk.scripting.effects.Effect];
     * it queues the result here instead, and
     * [com.wingedsheep.engine.replacement.ReplacementRiders.drain] runs it as soon as the effect that
     * dealt the damage finishes, or at the settle boundary for combat damage. Either way it runs
     * before state-based actions and before trigger detection, and it never uses the stack.
     */
    val pendingReplacementRiders: List<com.wingedsheep.engine.replacement.PendingReplacementRider> = emptyList(),

    /** Choices replayed while resolving one simultaneous damage event, cleared when it completes. */
    val damageReplacementChoices: List<String> = emptyList(),

    /** Original face-down components retained only while a damage replacement choice is pending. */
    val damageReplacementRevealOriginals: Map<EntityId, ComponentContainer> = emptyMap(),
    val damageReplacementRevealTimestamp: Long? = null,


    /**
     * The controller's orderings of granted entry copies (CR 616.1, two Mystic Reflections) for
     * entrants inserted with no pause before their entry — tokens, played lands, effect moves. An
     * entrant placed before its controller was asked records itself as unasked; the nearest replay
     * seam (an effect, a resumed answer, a land play) discards that work, asks, and replays it with
     * the answer here. See [com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val entryCopyOrders: com.wingedsheep.engine.handlers.effects.copy.EntryCopyOrders? = null,

    /**
     * A resolved "restart the game" (CR 728) waiting for its resolution to finish; the settle
     * boundary carries it out through [com.wingedsheep.engine.core.GameRestarter].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val pendingRestart: com.wingedsheep.engine.core.GameRestartRequest? = null,

    /**
     * The rest of the instructions of the ability that restarted the game, followed just before the
     * new game's first untap step (CR 728.4) by
     * [com.wingedsheep.engine.handlers.MulliganHandler.beginFirstTurn].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val restartFollowUp: com.wingedsheep.engine.core.TurnStartFollowUp? = null,

    /**
     * A resolved "play a Magic subgame" (CR 729). Recorded while the creating spell resolves, the
     * settle boundary then starts the subgame through [com.wingedsheep.engine.core.Subgames]; the
     * discontinued main game keeps it until the subgame is over, to finish the spell's text.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val pendingSubgame: com.wingedsheep.engine.core.SubgameRequest? = null,

    /**
     * Set only on a subgame (CR 729): the main game, discontinued exactly as it was when the
     * subgame began, which resumes when the subgame ends (CR 729.1a). Nothing in the subgame reads
     * it — no effect or definition of one game has meaning in the other (CR 729.1b).
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val mainGame: GameState? = null,

    /** Revealed sticker sheet collector numbers in each player's chosen order. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val stickerSheets: Map<EntityId, List<Int>> = emptyMap(),

    /** Absent in ordinary games. Hidden supplementary decks never enter a player's library. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val variants: VariantDecks? = null,
) {
    /**
     * Cached projection of the game state with all continuous effects (Rule 613) applied.
     * Evaluated exactly once per immutable GameState instance.
     * Not serialized — body properties are excluded from kotlinx.serialization.
     */
    val projectedState: ProjectedState
        get() = cachedProjection ?: synchronized(this) {
            cachedProjection ?: ProjectionReuse.projectionOf(this).also { cachedProjection = it }
        }

    // Sticker grants are derived from the current public objects. In particular a sticker can
    // be granted by an Equipment that moved without either object changing zones.
    @kotlinx.serialization.Transient @Volatile private var cachedStickers: com.wingedsheep.engine.mechanics.StickerGrants? = null
    internal val stickerGrants: com.wingedsheep.engine.mechanics.StickerGrants
        get() = if (stickerSheets.isEmpty()) com.wingedsheep.engine.mechanics.StickerGrants.EMPTY
            else cachedStickers ?: com.wingedsheep.engine.mechanics.StickerGrants.collect(this).also { cachedStickers = it }

    val activeActivatedGrants: List<GrantedActivatedAbility>
        get() = if (stickerSheets.isEmpty() || stickerGrants.activated.isEmpty()) grantedActivatedAbilities
            else grantedActivatedAbilities + stickerGrants.activated

    // The caches in this class are plain fields rather than `by lazy`: most states are intermediate
    // and never asked, and four lazies cost each of them more than the caches they'd hold.
    @kotlinx.serialization.Transient
    @Volatile
    private var cachedProjection: ProjectedState? = null

    /** What [com.wingedsheep.engine.mechanics.mana.ManaSolver.findAvailableManaSources] has found in this state. */
    @kotlinx.serialization.Transient
    @Volatile
    internal var knownManaSources: com.wingedsheep.engine.mechanics.mana.KnownManaSources? = null

    @kotlinx.serialization.Transient
    @Volatile
    private var cachedGlobalTextChanges: List<com.wingedsheep.engine.state.components.identity.TextReplacement>? = null

    /**
     * The text changes that reach every spell and permanent, computed at most once per state — see
     * [com.wingedsheep.engine.state.components.identity.TextChanges.global]. Asked for once per
     * permanent by the passes that walk the battlefield, and empty in virtually every game.
     */
    val globalTextChanges: List<com.wingedsheep.engine.state.components.identity.TextReplacement>
        get() = cachedGlobalTextChanges
            ?: com.wingedsheep.engine.state.components.identity.TextChanges.global(this).also { cachedGlobalTextChanges = it }

    /**
     * Every triggered ability that has triggered but isn't on the stack yet (CR 603.3), in the
     * order they'll get there: the rest of the wave being placed, then the next wave.
     */
    val waitingTriggers: List<com.wingedsheep.engine.event.PendingTrigger>
        get() = if (triggersBeingPlaced.isEmpty()) pendingTriggers else triggersBeingPlaced + pendingTriggers

    val faceUpVariants: List<EntityId>
        get() = variants?.faceUp.orEmpty()

    /** Ability sources only. Targets, costs and permanent counts still use getBattlefield(). */
    fun abilitySources(): List<EntityId> =
        if (variants == null) getBattlefield() else getBattlefield() + faceUpVariants


    // =========================================================================
    // Entity Operations
    // =========================================================================

    /**
     * Whether [id] is available for a tap cost (including convoke, crew and mana payments).
     * Summoning sickness is a separate check on tap symbols only. A restriction on becoming
     * tapped leaves the object untapped for every other purpose, including attacking.
     */
    fun canTapForCost(id: EntityId, container: ComponentContainer? = getEntity(id)): Boolean =
        container != null && !container.has<TappedComponent>() &&
            !projectedState.hasKeyword(id, AbilityFlag.CANT_TAP_EXCEPT_TO_ATTACK)

    /** A payment refusal must distinguish an untapped but restricted object from a tapped one. */
    fun tapCostError(id: EntityId, alreadyTapped: String): String =
        if (getEntity(id)?.has<TappedComponent>() == false &&
            projectedState.hasKeyword(id, AbilityFlag.CANT_TAP_EXCEPT_TO_ATTACK)
        ) "This permanent can only be tapped as an attacker" else alreadyTapped

    /**
     * Get an entity's components, or null if entity doesn't exist.
     */
    fun getEntity(id: EntityId): ComponentContainer? {
        val map = entities
        return if (map is EntityMap) map.find(id) else map[id]
    }

    /**
     * Check if an entity exists.
     */
    fun hasEntity(id: EntityId): Boolean = entities.containsKey(id)

    /**
     * Add or update an entity (returns new state).
     */
    fun withEntity(id: EntityId, container: ComponentContainer): GameState =
        copy(entities = EntityMap.of(entities).with(id, container)).pruneCounterWindows(id)

    // CR 611.2b: don't wait for the next state-based action. A later instruction of the
    // same spell might give the player another counter, which doesn't revive the old window.
    private fun pruneCounterWindows(changedId: EntityId? = null): GameState {
        if (delayedTriggers.isEmpty() || (changedId != null && changedId !in turnOrder)) return this
        if (delayedTriggers.none { it.counterWindowEnded(this) }) return this
        return copy(delayedTriggers = delayedTriggers.filterNot { it.counterWindowEnded(this) })
    }

    /**
     * Remove an entity (returns new state).
     */
    fun withoutEntity(id: EntityId): GameState =
        copy(entities = EntityMap.of(entities).without(id), objectIdentities = objectIdentities - id)

    /**
     * Update an entity's components (returns new state).
     */
    fun updateEntity(id: EntityId, update: (ComponentContainer) -> ComponentContainer): GameState {
        val existing = getEntity(id) ?: return withEntity(id, update(ComponentContainer.EMPTY))
        val updated = update(existing)
        return if (updated === existing) this else withEntity(id, updated)
    }

    /**
     * Update every entity at once (returns new state, or this one when [update] changes none).
     * [update] must return the container it was given when there's nothing to change. Use this
     * rather than a `copy` with a rebuilt map: that loses the [EntityMap], and with it the fast
     * lookups and the projection later states could have kept.
     */
    fun updateEntities(update: (EntityId, ComponentContainer) -> ComponentContainer): GameState {
        val before = EntityMap.of(entities)
        val after = before.mapContainers(update)
        return if (after === before) this else copy(entities = after).pruneCounterWindows()
    }

    // =========================================================================
    // Persistent Yields (MTGO right-click yields — backlog §C)
    // =========================================================================

    /** The player holding [designation], or null when nobody does. */
    fun designationHolder(designation: com.wingedsheep.sdk.core.PlayerDesignation): EntityId? =
        when (designation) {
            com.wingedsheep.sdk.core.PlayerDesignation.MONARCH -> monarch
            com.wingedsheep.sdk.core.PlayerDesignation.INITIATIVE -> initiative
        }

    /** [playerId]'s yield preferences, or [PlayerYields.EMPTY] if none. */
    fun yieldsFor(playerId: EntityId): PlayerYields = yieldsByPlayer[playerId] ?: PlayerYields.EMPTY

    /** True when [playerId] has asked to auto-pass priority on [identity]'s stack objects. */
    fun isYieldingTo(playerId: EntityId, identity: AbilityIdentity): Boolean =
        yieldsFor(playerId).isYieldingTo(identity)

    /**
     * [playerId]'s remembered may-question answer for [identity] (`true`/`false`), or null if the
     * player hasn't set an auto-answer for this ability.
     */
    fun autoAnswerFor(playerId: EntityId, identity: AbilityIdentity): Boolean? =
        yieldsFor(playerId).answerFor(identity)

    /** Replace [playerId]'s yields, pruning the entry entirely when it becomes empty. */
    private fun withYields(playerId: EntityId, yields: PlayerYields): GameState =
        copy(yieldsByPlayer = if (yields.isEmpty) yieldsByPlayer - playerId else yieldsByPlayer + (playerId to yields))

    /** Apply a [YieldKind] for [playerId] against [identity] (returns new state). */
    fun withYield(playerId: EntityId, identity: AbilityIdentity, kind: YieldKind): GameState {
        val current = yieldsFor(playerId)
        val updated = when (kind) {
            YieldKind.YIELD_UNTIL_END_OF_TURN -> current.copy(untilEndOfTurn = current.untilEndOfTurn + identity)
            YieldKind.YIELD_WHOLE_GAME -> current.copy(wholeGame = current.wholeGame + identity)
            YieldKind.ALWAYS_ANSWER_YES -> current.copy(autoAnswer = current.autoAnswer + (identity to true))
            YieldKind.ALWAYS_ANSWER_NO -> current.copy(autoAnswer = current.autoAnswer + (identity to false))
        }
        return withYields(playerId, updated)
    }

    /** Remove every yield [playerId] holds against [identity] (revoke), returning new state. */
    fun withoutYield(playerId: EntityId, identity: AbilityIdentity): GameState {
        val current = yieldsFor(playerId)
        return withYields(
            playerId,
            current.copy(
                untilEndOfTurn = current.untilEndOfTurn - identity,
                wholeGame = current.wholeGame - identity,
                autoAnswer = current.autoAnswer - identity,
            ),
        )
    }

    /** Drop all of [playerId]'s yields (the "clear yields" control). */
    fun withoutYields(playerId: EntityId): GameState = copy(yieldsByPlayer = yieldsByPlayer - playerId)

    /** True when [playerId] chooses the order of their own simultaneous triggers (CR 603.3b). */
    fun ordersOwnTriggers(playerId: EntityId): Boolean = playerId in manualTriggerOrdering

    /** Set whether [playerId] orders their own simultaneous triggers or leaves it automatic. */
    fun withManualTriggerOrdering(playerId: EntityId, manual: Boolean): GameState =
        copy(manualTriggerOrdering = if (manual) manualTriggerOrdering + playerId else manualTriggerOrdering - playerId)

    /** Clear every player's [PlayerYields.untilEndOfTurn] slice (turn-boundary cleanup, CR 514). */
    fun clearUntilEndOfTurnYields(): GameState {
        if (yieldsByPlayer.isEmpty()) return this
        val cleared = yieldsByPlayer
            .mapValues { (_, y) -> y.copy(untilEndOfTurn = emptySet()) }
            .filterValues { !it.isEmpty }
        return copy(yieldsByPlayer = cleared)
    }

    // =========================================================================
    // Zone Operations
    // =========================================================================

    /**
     * Get all entities in a zone.
     */
    fun getZone(key: ZoneKey): List<EntityId> = zones[key] ?: emptyList()

    /**
     * Get all entities in a player's zone.
     */
    fun getZone(playerId: EntityId, zoneType: Zone): List<EntityId> =
        getZone(ZoneKey(playerId, zoneType))

    /**
     * Add an entity to a zone (returns new state).
     * Automatically strips TappedComponent when moving to a non-battlefield zone,
     * since cards in the graveyard, exile, hand, or library are never tapped.
     */
    fun addToZone(key: ZoneKey, entityId: EntityId): GameState {
        val current = zones[key] ?: emptyList()
        if (entityId in current) return this
        requireDetachedForInsertion(entityId)
        var newState = enterObjectZone(key, entityId).copy(zones = zones + (key to current + entityId))
        // CR 113.6. The actual card changes characteristics as it crosses the battlefield
        // boundary. All off-battlefield readers (including stack filters) share that type line.
        val card = newState.getEntity(entityId)?.get<CardComponent>()
        val extra = card?.creatureOutsideBattlefield
        if (extra != null) {
            val creature = key.zoneType != Zone.BATTLEFIELD
            if (creature != card.typeLine.isCreature) {
                val line = card.typeLine
                val creatureType = com.wingedsheep.sdk.core.CardType.CREATURE
                newState = newState.updateEntity(entityId) { c ->
                    c.with(card.copy(
                        typeLine = line.copy(
                            cardTypes = if (creature) line.cardTypes + creatureType else line.cardTypes - creatureType,
                            subtypes = if (creature) line.subtypes + extra.subtype else line.subtypes - extra.subtype,
                        ),
                        baseStats = if (creature) extra.stats else null,
                    ))
                }
            }
        }
        if (newState.nextObjectGeneration != nextObjectGeneration) {
            newState = newState.forgetMayPlayGrants(entityId)
            if (key.zoneType != Zone.BATTLEFIELD &&
                objectIdentities[entityId]?.logicalZone?.zoneType == Zone.STACK
            ) {
                newState = newState.forgetSpellEffects(entityId)
            }
        }
        if (key.zoneType != Zone.BATTLEFIELD && key.zoneType != Zone.STACK) {
            val container = newState.getEntity(entityId)
            if (container != null && container.get<TappedComponent>() != null) {
                newState = newState.updateEntity(entityId) { c -> c.without<TappedComponent>() }
            }
        }
        if (key.zoneType == Zone.GRAVEYARD) {
            newState = newState.updateEntity(entityId) { c ->
                c.with(GraveyardEntryTurnComponent(turnNumber))
            }
        }
        if (key.zoneType == Zone.EXILE) {
            newState = newState.updateEntity(entityId) { c ->
                c.with(com.wingedsheep.engine.state.components.battlefield.ExileEntryTurnComponent(turnNumber))
            }
        }
        return newState
    }

    /** Positional real entry, also usable for a same-library reorder after removal. */
    fun insertIntoZone(key: ZoneKey, entityId: EntityId, index: Int): GameState {
        if (entityId in getZone(key)) return this
        val inserted = addToZone(key, entityId)
        val contents = inserted.getZone(key).toMutableList()
        contents.remove(entityId)
        contents.add(index.coerceIn(0, contents.size), entityId)
        return inserted.copy(zones = inserted.zones + (key to contents)).checkLibraryTop(key)
    }

    private fun checkLibraryTop(key: ZoneKey): GameState {
        if (key.zoneType != Zone.LIBRARY || grantedStaticAbilities.isEmpty()) return this
        val top = getZone(key).firstOrNull()
        return if (grantedStaticAbilities.any {
                it.entityId == key.ownerId && it.whileLibraryTop != null && it.whileLibraryTop != top
            }) endLibraryTopGrants(key.ownerId) else this
    }

    fun endLibraryTopGrants(playerId: EntityId): GameState {
        if (grantedStaticAbilities.none { it.entityId == playerId && it.whileLibraryTop != null }) return this
        return copy(grantedStaticAbilities = grantedStaticAbilities.filterNot {
            it.entityId == playerId && it.whileLibraryTop != null
        })
    }

    /**
     * Restore the "as long as that card remains on top of your library" grants that [before] held
     * and that only lapsed because one instruction takes cards out of a library and puts them back
     * one at a time. A card that is still the top one once the instruction is done never stopped
     * being on top. Not for a shuffle, after which nobody knows where the card is.
     */
    fun keepLibraryTopGrantsSince(before: GameState): GameState {
        val kept = before.grantedStaticAbilities.filter { grant ->
            val card = grant.whileLibraryTop ?: return@filter false
            grant !in grantedStaticAbilities && objectRef(card) == before.objectRef(card) &&
                getZone(ZoneKey(grant.entityId, Zone.LIBRARY)).firstOrNull() == card
        }
        return if (kept.isEmpty()) this else copy(grantedStaticAbilities = grantedStaticAbilities + kept)
    }

    fun wasPhasedOutBy(entityId: EntityId, sourceId: EntityId?): Boolean =
        sourceId != null && phasingHistory.any { (source, target) ->
            source.entityId == sourceId && target.entityId == entityId &&
                isCurrentObject(source) && isCurrentObject(target)
        }

    fun sectorOf(entityId: EntityId): com.wingedsheep.sdk.core.Sector? =
        sectors[entityId]?.takeIf { isCurrentObject(it.permanent) }?.sector

    fun objectRef(entityId: EntityId): ObjectRef? =
        if (getEntity(entityId) != null) objectIdentities[entityId]?.let { ObjectRef(entityId, it.generation) }
        else null

    fun isCurrentObject(ref: ObjectRef): Boolean =
        getEntity(ref.entityId) != null && objectIdentities[ref.entityId]?.generation == ref.generation

    /**
     * The zone holding the object [ref]'s card became by its very next zone change, or null when
     * that card is still [ref] itself, has ceased to exist, or has changed zones again since —
     * each further move makes another new object (CR 400.7).
     */
    fun successorZone(ref: ObjectRef): ZoneKey? {
        if (ref.entityId !in entities) return null
        val identity = objectIdentities[ref.entityId] ?: return null
        return identity.logicalZone.takeIf { identity.previousGeneration == ref.generation }
    }

    /** Retains STACK while a popped spell resolves, and the origin during source-list removal. */
    fun logicalZone(entityId: EntityId): ZoneKey? = objectIdentities[entityId]?.logicalZone

    /** Reject duplicate membership without scanning every card in every unrelated zone. */
    private fun requireDetachedForInsertion(entityId: EntityId) {
        val origin = logicalZone(entityId)
        require(entityId !in stack && (origin == null || entityId !in getZone(origin))) {
            "Remove $entityId from its current zone before inserting it into another zone"
        }
    }

    private fun enterObjectZone(key: ZoneKey, entityId: EntityId): GameState {
        val old = objectIdentities[entityId]
        val sameZone = old != null && old.logicalZone.zoneType == key.zoneType &&
            (key.zoneType in SHARED_OBJECT_ZONES || old.logicalZone.ownerId == key.ownerId)
        if (sameZone && key.zoneType != Zone.EXILE) {
            return if (old.logicalZone == key) this else copy(
                objectIdentities = objectIdentities + (entityId to old.copy(logicalZone = key))
            )
        }
        val unenchanted = if (old == null || old.logicalZone.zoneType == Zone.BATTLEFIELD) this
            else unattachFromDepartedCard(entityId)
        // A spell can go straight to its next zone without passing through the battlefield transition
        // service. Its counters don't follow it (CR 122.2), except to where a card says it keeps them.
        val uncountered = if (old != null && losesCountersEntering(key.zoneType, old.logicalZone.zoneType, entityId))
            unenchanted.updateEntity(entityId) { it.without<CountersComponent>() } else unenchanted
        // Nor do the uses of its "only once each turn" abilities: a card forecast in hand (CR 702.57b)
        // that leaves and comes back may be forecast again (CR 400.7). The battlefield clears its own.
        val cleaned = if (old != null && old.logicalZone.zoneType != Zone.BATTLEFIELD &&
            getEntity(entityId)?.has<AbilityActivatedThisTurnComponent>() == true
        ) uncountered.updateEntity(entityId) { it.without<AbilityActivatedThisTurnComponent>() } else uncountered
        // Stickers follow their card through public zones. Once the card becomes hidden,
        // the same sticker slot on the owner's revealed sheet is available again.
        val marked = when {
            stickerSheets.isEmpty() || cleaned.getEntity(entityId)?.has<StickersComponent>() != true -> cleaned
            key.zoneType.isHidden -> cleaned.updateEntity(entityId) {
                it.without<StickersComponent>()
            }
            // PermanentEntryTracker stamps the battlefield object and then its stickers.
            key.zoneType == Zone.BATTLEFIELD -> cleaned
            else -> cleaned.renewStickerTimestamps(entityId)
        }
        return marked.stampZoneStatics(key.zoneType, entityId).copy(
            objectIdentities = objectIdentities + (entityId to ObjectIdentity(nextObjectGeneration, key, old?.generation)),
            nextObjectGeneration = nextObjectGeneration + 1
        )
    }

    /**
     * A card whose static ability works where it now is, off the battlefield (Anger in a graveyard),
     * gets its timestamp as it arrives there (CR 613.7d), later than any effect made since the clock last
     * moved. [com.wingedsheep.engine.handlers.effects.PermanentEntryTracker] stamps permanents.
     */
    private fun stampZoneStatics(zone: Zone, entityId: EntityId): GameState {
        if (getEntity(entityId)?.get<ZoneStaticEffectsComponent>()?.effectsByZone?.containsKey(zone) != true) return this
        return tick().let { now -> now.updateEntity(entityId) { it.with(TimestampComponent(now.timestamp)) }.tick() }
    }

    private fun losesCountersEntering(to: Zone, from: Zone, entityId: EntityId): Boolean {
        val entity = getEntity(entityId)?.takeIf { it.has<CountersComponent>() } ?: return false
        return when (to) {
            Zone.HAND, Zone.LIBRARY -> true
            Zone.BATTLEFIELD, Zone.STACK -> false
            else -> from == Zone.STACK &&
                AbilityFlag.RETAIN_COUNTERS_EXCEPT_HAND_AND_LIBRARY !in entity.get<CardComponent>()?.baseFlags.orEmpty()
        }
    }

    /**
     * An enchanted card off the battlefield (Spellweaver Volute, Animate Dead) that changes zones is a
     * new object (CR 400.7), so the Auras on it become unattached (CR 701.3d). `ZoneTransitionService`
     * has already done that, with its event, for the moves it makes; this covers the paths that
     * bypass it, such as casting the card from the graveyard or exiling it to pay a cost. A
     * permanent's attachments are judged by the CR 704.5m/n state-based actions instead.
     */
    private fun unattachFromDepartedCard(cardId: EntityId): GameState {
        val attachedIds = getEntity(cardId)?.get<AttachmentsComponent>()?.attachedIds ?: return this
        return attachedIds.fold(updateEntity(cardId) { it.without<AttachmentsComponent>() }) { state, auraId ->
            if (state.getEntity(auraId)?.get<AttachedToComponent>()?.targetId != cardId) state
            else state.updateEntity(auraId) { it.without<AttachedToComponent>() }
        }
    }

    /**
     * Explicit import/fixture migration. Existing recorded visits and allocator survive unchanged;
     * unstamped members get their first identity without pretending they moved between zones.
     * Normal execution must use destination insertion, never this reconstruction boundary.
     */
    fun initializeObjectIdentities(): GameState {
        var initialized = this
        for ((key, ids) in zones) for (id in ids) {
            if (id !in initialized.objectIdentities && id in entities) {
                initialized = initialized.enterObjectZone(key, id)
            }
        }
        for (id in stack) {
            if (id !in initialized.objectIdentities && id in entities) {
                initialized = initialized.enterObjectZone(ZoneKey(id, Zone.STACK), id)
            }
        }
        return initialized
    }

    /** Replace storage order only; reconstruction must preserve membership and every visit. */
    fun reorderZone(key: ZoneKey, orderedIds: List<EntityId>): GameState {
        require(orderedIds.size == orderedIds.toSet().size &&
            orderedIds.size == getZone(key).size && orderedIds.toSet() == getZone(key).toSet())
        return copy(zones = zones + (key to orderedIds)).checkLibraryTop(key)
    }

    /**
     * Remove an entity from a zone (returns new state).
     */
    fun removeFromZone(key: ZoneKey, entityId: EntityId): GameState {
        val current = zones[key] ?: return this
        val unlinked = if (key.zoneType == Zone.EXILE && entityId in current) forgetExileLinks(entityId) else this
        return unlinked.copy(zones = unlinked.zones + (key to current - entityId)).checkLibraryTop(key)
    }

    /**
     * A card that arrives in a new zone is a new object (CR 400.7), so no "you may play this card"
     * permission granted to its previous object follows it — "If you play a legendary card and it
     * returns to your graveyard, it won't have the ability anymore" (Kethis, the Hidden Hand). Grants
     * are always registered after their card reaches its zone, so a fresh grant is never caught here.
     *
     * Not applied on the way onto the stack ([pushToStack]): the cast still reads and spends the
     * permission it was authorised by (capped groups, riders), and grants that survive the cast are
     * dropped wherever the spell lands next — a countered or fizzled spell included.
     */
    private fun forgetMayPlayGrants(cardId: EntityId): GameState =
        if (mayPlayPermissions.none { cardId in it.cardIds }) this
        else removeMayPlayPermissionsForCard(cardId)

    /**
     * A spell that leaves the stack for anywhere but the battlefield — countered, fizzled, exiled,
     * returned to hand — is a new object there, so a continuous effect that reached it as a spell
     * (suspend's haste) ends (CR 400.7). Only a permanent spell resolving keeps them (CR 400.7a).
     * A permanent's own exit is handled by `ZoneMovementUtils.removeFloatingEffectsTargeting`.
     */
    private fun forgetSpellEffects(spellId: EntityId): GameState {
        if (floatingEffects.none { spellId in it.effect.affectedEntities }) return this
        return copy(floatingEffects = floatingEffects.mapNotNull { floating ->
            val affected = floating.effect.affectedEntities
            when {
                spellId !in affected -> floating
                affected.size == 1 -> null
                else -> floating.copy(effect = floating.effect.copy(affectedEntities = affected - spellId))
            }
        })
    }

    /** A card leaving exile loses every old link, even if the same entity later returns to exile. */
    private fun forgetExileLinks(cardId: EntityId): GameState {
        val state = this
        var result = state
        val affectedHistory = state.departedLinkedExile.filterValues { cardId in it }
        if (affectedHistory.isNotEmpty()) {
            var history = state.departedLinkedExile
            for ((timestamp, ids) in affectedHistory) {
                val remaining = ids - cardId
                history = if (remaining.isEmpty()) history - timestamp else history + (timestamp to remaining)
            }
            result = result.copy(departedLinkedExile = history)
        }
        for ((sourceId, container) in state.entities) {
            val linked = container.get<LinkedExileComponent>() ?: continue
            if (cardId in linked.exiledIds) {
                result = result.updateEntity(sourceId) { it.with(LinkedExileComponent(linked.exiledIds - cardId)) }
            }
        }
        return result
    }

    /**
     * Re-file [entityId] under [newOwnerId]'s copy of the owner-keyed zone it sits in, after its
     * owner changed (CR 407.3 — Darkpact, Bronze Tablet). Not a zone change: the card stays the
     * same object in the same zone, so no new object identity is minted and no exile link is
     * forgotten — the engine merely keys owner-keyed zones by owner and must keep that true.
     * Battlefield and stack membership follow controller, not owner, so they are left alone.
     */
    fun refileUnderOwner(entityId: EntityId, newOwnerId: EntityId): GameState {
        val from = logicalZone(entityId) ?: return this
        if (from.zoneType == Zone.BATTLEFIELD || from.zoneType == Zone.STACK) return this
        if (from.ownerId == newOwnerId || entityId !in getZone(from)) return this
        val to = ZoneKey(newOwnerId, from.zoneType)
        val identity = objectIdentities.getValue(entityId)
        return copy(
            zones = zones + (from to getZone(from) - entityId) + (to to getZone(to) + entityId),
            objectIdentities = objectIdentities + (entityId to identity.copy(logicalZone = to)),
        ).checkLibraryTop(from).checkLibraryTop(to)
    }

    /**
     * Give [entityId] a freshly minted [EntityId], keeping everything else about it — its
     * components, its place in its zone, its object identity, the exile pile it was linked into (and
     * a source's chosen card from that pile) and any "you may play it" grant over it. Used when a face-down pile is shuffled
     * ([com.wingedsheep.sdk.scripting.effects.ShufflePileEffect]): ids are minted per card, so a
     * card that kept its id could be followed through the shuffle by anyone who saw it go in.
     *
     * ([sourceObjectRecords] only ever records battlefield objects, which are never renamed.)
     *
     * Not a zone change and not a new object: no event is emitted, nothing triggers, and the object
     * generation is carried over. The old id is recorded on the card
     * ([com.wingedsheep.engine.state.components.identity.ReidentifiedFromComponent]) so the events
     * already emitted under it are still masked for players who may not see the card. Only cards outside the battlefield and the stack may be renamed —
     * a permanent or spell is referenced from too many places (combat, attachments, targets).
     * Returns the id unchanged when [entityId] is missing or isn't such a card.
     */
    fun reidentify(entityId: EntityId): Pair<EntityId, GameState> {
        val zone = logicalZone(entityId) ?: return entityId to this
        if (zone.zoneType == Zone.BATTLEFIELD || zone.zoneType == Zone.STACK) return entityId to this
        val container = entities[entityId] ?: return entityId to this
        if (entityId !in getZone(zone)) return entityId to this
        val (newId, minted) = newEntity()
        fun rename(id: EntityId) = if (id == entityId) newId else id
        val previous = container.get<com.wingedsheep.engine.state.components.identity.ReidentifiedFromComponent>()
            ?.previousIds.orEmpty()
        val renamed = container.with(
            com.wingedsheep.engine.state.components.identity.ReidentifiedFromComponent(previous + entityId)
        )
        var result = minted.copy(
            entities = EntityMap.of(minted.entities).without(entityId).with(newId, renamed),
            zones = minted.zones + (zone to minted.getZone(zone).map(::rename)),
            objectIdentities = minted.objectIdentities - entityId + (newId to minted.objectIdentities.getValue(entityId)),
            departedLinkedExile = minted.departedLinkedExile.mapValues { (_, ids) -> ids.map(::rename) },
            mayPlayPermissions = minted.mayPlayPermissions.map { permission ->
                if (entityId in permission.cardIds) permission.copy(cardIds = permission.cardIds.mapTo(LinkedHashSet(), ::rename))
                else permission
            },
        )
        for ((sourceId, source) in minted.entities) {
            val linked = source.get<LinkedExileComponent>()
            if (linked != null && entityId in linked.exiledIds) {
                result = result.updateEntity(sourceId) { it.with(LinkedExileComponent(linked.exiledIds.map(::rename))) }
            }
            val chosen = source.get<com.wingedsheep.engine.state.components.battlefield.ChosenLinkedExileComponent>()
            if (chosen?.chosenId == entityId) {
                result = result.updateEntity(sourceId) {
                    it.with(com.wingedsheep.engine.state.components.battlefield.ChosenLinkedExileComponent(newId))
                }
            }
        }
        return newId to result
    }

    /**
     * Move an entity between zones (returns new state).
     */
    fun moveToZone(entityId: EntityId, from: ZoneKey, to: ZoneKey): GameState {
        return removeFromZone(from, entityId).addToZone(to, entityId)
    }

    // =========================================================================
    // Query Helpers
    // =========================================================================

    /**
     * Find all entities with a specific component type.
     */
    inline fun <reified T : Component> findEntitiesWith(): List<Pair<EntityId, T>> {
        return entities.mapNotNull { (id, container) ->
            container.get<T>()?.let { id to it }
        }
    }

    /**
     * Players still in the game, in turn order — excludes players who have lost or left
     * (CR 800.4a keeps them in [turnOrder] for entity history; every iteration helper
     * must skip them).
     */
    val activePlayers: List<EntityId>
        get() = if (turnOrder.none(::hasLost)) turnOrder else turnOrder.filterNot(::hasLost)

    private fun hasLost(playerId: EntityId): Boolean =
        getEntity(playerId)?.has<com.wingedsheep.engine.state.components.player.PlayerLostComponent>() == true

    /**
     * [activePlayers] rotated into **APNAP order** (CR 101.4): the active player first, then the
     * remaining players in turn order starting from the one after them. This is the order in which
     * players make simultaneous choices — "each player sacrifices a creature" asks the active
     * player first, then each nonactive player in turn order, and only then do the sacrifices
     * happen.
     *
     * Note this is a *rotation*, not "active player prepended to seat order": with seats [A, B, C]
     * and B active the order is [B, C, A], not [B, A, C]. Falls back to plain turn order when
     * there is no active player (before the first turn begins).
     */
    val apnapOrder: List<EntityId>
        get() = activePlayerId?.let { turnOrderStartingWith(it) } ?: activePlayers

    /**
     * [activePlayers] rotated to start with [playerId], then the remaining players in turn order
     * from the one after them — "starting with you, each player …". Plain turn order when
     * [playerId] has left the game.
     */
    fun turnOrderStartingWith(playerId: EntityId): List<EntityId> {
        val ordered = activePlayers
        val index = ordered.indexOf(playerId)
        return if (index <= 0) ordered else ordered.drop(index) + ordered.take(index)
    }

    /**
     * [activePlayers] rotated to start with the first opponent after [playerId] in turn order, so
     * [playerId] comes after every opponent before them — "starting with the next opponent in turn
     * order, each player …" (Sadistic Shell Game). A teammate seated between [playerId] and that
     * opponent is passed over to begin with and acts last in the rotation. Falls back to
     * [turnOrderStartingWith] [playerId] when they have no opponent left.
     */
    fun turnOrderStartingWithNextOpponent(playerId: EntityId): List<EntityId> {
        val fromYou = turnOrderStartingWith(playerId)
        val next = fromYou.firstOrNull { it != playerId && isOpponentOf(it, playerId) } ?: return fromYou
        return turnOrderStartingWith(next)
    }

    /**
     * Opponents of a player, in turn order, excluding players who have lost or left the
     * game. There is deliberately no single-opponent helper: any code that needs one
     * specific opponent must say which one (a chosen target, an iteration, or the
     * per-creature defending player — CR 802.2a).
     */
    fun getOpponents(playerId: EntityId): List<EntityId> {
        // CR 102.3: in a multiplayer game between teams a player's opponents are all players not
        // on their team, so exclude the player's whole team
        // (themselves and any teammates), not just themselves. In a non-team game a player is its
        // own team, so this is identical to "everyone but me".
        val ownTeam = teamOf(playerId)
        return activePlayers.filter { it !in ownTeam }
    }

    /**
     * Every player other than [playerId], in turn order, excluding players who have lost or left
     * the game — `Player.EachOtherPlayer`. Unlike [getOpponents] it keeps [playerId]'s teammates:
     * "each other player" is not "each opponent" in a team game (CR 102.3).
     */
    fun getOtherPlayers(playerId: EntityId): List<EntityId> = activePlayers.filter { it != playerId }

    /**
     * [playerId]'s teammates still in the game, in turn order — `Player.EachTeammate`. Empty in
     * non-team formats. [teammatesOf] is the same set with players who have lost or left kept in.
     */
    fun getTeammates(playerId: EntityId): List<EntityId> = teamActivePlayers(playerId).filter { it != playerId }

    /**
     * Whether [playerId] is an opponent of [ofPlayerId] (CR 102.3) — the predicate form of
     * [getOpponents], for the `Player.EachOpponent` branch of every "does this player match the
     * pattern?" check. Never spell that branch as `playerId != controllerId`: in a team game the
     * controller's teammate is not their opponent, and "your opponents can't gain life" must not
     * lock your own partner. A player who has left the game is nobody's opponent any more.
     */
    fun isOpponentOf(playerId: EntityId, ofPlayerId: EntityId): Boolean =
        playerId in getOpponents(ofPlayerId)

    /**
     * Whether the two players are opponents (CR 102.2-102.3: different players, not teammates),
     * whether or not either has left the game — "an opponent controls / controlled / owns", asked of
     * an object or event by the controller or owner it is recorded with. An opponent whose creature
     * died as they lost still controlled it, so this is the test for a controller or owner leaf;
     * [isOpponentOf] is the one for "which players may act or be affected now".
     */
    fun areOpponents(playerId: EntityId, otherPlayerId: EntityId): Boolean {
        if (playerId == otherPlayerId) return false
        val team = getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.identity.TeamComponent>()?.teamIndex
            ?: return true
        return team != getEntity(otherPlayerId)
            ?.get<com.wingedsheep.engine.state.components.identity.TeamComponent>()?.teamIndex
    }

    // =========================================================================
    // Teams (Two-Headed Giant and other team variants — CR 810)
    //
    // Team membership lives on the player entity as a
    // [com.wingedsheep.engine.state.components.identity.TeamComponent]; these helpers are the
    // single read surface for it. A player without that component is its own team, so every helper
    // degrades to per-player behaviour in non-team formats — `teamOf(p) == [p]`,
    // `teammatesOf(p) == []`, and `teams` is one singleton list per player. That is what keeps
    // future team-aware turn/priority/combat/SBA code a no-op for ordinary games.
    // =========================================================================

    /**
     * The game's teams, in turn order. Players sharing a `TeamComponent.teamIndex` are grouped into
     * one list; a player without the component forms a singleton team. Teams appear in the order
     * their first member appears in [turnOrder], and members keep turn order within a team. Includes
     * players who have lost or left — filter with [teamActivePlayers] when liveness matters.
     */
    val teams: List<List<EntityId>>
        get() {
            val ordered = mutableListOf<MutableList<EntityId>>()
            val byIndex = mutableMapOf<Int, MutableList<EntityId>>()
            for (playerId in turnOrder) {
                val idx = getEntity(playerId)
                    ?.get<com.wingedsheep.engine.state.components.identity.TeamComponent>()?.teamIndex
                if (idx == null) {
                    ordered.add(mutableListOf(playerId))
                } else {
                    val team = byIndex.getOrPut(idx) { mutableListOf<EntityId>().also { ordered.add(it) } }
                    team.add(playerId)
                }
            }
            return ordered
        }

    /**
     * Every player on [playerId]'s team, including [playerId] itself, in turn order. Returns just
     * `[playerId]` when it has no [com.wingedsheep.engine.state.components.identity.TeamComponent]
     * (its own team). Includes lost/left teammates.
     */
    fun teamOf(playerId: EntityId): List<EntityId> {
        val idx = getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.identity.TeamComponent>()?.teamIndex
            ?: return listOf(playerId)
        return turnOrder.filter {
            getEntity(it)?.get<com.wingedsheep.engine.state.components.identity.TeamComponent>()?.teamIndex == idx
        }
    }

    /**
     * [playerId]'s teammates — its team minus itself, in turn order. Empty in non-team formats.
     */
    fun teammatesOf(playerId: EntityId): List<EntityId> =
        teamOf(playerId).filter { it != playerId }

    /**
     * Members of [playerId]'s team still in the game (not lost/left), in turn order. The team-level
     * analogue of [activePlayers].
     */
    fun teamActivePlayers(playerId: EntityId): List<EntityId> =
        teamOf(playerId).filterNot(::hasLost)

    /**
     * The players who act together as one side on the active player's turn — every still-in
     * teammate in a shared-team-turns format (CR 805.4 / 805.10: untap, draw, attack, block as a
     * unit), otherwise just [playerId] itself. This is the single read surface for "who collaborates
     * this turn"; it degrades to `[playerId]` whenever [Format.sharesTeamTurns] is false (Free-for-All,
     * **Team vs. Team**, 1v1, Commander), so a player on a Team-vs-Team team still untaps/draws/
     * attacks/blocks strictly alone even though they have teammates.
     */
    fun sharedTurnTeam(playerId: EntityId): List<EntityId> =
        if (format.sharesTeamTurns) teamActivePlayers(playerId) else listOf(playerId)

    /**
     * Teams with at least one player still in the game (not lost/left), in turn order. The
     * team-level analogue of [activePlayers] — the game ends when only one of these remains
     * (CR 810.8a). In a non-team game each player is its own team, so this mirrors [activePlayers].
     */
    val activeTeams: List<List<EntityId>>
        get() = teams.filter { team ->
            team.any { getEntity(it)?.has<com.wingedsheep.engine.state.components.player.PlayerLostComponent>() != true }
        }

    /**
     * The shared poison-counter total for [playerId]'s team (CR 810.10 — poison counters are placed
     * on players individually but pooled by the team). Summed across all team members. For a player
     * with no team this is just that player's own poison count.
     */
    fun teamPoison(playerId: EntityId): Int =
        // Poison pools by team only when the team also shares its life total (CR 810.10 is part of
        // the 2HG shared-pool rules). In Team vs. Team and every non-pooled format each player has
        // their own poison total.
        (if (format.sharesTeamLife) teamOf(playerId) else listOf(playerId)).sumOf { member ->
            getEntity(member)
                ?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
                ?.getCount(com.wingedsheep.sdk.core.CounterType.POISON) ?: 0
        }

    // =========================================================================
    // Shared team turns (Two-Headed Giant — CR 805 / 810.2)
    //
    // A team takes ONE turn together (CR 805.4): both members untap and draw (805.4b), each may
    // play a land (805.4c), and either may take sorcery-speed actions while it is the team's turn
    // (805.5a — a player may act when their team has priority). The engine keeps a single
    // [activePlayerId] (CR 805.9 — "active player" is one specific player), but turn *ownership* —
    // "is it this player's turn?" — is a team question answered by [isActiveTurnFor].
    //
    // Priority is likewise a team question (CR 805.5: "Teams have priority, not individual
    // players"). [priorityPlayerId] stays a single seat — it is the baton: who the server nudges,
    // whose auto-pass runs, which board the UI focuses. But *permission* to act is
    // [hasPriority], which admits the baton holder's whole team. The phase still advances only
    // once every seat has passed ([allPlayersPassed]), so each player is still guaranteed their
    // own window; what changes is that a teammate no longer has to wait for the baton to reach
    // them before they can respond to what their partner just did.
    // =========================================================================

    /**
     * True when [playerId] may take a priority action right now — cast a spell, activate an
     * ability, take a special action, or pass (CR 805.5a). **The team-aware replacement for
     * `priorityPlayerId == playerId` at every action-legality gate.**
     *
     * In a shared-team-turns format the whole of the baton holder's team may act while their team
     * holds priority (CR 805.5). Everywhere else — 1v1, Free-for-All, Commander, Team vs. Team
     * (CR 808.4, individual turns) — [sharedTurnTeam] is the singleton `[playerId]`, so this is
     * literally `priorityPlayerId == playerId` and no non-2HG game changes behaviour.
     *
     * Note this is permission, not obligation: [priorityPlayerId] is still one seat, and the
     * auto-pass / AI paths deliberately keep following it so a bot teammate takes its window in
     * baton order instead of racing its human partner for every response.
     */
    fun hasPriority(playerId: EntityId): Boolean {
        val holder = priorityPlayerId ?: return false
        // Read the team off the *holder*, not off [playerId]: [sharedTurnTeam] drops members who
        // have left the game, so asking the holder is what keeps a departed teammate (CR 800.4a)
        // from inheriting a window they can no longer take.
        return holder == playerId || playerId in sharedTurnTeam(holder)
    }

    /**
     * Every player who may act in the current priority window — the baton holder's shared-turn
     * team (CR 805.5), or just the baton holder outside a shared-team-turns format. Empty when
     * nobody holds priority. The list form of [hasPriority], for the client DTO and for callers
     * that need to pick an acting seat rather than test one.
     */
    val priorityTeam: List<EntityId>
        get() = priorityPlayerId?.let { sharedTurnTeam(it) } ?: emptyList()

    /**
     * True when it is [playerId]'s team's turn — i.e. [playerId] is on the active team. The
     * team-aware replacement for `activePlayerId == playerId` at every turn-ownership / sorcery-speed
     * gate. In a non-team game the active team is just the active player, so this reduces to equality.
     */
    /**
     * True while the current turn belongs to a side that has entirely left the game. CR 800.4j: such
     * a turn continues to its completion without an active player, and whenever the active player
     * would receive priority the next player in turn order receives it instead — but the turn is
     * still the departed player's, not the next player's. Under shared team turns (CR 805.4) a
     * surviving teammate keeps the turn alive, so this is false while one remains.
     */
    val isActiveSideGone: Boolean
        get() {
            val active = activePlayerId ?: return false
            return sharedTurnTeam(active).all {
                getEntity(it)?.has<com.wingedsheep.engine.state.components.player.PlayerLostComponent>() == true
            }
        }

    /**
     * Whether the card [playerId] draws next is the first one they draw in their own current draw
     * step (CR 504.1) — read before that draw happens, against [drawStepStartDrawCountByPlayer].
     */
    fun nextDrawIsFirstInOwnDrawStep(playerId: EntityId): Boolean {
        if (step != Step.DRAW || !isActiveTurnFor(playerId)) return false
        val drawnSoFar = getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent>()?.count ?: 0
        return drawnSoFar == (drawStepStartDrawCountByPlayer[playerId] ?: 0)
    }

    fun isActiveTurnFor(playerId: EntityId): Boolean {
        val active = activePlayerId ?: return false
        // Only a shared-team-turns format (CR 805.5a) lets a teammate share turn ownership; in Team
        // vs. Team (CR 808.4) and every non-team format the active turn belongs to one player.
        return if (format.sharesTeamTurns) teamOf(active).contains(playerId) else active == playerId
    }

    /**
     * The representative (first still-in member) of the team that takes its turn after [afterPlayer]'s
     * team — the team-level analogue of [getNextPlayer]. Fully-eliminated teams are skipped. For a
     * player with no team this is identical to [getNextPlayer]. Used by turn advancement so the turn
     * passes to the next *team*, not to a teammate who shares the same turn (CR 805.4).
     */
    fun getNextTeam(afterPlayer: EntityId): EntityId {
        // Without shared team turns (Team vs. Team — CR 808.4, Free-for-All, 1v1) each player takes
        // their own turn, so the turn simply passes to the next still-in player.
        if (!format.sharesTeamTurns) return getNextPlayer(afterPlayer)
        val teamsList = teams
        if (teamsList.isEmpty()) return afterPlayer
        val curIdx = teamsList.indexOfFirst { afterPlayer in it }
        val n = teamsList.size
        for (step in 1..n) {
            val team = teamsList[((curIdx + step) % n + n) % n]
            val rep = team.firstOrNull {
                getEntity(it)?.has<com.wingedsheep.engine.state.components.player.PlayerLostComponent>() != true
            }
            if (rep != null) return rep
        }
        return afterPlayer
    }

    // =========================================================================
    // Shared life total (Two-Headed Giant — CR 810.4 / 810.9)
    //
    // A team has ONE life total (CR 810.4); "if a cost or effect needs an individual player's life
    // total, it uses the team's life total instead" (CR 810.9a). We model this by storing the single
    // [LifeTotalComponent] for a team on a stable *canonical owner* — the first member of the team in
    // turn order ([teamLifeOwnerOf]) — and resolving every life read/write to that owner.
    //
    // Every player still carries a [LifeTotalComponent] so player-detection (`has<LifeTotalComponent>`)
    // and entity shape are unchanged; only the canonical owner's value is authoritative. A
    // non-canonical teammate's component value is never read — all reads go through [lifeTotal] and
    // all writes through [withLifeTotal] / [adjustLife], which target the owner. In a non-team game a
    // player is its own team, so the owner is the player itself and these helpers are a pure pass-through.
    // =========================================================================

    /**
     * The entity that holds [playerId]'s team's authoritative [LifeTotalComponent] — the first
     * member of [teamOf] (stable across the game; team membership and turn order never change). For
     * a player with no team this is the player itself.
     */
    fun teamLifeOwnerOf(playerId: EntityId): EntityId =
        // Only a shared-life format (2HG — CR 810.4/810.9) routes every member's life to one
        // canonical owner. Team vs. Team (CR 808.5) and every non-team format keep per-player life.
        if (format.sharesTeamLife) teamOf(playerId).firstOrNull() ?: playerId else playerId

    /**
     * [playerId]'s life total — the team's shared total in a team game (CR 810.9a), the player's own
     * total otherwise. Returns 0 if the owner somehow has no [LifeTotalComponent] (should not happen
     * for a real player).
     */
    fun lifeTotal(playerId: EntityId): Int =
        getEntity(teamLifeOwnerOf(playerId))
            ?.get<com.wingedsheep.engine.state.components.identity.LifeTotalComponent>()?.life ?: 0

    /**
     * Whether [playerId] can't lose life (CR 119.8) — a `CantLoseLifeComponent` lock on them, or a
     * battlefield permanent's [com.wingedsheep.sdk.scripting.PlayersCantLoseLife] covering them
     * (Platinum Emperion); in a shared-life team game, either on any teammate (CR 810.9h). Damage
     * and life loss leave the total unchanged; a lowering exchange or redistribution doesn't happen.
     */
    fun isLifeLossLocked(playerId: EntityId): Boolean {
        val seats = if (format.sharesTeamLife) teamOf(playerId) else listOf(playerId)
        if (seats.any {
                getEntity(it)?.has<com.wingedsheep.engine.state.components.player.CantLoseLifeComponent>() == true
            }
        ) return true
        return getBattlefield().any { entityId ->
            val marker = getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.ForbidsLifeLossComponent>()
                ?: return@any false
            val sourceController = projectedState.getController(entityId) ?: return@any false
            !projectedState.hasNoPrintedAbilities(entityId) && marker.prohibitions.any { prohibition ->
                seats.any { seat -> coversPlayer(prohibition.affected, seat, sourceController) }
            }
        }
    }

    /**
     * Whether [playerId] can't get counters — of [counterType], or of any kind when it is null —
     * right now: a [com.wingedsheep.engine.state.components.player.CantGetCountersComponent] lock on
     * them is in force (Suncleanser), or a battlefield permanent's
     * [com.wingedsheep.sdk.scripting.PlayersCantGetCounters] covers them (Solemnity). A kind-scoped
     * prohibition answers only when asked about its kind. False for any entity that isn't a player,
     * so it is safe to ask of a permanent; `ProjectedState.canReceiveCounters` asks it of every
     * counter recipient.
     */
    fun cantGetCounters(playerId: EntityId, counterType: com.wingedsheep.sdk.core.CounterType? = null): Boolean {
        val player = getEntity(playerId) ?: return false
        if (player.get<com.wingedsheep.engine.state.components.player.CantGetCountersComponent>()
                ?.locks?.any { it.holds(this) } == true
        ) return true
        if (playerId !in turnOrder) return false
        return getBattlefield().any { entityId ->
            val marker = getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.ForbidsPlayerCountersComponent>()
                ?: return@any false
            val sourceController = projectedState.getController(entityId) ?: return@any false
            !projectedState.hasNoPrintedAbilities(entityId) && marker.prohibitions.any { prohibition ->
                (prohibition.counterType == null || prohibition.counterType == counterType) &&
                    coversPlayer(prohibition.affected, playerId, sourceController)
            }
        }
    }

    /**
     * Whether a player-scoped static's `affected` (`Each`, `You`, `EachOpponent`, read relative to
     * the source's controller) covers [playerId].
     */
    private fun coversPlayer(
        affected: com.wingedsheep.sdk.scripting.references.Player,
        playerId: EntityId,
        sourceController: EntityId
    ): Boolean = when (affected) {
        is com.wingedsheep.sdk.scripting.references.Player.Each -> true
        is com.wingedsheep.sdk.scripting.references.Player.You -> playerId == sourceController
        is com.wingedsheep.sdk.scripting.references.Player.EachOpponent -> isOpponentOf(playerId, sourceController)
        else -> false
    }

    /**
     * Whether [playerId] can pay [amount] life: paying 0 always can (CR 119.4 / 118.3); otherwise
     * the (team's, CR 810.9a) life total must be at least the amount and the player must be able to
     * lose life (CR 119.8 — "a cost that involves having that player pay life can't be paid"), and no
     * cost-scoped prohibition may forbid paying life for [purpose] (Karn's Sylex).
     */
    fun canPayLife(playerId: EntityId, amount: Int, purpose: LifePaymentPurpose): Boolean =
        amount <= 0 || (lifeTotal(playerId) >= amount && !isLifePaymentBlocked(playerId, purpose))

    /**
     * Whether [playerId] can't pay *any* life for [purpose]: they can't lose life (CR 119.8), or a
     * [com.wingedsheep.sdk.scripting.PlayersCantPayLifeForCosts] on the battlefield forbids paying
     * life in that context (Karn's Sylex). The "pay up to X life" paths read this to cap X at 0.
     */
    fun isLifePaymentBlocked(playerId: EntityId, purpose: LifePaymentPurpose): Boolean =
        isLifeLossLocked(playerId) || isLifePaymentForbidden(purpose)

    /**
     * Whether a permanent's [com.wingedsheep.sdk.scripting.PlayersCantPayLifeForCosts] forbids
     * paying life for [purpose]. It binds every player, so no player id is needed; a source that
     * has lost its abilities forbids nothing.
     */
    private fun isLifePaymentForbidden(purpose: LifePaymentPurpose): Boolean {
        if (purpose == LifePaymentPurpose.OTHER) return false
        return getBattlefield().any { entityId ->
            val marker = getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.ForbidsLifePaymentForCostsComponent>()
                ?: return@any false
            if (purpose == LifePaymentPurpose.ACTIVATE_MANA_ABILITY && marker.excludeManaAbilities) return@any false
            !projectedState.hasNoPrintedAbilities(entityId)
        }
    }

    /**
     * [playerId]'s **speed** (Aetherdrift, CR 702.179), 0–[com.wingedsheep.sdk.core.Speed.MAX].
     *
     * A player who has no speed reads as 0 per CR 702.179f, so every consumer — dynamic amounts, the
     * max-speed gate, the client DTO — can treat speed as a plain number. Use [hasSpeed] for the two
     * rules that genuinely distinguish "no speed" from "speed 0".
     *
     * Speed is per-player even in team games: unlike life and poison, CR 810 does not pool it.
     */
    fun speed(playerId: EntityId): Int =
        getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.PlayerSpeedComponent>()?.speed
            ?: com.wingedsheep.sdk.core.Speed.NONE

    /**
     * Whether [playerId] has a speed at all (CR 702.179b). False means the CR 704.5aa state-based
     * action may still start their speed at 1, and that they have no inherent speed trigger yet
     * (CR 702.179d).
     */
    fun hasSpeed(playerId: EntityId): Boolean =
        getEntity(playerId)
            ?.has<com.wingedsheep.engine.state.components.player.PlayerSpeedComponent>() == true

    /**
     * Set [playerId]'s (team's) life total to [newLife], writing the canonical owner's component.
     * Low-level — callers still emit the appropriate `LifeChangedEvent` (attributed to the
     * individual player per CR 810.9) and run any prevention/replacement before computing [newLife].
     */
    fun withLifeTotal(playerId: EntityId, newLife: Int): GameState =
        updateEntity(teamLifeOwnerOf(playerId)) { container ->
            container.with(
                com.wingedsheep.engine.state.components.identity.LifeTotalComponent(com.wingedsheep.engine.core.GameLimits.clamp(newLife))
            )
        }

    /**
     * Convenience: adjust [playerId]'s (team's) life by [delta] (negative to lose), returning the new
     * state. Equivalent to `withLifeTotal(playerId, lifeTotal(playerId) + delta)`.
     */
    fun adjustLife(playerId: EntityId, delta: Int): GameState =
        withLifeTotal(playerId, com.wingedsheep.engine.core.GameLimits.addClamped(lifeTotal(playerId), delta))

    /**
     * Returns the player who currently has *input authority* for [playerId] — that is,
     * who clicks the buttons and answers the decisions. Normally this is [playerId]
     * itself; during turn, combat or stack-resolution control this resolves to the controller.
     *
     * Resource ownership (mana, cards, life) is unaffected — it always stays with
     * [playerId]. This helper is consulted at input and private-view routing seams: legal action
     * enumeration, decision validation, per-action seat checks, and the information shown to the
     * connection acting for that seat.
     *
     * A session-level [com.wingedsheep.engine.state.components.player.HotseatControlComponent]
     * (play-against-yourself) takes precedence over a per-turn hijack: it permanently routes
     * input authority to its controller for the whole game.
     */
    fun actorFor(playerId: EntityId): EntityId {
        val entity = getEntity(playerId) ?: return playerId
        entity.get<com.wingedsheep.engine.state.components.player.HotseatControlComponent>()
            ?.let { return it.controllerId }
        resolutionControls.lastOrNull { it.playerId == playerId && isResolving(it.resolvingObject) }
            ?.let { return it.controllerId }
        val hijack = entity
            .get<com.wingedsheep.engine.state.components.player.PlayerTurnHijackedComponent>()
        return if (hijack != null &&
            hijack.state == com.wingedsheep.engine.state.components.player.PlayerTurnHijackedComponent.HijackState.ACTIVE
        ) hijack.controllerId else playerId
    }

    // =========================================================================
    // Stack Operations
    // =========================================================================

    /**
     * Push an entity onto the stack (returns new state).
     */
    fun pushToStack(entityId: EntityId): GameState {
        if (entityId in stack) return this
        requireDetachedForInsertion(entityId)
        val prior = departedSpells[entityId]
        return enterObjectZone(ZoneKey(entityId, Zone.STACK), entityId).copy(
            stack = stack + entityId,
            // A recast starts a new object. Only a reference to the old cast can still read it.
            departedSpells = if (prior != null) departedSpells - entityId else departedSpells,
            priorDepartedSpells = if (prior?.objectRef != null)
                priorDepartedSpells + (prior.objectRef.generation to prior) else priorDepartedSpells,
        )
    }

    /**
     * Pop the top entity from the stack (returns entity ID and new state).
     */
    fun popFromStack(): Pair<EntityId?, GameState> {
        if (stack.isEmpty()) return null to this
        val top = stack.last()
        return top to copy(stack = stack.dropLast(1))
    }

    /**
     * Get the top entity on the stack, or null if empty.
     */
    fun getTopOfStack(): EntityId? = stack.lastOrNull()

    /**
     * True if the stack entity is a *spell* (a card on the stack, CR 112.1), as opposed
     * to an activated/triggered ability on the stack (CR 113.3b/c, 113.7a). The canonical
     * marker is [SpellOnStackComponent]; ability entities never carry it. Use this for
     * "target spell" enumeration/validation so abilities aren't offered as spell targets.
     */
    fun isSpellOnStack(entityId: EntityId): Boolean =
        getEntity(entityId)?.has<SpellOnStackComponent>() == true

    /**
     * The spell [entityId] as it is on the stack, or — once it left the stack without resolving —
     * as it last existed there ([departedSpells], CR 608.2h). Null when it is neither.
     */
    fun spellOrLastKnown(entityId: EntityId): ComponentContainer? =
        getEntity(entityId)?.takeIf { it.has<SpellOnStackComponent>() }
            ?: departedSpells[entityId]?.spell
            ?: spellCopyTemplates[entityId]

    /**
     * The entity of the spell [ref] named while it was on the stack, once that spell has left the
     * stack without resolving — the last-known half of [spellOrLastKnown]. Null when [ref] names
     * no departed spell, including a later object of the same card.
     */
    fun departedSpellEntity(ref: ObjectRef): EntityId? =
        departedSpells[ref.entityId]?.takeIf { it.objectRef == ref }?.let { ref.entityId }

    /** A trigger can still need the old spell after its card has been cast again. */
    fun departedSpell(ref: ObjectRef): ComponentContainer? =
        departedSpells[ref.entityId]?.takeIf { it.objectRef == ref }?.spell
            ?: priorDepartedSpells[ref.generation]?.takeIf { it.objectRef == ref }?.spell

    /** The ability [ref] named while it was on the stack, as it last existed there once countered. */
    fun departedAbility(ref: ObjectRef): ComponentContainer? =
        departedAbilities[ref.entityId]?.takeIf { it.objectRef == ref }?.ability

    /**
     * The spells (never abilities) on the stack that [playerId] controls, top first — the pool of an
     * "exile a spell you control" cost (`CostAtom.ExileFrom(Zone.STACK)`, Nivmagus Elemental).
     */
    fun spellsControlledBy(playerId: EntityId): List<EntityId> =
        stack.asReversed().filter { getEntity(it)?.get<SpellOnStackComponent>()?.casterId == playerId }

    /**
     * Take an object off the stack without it resolving — countered, bounced, exiled, or moved by
     * any other zone change. The object it becomes is new (CR 400.7), so abilities granted to the
     * stack object (CR 400.7a — Thief of Existence's cast trigger) end here. A *resolving* permanent
     * spell leaves through [popFromStack] instead and keeps them on the permanent it becomes.
     */
    fun removeFromStack(entityId: EntityId): GameState =
        copy(
            stack = stack - entityId,
            departedSpells = getEntity(entityId)?.takeIf { entityId in stack && it.has<SpellOnStackComponent>() }
                ?.let { departedSpells + (entityId to DepartedSpell(objectRef(entityId), it)) } ?: departedSpells,
            resolutionControls = resolutionControls.filterNot {
                it.resolvingObject.entityId == entityId && !isResolving(it.resolvingObject)
            },
        ).withoutObjectGrants(entityId).withoutObjectKeywordGrants(entityId)

    /**
     * Drop the triggered, state-triggered and activated abilities granted to [entityId] — the
     * object stopped existing as the object those grants were made to (CR 400.7) — and the
     * self-scoped replacements it was given (a `selfOnly` [com.wingedsheep.sdk.scripting.RedirectZoneChange],
     * a replacement of damage dealt to it).
     * Other replacement grants anchored to it are floating riders that outlive their anchor
     * (Forgotten Cellar's "this turn" exile rider), so they stay.
     */
    fun withoutObjectGrants(entityId: EntityId): GameState =
        if (grantedTriggeredAbilities.none { it.entityId == entityId } &&
            grantedStateTriggeredAbilities.none { it.entityId == entityId } &&
            grantedActivatedAbilities.none { it.entityId == entityId } &&
            grantedReplacementEffects.none { it.isSelfScopedTo(entityId) }
        ) this
        else copy(
            grantedTriggeredAbilities = grantedTriggeredAbilities.filter { it.entityId != entityId },
            grantedStateTriggeredAbilities = grantedStateTriggeredAbilities.filter { it.entityId != entityId },
            grantedActivatedAbilities = grantedActivatedAbilities.filter { it.entityId != entityId },
            grantedReplacementEffects = grantedReplacementEffects.filterNot { it.isSelfScopedTo(entityId) }
        )

    /**
     * Drop the keyword abilities granted to [entityId] that end with its zone change even though the
     * physical card keeps its id: an individual escape grant, and the offspring a spell gained as it
     * was cast. The other cast keywords stay readable on the spell cast with them.
     */
    fun withoutObjectKeywordGrants(entityId: EntityId): GameState {
        fun ends(grant: GrantedKeywordAbility) = grant.entityId == entityId &&
            (grant.ability is com.wingedsheep.sdk.scripting.KeywordAbility.Escape ||
                grant.ability is com.wingedsheep.sdk.scripting.KeywordAbility.OptionalAdditionalCost)
        return if (grantedKeywordAbilities.none(::ends)) this
        else copy(grantedKeywordAbilities = grantedKeywordAbilities.filterNot(::ends))
    }

    // =========================================================================
    // Convenience Zone Accessors
    // =========================================================================

    /**
     * Get all entities on the battlefield.
     *
     * Phased-out permanents (Rule 702.26) are excluded: while phased out a permanent
     * is treated as though it doesn't exist. This is the central seam — state
     * projection, trigger detection, combat, targeting enumeration, and state-based
     * actions all funnel through here, so excluding phased-out permanents here removes
     * them from every game-logic query at once. They physically remain in the
     * battlefield zone (see [allBattlefieldEntities]) and the client still renders them.
     */
    fun getBattlefield(): List<EntityId> = cachedBattlefield ?: findBattlefield().also { cachedBattlefield = it }

    /**
     * Every emblem, memoized like [getBattlefield]. Emblems live in no zone, so finding them
     * means walking every entity; permission, cost, mana and trigger reads each want them once per
     * candidate card or permanent, and most games have none. Readers look up the emblem component
     * they are interested in.
     */
    val emblems: List<EntityId>
        get() = cachedEmblems ?: EntityMap.of(entities).emblems.also { cachedEmblems = it }

    /** Every token, in whatever zone or none, found once for as long as no token is made or ceases to exist. */
    val tokens: List<EntityId>
        get() = EntityMap.of(entities).tokens

    /**
     * Whether any entity, in whatever zone or none, has a [T]. Ask this before looking for a
     * component few games have on anything: it is answered once for as long as no entity gains or
     * loses one (see [EntityMap.anyHas]).
     */
    internal inline fun <reified T : Component> anyEntityHas(): Boolean = anyEntityHas(T::class.java)

    internal fun anyEntityHas(type: Class<*>): Boolean = EntityMap.of(entities).anyHas(type)

    @kotlinx.serialization.Transient
    @Volatile
    private var cachedEmblems: List<EntityId>? = null

    /** The [emblems] with static abilities. */
    val emblemStaticHolders: List<EntityId>
        get() = if (emblems.isEmpty()) emptyList() else emblems.filter {
            entities[it]?.has<com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent>() == true
        }

    /**
     * Whether any battlefield permanent hands out a replacement effect through a
     * [com.wingedsheep.sdk.scripting.GrantReplacementEffect] static — read off base components, so
     * the replacement read sites skip the projection lookup for granted ones in the common case
     * where nothing grants any.
     */
    val hasReplacementEffectGrants: Boolean
        get() = cachedReplacementGrants ?: findReplacementGrants().also { cachedReplacementGrants = it }

    @kotlinx.serialization.Transient
    @Volatile
    private var cachedReplacementGrants: Boolean? = null

    private fun findReplacementGrants(): Boolean {
        fun com.wingedsheep.engine.mechanics.layers.ContinuousEffectData.grantsReplacement(): Boolean =
            modification is com.wingedsheep.engine.mechanics.layers.Modification.GrantReplacementEffect ||
                (modification as? com.wingedsheep.engine.mechanics.layers.Modification.GrantStaticAbility)
                    ?.holderEffects?.any { it.grantsReplacement() } == true
        return getBattlefield().any { id ->
            entities[id]?.get<com.wingedsheep.engine.mechanics.layers.ContinuousEffectSourceComponent>()
                ?.effects?.any { it.grantsReplacement() } == true
        }
    }

    /**
     * The [emblems] carrying replacement effects of their own (Serra the Benevolent's life-floor
     * emblem). Emblems are never registered in a zone, so replacement read sites that walk the
     * battlefield consult this list beside it.
     */
    val emblemReplacementHolders: List<EntityId>
        get() = if (emblems.isEmpty()) emptyList() else emblems.filter {
            val container = entities[it]
            container != null &&
                container.has<com.wingedsheep.engine.state.components.identity.EmblemSourceComponent>() &&
                container.has<com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent>()
        }

    /**
     * The replacement effects [entityId] currently has, or null when it has none in force: its
     * printed ones plus any a [com.wingedsheep.sdk.scripting.GrantReplacementEffect] gives it
     * (projected, Layer 6).
     * A permanent that has lost all abilities (Humility, Infinite Coursework) or is face down
     * (CR 708.2) keeps its [com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent]
     * in base state, but none of its replacement abilities apply — so every read site that walks
     * permanents for their replacement effects goes through here rather than reading the
     * component directly. The printed ones read as the permanent's text now does (CR 612.1), a
     * granted one as whatever grants it says (CR 612.3), so no read site changes a word again.
     * Emblems and objects off the battlefield have no projection entry and
     * read their component as is.
     */
    fun activeReplacementSource(entityId: EntityId): com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent? {
        val component = getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent>()
        if (component == null && !hasReplacementEffectGrants) return null
        val printed = component?.takeUnless {
            projectedState.hasNoPrintedAbilities(entityId)
        }?.let { source ->
            val effects = source.replacementEffects.applyTextReplacement(
                com.wingedsheep.engine.state.components.identity.TextChanges.of(this, entityId))
            if (effects === source.replacementEffects) source else source.copy(replacementEffects = effects)
        }
        // A granted replacement survives a face-down holder and a removal applied before it in
        // Layer 6 (CR 613.7) — the projection already cleared the grants a later removal took.
        val granted = if (hasReplacementEffectGrants) projectedState.getGrantedReplacementEffects(entityId) else emptyList()
        if (granted.isEmpty()) return printed
        return com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent(
            (printed?.replacementEffects ?: emptyList()) + granted
        )
    }

    @kotlinx.serialization.Transient
    @Volatile
    private var cachedBattlefield: List<EntityId>? = null

    private fun findBattlefield(): List<EntityId> {
        val result = ArrayList<EntityId>()
        for ((key, ids) in zones) {
            if (key.zoneType != Zone.BATTLEFIELD) continue
            // Not a plain loop: this adds the ids as the zone holds them, where a loop boxes each again.
            ids.filterTo(result) { getEntity(it)?.has<PhasedOutComponent>() != true }
        }
        return result
    }

    /** Whether [getBattlefield] is the same as [earlier]'s. If so this state shares its list instead of building one. */
    internal fun keepsBattlefieldOf(earlier: GameState): Boolean {
        val known = earlier.getBattlefield()
        cachedBattlefield?.let { return it == known }
        var at = 0
        for ((key, ids) in zones) {
            if (key.zoneType != Zone.BATTLEFIELD) continue
            for (id in ids) {
                if (getEntity(id)?.has<PhasedOutComponent>() == true) continue
                if (at == known.size || known[at++] != id) return false
            }
        }
        if (at != known.size) return false
        cachedBattlefield = known
        return true
    }

    /**
     * Get all entities physically in the battlefield zone, **including phased-out
     * permanents**. Used by phase-in processing and client rendering, which must see
     * permanents that [getBattlefield] hides.
     */
    fun allBattlefieldEntities(): List<EntityId> {
        val result = ArrayList<EntityId>()
        for ((key, entities) in zones) if (key.zoneType == Zone.BATTLEFIELD) result.addAll(entities)
        return result
    }

    /**
     * Get entities in a player's owner-keyed battlefield zone.
     *
     * **This returns OWNED entities, not CONTROLLED entities.** Control-changing
     * effects (Annex, Threaten, Mind Control) do not move entities between
     * owner-keyed zones — they apply a Layer 2 floating effect that the
     * [projectedState] reads. For game logic that asks "what does this player
     * control?", use [controlledBattlefield] instead.
     *
     * The zone map is the source of truth for **ownership**; controller queries
     * always go through projection (Architecture Principle §2.3).
     */
    fun getBattlefield(playerId: EntityId): List<EntityId> =
        getZone(playerId, Zone.BATTLEFIELD)

    /**
     * Get entities on the battlefield currently **controlled by** [playerId],
     * after Rule 613 continuous effects have been applied (Layer 2 control
     * changes). This is the correct view for almost all game logic — costs,
     * targeting, static-ability scans, replacement-effect dispatch, and so on.
     *
     * Convenience wrapper around [ProjectedState.getBattlefieldControlledBy]
     * that lets executors avoid spelling out `state.projectedState.…` at every
     * call site.
     */
    fun controlledBattlefield(playerId: EntityId): List<EntityId> =
        projectedState.getBattlefieldControlledBy(playerId)

    /**
     * Who controls [entityId] now: the projected controller of a permanent, after control-changing
     * effects (Rule 613, layer 2), else the controller recorded on the object itself. Null when it
     * has none, like a card in a hand.
     *
     * [ControllerComponent] alone is who the permanent *entered* under. A stolen permanent keeps that
     * one, so game logic that asks "who controls this?" asks here.
     */
    fun controllerOf(entityId: EntityId): EntityId? =
        projectedState.getController(entityId) ?: getEntity(entityId)?.get<ControllerComponent>()?.playerId

    /**
     * Get a player's hand.
     */
    fun getHand(playerId: EntityId): List<EntityId> =
        getZone(playerId, Zone.HAND)

    /**
     * Get a player's library.
     */
    fun getLibrary(playerId: EntityId): List<EntityId> =
        getZone(playerId, Zone.LIBRARY)

    /**
     * Get a player's graveyard.
     */
    fun getGraveyard(playerId: EntityId): List<EntityId> =
        getZone(playerId, Zone.GRAVEYARD)

    /**
     * Get a player's exile zone.
     */
    fun getExile(playerId: EntityId): List<EntityId> =
        getZone(playerId, Zone.EXILE)

    /**
     * Remove an entity completely from the game (from all zones).
     */
    fun removeEntity(entityId: EntityId): GameState {
        // Leave the stack first, while the entity still exists, so its last-known spell is kept.
        var newState = if (entityId in stack) removeFromStack(entityId).withoutEntity(entityId) else withoutEntity(entityId)
        // Also remove from all zones
        zones.forEach { (key, ids) ->
            if (entityId in ids) {
                newState = newState.removeFromZone(key, entityId)
            }
        }
        return newState
    }

    // =========================================================================
    // State Transitions
    // =========================================================================

    /**
     * CR 613.7k — the stickers receive successive timestamps immediately after
     * their object's new stamp, preserving the order in which they applied.
     */
    internal fun renewStickerTimestamps(id: EntityId): GameState {
        if (stickerSheets.isEmpty()) return this
        val stickers = getEntity(id)?.get<StickersComponent>() ?: return this
        val placed = stickers.placed.mapIndexed { index, item -> item.copy(timestamp = timestamp + index) }
        return updateEntity(id) { it.with(stickers.copy(placed = placed)) }.copy(timestamp = timestamp + placed.size)
    }

    /**
     * Put [amount] counters of [type] on [entityId]. A counter that gives a keyword gets a timestamp
     * (CR 613.7c) of its own: later than what the same spell or ability did before it, which took the
     * clock's reading without moving it on, and earlier than whatever follows.
     */
    fun addCounters(entityId: EntityId, type: CounterType, amount: Int): GameState {
        val before = if (type.grantedKeyword == null) this else tick()
        val added = before.updateEntity(entityId) {
            it.with((it.get<CountersComponent>() ?: CountersComponent()).withAdded(type, amount, at = before.timestamp))
        }
        return if (type.grantedKeyword == null) added else added.tick()
    }

    /** Advance to the next timestamp (returns new state). */
    fun tick(): GameState = copy(timestamp = timestamp + 1)

    /**
     * Draw a random value, advancing the stored generator. The [draw] lambda receives the current
     * [rng] and returns `(value, nextRng)` — e.g. `state.nextRandom { nextBoolean() }` for a coin
     * flip or `state.nextRandom { shuffle(library) }` for a shuffle. Returns the drawn value paired
     * with the new [GameState] carrying the advanced generator; the caller must thread that state
     * onward, exactly like [tick].
     */
    fun <T> nextRandom(draw: GameRng.() -> Pair<T, GameRng>): Pair<T, GameState> {
        val (value, advanced) = rng.draw()
        return value to copy(rng = advanced)
    }

    /**
     * Mint a fresh, deterministic [EntityId] and return it with the state whose counter has been
     * advanced. Replaces [EntityId.generate] anywhere the id must be reproducible across runs.
     */
    fun newEntity(): Pair<EntityId, GameState> =
        EntityId("e$nextEntityId") to copy(nextEntityId = nextEntityId + 1)

    /**
     * Allocate an opaque, game-local routing token and carry the returned state forward.
     * Equal snapshots allocate equal tokens; distinct allocations along one timeline are unique.
     * These tokens are neither globally unique game IDs nor semantic action identities.
     */
    fun newRoutingId(): Pair<String, GameState> {
        check(nextRoutingId >= 0 && nextRoutingId < Long.MAX_VALUE) { "Routing ID counter exhausted" }
        return "r$nextRoutingId" to copy(nextRoutingId = nextRoutingId + 1)
    }

    /**
     * Set the priority player (returns new state).
     *
     * CR 800.4a / 800.4j: priority that would be given to a player who has left the game
     * passes instead to the next player still in the game. Routing every priority
     * assignment through here means the rest of the engine never has to special-case a
     * departed active player — a turn whose active player has left simply hands each
     * priority window to the next remaining player.
     */
    fun withPriority(playerId: EntityId?): GameState =
        copy(priorityPlayerId = redirectPriorityIfLeft(playerId), priorityPassedBy = emptySet())

    private fun redirectPriorityIfLeft(playerId: EntityId?): EntityId? {
        if (playerId == null) return null
        val hasLeft = getEntity(playerId)
            ?.has<com.wingedsheep.engine.state.components.player.PlayerLostComponent>() == true
        return if (hasLeft) getNextPlayer(playerId) else playerId
    }

    /**
     * Record that a player passed priority (returns new state).
     */
    fun withPriorityPassed(playerId: EntityId): GameState =
        copy(priorityPassedBy = priorityPassedBy + playerId)

    /**
     * Check if all players still in the game have passed priority. Players who have
     * left the game (CR 800.4a) never receive priority, so they are excluded — checking
     * against the full [turnOrder] would deadlock a multiplayer game once a player leaves.
     */
    fun allPlayersPassed(): Boolean = priorityPassedBy.containsAll(activePlayers)

    /**
     * Check if the engine is paused awaiting a decision.
     */
    fun isPaused(): Boolean = pendingDecision != null

    /**
     * The question is stored once, with its answer continuation at the top of the stack.
     */
    val pendingDecision: com.wingedsheep.engine.core.PendingDecision?
        get() = (continuationStack.lastOrNull() as? Suspension)?.question

    /**
     * Queue automatic work before running its nested execution. Player questions must be installed
     * with suspendForDecision so their answer continuation cannot be separated from the question.
     */
    fun pushContinuation(frame: AutomaticContinuation): GameState {
        check(pendingDecision == null) { "Automatic work cannot cover an unanswered suspension" }
        return copy(continuationStack = continuationStack + frame)
    }

    /**
     * Pop the top continuation frame from the stack.
     * Returns the frame and the new state, or null if stack is empty.
     */
    fun popContinuation(): Pair<ContinuationFrame?, GameState> {
        if (continuationStack.isEmpty()) return null to this
        val top = continuationStack.last()
        return top to copy(continuationStack = continuationStack.dropLast(1))
    }

    /**
     * Peek at the top continuation frame without removing it.
     */
    fun peekContinuation(): ContinuationFrame? = continuationStack.lastOrNull()

    /**
     * Add a delayed trigger to the state.
     */
    fun addDelayedTrigger(trigger: DelayedTriggeredAbility): GameState =
        if (trigger.counterWindowEnded(this)) this else copy(delayedTriggers = delayedTriggers + trigger)

    /**
     * Read the cumulative commander damage dealt by [commanderId] to [defendingPlayerId].
     */
    fun commanderDamageOf(commanderId: EntityId, defendingPlayerId: EntityId): Int =
        commanderDamage.firstOrNull {
            it.commanderId == commanderId && it.defendingPlayerId == defendingPlayerId
        }?.amount ?: 0

    /**
     * Increment cumulative commander damage from [commanderId] to [defendingPlayerId] by [amount].
     * Returns a new state with the updated tally. Negative or zero amounts are no-ops.
     */
    fun recordCommanderDamage(
        commanderId: EntityId,
        defendingPlayerId: EntityId,
        amount: Int,
    ): GameState {
        if (amount <= 0) return this
        val idx = commanderDamage.indexOfFirst {
            it.commanderId == commanderId && it.defendingPlayerId == defendingPlayerId
        }
        return if (idx >= 0) {
            val existing = commanderDamage[idx]
            val updated = commanderDamage.toMutableList()
            updated[idx] = existing.copy(amount = existing.amount + amount)
            copy(commanderDamage = updated)
        } else {
            copy(commanderDamage = commanderDamage + CommanderDamageEntry(commanderId, defendingPlayerId, amount))
        }
    }

    /**
     * Remove delayed triggers by their IDs.
     */
    fun removeDelayedTriggers(ids: Set<String>): GameState =
        copy(delayedTriggers = delayedTriggers.filter { it.id !in ids })

    /**
     * Get the next player still in the game in turn order after the given player.
     *
     * Players who have left the game (CR 800.4a) are skipped: priority that would pass
     * to a departed player goes to the next remaining player (CR 800.4a), and a turn a
     * departed player would begin doesn't begin — the next remaining player's turn is
     * next instead (CR 800.4k). If everyone else has left, returns [afterPlayer]
     * (the game-end SBA resolves the single survivor).
     */
    fun getNextPlayer(afterPlayer: EntityId): EntityId {
        val size = turnOrder.size
        if (size == 0) return afterPlayer
        val start = turnOrder.indexOf(afterPlayer)
        for (step in 1..size) {
            val candidate = turnOrder[((start + step) % size + size) % size]
            if (getEntity(candidate)
                    ?.has<com.wingedsheep.engine.state.components.player.PlayerLostComponent>() != true
            ) {
                return candidate
            }
        }
        return afterPlayer
    }

    /**
     * The next player still in the game, in turn order after [afterPlayer], who has **not already
     * passed** in the current priority round — i.e. the seat the priority baton should visit next.
     *
     * Identical to [getNextPlayer] whenever passing is strictly round-robin, which is every
     * non-team game: each seat passes in turn, so the seat after the passer is by construction one
     * that hasn't passed. It only diverges under team priority ([hasPriority]), where a teammate
     * may act — and therefore pass — out of baton order, leaving a seat behind the baton that
     * still owes a pass. Handing the baton to someone who already passed is harmless (they simply
     * pass again) but it costs a real click, so skip them.
     *
     * Falls back to [getNextPlayer] when every other seat has already passed — the caller only
     * reaches here when [allPlayersPassed] is false, so a seat that still owes a pass exists.
     */
    fun nextUnpassedPriorityAfter(afterPlayer: EntityId): EntityId {
        val size = turnOrder.size
        if (size == 0) return afterPlayer
        val start = turnOrder.indexOf(afterPlayer)
        for (step in 1..size) {
            val candidate = turnOrder[((start + step) % size + size) % size]
            if (candidate in priorityPassedBy) continue
            if (getEntity(candidate)
                    ?.has<com.wingedsheep.engine.state.components.player.PlayerLostComponent>() != true
            ) {
                return candidate
            }
        }
        return getNextPlayer(afterPlayer)
    }

    /**
     * Where the priority baton goes once [passer] has passed — the seat rule behind
     * [com.wingedsheep.engine.handlers.actions.priority.PassPriorityHandler].
     *
     * Identical to [getNextPlayer] in every non-team game: the only seat allowed to pass is the
     * baton holder, so `passer` is the holder and the seat after them has by construction not
     * passed. Under team priority (CR 805.5) a teammate may pass **out of baton order**, and then
     * two things differ:
     *
     * - the baton doesn't move at all — its holder hasn't passed yet, and taking their window away
     *   because their partner declined theirs would be exactly backwards;
     * - once it does move, it skips the seats that already passed this round rather than handing
     *   them a window they just declined.
     */
    fun nextPriorityAfterPass(passer: EntityId): EntityId {
        val holder = priorityPlayerId
        if (holder != null && holder != passer && holder !in priorityPassedBy) return holder
        return nextUnpassedPriorityAfter(passer)
    }

    /**
     * Get the previous player still in the game in turn order before the given player — the
     * mirror of [getNextPlayer], walking seats the other way. Players who have left the game
     * (CR 800.4a) are skipped. Used by the attack-right option (CR 803.1b): the player to your
     * right is the previous remaining seat in turn order. Returns [beforePlayer] if everyone
     * else has left.
     */
    fun getPreviousPlayer(beforePlayer: EntityId): EntityId {
        val size = turnOrder.size
        if (size == 0) return beforePlayer
        val start = turnOrder.indexOf(beforePlayer)
        for (step in 1..size) {
            val candidate = turnOrder[((start - step) % size + size) % size]
            if (getEntity(candidate)
                    ?.has<com.wingedsheep.engine.state.components.player.PlayerLostComponent>() != true
            ) {
                return candidate
            }
        }
        return beforePlayer
    }

    companion object {
        /**
         * Create an initial game state for a new game.
         */
        fun initial(playerIds: List<EntityId>): GameState {
            require(playerIds.size >= 2) { "Need at least 2 players" }
            return GameState(
                turnOrder = playerIds,
                activePlayerId = playerIds.first(),
                priorityPlayerId = playerIds.first()
            )
        }
    }
}

/**
 * Key for identifying a specific zone (player + zone type).
 */
@Serializable
data class ZoneKey(
    val ownerId: EntityId,
    val zoneType: Zone
) {
    override fun toString(): String = "${ownerId.value}:${zoneType.name}"
}

/**
 * Cumulative combat damage dealt by a single commander to a single player. Stored as a list of
 * entries (rather than a `Map<Pair<EntityId, EntityId>, Int>`) so kotlinx.serialization can
 * round-trip the state — map keys must be primitives.
 */
@Serializable
data class CommanderDamageEntry(
    val commanderId: EntityId,
    val defendingPlayerId: EntityId,
    val amount: Int,
)

/**
 * Snapshot of a spell's card characteristics at cast time,
 * used for retroactive filter matching (e.g., "did you cast a historic spell this turn?").
 *
 * [spentManaSubtypes] captures the producing-source subtypes of the mana spent to cast the spell —
 * `Subtype.TREASURE` when any was added by tapping a Treasure (see Rain of Riches, "the first spell
 * you cast each turn that mana from a Treasure was spent to cast").
 *
 * [sourceEntityId] is the entity id of the spell on the stack (the card entity that was cast).
 * It lets a resolving spell exclude its own record from a count of spells cast this turn —
 * e.g. Thunder Salvo's "the number of *other* spells you've cast this turn". Null for synthetic
 * records constructed only for retroactive filter matching.
 *
 * [castFromZone] is the zone the spell was cast from (HAND for a normal cast, GRAVEYARD for
 * flashback/forage, EXILE for a plotted/foretold/impulse cast, COMMAND for a commander, …). It
 * lets "you haven't cast a spell *from your hand* this turn" (Inventive Wingsmith, Prairie Dog,
 * Canyon Crab, Emergent Haunting, Wrangler of the Damned) distinguish hand casts from casts
 * originating in any other zone. Null for synthetic records and for casts whose origin zone
 * couldn't be determined.
 */
@Serializable
data class CastSpellRecord(
    val typeLine: TypeLine,
    val manaValue: Int,
    val colors: Set<Color>,
    val isFaceDown: Boolean,
    val spentManaSubtypes: Set<com.wingedsheep.sdk.core.Subtype> = emptySet(),
    val sourceEntityId: EntityId? = null,
    val castFromZone: Zone? = null,
    /**
     * The spell's card name, so name predicates ("the first Otter spell OTHER THAN ALANIA")
     * can match cast records. Null for records predating name tracking; name predicates
     * treat a missing name as unknown (NameEquals fails, so its negation matches).
     */
    val name: String? = null,
    /**
     * Damage this spell has dealt as its own source this turn — every point it dealt while it was
     * a spell on the stack, summed over all its recipients ([com.wingedsheep.engine.handlers.effects.DamageUtils.trackDamageDealt]).
     * Read by `ChooseSpellCastThisTurnEffect` ("the damage dealt by one of those sorcery spells
     * this turn" — Backdraft).
     */
    val damageDealt: Int = 0,
    /**
     * The optional additional cost this cast declared (CR 601.2b) — `ChoiceSlot.KICKED` for a
     * kicked spell, `BARGAINED` for a bargained one, null when it declared none. Lets
     * `CostGating.NthOfTypePerTurn.declaredCost` count "the first kicked spell you cast each turn".
     */
    val declaredCostSlot: com.wingedsheep.sdk.scripting.ChoiceSlot? = null,
    val manaCost: com.wingedsheep.sdk.core.ManaCost? = null,
    /** Zero-based cast order across players. Omitted for the first spell and older saves. */
    val turnIndex: Int? = null,
)

/**
 * A temporary, duration-scoped counter-placement *modifier* — the activated/spell-granted,
 * time-bounded analogue of the static [com.wingedsheep.sdk.scripting.ModifyCounterPlacement]
 * replacement (Hardened Scales). Created by
 * [com.wingedsheep.sdk.scripting.effects.GrantCounterPlacementModifierEffect] and stored on
 * [GameState.activeCounterPlacementModifiers].
 *
 * Controller-scoped exactly like the static version: [controllerId] is the player who controls
 * the effect, and the [recipient] filter ("a creature you control") and the placer gate both
 * resolve relative to *that* player — not to a battlefield permanent's controller. The entry is
 * consulted from the single counter-placement chokepoint
 * ([com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils.applyCounterPlacementModifiers])
 * alongside the battlefield `ModifyCounterPlacement` scan, and is removed when [duration] expires
 * (typically end of turn) by `CleanupPhaseManager.cleanupEndOfTurn`.
 *
 * @property modifier Additional counters placed (negative reduces; chokepoint floors at 0).
 * @property controllerId The player who controls this modifier ("you").
 * @property counterType Which counter kind the modifier applies to; null = every kind.
 * @property recipient Which recipients the modifier applies to, relative to [controllerId].
 * @property duration How long the modifier stays active.
 * @property placer Whose placements it modifies, relative to [controllerId] (You / Any / EachOpponent).
 */
@Serializable
data class ActiveCounterPlacementModifier(
    val modifier: Int,
    val controllerId: EntityId,
    val counterType: com.wingedsheep.sdk.core.CounterType?,
    val recipient: com.wingedsheep.sdk.scripting.events.Recipient,
    val duration: com.wingedsheep.sdk.scripting.Duration,
    val placer: com.wingedsheep.sdk.scripting.references.Player = com.wingedsheep.sdk.scripting.references.Player.You,
)

private val SHARED_OBJECT_ZONES = setOf(Zone.BATTLEFIELD, Zone.STACK, Zone.EXILE, Zone.COMMAND, Zone.ANTE)

private fun initialObjectIdentities(
    entities: Map<EntityId, ComponentContainer>,
    zones: Map<ZoneKey, List<EntityId>>,
    stack: List<EntityId>
): Map<EntityId, ObjectIdentity> {
    val identities = linkedMapOf<EntityId, ObjectIdentity>()
    var generation = 1L
    for ((zone, ids) in zones) for (id in ids) {
        if (id in entities && id !in identities) identities[id] = ObjectIdentity(generation++, zone)
    }
    for (id in stack) {
        if (id in entities && id !in identities) identities[id] = ObjectIdentity(generation++, ZoneKey(id, Zone.STACK))
    }
    return identities
}

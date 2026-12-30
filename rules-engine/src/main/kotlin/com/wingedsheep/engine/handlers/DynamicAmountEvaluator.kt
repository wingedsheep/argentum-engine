package com.wingedsheep.engine.handlers

import com.wingedsheep.engine.handlers.costs.GraveyardTotalExileResolver
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.departedSourceSnapshot
import com.wingedsheep.engine.handlers.effects.lastKnownRead
import com.wingedsheep.engine.handlers.effects.lkiSnapshotFor
import com.wingedsheep.engine.handlers.predicates.isAura
import com.wingedsheep.engine.mechanics.ControllerGrants
import com.wingedsheep.engine.mechanics.ManaValues
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.damagedBySourcesOf
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.blightAmountChoice
import com.wingedsheep.engine.state.components.battlefield.numberChoice
import com.wingedsheep.engine.state.components.battlefield.entitiesChoice
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsStationUsingToughnessComponent
import com.wingedsheep.engine.state.components.battlefield.IncreasesDevotionComponent
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.identity.NumericKeywordValuesComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.identity.roomDoors
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.PlayerCountersRemovedThisTurnComponent
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.state.components.identity.ToxicComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.sdk.scripting.CrewSaddleContribution
import com.wingedsheep.sdk.scripting.CrewSaddleCost
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.AttachmentKind
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.values.ContextPropertyKey
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.TurnTracker
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import kotlin.math.max
import kotlin.math.min
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent

private val BASIC_LAND_SUBTYPES: Set<String> = setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

/**
 * The names of every true card type (CR 205.2a). Used to count "card types" via
 * [Aggregation.DISTINCT_TYPES] without including supertypes/subtypes, which
 * [ProjectedState.getTypes] folds into the same set.
 */
private val CARD_TYPE_NAMES: Set<String> =
    com.wingedsheep.sdk.core.CardType.entries.mapTo(mutableSetOf()) { it.name }

/**
 * The names of every permanent card type (CR 110.4: artifact, battle, creature, enchantment, land,
 * planeswalker). Used to count "permanent types" via [Aggregation.DISTINCT_PERMANENT_TYPES]. Derived
 * from [com.wingedsheep.sdk.core.CardType.isPermanent], so kindred/instant/sorcery are excluded — a
 * kindred permanent (e.g. a kindred enchantment) contributes only its permanent type(s), never
 * "kindred" itself.
 */
private val PERMANENT_TYPE_NAMES: Set<String> =
    com.wingedsheep.sdk.core.CardType.entries.filter { it.isPermanent }.mapTo(mutableSetOf()) { it.name }

/**
 * Every official creature type (CR 205.3m), proper-cased to match the subtype strings carried in
 * [ProjectedState.getSubtypes]. Used by [DynamicAmount.LargestSharedCreatureTypeCount] to keep
 * non-creature subtypes (Equipment, Vehicle, basic land types, …) from polluting the tribe tally.
 */
private val CREATURE_TYPE_NAMES: Set<String> = Subtype.ALL_CREATURE_TYPES.toSet()

/** An entity's printed creature types — every one for a changeling (CR 702.73a). */
private fun baseCreatureTypes(state: GameState, entityId: EntityId): Set<String> {
    val card = state.getEntity(entityId)?.get<CardComponent>() ?: return emptySet()
    if (Keyword.CHANGELING in card.baseKeywords) return CREATURE_TYPE_NAMES
    return card.typeLine.subtypes.mapNotNullTo(mutableSetOf()) { it.value.takeIf { v -> v in CREATURE_TYPE_NAMES } }
}

/** The four creature types a party draws from (CR 700.8), in bit order for [largestParty]. */
private val PARTY_ROLES: List<String> = listOf("Cleric", "Rogue", "Warrior", "Wizard")

/**
 * The most party roles from [role] onward that can be filled, one creature per role, given how many
 * creatures carry each role bitmask. Exhaustive over a 4-role, 15-class space, so it is exact.
 */
private fun largestParty(role: Int, creaturesPerMask: IntArray): Int {
    if (role == PARTY_ROLES.size) return 0
    var best = largestParty(role + 1, creaturesPerMask)
    val bit = 1 shl role
    for (mask in 1 until creaturesPerMask.size) {
        if (mask and bit == 0 || creaturesPerMask[mask] == 0) continue
        creaturesPerMask[mask]--
        best = maxOf(best, 1 + largestParty(role + 1, creaturesPerMask))
        creaturesPerMask[mask]++
        if (best == PARTY_ROLES.size - role) break
    }
    return best
}

/**
 * Evaluates DynamicAmount values against the current game state.
 *
 * DynamicAmount represents values that depend on game state, like
 * "the number of creatures you control" or "your life total".
 */
class DynamicAmountEvaluator(
    /** The condition evaluator that owns this one — see [ConditionEvaluator.amounts]. */
    val conditions: ConditionEvaluator,
    /**
     * Projection used for battlefield reads when the caller doesn't pass one. Default reads
     * the canonical [GameState.projectedState]; the [com.wingedsheep.engine.mechanics.layers.StateProjector]
     * swaps in an empty projection so its internal evaluator never re-enters its own lazy
     * initializer. Only invoked from branches that actually need projection — never eagerly
     * at function entry, otherwise resolution-time `Compare` conditions evaluated mid-layer
     * would recurse.
     */
    private val defaultProjection: (GameState) -> ProjectedState = { it.projectedState }
) {

    /**
     * Resolve the projection for branches that need battlefield reads. Lazy by design:
     * called only inside aggregate / entity-property branches, never at evaluator entry.
     */
    private fun resolveProjection(state: GameState, explicit: ProjectedState?): ProjectedState =
        explicit ?: defaultProjection(state)

    /**
     * Evaluate [amount] for *display*, reporting `null` when [context] cannot determine it yet.
     *
     * [evaluate] answers `0` for a reference that doesn't resolve, which is the right answer when an
     * effect is actually being applied but the wrong one when text is being rendered: a caller can't
     * tell that `0` apart from an amount that genuinely resolved to zero. The gap that matters is the
     * targeting banner — it renders an ability's text *before* the player picks a target, so an
     * amount reading "target's power" cannot resolve by construction, and printing `0` claims a
     * concrete "+0/+0". Description renderers take `null` as "fall back to the amount's own wording".
     *
     * Only entity-reference reads can be undeterminable; every other amount reads state that already
     * exists. Composite amounts are undeterminable if any operand is.
     */
    fun evaluateForDisplay(
        state: GameState,
        amount: DynamicAmount,
        context: EffectContext,
        projectedState: ProjectedState? = null
    ): Int? = if (isDeterminable(state, amount, context)) {
        evaluate(state, amount, context, projectedState)
    } else {
        null
    }

    /**
     * Whether every entity reference inside [amount] binds in [context]. Mirrors the operand
     * structure of [evaluate]; a reference the evaluator would silently read as `0` is the thing
     * being detected, so this walks the same composites [evaluate] recurses through.
     */
    private fun isDeterminable(
        state: GameState,
        amount: DynamicAmount,
        context: EffectContext
    ): Boolean = when (amount) {
        is DynamicAmount.GraveyardRelativeCount ->
            TargetResolutionUtils.resolveTarget(amount.entity, context, state) != null

        is DynamicAmount.EntityProperty ->
            // The enchanted-creature branch of [evaluate] has its own last-known-information
            // fallback and stays determinable even once the aura has detached.
            amount.entity is EffectTarget.EnchantedCreature ||
                TargetResolutionUtils.resolveEntity(amount.entity, context, state) != null

        is DynamicAmount.Add -> isDeterminable(state, amount.left, context) &&
            isDeterminable(state, amount.right, context)
        is DynamicAmount.Subtract -> isDeterminable(state, amount.left, context) &&
            isDeterminable(state, amount.right, context)
        is DynamicAmount.Max -> isDeterminable(state, amount.left, context) &&
            isDeterminable(state, amount.right, context)
        is DynamicAmount.Min -> isDeterminable(state, amount.left, context) &&
            isDeterminable(state, amount.right, context)
        is DynamicAmount.Multiply -> isDeterminable(state, amount.amount, context)
        is DynamicAmount.Power -> isDeterminable(state, amount.exponent, context)
        is DynamicAmount.Divide -> isDeterminable(state, amount.numerator, context) &&
            isDeterminable(state, amount.denominator, context)
        // Both arms, not just the one the condition selects: the text renders before resolution,
        // and the condition itself may not be evaluable in a display-only context either.
        is DynamicAmount.Conditional -> isDeterminable(state, amount.ifTrue, context) &&
            isDeterminable(state, amount.ifFalse, context)
        is DynamicAmount.GreatestAmongPlayers -> isDeterminable(state, amount.inner, context)
        is DynamicAmount.LeastAmongPlayers -> isDeterminable(state, amount.inner, context)

        // Leaves with no entity reference to bind: they read game state, the resolution context
        // or a pipeline slot, each of which [evaluate] answers without a missing referent. A new
        // leaf that names an entity needs a branch of its own, like [DynamicAmount.EntityProperty].
        is DynamicAmount.Aggregate,
        is DynamicAmount.CastChoice,
        is DynamicAmount.CapturedAtCast,
        DynamicAmount.CastX,
        is DynamicAmount.ContextProperty,
        is DynamicAmount.CountPlayersWith,
        DynamicAmount.CraftedMaterialsColorCount,
        DynamicAmount.CraftedMaterialsTotalManaValue,
        DynamicAmount.CraftedMaterialsTotalPower,
        DynamicAmount.CreaturesThatCrewedOrSaddledThisTurn,
        is DynamicAmount.CommanderMaxManaValue,
        is DynamicAmount.CommanderCastCount,
        is DynamicAmount.CommanderColorIdentityCount,
        is DynamicAmount.DevotionTo,
        is DynamicAmount.DistinctCardTypesInCollections,
        is DynamicAmount.DistinctNamesInCollections,
        is DynamicAmount.DistinctColorsManaSpent,
        is DynamicAmount.DistinctEntitiesInCollections,
        is DynamicAmount.Fixed,
        is DynamicAmount.LargestSharedCreatureTypeCount,
        is DynamicAmount.PartySize,
        is DynamicAmount.LastKnownDamageDealtToSource,
        is DynamicAmount.LastKnownSourceCounters,
        is DynamicAmount.LifeTotal,
        is DynamicAmount.ManaOfColorSpent,
        is DynamicAmount.ManaSpentFromSubtype,
        DynamicAmount.SnowManaSpent,
        is DynamicAmount.ManaSpentOnX,
        is DynamicAmount.SumOfCollection,
        is DynamicAmount.TallyInCollection,
        DynamicAmount.PermanentsSacrificedThisWay,
        DynamicAmount.CountersRemovedAsCost,
        is DynamicAmount.PlayerCount,
        is DynamicAmount.PlayerCounterCount,
        is DynamicAmount.CardsCycledThisGame,
        is DynamicAmount.SpellsCastThisGame,
        is DynamicAmount.ExtraTurnsBegunThisGame,
        is DynamicAmount.Speed,
        is DynamicAmount.DungeonsCompleted,
        is DynamicAmount.SpellsCastLastTurn,
        is DynamicAmount.DamageSourcesThisTurn,
        is DynamicAmount.PermanentsSacrificedThisTurn,
        is DynamicAmount.SpellsCastThisTurn,
        is DynamicAmount.DraftCount, is DynamicAmount.StartingDeckSize, is DynamicAmount.StartingLifeTotal,
        DynamicAmount.StationCharge,
        is DynamicAmount.StoredCardManaValue,
        is DynamicAmount.SubtypeEnteredUnderControlThisTurn,
        is DynamicAmount.PermanentsEnteredUnderControlThisTurn,
        is DynamicAmount.CardTypeEnteredUnderControlLastTurn,
        is DynamicAmount.CreaturesDiedThisTurnMatching,
        DynamicAmount.TotalManaSpent,
        DynamicAmount.TotalPowerSacrificedThisWay,
        is DynamicAmount.TurnTracking,
        is DynamicAmount.UnlockedDoors,
        is DynamicAmount.UnspentMana,
        DynamicAmount.XValue -> true

        // A pipeline number a step writes during resolution isn't there while the spell or
        // ability waits on the stack; [evaluate] would read the missing slot as 0, so the text
        // keeps "that much" until the slot is bound (Backdraft, Galvanic Discharge).
        is DynamicAmount.VariableReference -> amount.variableName.let { name ->
            if (name.endsWith("_count")) name.removeSuffix("_count") in context.pipeline.storedCollections
            else name in context.pipeline.storedNumbers
        }
    }

    /**
     * Evaluate a DynamicAmount to get an actual integer value.
     *
     * @param projectedState Optional pre-computed projected state for battlefield reads.
     *   When provided, takes priority over [defaultProjection]. Mid-projection callers
     *   ([com.wingedsheep.engine.mechanics.layers.EffectApplicator]) pass their intermediate
     *   snapshot so layer-by-layer changes are visible to nested aggregates.
     */
    fun evaluate(
        state: GameState,
        amount: DynamicAmount,
        context: EffectContext,
        projectedState: ProjectedState? = null
    ): Int {
        return when (amount) {
            is DynamicAmount.Fixed -> amount.amount

            is DynamicAmount.XValue -> context.xValue ?: 0

            // Counters the source had as it last existed on the battlefield (CR 113.7a / 608.2h).
            // Two snapshots feed this, and they never both apply to one resolution: the cost-payment
            // one, taken when a self-exile / self-sacrifice cost wiped the counters (Lost Isle
            // Calling), and the leaves-the-battlefield one carried on a dies/leaves trigger
            // (Nine-Lives Familiar's "if it had a revival counter on it"). Prefer the cost snapshot
            // and fall back to the trigger's, so either path reads the pre-departure count rather
            // than zero.
            is DynamicAmount.LastKnownSourceCounters -> {
                val snapshot = context.lastKnownSourceCounters
                    .ifEmpty { context.triggerContext?.lastKnownCounters ?: emptyMap() }
                amount.counterType?.let { snapshot[it] ?: 0 } ?: snapshot.values.sum()
            }

            // Damage dealt to the source this turn, summed over the per-source record captured
            // onto the ZoneChangeEvent when the permanent left the battlefield, so a dies trigger
            // still reads it after the entity is gone. Each source is judged as it stood when it
            // dealt the damage; "you" in the filter is the ability's controller.
            is DynamicAmount.LastKnownDamageDealtToSource -> evaluateLastKnownDamageDealtToSource(state, amount, context)

            // The {X} this object was cast with, read off the current object regardless of zone.
            // Reads, in order: the durable CastChoicesComponent on the battlefield permanent (and
            // for a later activated ability); the SpellOnStackComponent while the object is still
            // on the stack (its own resolution and a "when you cast this spell" trigger, since the
            // trigger source is the spell entity); then the resolution context's xValue, which
            // carries the cast X as last-known information into dies/leaves triggers (from the
            // leave ZoneChangeEvent).
            is DynamicAmount.CastX -> {
                val source = context.sourceId?.let { state.getEntity(it) }
                source?.get<CastChoicesComponent>()?.x
                    ?: source?.get<SpellOnStackComponent>()?.xValue
                    ?: context.xValue
                    ?: 0
            }

            // A number frozen as the source spell was cast (CR 601.2i). The entity keeps its id
            // across hand→stack→battlefield, so the sourceId locates it: the permanent a permanent
            // spell became reads it off its durable cast-choices bag (its enters trigger or
            // enters-with replacement), the spell still on the stack off SpellOnStackComponent.
            // The source's own enters trigger reads the snapshot frozen when it triggered first, so
            // the source leaving in response doesn't lose it.
            is DynamicAmount.CapturedAtCast -> evaluateCapturedAtCast(state, amount, context)

            // A numeric value locked in for a ChoiceSlot, read off the durable cast-choices bag on
            // the source, falling back to the resolution context so an instant/sorcery that never
            // becomes a permanent still resolves it from what was paid at cast.
            is DynamicAmount.CastChoice -> evaluateCastChoice(state, amount, context)

            // A resolving spell carries its own total; any other reader (the permanent's own
            // enters trigger, a cast trigger) falls back to the source's recorded payment, the
            // same snapshot-then-entity read as ManaOfColorSpent below. Covers generic/colorless.
            is DynamicAmount.TotalManaSpent -> evaluateTotalManaSpent(state, context)

            // Distinct colors of mana spent to cast the source (Converge / Sunburst). Read off
            // the source entity's recorded payment via the shared reader so it resolves at ETB
            // (EntersWithDynamicCounters) as well as mid-resolution; falls through to the context
            // total being irrelevant — color breakdown only lives on the entity's components.
            // ACTIVATION reads the resolving ability's own saved payment instead.
            is DynamicAmount.DistinctColorsManaSpent -> when (amount.payment) {
                com.wingedsheep.sdk.scripting.values.ManaPayment.CAST ->
                    context.sourceId?.let { ManaSpentReader.distinctColorsSpent(state, it) } ?: 0
                com.wingedsheep.sdk.scripting.values.ManaPayment.ACTIVATION ->
                    context.manaSpent?.distinctColors ?: 0
                com.wingedsheep.sdk.scripting.values.ManaPayment.KEYWORD_COST ->
                    context.triggerContext?.keywordCostManaSpent?.distinctColors ?: 0
            }

            is DynamicAmount.ManaSpentFromSubtype -> when (amount.payment) {
                com.wingedsheep.sdk.scripting.values.ManaPayment.CAST ->
                    context.sourceId?.let { ManaSpentReader.subtypeSpent(state, it, amount.subtype) } ?: 0
                com.wingedsheep.sdk.scripting.values.ManaPayment.ACTIVATION ->
                    context.manaSpent?.provenance?.bySubtype?.get(amount.subtype) ?: 0
                com.wingedsheep.sdk.scripting.values.ManaPayment.KEYWORD_COST ->
                    context.triggerContext?.keywordCostManaSpent?.provenance?.bySubtype?.get(amount.subtype) ?: 0
            }

            // Same snapshot-then-entity read as SnowManaSpent: a cast trigger outlives the spell.
            is DynamicAmount.ManaOfColorSpent -> when (amount.payment) {
                com.wingedsheep.sdk.scripting.values.ManaPayment.CAST -> context.sourceId?.let { sourceId ->
                    context.triggerContext?.takeIf { it.triggeringEntityId == sourceId }?.selfCastManaSpent
                        ?.let { ManaSpentReader.colorSpent(it, amount.color) }
                        ?: ManaSpentReader.colorSpent(state, sourceId, amount.color)
                } ?: 0
                com.wingedsheep.sdk.scripting.values.ManaPayment.ACTIVATION -> context.manaSpent?.of(amount.color) ?: 0
                com.wingedsheep.sdk.scripting.values.ManaPayment.KEYWORD_COST ->
                    context.triggerContext?.keywordCostManaSpent?.of(amount.color) ?: 0
            }

            // A cast trigger carries its own payment snapshot (it outlives the spell object);
            // otherwise the source's stack component or cast record holds it.
            DynamicAmount.SnowManaSpent -> context.sourceId?.let { sourceId ->
                context.triggerContext?.takeIf { it.triggeringEntityId == sourceId }?.selfCastManaSpent?.snowSpent
                    ?: ManaSpentReader.snowSpent(state, sourceId)
            } ?: 0

            is DynamicAmount.ManaSpentOnX -> context.manaSpentOnXByColor[amount.color] ?: 0

            is DynamicAmount.LifeTotal -> {
                val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
                val playerId = playerIds.firstOrNull() ?: return 0
                state.lifeTotal(playerId)
            }

            is DynamicAmount.DraftCount -> {
                val notes = state.getEntity(context.controllerId)
                    ?.get<com.wingedsheep.engine.state.components.player.DraftNotesComponent>()?.notes ?: return 0
                notes.numbers[amount.ability] ?: notes.removed[amount.ability].orEmpty().size
            }

            is DynamicAmount.StartingDeckSize -> {
                val player = resolveUnifiedPlayerIds(state, amount.player, context, projectedState).firstOrNull() ?: return 0
                state.getEntity(player)?.get<PlayerComponent>()?.startingDeckSize ?: 0
            }

            is DynamicAmount.StartingLifeTotal -> {
                val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
                val playerId = playerIds.firstOrNull() ?: return 0
                state.getEntity(playerId)?.get<PlayerComponent>()?.startingLifeTotal ?: 20
            }

            // A player's speed, 0–4 (CR 702.179). "No speed" reads as 0 per CR 702.179f, which
            // GameState.speed already returns, so there is no has-speed branch here. Speed is not
            // pooled in team games, unlike life and poison.
            is DynamicAmount.Speed -> {
                val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
                val playerId = playerIds.firstOrNull() ?: return 0
                state.speed(playerId)
            }

            // Dungeons completed this game (CR 309.7), optionally of one dungeon by name or once per name.
            is DynamicAmount.DungeonsCompleted -> {
                val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
                val playerId = playerIds.firstOrNull() ?: return 0
                com.wingedsheep.engine.mechanics.dungeon.DungeonService.completedCount(state, playerId, amount.dungeon, amount.distinctNames)
            }

            // Unspent mana in the player's pool: the whole pool (Ozai, the Phoenix King's "six or
            // more unspent mana") or one colour of it, restricted entries of that colour included
            // (Omnath, Locus of Mana's "each unspent green mana"), colorless counted as a type of
            // its own (Doubling Cube, CR 106.1b). Reads the base-state
            // ManaPoolComponent, which is unaffected by continuous projection.
            is DynamicAmount.UnspentMana -> evaluateUnspentMana(state, amount, context, projectedState)

            // How many counters of a given kind a player has (poison, energy — CR 122.1, 107.14).
            // Reads the same CountersComponent as any battlefield permanent, just keyed to the
            // player entity, so this shares counterCountOf with EntityNumericProperty.CounterCount.
            // A multi-player scope (EachOpponent) sums, like every other player-keyed count; it
            // used to read only the first opponent, silently ignoring the rest in multiplayer.
            // "An opponent has N or more" is a per-player test: GreatestAmongPlayers over You.
            is DynamicAmount.PlayerCounterCount ->
                resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
                    .sumOf { counterCountOf(state, it, amount.counterType) }

            is DynamicAmount.CardsCycledThisGame ->
                resolveUnifiedPlayerIds(state, amount.player, context, projectedState).sumOf { playerId ->
                    state.getEntity(playerId)
                        ?.get<com.wingedsheep.engine.state.components.player.CardsCycledThisGameComponent>()
                        ?.count(amount.cardName) ?: 0
                }

            is DynamicAmount.SpellsCastThisGame ->
                resolveUnifiedPlayerIds(state, amount.player, context, projectedState).sumOf { playerId ->
                    state.getEntity(playerId)
                        ?.get<com.wingedsheep.engine.state.components.player.SpellsCastThisGameComponent>()
                        ?.count(amount.cardName) ?: 0
                }

            is DynamicAmount.ExtraTurnsBegunThisGame ->
                resolveUnifiedPlayerIds(state, amount.player, context, projectedState).sumOf { playerId ->
                    state.getEntity(playerId)
                        ?.get<com.wingedsheep.engine.state.components.player.ExtraTurnsComponent>()
                        ?.begun ?: 0
                }

            // Unlocked doors among Rooms the player controls (CR 709.5). Reads per-face door
            // state off each Room's RoomComponent — a single Room entity can contribute two
            // doors, so this can't go through the entity-level AggregateBattlefield. Controller
            // is read from projection so control-changing effects move a Room's doors with it.
            is DynamicAmount.UnlockedDoors -> evaluateUnlockedDoors(state, amount, context, projectedState)

            is DynamicAmount.VariableReference -> {
                val name = amount.variableName
                if (name.endsWith("_count")) {
                    val collectionName = name.removeSuffix("_count")
                    context.pipeline.storedCollections[collectionName]?.size ?: 0
                } else {
                    context.pipeline.storedNumbers[name] ?: 0
                }
            }

            is DynamicAmount.StoredCardManaValue -> evaluateStoredCardManaValue(state, amount, context)

            is DynamicAmount.TallyInCollection -> {
                val entries = context.pipeline.storedCollections[amount.collectionName] ?: return 0
                val playerId = TargetResolutionUtils.resolvePlayerRef(amount.player, context, state, projectedState) ?: return 0
                entries.count { it == playerId }
            }

            is DynamicAmount.DistinctEntitiesInCollections -> {
                amount.collections
                    .flatMap { context.pipeline.storedCollections[it].orEmpty() }
                    .distinct()
                    .size
            }

            is DynamicAmount.DistinctCardTypesInCollections -> evaluateDistinctCardTypesInCollections(state, amount, context)

            is DynamicAmount.DistinctNamesInCollections -> evaluateDistinctNamesInCollections(state, amount, context)

            is DynamicAmount.SumOfCollection -> {
                val cards = context.pipeline.storedCollections[amount.collectionName] ?: return 0
                cards.sumOf { cardId ->
                    if (cardId in context.pipeline.storedCollections[com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + amount.collectionName].orEmpty()) 0
                    else departedManaValue(context, cardId).takeIf { amount.measure is com.wingedsheep.sdk.scripting.costs.CardMeasure.ManaValue }
                        ?: GraveyardTotalExileResolver.weightOf(state, cardId, amount.measure)
                }
            }

            // Math operations — propagate [projectedState] so a mid-projection caller's
            // intermediate snapshot survives nested aggregates. Arithmetic is saturating
            // (GameLimits.*Clamped): a "twice the number of X" / doubling chain must clamp at
            // MAX_QUANTITY, never silently overflow `Int` to a negative value.
            is DynamicAmount.Add ->
                GameLimits.addClamped(
                    evaluate(state, amount.left, context, projectedState),
                    evaluate(state, amount.right, context, projectedState)
                )

            is DynamicAmount.Subtract ->
                GameLimits.subClamped(
                    evaluate(state, amount.left, context, projectedState),
                    evaluate(state, amount.right, context, projectedState)
                )

            is DynamicAmount.Multiply ->
                GameLimits.mulClamped(
                    evaluate(state, amount.amount, context, projectedState),
                    amount.multiplier
                )

            is DynamicAmount.Power ->
                GameLimits.powClamped(
                    amount.base,
                    evaluate(state, amount.exponent, context, projectedState)
                )

            is DynamicAmount.Max ->
                max(evaluate(state, amount.left, context, projectedState), evaluate(state, amount.right, context, projectedState))

            is DynamicAmount.Min ->
                min(evaluate(state, amount.left, context, projectedState), evaluate(state, amount.right, context, projectedState))

            is DynamicAmount.ContextProperty -> evaluateContextProperty(state, amount.key, context)

            // Battlefield / zone aggregates — propagate the explicit snapshot (may be null);
            // each helper decides whether it actually needs to reach for [defaultProjection].
            // Doing this eagerly here would touch [state.projectedState] for non-battlefield
            // zones (e.g., GRAVEYARD `AggregateZone`), which infinitely recurses if a mid-projection
            // caller (a `ConditionalStaticAbility` condition evaluated inside [EffectApplicator])
            // reaches this branch through a default-constructed [ConditionEvaluator].
            is DynamicAmount.GraveyardRelativeCount -> evaluateGraveyardRelativeCount(state, amount, context, projectedState)

            is DynamicAmount.Aggregate ->
                evaluateAggregate(state, amount, context, projectedState)

            // "the greatest <inner> a player controls / has" — the one aggregation whose boundary is
            // the *player* rather than the object, so it cannot be an `Aggregation` on the two
            // primitives above: those flatten every player's objects into one list before
            // aggregating. Each iteration rebinds the controller so `Player.You` inside [inner]
            // means the player being measured, exactly as `ForEachPlayerEffect` does.
            is DynamicAmount.GreatestAmongPlayers -> {
                val current = resolveUnifiedPlayerIds(state, amount.players, context, projectedState)
                // Damage history includes a player who has since lost (Lightning Phoenix).
                // Preserve that scope when comparing individual opponents instead of summing them.
                val inner = amount.inner as? DynamicAmount.TurnTracking
                val players = if (inner?.player == Player.You && inner.tracker in COUNTS_DEPARTED_OPPONENTS)
                    opponentsIncludingDeparted(state, amount.players, context, current)
                else current
                players.maxOfOrNull { playerId ->
                    evaluate(state, amount.inner, context.forIteratedPlayer(playerId), projectedState)
                } ?: 0
            }

            // The minimum twin: "the player who controls the fewest" (Balance).
            is DynamicAmount.LeastAmongPlayers ->
                resolveUnifiedPlayerIds(state, amount.players, context, projectedState).minOfOrNull { playerId ->
                    evaluate(state, amount.inner, context.forIteratedPlayer(playerId), projectedState)
                } ?: 0

            // The number of colors in a player's commanders' color identity (CR 903.4) — the union
            // across a Partner / Background pair. No commander (or a registry-free evaluator, with no
            // definitions to read identity off) reads 0: CR 903.4f's "won't do anything". A *cost*
            // priced from it is unpayable instead — see CostAtomAmounts.
            is DynamicAmount.CommanderMaxManaValue -> {
                resolveUnifiedPlayerIds(state, amount.player, context, projectedState).maxOfOrNull { player ->
                    state.getEntity(player)?.get<CommanderRegistryComponent>()?.commanderIds.orEmpty()
                        .maxOfOrNull { ManaValues.of(state, it) } ?: 0
                } ?: 0
            }
            is DynamicAmount.CommanderCastCount -> {
                amount.commander?.let { commander ->
                    // A commander retains its designation and cast history across zone changes.
                    val id = context.resolveTarget(commander) ?: return 0
                    return state.getEntity(id)?.get<CommanderComponent>()?.castsFromCommandZone ?: 0
                }
                val playerId = resolveUnifiedPlayerIds(state, amount.player, context, projectedState).firstOrNull()
                    ?: return 0
                state.getEntity(playerId)?.get<CommanderRegistryComponent>()?.commanderIds.orEmpty().sumOf {
                    state.getEntity(it)?.get<CommanderComponent>()?.castsFromCommandZone ?: 0
                }
            }
            is DynamicAmount.CommanderColorIdentityCount -> {
                val playerId = resolveUnifiedPlayerIds(state, amount.player, context, projectedState).firstOrNull()
                    ?: return 0
                predicates.commanderColorIdentity(state, playerId)?.size ?: 0
            }

            // Devotion (CR 700.5): the number of mana symbols of the named colors among the mana
            // costs of permanents the player controls. Hybrid ({W/U}), monocolored hybrid ({2/B}),
            // and Phyrexian ({B/P}) symbols each count toward their color(s); a symbol matching more
            // than one of the requested colors is still counted once. Controller is read from
            // projection so control-changing effects are honored (700.5a). Face-down permanents have
            // no mana cost (CR 708.2a) and contribute nothing. A permanent with ModifyDevotion
            // (Altar of the Pantheon) adds its amount to every devotion count of its controller's —
            // even after it loses its abilities, per the Altar's ruling.
            is DynamicAmount.DevotionTo -> evaluateDevotionTo(state, amount, context, projectedState)

            is DynamicAmount.Conditional -> {
                // Thread the caller's projection: a CDA ("*/*") is evaluated mid-projection, and a
                // condition that reads the source's characteristics (Gaea's Liege's "is attacking")
                // would otherwise re-enter GameState.projectedState and recurse.
                val met = conditions.evaluate(state, amount.condition, context, projectedState)
                if (met) evaluate(state, amount.ifTrue, context, projectedState)
                else evaluate(state, amount.ifFalse, context, projectedState)
            }

            // "For each opponent" / "for each other player" — how many players the scope names.
            // resolveUnifiedPlayerIds already yields only players still in the game, so a pod that
            // has lost a player reports the live number (CR 800.4a).
            is DynamicAmount.PlayerCount -> if (amount.lost) state.turnOrder.size - state.activePlayers.size
                else resolveUnifiedPlayerIds(state, amount.scope, context, projectedState).size

            is DynamicAmount.CountPlayersWith -> {
                val eval = conditions
                val playerIds = resolveUnifiedPlayerIds(state, amount.scope, context, projectedState)
                playerIds.count { playerId ->
                    eval.evaluate(state, amount.condition, context.forIteratedPlayer(playerId))
                }
            }

            // Composable entity property — replaces SourcePower, TargetPower, CountersOnSelf, etc.
            is DynamicAmount.EntityProperty -> evaluateEntityProperty(state, amount, context, projectedState)

            // Station charge amount (CR 702.184a): charge counters equal to the power of the
            // creature tapped to pay the station cost. CR 702.184c lets a static ability change
            // which characteristic is counted; Tapestry Warden's [GrantsStationUsingToughnessComponent]
            // substitutes toughness when toughness > power. Reads with last-known information if the
            // tapped creature has left the battlefield (CR 113.7a). Keeping this on its own node
            // confines the substitution to station abilities.
            is DynamicAmount.StationCharge -> evaluateStationCharge(state, context, projectedState)

            is DynamicAmount.Divide -> {
                val num = evaluate(state, amount.numerator, context, projectedState)
                val den = evaluate(state, amount.denominator, context, projectedState)
                if (den == 0) return 0
                if (amount.roundUp) {
                    (num + den - 1) / den
                } else {
                    num / den
                }
            }

            is DynamicAmount.TurnTracking -> evaluateTurnTracking(state, amount, context, projectedState)

            // Each player's frozen record of the sources that dealt them damage this turn, counted
            // once per source object (Admiral Beckett Brass, Blitzball, Inferno Trap).
            is DynamicAmount.DamageSourcesThisTurn -> {
                val you = context.controllerId
                resolveUnifiedPlayerIds(state, amount.player, context, projectedState).sumOf { playerId ->
                    state.getEntity(playerId)
                        ?.get<com.wingedsheep.engine.state.components.player.DamageReceivedSourcesThisTurnComponent>()
                        ?.countMatching(amount.sourceFilter, you, amount.combatOnly, state, context.sourceId, context.objectReferences.source) ?: 0
                }
            }
            is DynamicAmount.PermanentsSacrificedThisTurn -> evaluatePermanentsSacrificedThisTurn(state, amount, context, projectedState)
            is DynamicAmount.SpellsCastThisTurn -> evaluateSpellsCastThisTurn(state, amount, context, projectedState)

            is DynamicAmount.SpellsCastLastTurn ->
                resolveUnifiedPlayerIds(state, amount.player, context, projectedState).sumOf { playerId ->
                    state.previousTurnSpellCountsByPlayer[playerId] ?: 0
                }

            is DynamicAmount.CraftedMaterialsTotalPower -> evaluateCraftedMaterialsTotalPower(state, context, projectedState)

            is DynamicAmount.CraftedMaterialsTotalManaValue -> evaluateCraftedMaterialsTotalManaValue(state, context)

            is DynamicAmount.CraftedMaterialsColorCount -> evaluateCraftedMaterialsColorCount(state, context, projectedState)

            is DynamicAmount.CreaturesThatCrewedOrSaddledThisTurn -> {
                val sourceId = context.sourceId
                if (sourceId == null) 0 else {
                    state.getEntity(sourceId)
                        ?.get<com.wingedsheep.engine.state.components.battlefield.CrewSaddleContributorsComponent>()
                        ?.creatureIds?.size ?: 0
                }
            }

            // Matched against each entry's frozen characteristics, not the permanent as it is now.
            is DynamicAmount.PermanentsEnteredUnderControlThisTurn -> evaluatePermanentsEnteredUnderControlThisTurn(state, amount, context, projectedState)

            is DynamicAmount.CardTypeEnteredUnderControlLastTurn -> evaluateCardTypeEnteredUnderControlLastTurn(state, amount, context, projectedState)

            is DynamicAmount.SubtypeEnteredUnderControlThisTurn -> evaluateSubtypeEnteredUnderControlThisTurn(state, amount, context, projectedState)

            // One record per death, holding that creature's last-known (projected) characteristics,
            // token status, controller and owner — so a creature that was a Zubera only through a
            // continuous effect still counts, and an owner filter ("put into your graveyard") reads
            // the owner every seat's record froze rather than the controller it is filed under.
            is DynamicAmount.CreaturesDiedThisTurnMatching -> evaluateCreaturesDiedThisTurnMatching(state, amount, context, projectedState)

            is DynamicAmount.PermanentsSacrificedThisWay -> sacrificedFor(state, context).size
            is DynamicAmount.CountersRemovedAsCost -> context.countersRemovedAsCost

            // "Their total power" over the same snapshots — last-known power as each permanent was
            // sacrificed (Rule 608.2h), because they are all in the graveyard by the time a later
            // sibling effect asks. A snapshot with no power at all (a sacrificed noncreature) adds
            // nothing rather than being an error: "sacrifice any number of other creatures" is the
            // only shape that reaches here today, but the amount is defined over permanents.
            is DynamicAmount.TotalPowerSacrificedThisWay ->
                sacrificedFor(state, context).sumOf { it.power ?: 0 }

            // "The greatest number of creatures you control that have a creature type in common"
            // (White Lotus Tile). For every creature type present among the player's creatures,
            // tally how many of those creatures have it, then take the max. A creature with several
            // creature types feeds each of its tribes (a Bird Soldier adds to both the Bird and the
            // Soldier tally); a Changeling — projected to ALL_CREATURE_TYPES (StateProjector) — feeds
            // every tribe. Reads projected subtypes so type-changing effects and Changeling are
            // honored (CLAUDE.md battlefield-projection rule), restricting to actual creature types so
            // artifact/land subtypes can't inflate the count. Zero when no creature shares a type.
            is DynamicAmount.LargestSharedCreatureTypeCount -> evaluateLargestSharedCreatureTypeCount(state, amount, context, projectedState)

            // CR 700.8: one Cleric, one Rogue, one Warrior and one Wizard at most. Each creature is
            // reduced to the bitmask of party roles it can fill (projected subtypes, so Changeling
            // and type-changing effects count); CR 700.8b's "count it the way that gives the highest
            // result" is then a maximum matching of roles to creatures, found by trying each role
            // against each mask class still available — at most 4 roles over 15 classes.
            is DynamicAmount.PartySize -> evaluatePartySize(state, amount, context, projectedState)

        }
    }

    // Branches of [evaluate], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
    // compilation (see MethodSizeTest).

    private fun evaluateLastKnownDamageDealtToSource(
        state: GameState,
        amount: DynamicAmount.LastKnownDamageDealtToSource,
        context: EffectContext,
    ): Int {
        val sourceFilter = amount.sourceFilter
        return context.triggerContext?.lastKnownDamageSources.orEmpty().sumOf { source ->
            val counted = !(amount.excludeSelf && source.sourceId == context.sourceId) &&
                (sourceFilter == null || source.matches(sourceFilter, context.controllerId, state))
            if (counted) source.amount else 0
        }
    }

    private fun evaluateCapturedAtCast(
        state: GameState,
        amount: DynamicAmount.CapturedAtCast,
        context: EffectContext,
    ): Int {
        val source = context.sourceId?.let { state.getEntity(it) }
        return context.triggerContext?.takeIf { it.triggeringEntityId == context.sourceId }
            ?.selfCastTimeValues?.get(amount.captureName)
            ?: source?.get<CastChoicesComponent>()?.castTimeValues?.get(amount.captureName)
            ?: source?.get<SpellOnStackComponent>()?.castTimeValues?.get(amount.captureName)
            ?: 0
    }

    private fun evaluateCastChoice(
        state: GameState,
        amount: DynamicAmount.CastChoice,
        context: EffectContext,
    ): Int {
        val source = context.sourceId?.let { state.getEntity(it) }
        val branchSnapshot = context.triggerContext
            ?.takeIf { it.triggeringEntityId == context.sourceId }?.selfCastAdditionalCostChoices
        val branch = branchSnapshot?.get(amount.slot)
            ?: source?.get<SpellOnStackComponent>()?.additionalCostChoices?.get(amount.slot)
        return if (branchSnapshot != null && amount.slot == com.wingedsheep.sdk.scripting.ChoiceSlot.ADDITIONAL_COST_BRANCH) {
            branchSnapshot[amount.slot] ?: 0
        } else if (branch != null) {
            branch
        } else when (amount.slot) {
            com.wingedsheep.sdk.scripting.ChoiceSlot.BLIGHT_AMOUNT ->
                source?.blightAmountChoice() ?: context.additionalCostBlightAmount
            // "The number of creatures that convoked it" (CR 702.51c) — every creature
            // that tapped, even one that has since left; the spell's own record while it
            // is still on the stack.
            com.wingedsheep.sdk.scripting.ChoiceSlot.CONVOKED_CREATURES ->
                source?.entitiesChoice(amount.slot)?.entityIds?.size
                    ?: source?.get<SpellOnStackComponent>()?.convokedCreatures?.size
                    ?: 0
            // "The number of cards exiled with its delve ability" (CR 702.66a).
            com.wingedsheep.sdk.scripting.ChoiceSlot.DELVED_CARDS ->
                source?.entitiesChoice(amount.slot)?.entityIds?.size
                    ?: source?.get<SpellOnStackComponent>()?.delvedCards?.size
                    ?: 0
            // Any other numeric slot (e.g. CHOSEN_NUMBER for Shapeshifter) is read
            // generically off the durable cast-choices bag as a NumberChoice — or, once an
            // ability's source has left the battlefield, off its last-known snapshot
            // (CR 113.7a), never off a new object that has since returned.
            // Last of all, the count announced for this very cast (CR 601.2b) when the
            // spell doesn't exist yet: the enumerator offering and the validator checking
            // "another target for each time this spell was kicked" (Comet Storm).
            else -> context.departedSourceSnapshot()?.let { it.numberChoices[amount.slot] ?: 0 }
                ?: source?.numberChoice(amount.slot)
                ?: context.declaredCostTimes.takeIf { context.declaredCostSlot == amount.slot }
                ?: 0
        }
    }

    private fun evaluateTotalManaSpent(
        state: GameState,
        context: EffectContext,
    ): Int {
        return context.totalManaSpent.takeIf { it > 0 }
            ?: context.sourceId?.let { sourceId ->
                context.triggerContext?.takeIf { it.triggeringEntityId == sourceId }?.selfCastManaSpent
                    ?.let { ManaSpentReader.totalSpent(it) }
                    ?: ManaSpentReader.totalSpent(state, sourceId)
            } ?: 0
    }

    private fun evaluateUnspentMana(
        state: GameState,
        amount: DynamicAmount.UnspentMana,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
        val playerId = playerIds.firstOrNull() ?: return 0
        val pool = state.getEntity(playerId)?.get<ManaPoolComponent>() ?: return 0
        val type = amount.manaType
        return if (type == null) pool.total
        else {
            val color = type.color
            val unrestricted = if (color == null) pool.colorless else pool.getAmount(color)
            unrestricted + pool.restrictedMana.count { it.color == color }
        }
    }

    private fun evaluateUnlockedDoors(
        state: GameState,
        amount: DynamicAmount.UnlockedDoors,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState).toSet()
        val projection = resolveProjection(state, projectedState)
        val rooms = state.getBattlefield().mapNotNull { entityId ->
            val room = state.getEntity(entityId)?.roomDoors ?: return@mapNotNull null
            if (controllerOf(state, projection, entityId) in playerIds) room else null
        }
        return if (amount.distinctNames) {
            rooms.flatMapTo(mutableSetOf()) { room ->
                room.faces.filter { it.id in room.unlocked }.map { it.name }
            }.size
        } else {
            rooms.sumOf { it.unlocked.size }
        }
    }

    private fun evaluateStoredCardManaValue(
        state: GameState,
        amount: DynamicAmount.StoredCardManaValue,
        context: EffectContext,
    ): Int {
        val cards = context.pipeline.storedCollections[amount.collectionName] ?: return 0
        val cardId = cards.firstOrNull() ?: return 0
        if (cardId in context.pipeline.storedCollections[com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + amount.collectionName].orEmpty()) return 0
        return state.getEntity(cardId)?.get<CardComponent>()?.manaValue ?: 0
    }

    private fun evaluateDistinctCardTypesInCollections(
        state: GameState,
        amount: DynamicAmount.DistinctCardTypesInCollections,
        context: EffectContext,
    ): Int {
        // Union the card types across every card in the named collections (read by entity
        // id, so still correct after the cards moved to a graveyard). Mirrors the
        // LINKED_EXILE_DISTINCT_CARD_TYPE_COUNT counting logic.
        val cardTypes = mutableSetOf<com.wingedsheep.sdk.core.CardType>()
        for (collectionName in amount.collections) {
            for (cardId in context.pipeline.storedCollections[collectionName].orEmpty()) {
                if (cardId in context.pipeline.storedCollections[com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + collectionName].orEmpty()) continue
                val card = state.getEntity(cardId)?.get<CardComponent>() ?: continue
                cardTypes.addAll(card.typeLine.cardTypes)
            }
        }
        return cardTypes.size
    }

    private fun evaluateDistinctNamesInCollections(
        state: GameState,
        amount: DynamicAmount.DistinctNamesInCollections,
        context: EffectContext,
    ): Int {
        // Same reading as DistinctCardTypesInCollections, keyed by card name instead.
        val names = mutableSetOf<String>()
        for (collectionName in amount.collections) {
            for (cardId in context.pipeline.storedCollections[collectionName].orEmpty()) {
                if (cardId in context.pipeline.storedCollections[com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + collectionName].orEmpty()) continue
                val card = state.getEntity(cardId)?.get<CardComponent>() ?: continue
                names.add(card.name)
            }
        }
        return names.size
    }

    private fun evaluateGraveyardRelativeCount(
        state: GameState,
        amount: DynamicAmount.GraveyardRelativeCount,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val id = TargetResolutionUtils.resolveTarget(amount.entity, context, state)
        val zone = id?.let { state.logicalZone(it) }
        return if (zone?.zoneType != Zone.GRAVEYARD) 0 else {
            val cards = state.getZone(zone)
            val index = cards.indexOf(id)
            if (index < 0) 0 else {
                val predicateContext = PredicateContext.fromEffectContext(context)
                // Reuse the caller's intermediate projection during layer evaluation.
                val projection = resolveProjection(state, projectedState)
                cards.indices.count { i ->
                    (if (amount.above) i > index else i < index) &&
                        conditions.predicates.matches(state, projection, cards[i], amount.filter, predicateContext)
                }
            }
        }
    }

    private fun evaluateDevotionTo(
        state: GameState,
        amount: DynamicAmount.DevotionTo,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState).toSet()
        if (playerIds.isEmpty()) return 0
        val projection = resolveProjection(state, projectedState)
        val wanted = if (amount.ofChosenColor) amount.colors.toSet() + listOfNotNull(context.chosenColor)
            else amount.colors.toSet()
        if (wanted.isEmpty()) return 0
        return state.getBattlefield().sumOf { entityId ->
            if (controllerOf(state, projection, entityId) !in playerIds) return@sumOf 0
            val entity = state.getEntity(entityId) ?: return@sumOf 0
            if (entity.has<FaceDownComponent>()) return@sumOf 0
            val bonus = entity.get<IncreasesDevotionComponent>()?.amount?.takeUnless { projection.hasNoPrintedAbilities(entityId) } ?: 0
            val cost = entity.get<CardComponent>()?.manaCost ?: return@sumOf bonus
            cost.coloredSymbolCount(wanted) + bonus
        }
    }

    private fun evaluateEntityProperty(
        state: GameState,
        amount: DynamicAmount.EntityProperty,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val entityId = TargetResolutionUtils.resolveEntity(amount.entity, context, state)
        if (amount.numericProperty == EntityNumericProperty.EnlistmentsThisCombat ||
            amount.numericProperty == EntityNumericProperty.RegenerationsThisTurn) {
            val reference = when (amount.entity) {
                EffectTarget.Self -> if (context.objectReferences.captured) context.objectReferences.origin
                    else entityId?.let(state::objectRef)
                EffectTarget.TriggeringEntity -> if (context.objectReferences.captured) context.objectReferences.triggering
                    else context.triggerContext?.triggeringObject ?: entityId?.let(state::objectRef)
                EffectTarget.IterationEntity -> context.objectReferences.iteration?.let { it.objectRef }
                    ?: if (context.objectReferences.iteration != null) null else entityId?.let(state::objectRef)
                else -> entityId?.let { context.lkiSnapshotFor(amount.entity, it)?.objectRef ?: state.objectRef(it) }
            }
            val records = if (amount.numericProperty == EntityNumericProperty.RegenerationsThisTurn)
                state.regenerationsThisTurn else state.enlistmentsThisCombat
            return if (reference == null) 0 else records.count { it == reference }
        }
        // Enchanted-creature power reads use last-known information when the source aura
        // has detached: the enchanted creature (and the aura) can leave the battlefield
        // before the ability resolves — e.g. removed in response to the aura's ETB
        // trigger — and "deals damage equal to its power" must use the power as it last
        // existed on the battlefield (CR 608.2h). Captured at trigger time.
        if (amount.entity is EffectTarget.EnchantedCreature &&
            amount.numericProperty is EntityNumericProperty.Power &&
            (entityId == null || context.lkiSnapshotFor(amount.entity, entityId) == null) &&
            (entityId == null || entityId !in state.getBattlefield())
        ) {
            return context.triggerContext?.enchantedCreatureLastKnownPower ?: 0
        }
        if (entityId == null) return 0
        // A spell target that left the stack without resolving keeps the mana value it had
        // there, its X included (CR 202.3e, CR 608.2h): "counter target spell … where X is
        // that spell's mana value" reads it after the counter (Hurl into History).
        if (amount.numericProperty == EntityNumericProperty.ManaValue && entityId !in state.stack &&
            TargetResolutionUtils.chosenTargetOf(amount.entity, context) is com.wingedsheep.engine.state.components.stack.ChosenTarget.Spell
        ) {
            ManaValues.ofDepartedSpell(state, entityId)?.let { return it }
        }
        val pipelineTarget = amount.entity as? EffectTarget.PipelineTarget
        if (pipelineTarget != null && entityId in context.pipeline.storedCollections[
                com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + pipelineTarget.collectionName
            ].orEmpty()) return 0
        // An object that has left is read as it last existed ([lastKnownRead]). A property the snapshot
        // doesn't hold falls through to base characteristics.
        context.lastKnownRead(amount.entity, entityId, state)?.let { snapshot ->
            when (val property = amount.numericProperty) {
                is EntityNumericProperty.Power -> {
                    if (snapshot.typeLine?.isCreature == false) return 0
                    snapshot.power?.let { return it }
                }
                is EntityNumericProperty.Toughness -> {
                    if (snapshot.typeLine?.isCreature == false) return 0
                    snapshot.toughness?.let { return it }
                }
                is EntityNumericProperty.BasePower -> {
                    if (snapshot.typeLine?.isCreature == false) return 0
                    snapshot.basePower?.let { return it }
                }
                is EntityNumericProperty.BaseToughness -> {
                    if (snapshot.typeLine?.isCreature == false) return 0
                    snapshot.baseToughness?.let { return it }
                }
                is EntityNumericProperty.KeywordValue ->
                    snapshot.lookBackGrants?.dynamicKeywordValues?.get(property.keyword)?.let { return it }
                is EntityNumericProperty.ManaValue -> snapshot.manaValue?.let { return it }
                is EntityNumericProperty.TimesMutated -> snapshot.timesMutated?.let { return it }
                is EntityNumericProperty.NameStickers ->
                    return com.wingedsheep.engine.state.components.identity.StickersComponent(snapshot.stickers).countNames(property)
                EntityNumericProperty.GenericManaAmount -> return snapshot.genericManaAmount
                EntityNumericProperty.TypeLineCount -> snapshot.typeLine?.let {
                    return it.supertypes.size + it.cardTypes.size + it.subtypes.size
                }
                is EntityNumericProperty.ColorCount -> snapshot.colors?.let { return it.size }
                // The mana cost it had on the battlefield (Fiery Bombardment's "the sacrificed
                // creature's mana cost"): its copiable values, so a copy reads the copied cost
                // and a token that has ceased to exist still counts; face-down had none
                // (CR 708.2a). The card in the graveyard is a new object (CR 400.7).
                is EntityNumericProperty.ColoredManaSymbolCount -> if (snapshot.wasFaceDown) return 0
                    else snapshot.copiableCard?.let { return it.manaCost.coloredSymbolCount(property.colors.toSet()) }
                EntityNumericProperty.CounterKindCount -> return snapshot.counters.count { (_, n) -> n > 0 }
                is EntityNumericProperty.CounterCount -> return property.counterType?.let { type -> snapshot.counters[type] ?: 0 } ?: snapshot.totalCounters
                // The attachments and their controllers as the permanent last existed —
                // the unattached-Aura SBA has usually swept the Auras off by now (Hateful Eidolon).
                is EntityNumericProperty.AttachmentCount -> {
                    val controllers = attachmentControllers(state, property, context, projectedState)
                    val subtype = attachmentKindSubtype(property.kind)
                    return snapshot.attachments.count { attachment ->
                        (controllers == null || attachment.controllerId in controllers) &&
                            (subtype == null || attachment.hasSubtype(subtype))
                    }
                }
                else -> { /* fall through to base characteristics */ }
            }
        }
        return resolveNumericProperty(state, entityId, amount.numericProperty, context, useProjected = true, explicitProjected = projectedState)
    }

    private fun evaluateStationCharge(
        state: GameState,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val entityId = context.tappedPermanents.firstOrNull() ?: return 0
        val snapshot = context.tappedEntitySnapshots.firstOrNull { it.entityId == entityId }
        val useSnapshot = snapshot != null && entityId !in state.getBattlefield()
        val power = if (useSnapshot) snapshot.power ?: 0
            else resolveNumericProperty(state, entityId, EntityNumericProperty.Power, context, useProjected = true, explicitProjected = projectedState)
        val toughness = if (useSnapshot) snapshot.toughness ?: 0
            else resolveNumericProperty(state, entityId, EntityNumericProperty.Toughness, context, useProjected = true, explicitProjected = projectedState)
        val registry = predicates.cardRegistry
        val abilities = when {
            registry == null -> emptyList()
            useSnapshot -> if (snapshot?.lostAllAbilities == true) emptyList()
                else snapshot?.name?.let { registry.getCard(it) }?.script?.staticAbilities.orEmpty()
            else -> state.functioningPrintedStatics(entityId, registry) +
                (projectedState ?: state.projectedState).liveStaticGrantsOn(entityId)
        }
        val contribution = abilities.filterIsInstance<CrewSaddleContribution>()
            .filter { CrewSaddleCost.STATION in it.costs }
            .maxOfOrNull { power * it.multiplier + it.modifier } ?: power
        return if (toughness > contribution &&
            controllerHasStationUsingToughness(state, entityId, snapshot?.controllerId)
        ) toughness else contribution
    }

    private inline fun <reified T : Component> Collection<EntityId>.sumTracked(
        state: GameState,
        noinline read: (T) -> Int?,
    ): Int = sumTracked(state, T::class.java, read)

    @Suppress("UNCHECKED_CAST")
    private fun <T : Component> Collection<EntityId>.sumTracked(
        state: GameState,
        type: Class<T>,
        read: (T) -> Int?,
    ): Int = sumOf { playerId -> (state.getEntity(playerId)?.components?.get(type) as T?)?.let(read) ?: 0 }

    private inline fun <reified T : Component> Collection<EntityId>.countTracked(state: GameState): Int =
        count { playerId -> state.getEntity(playerId)?.has<T>() == true }

    private fun evaluateTurnTracking(
        state: GameState,
        amount: DynamicAmount.TurnTracking,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val current = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
        val playerIds = if (amount.tracker in COUNTS_DEPARTED_OPPONENTS)
            opponentsIncludingDeparted(state, amount.player, context, current) else current
        return when (amount.tracker) {
            TurnTracker.CREATURES_DIED -> everyoneIncludingDeparted(state, amount.player, playerIds)
                .sumTracked<com.wingedsheep.engine.state.components.player.CreaturesDiedThisTurnComponent>(state) { it.count }
            // Player.Each sums every seat, which is the game-wide "artifacts that were put
            // into graveyards from the battlefield this turn" (Anzrag's Rampage).
            TurnTracker.ATTRACTIONS_VISITED -> playerIds.sumOf { state.attractionsVisitedThisTurn[it].orEmpty().size }
            TurnTracker.DICE_ROLLED -> playerIds.sumOf { player ->
                val results = state.dieResultsThisTurn[player].orEmpty()
                amount.dieResult?.let { result -> results.count { it == result } }
                    ?: (results.size + state.planarRollsThisTurn.getOrDefault(player, 0))
            }
            TurnTracker.ARTIFACTS_DIED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.ArtifactsDiedThisTurnComponent>(state) { it.count }
            TurnTracker.PERMANENTS_PUT_INTO_GRAVEYARD_FROM_BATTLEFIELD -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentsPutIntoGraveyardFromBattlefieldThisTurnComponent>(state) { it.count }
            TurnTracker.NONTOKEN_CREATURES_DIED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.NonTokenCreaturesDiedThisTurnComponent>(state) { it.count }
            TurnTracker.CREATURES_LEFT_BATTLEFIELD -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CreatureLeftBattlefieldThisTurnComponent>(state) { it.count }
            TurnTracker.OPPONENT_CREATURES_EXILED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.OpponentCreaturesExiledThisTurnComponent>(state) { it.count }
            TurnTracker.OPPONENTS_WHO_LOST_LIFE -> {
                val controllerId = context.controllerId
                state.turnOrder
                    .filter { state.areOpponents(it, controllerId) }
                    .count { opponentId ->
                        state.getEntity(opponentId)
                            ?.get<com.wingedsheep.engine.state.components.player.LifeLostThisTurnComponent>() != null
                    }
            }
            // Damage dealt to opponents who have since lost the game still counts
            // (Notorious Throng, Chandra's Incinerator rulings): their damage history stays
            // on their entity, so widen EachOpponent back past the active-player filter.
            TurnTracker.DAMAGE_RECEIVED -> playerIds
                .sumOf { playerId ->
                    state.getEntity(playerId)
                        ?.get<com.wingedsheep.engine.state.components.player.DamageReceivedThisTurnComponent>()
                        ?.amount ?: 0
                }
            TurnTracker.NONCOMBAT_DAMAGE_RECEIVED -> {
                playerIds.sumOf { playerId ->
                    state.getEntity(playerId)
                        ?.get<com.wingedsheep.engine.state.components.player.DamageReceivedThisTurnComponent>()
                        ?.noncombatAmount ?: 0
                }
            }
            TurnTracker.DAMAGE_RECEIVED_FROM_ARTIFACTS -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.DamageReceivedFromArtifactsThisTurnComponent>(state) { it.amount }
            // Read off the source's own damage memory, which survives its move off the
            // battlefield as last-known information (CR 113.7a).
            TurnTracker.DAMAGE_RECEIVED_FROM_SOURCE -> {
                val memory = context.sourceId?.let { state.getEntity(it) }
                    ?.get<com.wingedsheep.engine.state.components.battlefield.DealtDamageToThisGameComponent>()
                playerIds.sumOf { playerId -> memory?.damageDealtToOnTurn(playerId, state.turnNumber) ?: 0 }
            }
            TurnTracker.LIFE_GAINED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.LifeGainedAmountThisTurnComponent>(state) { it.amount }
            TurnTracker.LIFE_LOST -> {
                // "A player other than you lost life" also sees someone who has since left the game.
                val players = if (amount.player == Player.EachOtherPlayer) state.turnOrder - context.controllerId else playerIds
                players.countTracked<com.wingedsheep.engine.state.components.player.LifeLostThisTurnComponent>(state)
            }
            TurnTracker.LIFE_LOST_AMOUNT -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.LifeLostAmountThisTurnComponent>(state) { it.amount }
            TurnTracker.LIFE_LOST_LAST_TURN -> playerIds.count { it in state.playersWhoLostLifeLastTurn }
            TurnTracker.PLAYER_ATTACKED -> playerIds.countTracked<com.wingedsheep.engine.state.components.combat.PlayerAttackedThisTurnComponent>(state)
            TurnTracker.OPPONENTS_ATTACKED_THIS_COMBAT ->
                playerIds.sumTracked<com.wingedsheep.engine.state.components.combat.PlayerAttackersThisCombatComponent>(state) {
                    it.defendingPlayerIds?.size
                }
            TurnTracker.OPPONENTS_ATTACKED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.combat.PlayerAttackedPlayersThisTurnComponent>(state) { it.defendingPlayerIds?.size }
            TurnTracker.CREATURES_ATTACKED_THIS_COMBAT -> playerIds.sumTracked<com.wingedsheep.engine.state.components.combat.PlayerAttackersThisCombatComponent>(state) { it.attackerIds?.size }
            TurnTracker.DEALT_COMBAT_DAMAGE -> playerIds
                .countTracked<com.wingedsheep.engine.state.components.player.WasDealtCombatDamageThisTurnComponent>(state)
            TurnTracker.DEALT_NONCOMBAT_DAMAGE -> playerIds.count { it in state.playersDealtNoncombatDamageThisTurn }
            TurnTracker.DEALT_NONCOMBAT_DAMAGE_LAST_TURN -> playerIds.count { it in state.playersDealtNoncombatDamageLastTurn }
            TurnTracker.PERMANENT_DEALT_EXCESS_DAMAGE ->
                playerIds.count { it in state.playersWithPermanentDealtExcessDamageThisTurn }
            TurnTracker.DEALT_COMBAT_DAMAGE_SINCE_YOUR_LAST_TURN ->
                playerIds.count { it in state.playersDealtCombatDamageSinceTheirLastTurn }
            TurnTracker.SPELLS_CAST_DURING_THEIR_LAST_TURN -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.LastTurnActivityComponent>(state) { it.spellsCast }
            TurnTracker.NONTOKEN_PERMANENTS_PUT_DURING_THEIR_LAST_TURN -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.LastTurnActivityComponent>(state) { it.nontokenPermanentsPutOntoBattlefield }
            TurnTracker.COUNTERS_PUT_ON_CREATURE -> playerIds.countTracked<com.wingedsheep.engine.state.components.player.PutCounterOnCreatureThisTurnComponent>(state)
            TurnTracker.LANDS_TAPPED_FOR_MANA ->
                playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentAbilitiesActivatedThisTurnComponent>(state) {
                    it.landsTappedForMana
                }
            TurnTracker.LANDS_PLAYED -> playerIds.sumOf { playerId ->
                val landDrops = state.getEntity(playerId)
                    ?.get<com.wingedsheep.engine.state.components.player.LandDropsComponent>()
                    ?: return@sumOf 0
                landDrops.playedThisTurn
            }
            TurnTracker.LANDS_ENTERED_UNDER_CONTROL -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>(state) { it.countOfType(com.wingedsheep.sdk.core.CardType.LAND) }
            TurnTracker.NONLAND_PERMANENTS_ENTERED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>(state) { it.countNonland() }
            TurnTracker.CREATURES_ENTERED_UNDER_CONTROL -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>(state) { it.countOfType(com.wingedsheep.sdk.core.CardType.CREATURE) }
            TurnTracker.NONTOKEN_CREATURES_ENTERED_UNDER_CONTROL -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>(state) { it.entries?.count { !it.isToken && com.wingedsheep.sdk.core.CardType.CREATURE in it.cardTypes } }
            TurnTracker.CARDS_CYCLED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CycledThisTurnComponent>(state) { it.count }
            TurnTracker.TOKENS_CREATED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>(state) { it.countTokens() }
            TurnTracker.SCRIED_OR_SURVEILED -> playerIds.countTracked<com.wingedsheep.engine.state.components.player.ScriedOrSurveiledThisTurnComponent>(state)
            TurnTracker.SURVEILED -> playerIds.countTracked<com.wingedsheep.engine.state.components.player.SurveiledThisTurnComponent>(state)
            TurnTracker.CREATURE_CARDS_LEFT_GRAVEYARD ->
                playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsLeftGraveyardThisTurnComponent>(state) { it.creatures }
            TurnTracker.CARDS_LEFT_GRAVEYARD -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsLeftGraveyardThisTurnComponent>(state) { it.count }
            TurnTracker.PERMANENTS_PUT_INTO_HAND_FROM_BATTLEFIELD -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentsPutIntoHandFromBattlefieldThisTurnComponent>(state) { it.count }
            TurnTracker.DESCENDED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PlayerDescendedThisTurnComponent>(state) { it.count }
            TurnTracker.CREATURE_CARDS_PUT_INTO_GRAVEYARD -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CreatureCardsPutIntoGraveyardThisTurnComponent>(state) { it.count }
            TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_LIBRARY -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardByOriginThisTurnComponent>(state) { it.count(Zone.LIBRARY) }
            TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_HAND -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardByOriginThisTurnComponent>(state) { it.count(Zone.HAND) }
            TurnTracker.CARDS_PUT_INTO_GRAVEYARD_NOT_FROM_BATTLEFIELD ->
                playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardByOriginThisTurnComponent>(state) {
                    it.counts.values.sum() - it.count(Zone.BATTLEFIELD)
                }
            TurnTracker.CARDS_PUT_INTO_GRAVEYARD -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardThisTurnComponent>(state) { it.cardIds?.size }
            TurnTracker.CARDS_DRAWN_LAST_TURN -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent>(state) { it.lastTurnCount }
            TurnTracker.CARDS_DRAWN -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent>(state) { it.count }
            // A snapshot, written for every player in the untap step. Missing only before
            // the game's first untap step has run, where a live hand read is the same
            // answer — no card can have moved yet.
            TurnTracker.CARDS_IN_HAND_AT_TURN_START -> playerIds.sumOf { playerId ->
                state.getEntity(playerId)
                    ?.get<com.wingedsheep.engine.state.components.player.CardsInHandAtTurnStartComponent>()
                    ?.count
                    ?: state.getZone(
                        com.wingedsheep.engine.state.ZoneKey(playerId, Zone.HAND)
                    ).size
            }
            // Same untap-step snapshot. Before the first untap step every land is still
            // untapped where it entered, so a live count is the same answer.
            TurnTracker.UNTAPPED_LANDS_AT_TURN_START -> playerIds.sumOf { playerId ->
                state.getEntity(playerId)
                    ?.get<com.wingedsheep.engine.state.components.player.UntappedLandsAtTurnStartComponent>()
                    ?.count
                    ?: state.controlledBattlefield(playerId).count { id ->
                        state.projectedState.hasType(id, "LAND") &&
                            state.getEntity(id)?.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>() != true
                    }
            }
            TurnTracker.CARDS_DISCARDED -> playerIds
                .sumTracked<com.wingedsheep.engine.state.components.player.CardsDiscardedThisTurnComponent>(state) { it.count }
            TurnTracker.CARDS_PUT_INTO_EXILE -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.CardsPutIntoExileThisTurnComponent>(state) { it.count }
            TurnTracker.RED_NONCOMBAT_DAMAGE_DEALT -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.RedNoncombatDamageDealtThisTurnComponent>(state) { it.amount }
            // Distinct source objects, so a multi-player scope unions rather than sums —
            // the same object can't be controlled by two players at once, but summing set
            // sizes across players is the same number either way.
            TurnTracker.GREATEST_DAMAGE_DEALT -> everyoneIncludingDeparted(state, amount.player, playerIds).maxOfOrNull {
                state.getEntity(it)?.get<com.wingedsheep.engine.state.components.player.DamageSourcesThisTurnComponent>()?.greatestAmount ?: 0
            } ?: 0
            TurnTracker.CREATURES_DEALT_COMBAT_DAMAGE_TO_PLAYER ->
                playerIds.sumTracked<com.wingedsheep.engine.state.components.player.DamageSourcesThisTurnComponent>(state) { it.creaturesThatHitPlayersInCombat?.size }
            TurnTracker.DAMAGE_SOURCES -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.DamageSourcesThisTurnComponent>(state) { it.sources?.size }
            TurnTracker.DISTINCT_BENDS -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.BendsThisTurnComponent>(state) { it.types?.size }
            TurnTracker.GRAVEYARD_ABILITIES_ACTIVATED ->
                playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PermanentAbilitiesActivatedThisTurnComponent>(state) { it.graveyardActivations }
            TurnTracker.LOYALTY_ABILITIES_ACTIVATED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.LoyaltyAbilitiesActivatedThisTurnComponent>(state) { it.count }
            TurnTracker.DILEMMAS_FACED -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.DilemmasFacedThisTurnComponent>(state) { it.count }
            TurnTracker.ENERGY_PAID_OR_LOST -> playerIds.sumTracked<PlayerCountersRemovedThisTurnComponent>(state) { it.count(CounterType.ENERGY) }
            TurnTracker.PLUS_ONE_COUNTERS_PUT_ON_YOUR_CREATURES -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.PlusOneCountersPutOnYourCreaturesThisTurnComponent>(state) { it.count }
            TurnTracker.LIBRARY_SEARCHES -> playerIds.sumTracked<com.wingedsheep.engine.state.components.player.LibrariesSearchedThisTurnComponent>(state) { it.count }
        }
    }

    private fun evaluatePermanentsSacrificedThisTurn(
        state: GameState,
        amount: DynamicAmount.PermanentsSacrificedThisTurn,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val predicateContext = PredicateContext.fromEffectContext(context)
        val players = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
        val sacrifices = players.asSequence().flatMap { playerId ->
            state.getEntity(playerId)
                ?.get<com.wingedsheep.engine.state.components.player.PermanentsSacrificedThisTurnComponent>()
                ?.sacrificed.orEmpty()
        }.filter { predicates.matchesSnapshot(state, it, amount.filter, predicateContext) }
        return if (amount.countDistinctCardTypes) {
            sacrifices.flatMap { it.typeLine?.cardTypes.orEmpty() }.distinct().count()
        } else sacrifices.count()
    }

    private fun evaluateSpellsCastThisTurn(
        state: GameState,
        amount: DynamicAmount.SpellsCastThisTurn,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
        // excludeSelf drops the resolving spell's own record, matched by the spell's
        // stack entity id (CastSpellRecord.sourceEntityId == context.sourceId).
        val selfId = if (amount.excludeSelf) context.sourceId else null
        // Same reason as the condition form: a cast-history filter may name a value
        // captured into the pipeline earlier in this resolution.
        val predicateContext = PredicateContext.fromEffectContext(context)
        fun matches(record: com.wingedsheep.engine.state.CastSpellRecord) =
            (selfId == null || record.sourceEntityId != selfId) &&
                // Zone qualifier is checked independently of the filter (see condition note).
                (amount.fromZone == null || record.castFromZone == amount.fromZone) &&
                predicates.matchesFilter(record, amount.filter, predicateContext, state)
        // Count earlier casts across players at the same boundary, even if a player responded
        // after the trigger was put on the stack. Old saves have only local cast order.
        val cutoff = if (amount.beforeTriggeringSpell && context.triggeringEntityId != null) {
            state.spellsCastThisTurnByPlayer.values.firstNotNullOfOrNull { casts ->
                casts.lastOrNull { it.sourceEntityId == context.triggeringEntityId }?.turnIndex
            }
        } else null
        fun history(playerId: EntityId): List<com.wingedsheep.engine.state.CastSpellRecord> {
            val records = state.spellsCastThisTurnByPlayer[playerId] ?: emptyList()
            if (!amount.beforeTriggeringSpell) return records
            if (cutoff != null) return records.takeWhile { (it.turnIndex ?: -1) < cutoff }
            val boundary = records.indexOfLast { it.sourceEntityId == context.triggeringEntityId }
            return if (boundary < 0) emptyList() else records.subList(0, boundary)
        }
        if (amount.aggregation != com.wingedsheep.sdk.scripting.values.Aggregation.COUNT) {
            // The mana value is the only property a cast record keeps (SpellsCastThisTurn requires it).
            val values = playerIds.flatMap { history(it) }.filter(::matches).map { it.manaValue }
            return when (amount.aggregation) {
                com.wingedsheep.sdk.scripting.values.Aggregation.SUM -> values.sum()
                com.wingedsheep.sdk.scripting.values.Aggregation.MAX -> values.maxOrNull() ?: 0
                else -> values.minOrNull() ?: 0
            }
        }
        return if (amount.countDistinctCardTypes) {
            // "for each card type among spells you've cast this turn" — union the card types
            // across every matching record (an artifact creature spell counts for both).
            playerIds
                .flatMap { history(it) }
                .filter { matches(it) }
                .flatMap { it.typeLine.cardTypes }
                .toSet()
                .size
        } else {
            playerIds.sumOf { playerId -> history(playerId).count { matches(it) } }
        }
    }

    private fun evaluateCraftedMaterialsTotalPower(
        state: GameState,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val sourceId = context.sourceId
        return if (sourceId == null) 0 else {
            val materials = state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent>()
            if (materials == null) 0 else {
                var total = 0
                for (exiledId in materials.exiledIds) {
                    total += offBattlefieldStat(state, exiledId, isPower = true, projectedState) ?: 0
                }
                total
            }
        }
    }

    private fun evaluateCraftedMaterialsTotalManaValue(
        state: GameState,
        context: EffectContext,
    ): Int {
        val sourceId = context.sourceId
        return if (sourceId == null) 0 else {
            state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent>()
                ?.exiledIds
                ?.sumOf { exiledId -> state.getEntity(exiledId)?.get<CardComponent>()?.manaValue ?: 0 }
                ?: 0
        }
    }

    private fun evaluateCraftedMaterialsColorCount(
        state: GameState,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val sourceId = context.sourceId
        return if (sourceId == null) 0 else {
            state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent>()
                ?.exiledIds
                ?.flatMap { exiledId -> resolveProjection(state, projectedState).colorSetOf(exiledId) }
                ?.toSet()?.size
                ?: 0
        }
    }

    private fun evaluatePermanentsEnteredUnderControlThisTurn(
        state: GameState,
        amount: DynamicAmount.PermanentsEnteredUnderControlThisTurn,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val predicateContext = PredicateContext.fromEffectContext(context)
        val source = context.sourceId.takeIf { amount.excludeSource }
        val timestamp = source?.let { state.getEntity(it)?.get<BattlefieldEntryTimestampComponent>()?.timestamp }
        return resolveUnifiedPlayerIds(state, amount.player, context, projectedState).sumOf { playerId ->
            state.getEntity(playerId)
                ?.get<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>()
                ?.entries
                ?.count { record ->
                    val self = source != null && record.entityId == source &&
                        (timestamp == null || record.entryTimestamp == null || record.entryTimestamp == timestamp)
                    !self && predicates.matchesSnapshot(state, record.asSnapshot(), amount.filter, predicateContext)
                }
                ?: 0
        }
    }

    private fun evaluateCardTypeEnteredUnderControlLastTurn(
        state: GameState,
        amount: DynamicAmount.CardTypeEnteredUnderControlLastTurn,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val sourceId = if (amount.excludeSource) context.sourceId else null
        val sourceTimestamp = sourceId?.let {
            state.getEntity(it)?.get<BattlefieldEntryTimestampComponent>()?.timestamp
        }
        return resolveUnifiedPlayerIds(state, amount.player, context, projectedState).sumOf { playerId ->
            val record = state.getEntity(playerId)
                ?.get<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlLastTurnComponent>()
                ?.takeIf { it.turnNumber == state.turnNumber - 1 }
            record?.entries.orEmpty().count { rec ->
                amount.cardType in rec.cardTypes && !(
                    rec.entityId == sourceId &&
                        (sourceTimestamp == null || rec.entryTimestamp == null || rec.entryTimestamp == sourceTimestamp)
                    )
            }
        }
    }

    private fun evaluateSubtypeEnteredUnderControlThisTurn(
        state: GameState,
        amount: DynamicAmount.SubtypeEnteredUnderControlThisTurn,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState)
        val wanted = amount.subtypes.map { it.value }
        val excludeId = if (amount.excludeTriggeringEntity) context.triggeringEntityId else null
        // "Another" drops only the source's current object: an earlier entry under the
        // same id, before it left and returned, was a different object (CR 400.7). A
        // source that has since left keeps no timestamp, so all of its entries drop.
        val sourceId = if (amount.excludeSource) context.sourceId else null
        val sourceTimestamp = sourceId?.let {
            state.getEntity(it)?.get<BattlefieldEntryTimestampComponent>()?.timestamp
        }
        fun isSource(rec: com.wingedsheep.engine.state.components.player.EnteredPermanentRecord) =
            rec.entityId == sourceId &&
                (sourceTimestamp == null || rec.entryTimestamp == null || rec.entryTimestamp == sourceTimestamp)
        return playerIds.sumOf { playerId ->
            val entries = state.getEntity(playerId)
                ?.get<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>()
                ?.entries
                ?: emptyList()
            // Any-of over the wanted subtypes, counted per *entry* — an entry carrying two
            // of them ("Mounts and/or Vehicles") still contributes 1.
            entries.count { rec ->
                rec.entityId != excludeId && !isSource(rec) &&
                    rec.subtypes.any { have -> wanted.any { have.equals(it, ignoreCase = true) } }
            }
        }
    }

    private fun evaluateCreaturesDiedThisTurnMatching(
        state: GameState,
        amount: DynamicAmount.CreaturesDiedThisTurnMatching,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val predicateContext = PredicateContext.fromEffectContext(context)
        return resolveUnifiedPlayerIds(state, amount.player, context, projectedState).sumOf { playerId ->
            state.getEntity(playerId)
                ?.get<com.wingedsheep.engine.state.components.player.CreatureDeathsThisTurnComponent>()
                ?.deaths
                ?.sumOf { snapshot ->
                    if (!predicates.matchesSnapshot(state, snapshot, amount.filter, predicateContext)) 0
                    else when (amount.sum) {
                        CardNumericProperty.POWER -> snapshot.power ?: 0
                        CardNumericProperty.TOUGHNESS -> snapshot.toughness ?: 0
                        else -> 1
                    }
                }
                ?: 0
        }
    }

    private fun evaluateLargestSharedCreatureTypeCount(
        state: GameState,
        amount: DynamicAmount.LargestSharedCreatureTypeCount,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState).toSet()
        if (playerIds.isEmpty()) return 0
        val projection = resolveProjection(state, projectedState)
        val tally = HashMap<String, Int>()
        for (entityId in state.getBattlefield()) {
            if (controllerOf(state, projection, entityId) !in playerIds) continue
            if (!projection.isCreature(entityId)) continue
            val subtypes = projection.getSubtypes(entityId).ifEmpty {
                state.getEntity(entityId)?.get<CardComponent>()?.typeLine?.subtypes
                    ?.map { it.value }?.toSet() ?: emptySet()
            }
            for (subtype in subtypes) {
                if (subtype in CREATURE_TYPE_NAMES) {
                    tally[subtype] = (tally[subtype] ?: 0) + 1
                }
            }
        }
        return tally.values.maxOrNull() ?: 0
    }

    private fun evaluatePartySize(
        state: GameState,
        amount: DynamicAmount.PartySize,
        context: EffectContext,
        projectedState: ProjectedState?,
    ): Int {
        val playerIds = resolveUnifiedPlayerIds(state, amount.player, context, projectedState).toSet()
        if (playerIds.isEmpty()) return 0
        val projection = resolveProjection(state, projectedState)
        val creaturesPerMask = IntArray(16)
        for (entityId in state.getBattlefield()) {
            if (controllerOf(state, projection, entityId) !in playerIds) continue
            if (!projection.isCreature(entityId)) continue
            val subtypes = projection.getSubtypes(entityId).ifEmpty {
                state.getEntity(entityId)?.get<CardComponent>()?.typeLine?.subtypes
                    ?.map { it.value }?.toSet() ?: emptySet()
            }
            var mask = 0
            PARTY_ROLES.forEachIndexed { bit, role -> if (role in subtypes) mask = mask or (1 shl bit) }
            if (mask != 0 && creaturesPerMask[mask] < PARTY_ROLES.size) creaturesPerMask[mask]++
        }
        return largestParty(0, creaturesPerMask)
    }

    // =========================================================================
    // Context Property Evaluation
    // =========================================================================

    /**
     * Resolve a [ContextPropertyKey] against the current resolution [context].
     *
     * The trigger amount keys (damage / life-gained / life-lost) all read the same
     * `TriggerContext.damageAmount` field — `LifeChangedEvent` populates it with the absolute
     * amount of life moved, regardless of direction.
     */
    private fun evaluateContextProperty(
        state: GameState,
        key: ContextPropertyKey,
        context: EffectContext
    ): Int = when (key) {
        ContextPropertyKey.TRIGGER_DAMAGE_AMOUNT,
        ContextPropertyKey.PREVENTED_DAMAGE_AMOUNT,
        ContextPropertyKey.TRIGGER_LIFE_GAINED,
        ContextPropertyKey.TRIGGER_LIFE_LOST -> context.triggerContext?.damageAmount ?: 0
        ContextPropertyKey.WOULD_BE_DAMAGE_AMOUNT ->
            context.triggerContext?.let { it.wouldBeDamageAmount ?: it.damageAmount } ?: 0

        ContextPropertyKey.LAST_KNOWN_PLUS_ONE_COUNTER_COUNT,
        ContextPropertyKey.TRIGGER_COUNTERS_PLACED_AMOUNT -> context.triggerContext?.counterCount ?: 0
        ContextPropertyKey.TRIGGER_COUNTERS_REMOVED_AMOUNT -> context.triggerContext?.counterCount ?: 0
        ContextPropertyKey.LAST_KNOWN_TOTAL_COUNTER_COUNT -> context.triggerContext?.totalCounterCount ?: 0

        ContextPropertyKey.ADDITIONAL_COST_EXILED_COUNT -> context.exiledCardCount

        // Every permanent tapped to pay the cost, recorded at payment (CR 601.2h): untapping or
        // leaving the battlefield since doesn't undo that it was tapped this way.
        ContextPropertyKey.TAPPED_AS_COST_COUNT -> context.tappedPermanents.size

        // Every card discarded to pay the cost, in whatever zone it is now: the discard is a fact
        // of the cast, not a reference to an object that must still be in the graveyard (Nahiri's
        // Wrath ruling — madness exile and later moves still count).
        ContextPropertyKey.DISCARDED_AS_COST_TOTAL_MANA_VALUE ->
            context.discardedAsCostCards.sumOf { com.wingedsheep.engine.mechanics.ManaValues.of(state, it) }

        ContextPropertyKey.TARGET_COUNT -> context.targets.size
        ContextPropertyKey.TRIGGERING_SPELL_TARGET_COUNT,
        ContextPropertyKey.TRIGGERING_SPELL_PERMANENT_OR_PLAYER_TARGET_COUNT -> {
            // Read the spell, not the trigger's own targets. A countered spell still supplies
            // its last targets, and one object chosen for several modes counts only once.
            val spellId = context.resolveTarget(EffectTarget.TriggeringEntity)
                ?: context.objectReferences.triggering?.let(state::departedSpellEntity)
            val targets = spellId?.let(state::spellOrLastKnown)?.get<TargetsComponent>()?.targets.orEmpty().distinct()
            if (key == ContextPropertyKey.TRIGGERING_SPELL_TARGET_COUNT) targets.size
            else targets.count { it is ChosenTarget.Permanent || it is ChosenTarget.Player }
        }

        // The summing sibling of TARGET_COUNT, over the same list. A cost carrying this key is
        // priced before resolution by CostAtomAmounts instead — both read the announced targets,
        // so the two paths agree by construction.
        ContextPropertyKey.TARGETS_TOTAL_MANA_VALUE ->
            com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                .totalManaValueOf(state, context.targets)

        ContextPropertyKey.MODES_CHOSEN_ON_TRIGGERING_SPELL -> context.triggerContext?.modesChosenCount ?: 0

        ContextPropertyKey.MANA_SPENT_ON_TRIGGERING_SPELL -> context.triggerContext?.manaSpentOnTriggeringSpell ?: 0

        ContextPropertyKey.COLORS_SPENT_ON_TRIGGERING_SPELL -> context.triggerContext?.colorsSpentOnTriggeringSpell ?: 0

        ContextPropertyKey.TRIGGERING_SPELL_MANA_VALUE -> context.triggerContext?.manaValueOfTriggeringSpell ?: 0
        ContextPropertyKey.GUESSES_OR_PILES_THIS_TURN -> state.guessesOrPilesThisTurn.size

        ContextPropertyKey.TIMES_TRIGGERING_SPELL_WAS_KICKED -> context.triggerContext?.timesTriggeringSpellWasKicked ?: 0
        ContextPropertyKey.X_VALUE_OF_TRIGGERING_SPELL ->
            context.triggeringEntityId?.let { state.getEntity(it)?.get<SpellOnStackComponent>()?.xValue }
                ?: context.triggerContext?.xValueOfTriggeringSpell ?: 0

        ContextPropertyKey.MOST_MATCHING_STORED_DICE -> context.sourceId?.let { source ->
            state.getEntity(source)?.get<com.wingedsheep.engine.state.components.battlefield.StoredDiceComponent>()
                ?.takeIf { state.isCurrentObject(it.source) }?.results
                ?.groupingBy { it.value }?.eachCount()?.values?.maxOrNull()
        } ?: 0
        ContextPropertyKey.TRIGGER_DIE_RESULT -> context.triggerContext?.dieResult ?: 0
        ContextPropertyKey.TRIGGER_HIGHEST_DIE_RESULT -> context.triggerContext?.dieResults?.maxOrNull() ?: 0
        ContextPropertyKey.TRIGGER_SCRY_COUNT -> context.triggerContext?.scryCount ?: 0

        ContextPropertyKey.TRIGGER_SCRY_BOTTOM_COUNT -> context.triggerContext?.scryBottomCount ?: 0

        ContextPropertyKey.TRIGGER_DISCARD_COUNT -> context.triggerContext?.discardedCardCount ?: 0

        ContextPropertyKey.TRIGGER_DISCOVER_VALUE -> context.triggerContext?.discoverValue ?: 0

        ContextPropertyKey.TRIGGER_MANA_PRODUCED -> context.triggerContext?.manaProduced ?: 0

        ContextPropertyKey.TRIGGER_EXCESS_DAMAGE_AMOUNT -> context.triggerContext?.excessDamageAmount ?: 0

        ContextPropertyKey.TRIGGER_RECIPIENT_TOUGHNESS -> context.triggerContext?.recipientToughnessAtDamage ?: 0

        ContextPropertyKey.DIED_BATCH_TOTAL_POWER -> context.triggerContext?.diedBatchTotalPower ?: 0

        ContextPropertyKey.TRIGGERING_ATTACKERS_TOTAL_POWER,
        ContextPropertyKey.TRIGGERING_ATTACKERS_GREATEST_POWER -> context.triggerContext?.let { trigger ->
            val powers = trigger.capturedEntityIds.orEmpty().map { attacker ->
                trigger.departedAttackerPower[attacker] ?: state.projectedState.getPower(attacker) ?: 0
            }
            if (key == ContextPropertyKey.TRIGGERING_ATTACKERS_TOTAL_POWER) powers.sum() else powers.maxOrNull()
        } ?: 0

        ContextPropertyKey.GREATEST_POWER_SACRIFICED_THIS_WAY ->
            sacrificedFor(state, context).maxOfOrNull { it.power ?: 0 } ?: 0

        ContextPropertyKey.MAX_NOTED_EXILE_MANA_VALUE ->
            context.sourceId?.let { state.notedExileManaValues[it] } ?: 0

        ContextPropertyKey.LINKED_EXILE_CARD_COUNT -> {
            val sourceId = context.sourceId
            if (sourceId == null) 0 else state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>()
                ?.exiledIds?.size ?: 0
        }

        ContextPropertyKey.LINKED_EXILE_TOTAL_POWER -> context.sourceId
            ?.let { state.getEntity(it)?.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>() }
            ?.exiledIds.orEmpty().sumOf {
                evaluate(
                    state, DynamicAmount.EntityProperty(
                        com.wingedsheep.sdk.scripting.targets.EffectTarget.SpecificEntity(it), EntityNumericProperty.Power
                    ), context
                )
            }

        ContextPropertyKey.LINKED_EXILE_DISTINCT_CARD_TYPE_COUNT -> {
            val sourceId = context.sourceId
            if (sourceId == null) 0 else {
                val linkedExile = state.getEntity(sourceId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>()
                if (linkedExile == null) 0 else {
                    val cardTypes = mutableSetOf<com.wingedsheep.sdk.core.CardType>()
                    for (exiledId in linkedExile.exiledIds) {
                        val card = state.getEntity(exiledId)?.get<CardComponent>() ?: continue
                        cardTypes.addAll(card.typeLine.cardTypes)
                    }
                    cardTypes.size
                }
            }
        }
    }

    /**
     * The mana value a permanent this resolution moved off the battlefield had there: "the total mana
     * value of permanents destroyed this way" counts a destroyed token copy and a copy's own cost
     * (CR 608.2h). Null for a card that wasn't a permanent.
     */
    private fun departedManaValue(context: EffectContext, cardId: EntityId): Int? =
        context.departedPermanents.lastOrNull { it.entityId == cardId }
            ?.let { if (it.wasFaceDown) 0 else it.copiableCard?.manaValue }

    /** What was sacrificed for this: its own cost, or for an enters ability the cost of the spell that became it. */
    private fun sacrificedFor(state: GameState, context: EffectContext): List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> =
        context.sacrificedPermanents.ifEmpty {
            val sourceId = context.sourceId ?: return@ifEmpty emptyList()
            context.lastKnownSourceSnapshot?.sacrificedToCast
                ?: state.getEntity(sourceId)?.get<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()?.sacrificed
                ?: emptyList()
        }

    // =========================================================================
    // Unified Filter Evaluation
    // =========================================================================

    /** The predicate evaluator [conditions] is built over. */
    val predicates: PredicateEvaluator get() = conditions.predicates

    private fun controllerOf(state: GameState, projection: ProjectedState, entityId: EntityId): EntityId? =
        projection.getController(entityId)
            ?: state.getEntity(entityId)?.get<ControllerComponent>()?.playerId

    /**
     * Select by projected controller on the battlefield and by zone owner elsewhere.
     * Each aggregation consumes the matches once, so counts never allocate a list of cards.
     */
    private fun evaluateAggregate(
        state: GameState,
        amount: DynamicAmount.Aggregate,
        context: EffectContext,
        explicitProjection: ProjectedState?
    ): Int {
        val players = resolveUnifiedPlayerIds(state, amount.player, context, explicitProjection)
        val predicateContext = PredicateContext.fromEffectContext(context)
        // A zone count inside a characteristic-defining ability must not re-enter state.projectedState.
        val battlefield = if (amount is DynamicAmount.AggregateBattlefield) {
            resolveProjection(state, explicitProjection)
        } else null
        val cdaProjection = battlefield ?: explicitProjection
        val projection = cdaProjection ?: ProjectedState(state, emptyMap())
        val candidates = when (amount) {
            is DynamicAmount.AggregateBattlefield -> {
                // In a granted effect "other" excludes the affected object, not the Aura.
                val self = if (amount.excludeSelf) context.affectedEntityId ?: context.sourceId else null
                val triggering = if (amount.excludeTriggeringEntity) context.triggeringEntityId else null
                val selected = amount.withinCollection?.let { context.pipeline.storedCollections[it].orEmpty().toSet() }
                state.getBattlefield().asSequence().filter { id ->
                    id != self && id != triggering && (selected == null || id in selected) &&
                        controllerOf(state, projection, id) in players
                }
            }
            is DynamicAmount.AggregateZone -> players.asSequence().flatMap { player ->
                state.getZone(ZoneKey(player, amount.zone))
            }
        }
        val matches = candidates.filter { predicates.matches(state, projection, it, amount.filter, predicateContext) }
        val counterType = (amount as? DynamicAmount.AggregateBattlefield)?.counterType
        val measure = amount.measure
        val property = amount.property
        fun value(id: EntityId): Int = when {
            counterType != null -> counterCountOf(state, id, counterType)
            measure != null -> if (battlefield != null && state.getEntity(id)?.has<FaceDownComponent>() == true) 0
                else GraveyardTotalExileResolver.weightOf(state, id, measure)
            property != null -> resolveCardNumericProperty(state, battlefield, id, property, cdaProjection)
            else -> 0
        }

        // A projected set can be empty because an effect removed a characteristic. Only a
        // missing projection entry falls back to printed values.
        fun types(id: EntityId) = battlefield?.getProjectedValues(id)?.types
            ?: state.getEntity(id)?.get<CardComponent>()?.typeLine?.cardTypes?.map { it.name }.orEmpty()
        fun subtypes(id: EntityId) = battlefield?.getProjectedValues(id)?.subtypes
            ?: state.getEntity(id)?.get<CardComponent>()?.typeLine?.subtypes?.map { it.value }.orEmpty()
        fun name(id: EntityId): String? {
            if (battlefield != null && state.getEntity(id)?.has<FaceDownComponent>() == true) return null
            return battlefield?.getName(id) ?: state.getEntity(id)?.get<CardComponent>()?.name
        }

        return when (amount.aggregation) {
            Aggregation.COUNT -> matches.count()
            Aggregation.SUM -> matches.sumOf(::value)
            Aggregation.MAX -> matches.maxOfOrNull(::value) ?: 0
            Aggregation.MIN -> matches.minOfOrNull(::value) ?: 0
            Aggregation.DISTINCT_TYPES, Aggregation.DISTINCT_PERMANENT_TYPES -> {
                val allowed = if (amount.aggregation == Aggregation.DISTINCT_TYPES) CARD_TYPE_NAMES else PERMANENT_TYPE_NAMES
                matches.flatMap { types(it) }.filter { it in allowed }.toSet().size
            }
            Aggregation.DISTINCT_COLORS -> {
                val colors = battlefield ?: resolveProjection(state, explicitProjection)
                matches.flatMap { colors.colorsOf(it) }.toSet().size
            }
            Aggregation.DISTINCT_COLOR_PAIRS -> {
                val colors = battlefield ?: resolveProjection(state, explicitProjection)
                matches.map { colors.colorsOf(it) }.filter { it.size == 2 }.toSet().size
            }
            Aggregation.DISTINCT_NAMES -> matches.mapNotNull(::name).toSet().size
            Aggregation.LARGEST_SAME_NAME_GROUP ->
                matches.mapNotNull(::name).groupingBy { it }.eachCount().values.maxOrNull() ?: 0
            Aggregation.DISTINCT_BASIC_LAND_SUBTYPES ->
                matches.flatMap { subtypes(it) }.filter { it in BASIC_LAND_SUBTYPES }.toSet().size
            Aggregation.DISTINCT_PLANESWALKER_SUBTYPES ->
                matches.filter { "PLANESWALKER" in types(it) }.flatMap { subtypes(it) }
                    .filterNot { it in CREATURE_TYPE_NAMES }.toSet().size
            Aggregation.DISTINCT_CREATURE_TYPES ->
                matches.flatMap { battlefield?.getProjectedValues(it)?.subtypes ?: baseCreatureTypes(state, it) }
                    .filter { it in CREATURE_TYPE_NAMES }.toSet().size
            Aggregation.DISTINCT_COUNTER_TYPES ->
                matches.flatMap { state.getEntity(it)?.get<CountersComponent>()?.counters?.keys.orEmpty() }.toSet().size
            Aggregation.DISTINCT_VALUES -> {
                if (property == null) return 0
                matches.map { resolveCardNumericProperty(state, battlefield, it, property, cdaProjection) }.toSet().size
            }
            Aggregation.DISTINCT_MANA_COSTS -> distinctManaCostCount(state, matches)
        }
    }

    private fun resolveUnifiedPlayerIds(
        state: GameState,
        player: Player,
        context: EffectContext,
        projectedState: ProjectedState?
    ): List<EntityId> {
        return when (player) {
            is Player.You -> listOf(context.controllerId)
            // "its controller" for the permanent a continuous effect is modifying — read from the
            // caller's projection, which mid-projection is the intermediate one (control changes
            // are layer 2, so they are already applied by the time a layer-7 amount asks).
            is Player.ControllerOfAffectedEntity -> listOfNotNull(
                context.affectedEntityId?.let { controllerOf(state, resolveProjection(state, projectedState), it) }
            )
            // "its controller" inside a ForEach over entities — a single player, or
            // none outside such a loop.
            is Player.ControllerOfIterationEntity ->
                listOfNotNull(TargetResolutionUtils.resolvePlayerRef(player, context, state, projectedState))
            is Player.EachOpponent -> state.getOpponents(context.controllerId)
            is Player.EachOtherPlayer -> state.getOtherPlayers(context.controllerId)
            is Player.EachTeammate -> state.getTeammates(context.controllerId)
            is Player.TargetOpponent, is Player.TargetPlayer -> listOfNotNull(
                TargetResolutionUtils.resolvePlayerRef(player, context, state, projectedState)
            )
            // "those players" — every player among the chosen targets, so counting primitives sum
            // across all of them ("the total number of creatures those players control"). Targets
            // that became illegal are already absent from `context.targets`, so they drop out.
            is Player.EachTargetedPlayer -> context.targets
                .filterIsInstance<com.wingedsheep.engine.state.components.stack.ChosenTarget.Player>()
                .map { it.playerId }
                .distinct()
            is Player.EachDefendingPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
            is Player.EachAttackedPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state)
            is Player.Each -> state.activePlayers
            is Player.Any -> state.activePlayers
            // "those players" recorded by a `StorePlayer` step earlier in this resolution.
            is Player.InCollection ->
                TargetResolutionUtils.playersInCollection(state, context, player.collection)
            is Player.TargetedByLinkedAbility -> com.wingedsheep.engine.state.LinkedTargetPlayers.of(state, context)
            is Player.ContextPlayer, is Player.BoundVariable -> {
                val target = (
                    if (player is Player.ContextPlayer) context.positionalTarget(player.index)
                    else context.pipeline.namedTargets[(player as Player.BoundVariable).name]
                    ) ?: return emptyList()
                when (target) {
                    is com.wingedsheep.engine.state.components.stack.ChosenTarget.Player -> listOf(target.playerId)
                    else -> emptyList()
                }
            }
            // Controller/owner of the effect's chosen target — resolved via the shared single-player
            // resolver (parity with resolvePlayerRef), so aggregates like "creatures that target's
            // controller controls" work (Skulking Killer's "if that opponent controls no other
            // creatures" = AggregateBattlefield(ControllerOf("target"), Creature) == 1).
            is Player.ControllerOf, is Player.OwnerOf,
            is Player.ControllerOfSource, is Player.ControllerOfCause,
            is Player.ControllerOfTriggeringEntity,
            is Player.ControllerOfGrantingSource -> listOfNotNull(
                TargetResolutionUtils.resolvePlayerRef(player, context, state, projectedState)
            )
            is Player.TriggeringPlayer -> {
                // The player associated with the trigger event (e.g. the caster for a
                // SpellCastEvent, whose triggeringEntityId is the spell, not the player).
                // Fall back to the triggering entity for legacy events that only stamp it
                // when the entity itself is the player — mirrors TargetResolutionUtils.
                listOfNotNull(context.triggeringPlayerId ?: context.triggeringEntityId)
            }
            is Player.ActivePlayerFirst -> state.apnapOrder
            is Player.EachStartingWithYou -> state.turnOrderStartingWith(context.controllerId)
            is Player.EachStartingWithNextOpponent -> state.turnOrderStartingWithNextOpponent(context.controllerId)
            is Player.Candidate -> listOfNotNull(context.candidatePlayerId)
            is Player.ChosenOpponent -> listOfNotNull(
                context.chosenOpponent(state)
            )
            is Player.ChosenPlayer -> listOfNotNull(context.chosenPlayer(state))
            is Player.Neighbor, is Player.AnOpponent, is Player.DefendingPlayer,
            is Player.EnchantedPlayer, is Player.ActivePlayer -> listOfNotNull(
                TargetResolutionUtils.resolvePlayerRef(player, context, state, projectedState)
            )
            is Player.OwnersOfLinkedExile -> TargetResolutionUtils.linkedExileOwners(state, context)
        }
    }

    /** A game-wide tally still counts what happened under a player who has since left the game. */
    private fun everyoneIncludingDeparted(state: GameState, player: Player, playerIds: List<EntityId>): List<EntityId> =
        if (player is Player.Each) state.turnOrder else playerIds

    /**
     * [Player.EachOpponent] widened to every opposing seat in turn order, including opponents who
     * have lost the game — for per-turn damage history that keeps counting after they leave. Any
     * other [player] keeps its already-resolved [playerIds].
     */
    private fun opponentsIncludingDeparted(
        state: GameState,
        player: Player,
        context: EffectContext,
        playerIds: List<EntityId>
    ): List<EntityId> {
        if (player !is Player.EachOpponent) return playerIds
        return state.turnOrder.filter { state.areOpponents(it, context.controllerId) }
    }

    /**
     * How many different mana costs (CR 202.1) the [entities] have — see
     * [Aggregation.DISTINCT_MANA_COSTS]. Two costs are the same when they hold the same symbols:
     * the generic part is compared as one total and every other symbol as a multiset, so symbol
     * order doesn't matter while {X} stays apart from {0} and {B/R} apart from {B} and {R}.
     */
    private fun distinctManaCostCount(state: GameState, entities: Sequence<EntityId>): Int =
        entities.mapNotNullTo(mutableSetOf()) { entityId ->
            predicates.manaCostOf(state, entityId)?.let { cost ->
                val generic = cost.symbols.filterIsInstance<ManaSymbol.Generic>().sumOf { it.amount }
                generic to cost.symbols.filterNot { it is ManaSymbol.Generic }.map { it.toString() }.sorted()
            }
        }.size

    /**
     * [entityId]'s [property]. Power and toughness come from [projected] when the object has an
     * entry there (a creature on the battlefield); anywhere else they are its [offBattlefieldStat] —
     * a characteristic-defining ability still functions in exile or a graveyard (CR 604.3), so a
     * `*` creature card counts its CDA value, not its printed `0` (Sutured Ghoul exiling a Dungrove
     * Elder). [cdaProjection] is the projection that CDA reads the battlefield through — a
     * mid-projection caller passes its intermediate one so it doesn't re-enter the lazy projection.
     */
    private fun resolveCardNumericProperty(
        state: GameState,
        projected: ProjectedState?,
        entityId: EntityId,
        property: CardNumericProperty,
        cdaProjection: ProjectedState? = projected
    ): Int {
        return when (property) {
            CardNumericProperty.MANA_VALUE -> {
                val entity = state.getEntity(entityId)
                // Rule 202.3b: face-down permanents have mana value 0
                if (entity?.has<FaceDownComponent>() == true) 0
                else ManaValues.of(state, entityId)
            }
            CardNumericProperty.POWER ->
                projected?.getPower(entityId)
                    ?: offBattlefieldStat(state, entityId, isPower = true, cdaProjection)
                    ?: 0
            CardNumericProperty.TOUGHNESS ->
                projected?.getToughness(entityId)
                    ?: offBattlefieldStat(state, entityId, isPower = false, cdaProjection)
                    ?: 0
            CardNumericProperty.COUNTERS -> counterCountOf(state, entityId, counterType = null)
            CardNumericProperty.COLOR_COUNT ->
                resolveColorCount(state, entityId, useProjected = projected != null, explicitProjected = projected)
            CardNumericProperty.STICKER_POWER ->
                state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.totalPower ?: 0
            CardNumericProperty.STICKER_TOUGHNESS ->
                state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.totalToughness ?: 0
            CardNumericProperty.TOTAL_POWER_AND_TOUGHNESS ->
                resolveCardNumericProperty(state, projected, entityId, CardNumericProperty.POWER, cdaProjection) +
                    resolveCardNumericProperty(state, projected, entityId, CardNumericProperty.TOUGHNESS, cdaProjection)
            CardNumericProperty.POWER_MINUS_TOUGHNESS ->
                resolveCardNumericProperty(state, projected, entityId, CardNumericProperty.POWER, cdaProjection) -
                    resolveCardNumericProperty(state, projected, entityId, CardNumericProperty.TOUGHNESS, cdaProjection)
        }
    }

    // =========================================================================
    // Station Toughness Override
    // =========================================================================

    /**
     * Returns true if any permanent controlled by [entityId]'s controller has the
     * [GrantsStationUsingToughnessComponent], enabling the creature to station using
     * toughness instead of power. Reads projected controllers (Rule 613) so the
     * effect survives control-changing continuous effects on either permanent.
     *
     * [fallbackControllerId] is consulted when [entityId] is no longer on the battlefield
     * (projection has no controller) — typically the snapshot's last-known controller
     * captured at cost-payment time (Rule 113.7a).
     */
    private fun controllerHasStationUsingToughness(
        state: GameState,
        entityId: EntityId,
        fallbackControllerId: EntityId? = null
    ): Boolean {
        val controller = state.projectedState.getController(entityId)
            ?: fallbackControllerId
            ?: return false
        return ControllerGrants.grantedTo<GrantsStationUsingToughnessComponent>(state, controller, predicateEvaluator = predicates)
    }

    // =========================================================================
    // Entity Numeric Property Resolution
    // =========================================================================

    /** The subtype an [AttachmentKind] narrows to, or null for [AttachmentKind.ANY]. */
    private fun attachmentKindSubtype(kind: AttachmentKind): Subtype? = when (kind) {
        AttachmentKind.ANY -> null
        AttachmentKind.EQUIPMENT -> Subtype.EQUIPMENT
        AttachmentKind.AURA -> Subtype.AURA
        AttachmentKind.CURSE -> Subtype.CURSE
    }

    /** The players whose attachments [property] counts, or null when it counts every controller's. */
    private fun attachmentControllers(
        state: GameState,
        property: EntityNumericProperty.AttachmentCount,
        context: EffectContext,
        projectedState: ProjectedState?
    ): Set<EntityId>? =
        if (property.controller == Player.Any) null
        else resolveUnifiedPlayerIds(state, property.controller, context, projectedState).toSet()

    /**
     * Resolve a numeric property from an entity. Unified handler for [DynamicAmount.EntityProperty].
     */
    private fun resolveNumericProperty(
        state: GameState,
        entityId: EntityId,
        property: EntityNumericProperty,
        context: EffectContext,
        useProjected: Boolean,
        explicitProjected: ProjectedState? = null
    ): Int {
        return when (property) {
            is EntityNumericProperty.RegenerationsThisTurn ->
                state.objectRef(entityId)?.let { ref -> state.regenerationsThisTurn.count { it == ref } } ?: 0
            is EntityNumericProperty.EnlistmentsThisCombat ->
                state.objectRef(entityId)?.let { ref -> state.enlistmentsThisCombat.count { it == ref } } ?: 0

            is EntityNumericProperty.Power ->
                resolvePowerOrToughness(state, entityId, isPower = true, context, useProjected, explicitProjected)

            is EntityNumericProperty.Toughness ->
                resolvePowerOrToughness(state, entityId, isPower = false, context, useProjected, explicitProjected)

            // Effective base power/toughness — the layer-7b snapshot, the same reading the
            // CardPredicate.PowerGreaterThanBase filter uses, so "difference = power − base power"
            // stays consistent (Sovereign Okinec Ahau).
            is EntityNumericProperty.BasePower ->
                resolveBaseStat(state, entityId, isPower = true, useProjected, explicitProjected)

            is EntityNumericProperty.BaseToughness ->
                resolveBaseStat(state, entityId, isPower = false, useProjected, explicitProjected)

            // A spell on the stack counts its chosen X (CR 202.3e) — see [ManaValues].
            is EntityNumericProperty.ManaValue -> ManaValues.of(state, entityId)

            is EntityNumericProperty.ManaSpent -> {
                val spell = state.getEntity(entityId)?.get<SpellOnStackComponent>() ?: return 0
                spell.manaSpentWhite + spell.manaSpentBlue + spell.manaSpentBlack +
                    spell.manaSpentRed + spell.manaSpentGreen + spell.manaSpentColorless
            }

            is EntityNumericProperty.PermanentsSacrificedToCast ->
                state.getEntity(entityId)?.let {
                    it.get<SpellOnStackComponent>()?.sacrificedPermanents
                        ?: it.get<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()?.sacrificed
                }?.size ?: 0

            EntityNumericProperty.CounterKindCount ->
                state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
                    ?.counters?.count { (_, n) -> n > 0 } ?: 0

            is EntityNumericProperty.CounterCount ->
                counterCountOf(state, entityId, property.counterType)

            // The number chosen as the permanent entered (Nameless Race). Plain per-entity state
            // with no projection dependency, so a CDA reading it resolves the same during layer
            // projection as at resolution time.
            is EntityNumericProperty.ValueChosenAsEntered ->
                state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.EnteredWithValueComponent>()
                    ?.value ?: 0

            // How many it devoured as it entered (CR 702.82b); per-object state, LKI off the battlefield.
            // A filter is matched against each devoured permanent as it last existed (CR 608.2h).
            is EntityNumericProperty.DevouredCount -> {
                val devoured = state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.DevouredComponent>()
                    ?.devoured.orEmpty()
                val filter = property.filter
                if (filter == null) devoured.size
                else {
                    val predicateContext = PredicateContext.fromEffectContext(context)
                    devoured.count { predicates.matchesSnapshot(state, it, filter, predicateContext) }
                }
            }

            is EntityNumericProperty.AttachmentCount -> {
                val attachedIds = state.getEntity(entityId)?.get<AttachmentsComponent>()?.attachedIds ?: emptyList()
                val projection = resolveProjection(state, explicitProjected)
                val controllers = attachmentControllers(state, property, context, projection)
                val subtype = attachmentKindSubtype(property.kind)
                attachedIds.count { id ->
                    // Phasing preserves the link but removes the attachment from play.
                    val attachment = state.getEntity(id) ?: return@count false
                    if (attachment.has<PhasedOutComponent>()) return@count false
                    if (controllers != null && projection.getController(id) !in controllers) return@count false
                    when {
                        subtype == null -> true
                        subtype == Subtype.AURA -> isAura(state, projection, id)
                        projection.getProjectedValues(id) != null -> projection.hasSubtype(id, subtype.value)
                        else -> attachment.get<CardComponent>()?.typeLine?.hasSubtype(subtype) == true
                    }
                }
            }

            is EntityNumericProperty.BlockerCount ->
                state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.combat.BlockedComponent>()
                    ?.blockerIds?.size ?: 0

            // Read from projected state when available so layer-4 type-changing effects
            // (including Changeling) are honored. Falls back to base subtypes off the battlefield.
            is EntityNumericProperty.SubtypeCount ->
                resolveSubtypeCount(state, entityId, useProjected, explicitProjected)

            is EntityNumericProperty.NameStickers ->
                state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.countNames(property) ?: 0
            EntityNumericProperty.GenericManaAmount -> com.wingedsheep.engine.state.components.stack.genericManaAmount(state, entityId)
            EntityNumericProperty.TypeLineCount -> {
                if (useProjected && entityId in state.getBattlefield()) {
                    val current = resolveProjection(state, explicitProjected)
                    // The projected type index also contains subtype names. Count each column once.
                    current.getTypes(entityId).count { it in CARD_TYPE_NAMES } +
                        current.getSupertypes(entityId).size + current.getSubtypes(entityId).size
                } else {
                    val line = state.getEntity(entityId)?.get<CardComponent>()?.typeLine ?: return 0
                    line.supertypes.size + line.cardTypes.size + line.subtypes.size
                }
            }

            EntityNumericProperty.NotedCreatureTypeCount ->
                state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.NotedCreatureTypesComponent>()
                    ?.types?.size ?: 0

            // Read from projected state when available so layer-5 color-changing effects are
            // honored. Falls back to the printed colors off the battlefield.
            is EntityNumericProperty.ColorCount ->
                resolveColorCount(state, entityId, useProjected, explicitProjected)

            // Pips of the named colors in *this* object's printed mana cost — the per-object twin
            // of DevotionTo, sharing its counting rule via ManaCost.coloredSymbolCount (hybrid and
            // Phyrexian pips count for their colors, CR 107.4e/f). Never projected: a card's mana
            // cost is the symbols printed on it (CR 202.1/202.1a), and cost increases/reductions
            // only build the spell's total cost (CR 601.2f), so they never change this count.
            // A face-down object has no mana cost (CR 708.2a) and counts 0.
            is EntityNumericProperty.ColoredManaSymbolCount -> {
                val entity = state.getEntity(entityId) ?: return 0
                if (entity.has<FaceDownComponent>()) return 0
                entity.get<CardComponent>()?.manaCost?.coloredSymbolCount(property.colors.toSet()) ?: 0
            }

            // Per-permanent tally the counted ability bumps as it resolves; cleared at cleanup
            // and on a zone change, so a returned permanent starts a new count.
            is EntityNumericProperty.AbilityResolutionsThisTurn -> state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.AbilityResolutionCountThisTurnComponent>()
                ?.count ?: 0

            // Stamped once per attacker declaration and scoped to this turn and this object, so a
            // permanent that changed zones is a new object that hasn't attacked (CR 400.7).
            is EntityNumericProperty.TimesAttackedThisTurn -> state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()
                ?.countFor(state.turnNumber, state.objectRef(entityId)) ?: 0

            // The merge record is dropped as the permanent leaves, so a new object starts at zero
            // (CR 400.7); a departed source is read from its snapshot above.
            is EntityNumericProperty.TimesMutated ->
                com.wingedsheep.engine.state.components.stack.timesMutatedOf(state, entityId)

            is EntityNumericProperty.DamageReceivedThisTurn -> damagedBySourcesOf(state, entityId).sumOf { it.amount }

            is EntityNumericProperty.DamageDealtThisTurn -> state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.DamageDealtThisTurnComponent>()
                ?.takeIf { it.turnNumber == state.turnNumber && it.sourceObject == state.objectRef(entityId) }
                ?.amount ?: 0

            // Excess damage (CR 120.4a) marked on the creature: max(0, marked − toughness).
            // Amount-valued twin of the TargetMarkedDamageExceedsToughness condition — read it after
            // a deal-damage step in the same composite (Hell to Pay's "excess damage dealt this
            // way"). Off the battlefield / non-creature → 0.
            is EntityNumericProperty.ExcessMarkedDamage -> {
                if (entityId !in state.getBattlefield()) return 0
                val projection = resolveProjection(state, explicitProjected)
                if (!projection.isCreature(entityId)) return 0
                val marked = state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>()
                    ?.amount ?: 0
                // Past lethal: toughness, or power under a lethal-damage-by-power rule (Zilortha).
                (marked - projection.lethalDamageThreshold(entityId)).coerceAtLeast(0)
            }

            is EntityNumericProperty.KeywordValue ->
                resolveKeywordValue(state, entityId, property.keyword, useProjected, explicitProjected)
        }
    }

    /**
     * Total N of a numeric keyword (bushido N). The printed values come from
     * [NumericKeywordValuesComponent]; on the
     * battlefield they count only while the projected keyword survives (layer 6 ability loss, face
     * down), and any `<KEYWORD>_<n>` projected grant (granted toxic) adds its N.
     */
    private fun resolveKeywordValue(
        state: GameState,
        entityId: EntityId,
        keyword: Keyword,
        useProjected: Boolean,
        explicitProjected: ProjectedState?
    ): Int {
        val entity = state.getEntity(entityId) ?: return 0
        val numeric = entity.get<NumericKeywordValuesComponent>()
        // "Bushido X, where X is …": X as it is right now, on the projection being read.
        val worked = numeric?.dynamic?.get(keyword)?.sumOf { amount ->
            val controllerId = explicitProjected?.getController(entityId)
                ?: entity.get<ControllerComponent>()?.playerId ?: entity.get<OwnerComponent>()?.playerId ?: return@sumOf 0
            evaluate(state, amount, EffectContext(sourceId = entityId, controllerId = controllerId), explicitProjected)
        } ?: 0
        val printed = (numeric?.values?.get(keyword) ?: 0) + worked
        if (!useProjected || entityId !in state.getBattlefield()) {
            if (entity.has<FaceDownComponent>()) return 0
            // Printed toxic lives on ToxicComponent, not in the numeric-values map.
            val printedToxic = if (keyword == Keyword.TOXIC) entity.get<ToxicComponent>()?.amount ?: 0 else 0
            return printed + printedToxic
        }
        val projection = resolveProjection(state, explicitProjected)
        val prefix = "${keyword.name}_"
        val granted = projection.getKeywords(entityId).sumOf {
            val n = if (it.startsWith(prefix)) it.removePrefix(prefix).toIntOrNull() ?: 0 else 0
            // Renown and absorb grants aren't summed into one string, so count each instance's N.
            if (n == 0) 0 else n * projection.grantedKeywordInstances(entityId, it)
        }
        // The bare name only: a granted `<KEYWORD>_<n>` doesn't bring back a printed N the object lost.
        return granted + if (keyword.name in projection.getKeywords(entityId)) printed else 0
    }

    private fun resolveSubtypeCount(
        state: GameState,
        entityId: EntityId,
        useProjected: Boolean,
        explicitProjected: ProjectedState?
    ): Int {
        if (useProjected) {
            val projectedSubtypes = resolveProjection(state, explicitProjected).getSubtypes(entityId)
            if (projectedSubtypes.isNotEmpty()) return projectedSubtypes.size
        }
        return state.getEntity(entityId)?.get<CardComponent>()?.typeLine?.subtypes?.size ?: 0
    }

    private fun resolveColorCount(
        state: GameState,
        entityId: EntityId,
        useProjected: Boolean,
        explicitProjected: ProjectedState?
    ): Int {
        // For battlefield permanents the projected color set is authoritative even when empty —
        // a creature turned colorless by a layer-5 effect must count 0, not fall back to its
        // printed colors. Off the battlefield read the card's colors through the projection, which
        // honours an off-battlefield SetColors (Mycosynth Lattice).
        if (useProjected && entityId in state.getBattlefield()) {
            return resolveProjection(state, explicitProjected).getColors(entityId).size
        }
        if (state.getEntity(entityId)?.get<CardComponent>() == null) return 0
        return resolveProjection(state, explicitProjected).offBattlefieldColors(entityId)?.size
            ?: state.getEntity(entityId)?.get<CardComponent>()?.colors?.size ?: 0
    }

    /**
     * Resolve power or toughness for an entity, using projected state when available
     * and falling back to base characteristic values.
     */
    private fun resolvePowerOrToughness(
        state: GameState,
        entityId: EntityId,
        isPower: Boolean,
        context: EffectContext,
        useProjected: Boolean,
        explicitProjected: ProjectedState? = null
    ): Int {
        val staleTrigger = entityId == context.triggeringEntityId && context.objectReferences.captured &&
            !context.objectReferences.isCurrent(context.objectReferences.triggering, state)
        val staleSource = entityId == context.sourceId && context.objectReferences.captured &&
            !context.objectReferences.isCurrent(context.objectReferences.source, state)
        if (staleTrigger || staleSource) {
            val lastKnown = if (isPower) context.triggerContext?.lastKnownPower else context.triggerContext?.lastKnownToughness
            if (lastKnown != null) return lastKnown
        }
        if (useProjected) {
            val projection = resolveProjection(state, explicitProjected)
            if (entityId in state.getBattlefield() && !projection.isCreature(entityId)) return 0
            val projectedValue = if (isPower) projection.getPower(entityId) else projection.getToughness(entityId)
            if (projectedValue != null) return projectedValue
        }
        // Last-known-info fallback for dies/leaves-the-battlefield triggers: when the
        // triggering entity is no longer on the battlefield, its projected P/T is gone,
        // so consult the value captured on the ZoneChangeEvent (Rule 603.10, 113.7a).
        if (entityId == context.triggeringEntityId || entityId == context.sourceId) {
            val lastKnown = if (isPower) context.triggerContext?.lastKnownPower else context.triggerContext?.lastKnownToughness
            if (lastKnown != null) return lastKnown
        }
        // Fall back to base stats (entity not on battlefield or projection disabled)
        return offBattlefieldStat(state, entityId, isPower, explicitProjected) ?: 0
    }

    /**
     * An object's base power or toughness: its value after copy effects, characteristic-defining
     * abilities and "base power is N" effects, before modifications and counters. On the battlefield
     * that's the projection's layer-7b snapshot; elsewhere it's the printed (or CDA-evaluated) stat,
     * since nothing else applies there.
     */
    private fun resolveBaseStat(
        state: GameState,
        entityId: EntityId,
        isPower: Boolean,
        useProjected: Boolean,
        explicitProjected: ProjectedState?
    ): Int {
        if (useProjected) {
            val projection = resolveProjection(state, explicitProjected)
            val base = if (isPower) projection.getBasePower(entityId) else projection.getBaseToughness(entityId)
            if (base != null) return base
        }
        return offBattlefieldStat(state, entityId, isPower, explicitProjected, baseOnly = true) ?: 0
    }

    /**
     * An object's power or toughness where it has no projection entry — a card in a library, hand,
     * graveyard or exile, or a spell on the stack. A characteristic-defining ability functions in
     * every zone (CR 604.3), so a `*` stat is evaluated here rather than read as its printed `0`:
     * Keldon Warlord in a library has power equal to the non-Wall creatures its owner controls.
     * The CDA is read from the object's own perspective — "you" is its controller, or its owner
     * when it has none (CR 108.4a) — never from whichever effect is asking. Null when the object
     * has no power/toughness box. A mid-projection caller passes its intermediate [projectedState]
     * so the CDA's battlefield reads don't re-enter [GameState.projectedState].
     */
    fun offBattlefieldStat(
        state: GameState,
        entityId: EntityId,
        isPower: Boolean,
        projectedState: ProjectedState? = null,
        baseOnly: Boolean = false
    ): Int? {
        val container = state.getEntity(entityId) ?: return null
        val card = container.get<CardComponent>() ?: return null
        val value = (if (isPower) card.baseStats?.power else card.baseStats?.toughness) ?: return null
        val modifier = if (baseOnly) 0 else (container.get<CountersComponent>()?.statDelta(isPower) ?: 0) +
            resolveProjection(state, projectedState).creatureStatBonus(entityId, isPower)
        val sticker = container.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()
            ?.placed?.lastOrNull { it.kind == com.wingedsheep.sdk.model.StickerKind.POWER_TOUGHNESS }?.sticker
        if (sticker != null) return modifier + if (isPower) sticker.power else sticker.toughness
        if (value is CharacteristicValue.Fixed) return value.value + modifier
        // With its characteristic-defining ability gone (Yixlid Jailer), a graveyard card's * is 0
        // (CR 208.5): Tarmogoyf's "*/1+*" is 0/1.
        if (resolveProjection(state, projectedState).hasLostAbilitiesInGraveyard(entityId)) {
            return ((value as? CharacteristicValue.DynamicWithOffset)?.offset ?: 0) + modifier
        }
        val controllerId = container.get<SpellOnStackComponent>()?.casterId
            ?: container.get<ControllerComponent>()?.playerId ?: card.ownerId ?: return null
        val context = EffectContext(sourceId = entityId, controllerId = controllerId)
        return modifier + when (value) {
            is CharacteristicValue.Fixed -> value.value
            is CharacteristicValue.Dynamic -> evaluate(state, value.source, context, projectedState)
            is CharacteristicValue.DynamicWithOffset -> evaluate(state, value.source, context, projectedState) + value.offset
        }
    }

    /**
     * Count of [counterType] counters on [entityId]. Counters are physically stored on the permanent
     * (base state, layer-independent), so this reads [CountersComponent] directly. A `null`
     * [counterType] sums every kind present.
     */
    private fun counterCountOf(state: GameState, entityId: EntityId, counterType: CounterType?): Int {
        val counters = state.getEntity(entityId)?.get<CountersComponent>() ?: return 0
        return counterType?.let(counters::getCount) ?: counters.counters.values.sum()
    }
}

/**
 * The histories that keep counting an opponent who has since lost the game. [DynamicAmount.TurnTracking]
 * sums them and [DynamicAmount.GreatestAmongPlayers] compares them, so both must widen the same ones.
 */
private val COUNTS_DEPARTED_OPPONENTS = setOf(
    TurnTracker.DAMAGE_RECEIVED,
    TurnTracker.NONCOMBAT_DAMAGE_RECEIVED,
    TurnTracker.DEALT_COMBAT_DAMAGE,
    TurnTracker.CARDS_DISCARDED,
)

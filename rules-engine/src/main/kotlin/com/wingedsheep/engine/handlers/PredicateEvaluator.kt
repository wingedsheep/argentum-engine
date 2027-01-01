package com.wingedsheep.engine.handlers

import com.wingedsheep.engine.mechanics.mana.IntrinsicManaAbilities
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.handlers.predicates.isAttachedEquipment
import com.wingedsheep.engine.handlers.predicates.matchesFilterTree
import com.wingedsheep.engine.event.entityId
import com.wingedsheep.engine.mechanics.ManaValues
import com.wingedsheep.engine.mechanics.layers.matchesKeywordPredicate
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureType
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureOf
import com.wingedsheep.engine.mechanics.ObjectNames
import com.wingedsheep.engine.state.components.identity.roomDoors
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.engine.state.components.battlefield.entitiesChoice
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.handlers.effects.LkiPolicy
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.lkiPolicyFor
import com.wingedsheep.engine.handlers.effects.lkiSnapshotFor
import com.wingedsheep.engine.handlers.predicates.becameTappedOnlyOnceThisTurn
import com.wingedsheep.engine.handlers.predicates.hasDealtDamage
import com.wingedsheep.engine.handlers.predicates.receivedCounterThisTurn
import com.wingedsheep.engine.mechanics.FlashbackGrants
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.ProjectedValues
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.CrewSaddleContributorsComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.battlefield.DealtCombatDamageToPlayersThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.DamageDealtToCreaturesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.DamagedBySourcesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.WasDealtDamageThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.PreparedComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.SaddledComponent
import com.wingedsheep.engine.state.components.battlefield.SolvedComponent
import com.wingedsheep.engine.state.components.battlefield.MonstrousComponent
import com.wingedsheep.engine.state.components.battlefield.RenownedComponent
import com.wingedsheep.engine.state.components.combat.AttackedThisCombatComponent
import com.wingedsheep.engine.state.components.combat.AttackersDeclaredThisTurnComponent
import com.wingedsheep.engine.mechanics.combat.CombatStatusQueries
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedThisCombatComponent
import com.wingedsheep.engine.state.components.combat.BlockedThisTurnComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackersThisTurnComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackersLastTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.HasMorphAbilityComponent
import com.wingedsheep.engine.state.components.battlefield.chosenPlayer
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.MorphDataComponent
import com.wingedsheep.engine.state.components.identity.PutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.identity.DrawnThisTurnComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.state.components.stack.EntryControllerComponent
import com.wingedsheep.engine.state.components.stack.captureLastKnown
import com.wingedsheep.engine.state.components.stack.chosenSubtype
import com.wingedsheep.engine.state.components.stack.isFaceDownObject
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.evaluateWith
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.predicates.BlockDirection
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import com.wingedsheep.engine.state.CastSpellRecord
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

/**
 * Evaluates the new unified predicates and filters against game state.
 *
 * This provides evaluation for:
 * - CardPredicate (type, color, subtype, mana value, P/T, keywords)
 * - StatePredicate (tapped, attacking, blocking)
 * - ControllerPredicate (youControl, opponentControls)
 * - GameObjectFilter (composed from the above predicates)
 */
class PredicateEvaluator(
    /**
     * Printed definitions, for the few predicates that read a candidate's script rather than its
     * components (an Aura's enchant restriction for [CardPredicate.CouldAttachTo]). Those predicates
     * fail closed on an evaluator built without one — which only the pure-data layers that have no
     * engine to ask (the layer projection behind [GameState.projectedState]) should build. Everything
     * in the engine graph shares [com.wingedsheep.engine.core.EngineServices.predicateEvaluator].
     */
    internal val cardRegistry: com.wingedsheep.engine.registry.CardRegistry?,
    private val manaAbilityQueries: Set<EntityId> = emptySet(),
) {

    private fun isCombatDefender(state: GameState, playerId: EntityId?): Boolean =
        com.wingedsheep.engine.mechanics.combat.CombatDefenders.isCombatDefender(state, playerId)

    /**
     * "Defending player" as [context]'s ability means it. An ability of an attacking creature, or one
     * about an attacking creature (the attack trigger of an Equipment it wears, "whenever a creature
     * you control attacks"), means the one player that creature is attacking (CR 508.5a), not every
     * player who could be attacked. Anything else means any defending player.
     */
    private fun isDefendingPlayerFor(state: GameState, playerId: EntityId?, context: PredicateContext): Boolean {
        val attack = sequenceOf(
            context.triggeringEntityId, context.sourceId,
            context.sourceId?.let { state.getEntity(it)?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId }
        ).filterNotNull().firstNotNullOfOrNull {
            state.getEntity(it)?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()
        } ?: return isCombatDefender(state, playerId)
        return playerId != null &&
            playerId == com.wingedsheep.engine.mechanics.combat.CombatDefenders.defendingPlayerOf(state, attack, state.projectedState)
    }

    /**
     * The union of [playerId]'s commanders' color identities (CR 903.4) — the same read Command
     * Tower's [com.wingedsheep.sdk.scripting.values.ManaColorSet.CommanderIdentity] makes. Null on
     * a registry-free evaluator, which has no definitions to read identity off; callers decide
     * what "unknown" means (an effect reads 0, a cost is unpayable).
     */
    fun commanderColorIdentity(state: GameState, playerId: EntityId): Set<com.wingedsheep.sdk.core.Color>? {
        val registry = cardRegistry ?: return null
        return com.wingedsheep.engine.mechanics.mana.ManaColorSetResolver.resolve(
            com.wingedsheep.sdk.scripting.values.ManaColorSet.CommanderIdentity, state, state.projectedState,
            sourceId = null, controllerId = playerId, cardRegistry = registry, predicateEvaluator = this,
        )
    }

    /**
     * [entityId]'s mana cost as CR 202.1 reads it in its current zone, or null when it has none
     * (CR 202.1b: a land, a card printed with no mana symbols, a token that wasn't given one, a
     * face-down permanent). A printed {0} is a mana cost and is returned. The card component already
     * holds the cost in force: a split card's halves combined (CR 709.4b), one half on the stack
     * (CR 709.3b), or a Room's unlocked halves on the battlefield (CR 709.5).
     */
    fun manaCostOf(state: GameState, entityId: EntityId): ManaCost? {
        val entity = state.getEntity(entityId) ?: return null
        if (entity.has<FaceDownComponent>()) return null
        return entity.get<CardComponent>()?.manaCost?.takeIf { it.symbols.isNotEmpty() }
    }

    internal fun duringManaAbilityQuery(entityId: EntityId): PredicateEvaluator =
        PredicateEvaluator(cardRegistry, manaAbilityQueries + entityId)

    /**
     * The condition evaluator over this predicate evaluator. Predicates, conditions and dynamic
     * amounts call one another — a condition compares amounts, an amount counts what a filter
     * matches, a filter can cap on an amount — so the three are built as one unit, here, and all
     * see this evaluator's card registry.
     */
    val conditions: ConditionEvaluator = ConditionEvaluator(this)

    /** The dynamic-amount evaluator of [conditions]. */
    val amounts: DynamicAmountEvaluator get() = conditions.amounts

    /**
     * Whether [targetId], one of the targets a spell or ability chose, is an object [subfilter]
     * describes in "a spell that targets a creature" — the shared reading behind
     * [CardPredicate.TargetsMatching] and [com.wingedsheep.sdk.scripting.events.SpellCastPredicate.TargetsMatching].
     *
     * CR 109.2: a description naming a card type without naming a zone (or saying "card" /
     * "spell") means a permanent on the battlefield. So "targets a creature" is not satisfied by
     * a creature *card* in a graveyard (Raise Dead) or a creature *spell* on the stack; a
     * subfilter that names a zone itself ([StatePredicate.InZone]) is matched wherever it says.
     */
    fun matchesChosenTarget(
        state: GameState,
        projected: ProjectedState,
        targetId: EntityId,
        subfilter: GameObjectFilter,
        context: PredicateContext
    ): Boolean {
        if (!subfilter.namesZone() && targetId !in state.getBattlefield()) return false
        return matches(state, projected, targetId, subfilter, context)
    }

    private fun GameObjectFilter.namesZone(): Boolean =
        statePredicates.any { it is StatePredicate.InZone || it == StatePredicate.IsOnBattlefield } ||
            anyOf.any { it.namesZone() }

    /**
     * Evaluate a GameObjectFilter against an entity using projected state.
     *
     * Always pass a [ProjectedState] — for battlefield entities this is required to see
     * continuous effects (type/color/control changes, granted keywords, P/T mods). For
     * entities in non-battlefield zones (hand, library, graveyard, stack), the projection
     * has no entry and the predicate matchers fall back to base [CardComponent] data, so
     * passing `state.projectedState` is always correct.
     *
     * Mid-projection callers (e.g. [com.wingedsheep.engine.mechanics.layers.EffectApplicator])
     * pass their intermediate projected state instead of the cached one.
     *
     * @param state Current game state
     * @param projected Projected (post-Rule 613) state — typically `state.projectedState`
     * @param entityId Entity to evaluate
     * @param filter The filter to match against
     * @param context Evaluation context (for controller resolution)
     * @return true if the entity matches all predicates in the filter
     */
    fun matches(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        filter: GameObjectFilter,
        context: PredicateContext
    ): Boolean {
        if (state.getEntity(entityId) == null) return false
        // Not there yet for the "as this enters" effect asking (CR 614.12a, 614.13a).
        if (context.resolution != null && entityId in context.resolution.simultaneousEntrants) return false
        // Thread the caller's projection through every branch, including mid-layer reads.
        return filter.matchesFilterTree { node ->
            val controller = node.controllerPredicate
            (controller == null || matchesControllerPredicate(state, projected, entityId, controller, context)) &&
                node.cardPredicates.all { matchesCardPredicate(state, projected, entityId, it, context) } &&
                node.statePredicates.all { matchesStatePredicate(state, entityId, it, context, projected) }
        }
    }

    /**
     * Evaluate [filter] against **frozen last-known information** instead of a live entity — the
     * arm of [matches] for an object the engine can no longer look up at all. Today that means a
     * *token*: CR 704.5d sweeps a token out of any non-battlefield zone as a state-based action and
     * the entity is deleted, so a Clue that sacrificed itself to pay for its own draw ability has no
     * `getEntity` row left while that ability sits on the stack (CR 113.7a — the ability exists
     * independently of its source, and the source's last known information is what answers
     * questions about it).
     *
     * **Partial by construction**, and deliberately so: what is answered here is what the snapshot
     * froze — types, colors, keywords, power and toughness, mana value, token-ness and controller.
     * A predicate outside that set ("has a non-mana activated ability", …) reports
     * *unanswerable* rather than guessing — see [matchesSnapshotPredicate] — and an unanswerable
     * predicate makes the whole filter fail to match, which is the same answer the caller got before
     * any snapshot existed. Of the state predicates only the combat status the snapshot freezes —
     * attacking, blocking, tapped — is answered (see [matchesSnapshotState]): a blocker killed by the
     * damage is still "a blocking creature" to the trigger that damage fired (CR 603.10). Pass
     * [zone] when [snapshot] is known to be the object as it last existed in that zone: the zone
     * predicates (`onBattlefield()`, `currentlyIn(zone)`) then answer against it rather than
     * unknown — Harsh Mentor's "an ability of an artifact, creature, or land on the battlefield"
     * read off a sacrificed source, Neerdiv's "an ability of a card in your graveyard" read off a
     * card its own embalm exiled. Every other state predicate describes a battlefield presence the
     * object no longer has and is unanswerable.
     *
     * **Caller invariant: pass a snapshot captured with the state-aware
     * [com.wingedsheep.engine.state.components.stack.captureEntitySnapshots] overload** (the
     * `(ids, state)` one), and populate [EntitySnapshot.typeLine] and [EntitySnapshot.keywords] on
     * top of it. The unanswerable-reports-null discipline above cannot cover
     * [EntitySnapshot.wasToken], [EntitySnapshot.wasFaceDown], [EntitySnapshot.keywords], [EntitySnapshot.wasAttacking],
     * [EntitySnapshot.wasBlocking], [EntitySnapshot.wasTapped] or [EntitySnapshot.wasModified]: each defaults to a *legitimate* value
     * (`false` / empty) with no "was never captured" state, so a snapshot taken by the projection-
     * only overload answers `IsToken` false, `IsNontoken` true, `IsFaceDown` false and every `HasKeyword` false with
     * full confidence rather than reporting unknown. There is one caller today
     * ([CardPredicate.AbilitySourceMatches] against
     * [com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent.lastKnownSourceSnapshot],
     * which does exactly that). The second, the `firstEachTurn` gate of
     * [com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost], reads snapshots built by
     * `activationSourceSnapshot`, which populates every field this function answers directly except
     * the combat and tap status (its filters never ask about those — the snapshot is a per-turn
     * identity, so it must not vary with tapping). The third,
     * [com.wingedsheep.sdk.scripting.conditions.PlayerAttackedWithCreaturesThisTurn], reads the
     * attack record's `declaredAs` snapshots from `AttackPhaseManager.declaredAttackerSnapshots`:
     * taken just before declaration, they populate types, subtypes, colors, keywords, controller
     * and token-ness but leave tap, combat and battlefield-entry status at their defaults ("attacked
     * with a tapped creature" is not a shape any card prints). A further caller must do one or the other.
     */
    fun matchesSnapshot(
        state: GameState,
        snapshot: EntitySnapshot,
        filter: GameObjectFilter,
        context: PredicateContext,
        zone: Zone? = null,
    ): Boolean = matchesSnapshot(state, snapshot, filter, context, zone, unknownAs = false)

    /**
     * [matchesSnapshot], but null when the answer turns on something the snapshot doesn't carry, for
     * a caller with another place to look.
     */
    fun matchesSnapshotOrNull(
        state: GameState,
        snapshot: EntitySnapshot,
        filter: GameObjectFilter,
        context: PredicateContext,
        zone: Zone? = null,
    ): Boolean? {
        // The filter tree is monotone in its predicates, so an unknown one decides the answer
        // exactly when reading it as true and as false disagree.
        val atLeast = matchesSnapshot(state, snapshot, filter, context, zone, unknownAs = false)
        val atMost = matchesSnapshot(state, snapshot, filter, context, zone, unknownAs = true)
        return atLeast.takeIf { it == atMost }
    }

    private fun matchesSnapshot(
        state: GameState,
        snapshot: EntitySnapshot,
        filter: GameObjectFilter,
        context: PredicateContext,
        zone: Zone?,
        unknownAs: Boolean,
    ): Boolean = filter.matchesFilterTree { node ->
        val controller = node.controllerPredicate
        (controller == null || matchesSnapshotController(state, snapshot, controller, context)) &&
            node.statePredicates.all { matchesSnapshotState(state, snapshot, it, context, zone) ?: unknownAs } &&
            node.cardPredicates.all { matchesSnapshotPredicate(state, snapshot, it, context) ?: unknownAs }
    }

    /**
     * Whether [entityId] — a player or an object — is the [recipient] an event pattern names: the
     * one matcher behind every damage-recipient, counter-recipient and ability-target test, so the
     * trigger side and every replacement scan answer the same question the same way.
     *
     * A [Recipient.Player] reads its [Player] reference relative to [context] — `You` is
     * [PredicateContext.controllerId], `EachOpponent` a real opponent of that player (a teammate in
     * a team game is not one, CR 102.3), `EnchantedPlayer` the player the context's source is
     * attached to. [Recipient.AnotherPlayer] is any player but that controller — teammates
     * included. A [Recipient.Object] is a [matches] of its filter against the live object, with
     * the context's [PredicateContext.sourceId] answering `sourceItself()` /
     * `attachedToBySource()`; an object that isn't on the battlefield yet (a creature entering with
     * counters) reads its own characteristics, as [matches] always does off the battlefield.
     *
     * @param lastKnown the recipient as it last existed when the event happened — pass it when the
     *   event may have *removed* the recipient before the question is asked (a creature destroyed
     *   by the damage whose trigger is being matched, CR 603.10). It is consulted only when the
     *   object is no longer on the battlefield, through [matchesSnapshot]; a token swept by
     *   CR 704.5d has nothing else left to read.
     */
    fun matchesRecipient(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        recipient: Recipient,
        context: PredicateContext,
        lastKnown: EntitySnapshot? = null,
    ): Boolean = when (recipient) {
        is Recipient.AnyOf -> recipient.options.any {
            matchesRecipient(state, projected, entityId, it, context, lastKnown)
        }
        is Recipient.Player ->
            entityId in state.turnOrder && (recipient.fixedPlayer?.let { it == entityId }
                ?: matchesPlayer(state, projected, recipient.player, entityId, context))
        Recipient.AnotherPlayer -> entityId in state.turnOrder && entityId != context.controllerId
        is Recipient.Object -> when {
            entityId in state.turnOrder -> false
            lastKnown != null && entityId !in state.getBattlefield() ->
                matchesSnapshot(state, lastKnown, recipient.filter, context)
            else -> matches(state, projected, entityId, recipient.filter, context)
        }
    }

    /**
     * Whether [playerId] is the player [player] names, read relative to [context] — the player half
     * of [matchesRecipient], also used on its own where an event names a player symbolically (the
     * player a token is being created under).
     */
    fun matchesPlayer(
        state: GameState,
        projected: ProjectedState,
        player: Player,
        playerId: EntityId,
        context: PredicateContext,
    ): Boolean = when (player) {
        Player.EachDefendingPlayer -> playerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
        Player.EachAttackedPlayer -> playerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state)
        Player.Any, Player.Each -> true
        Player.You -> playerId == context.controllerId
        Player.EachOpponent, Player.AnOpponent -> state.isOpponentOf(playerId, context.controllerId)
        Player.EachOtherPlayer -> playerId != context.controllerId && playerId in state.activePlayers
        Player.EachTeammate -> playerId in state.getTeammates(context.controllerId)
        else -> {
            val reference = EffectTarget.PlayerRef(player)
            (context.resolvePlayerTarget(reference)
                ?: resolveReferencedPlayerFromState(state, projected, reference, context)) == playerId
        }
    }

    /**
     * Tri-state evaluation of one [StatePredicate] against frozen last-known information — the
     * state-predicate sibling of [matchesSnapshotPredicate], with the same null-means-unknown
     * discipline. Only the status [EntitySnapshot] freezes is answered: attacking
     * ([EntitySnapshot.wasAttacking]), blocking ([EntitySnapshot.wasBlocking]), modified
     * ([EntitySnapshot.wasModified]), face-down ([EntitySnapshot.wasFaceDown]), tapped
     * ([EntitySnapshot.wasTapped]), entered this turn or since your last turn ended ([EntitySnapshot.enteredOnTurn]),
     * its damage sources this turn ([EntitySnapshot.damageSources]) and [FROZEN_STATUS_WORDS]
     * ([EntitySnapshot.statusWords]).
     */
    internal fun matchesSnapshotState(
        state: GameState,
        snapshot: EntitySnapshot,
        predicate: StatePredicate,
        context: PredicateContext,
        zone: Zone?,
    ): Boolean? =
        when (predicate) {
            StatePredicate.IsAttacking -> snapshot.wasAttacking
            StatePredicate.IsGoaded -> snapshot.wasGoaded
            StatePredicate.AttackingOrBlockingAlone -> snapshot.wasAttackingOrBlockingAlone
            StatePredicate.TurnedFaceUpThisTurn -> snapshot.wasTurnedFaceUpThisTurn
            StatePredicate.WasDealtDamageBySourceThisTurn ->
                matchesWasDealtDamageBySourceThisTurn(state, snapshot.entityId, context)
            StatePredicate.IsBlocking -> snapshot.wasBlocking
            is StatePredicate.BlockPairedWithMatchingThisTurn ->
                if (predicate.direction == BlockDirection.BLOCKED_BY && predicate.partner == GameObjectFilter.Any)
                    snapshot.wasBlockedThisTurn else null
            StatePredicate.IsTapped -> snapshot.wasTapped
            StatePredicate.IsUntapped -> !snapshot.wasTapped
            StatePredicate.IsModified -> snapshot.wasModified
            StatePredicate.IsAttachedToBySource -> context.sourceId?.let { it in snapshot.attachmentIds }
            StatePredicate.IsMonstrous -> snapshot.wasMonstrous
            StatePredicate.IsEnchanted -> snapshot.wasEnchanted || snapshot.attachments.any { it.hasSubtype(Subtype.AURA) }
            StatePredicate.IsEquipped -> snapshot.wasEquipped || snapshot.attachments.any { it.hasSubtype(Subtype.EQUIPMENT) }
            is StatePredicate.HasSticker -> snapshot.stickers.any { predicate.kind == null || it.kind == predicate.kind }
            is StatePredicate.HasCounter -> (snapshot.counters[predicate.counterType] ?: 0) >= predicate.minCount
            StatePredicate.HasAnyCounter -> snapshot.totalCounters > 0
            is StatePredicate.CanReceiveCounter -> AbilityFlag.CANT_RECEIVE_COUNTERS.name !in snapshot.keywords &&
                ProjectedState.cantReceiveCountersKeyword(predicate.counterType) !in snapshot.keywords
            StatePredicate.CreatedBySource -> context.sourceId?.let { it == snapshot.createdBy }
            StatePredicate.SharesNameWithSpellCastThisTurn ->
                com.wingedsheep.engine.handlers.predicates.sharesNameWithSpellCastThisTurn(state, snapshot.name)
            StatePredicate.IsFaceDown -> snapshot.wasFaceDown
            StatePredicate.IsFaceUp -> !snapshot.wasFaceDown
            // Only the caller knows whether the snapshot is of a permanent: "an ability of a land on
            // the battlefield" read off a fetch land its own cost sacrificed (Harsh Mentor).
            StatePredicate.IsOnBattlefield -> zone?.let { it == Zone.BATTLEFIELD }
            is StatePredicate.InZone -> zone?.let { it == predicate.zone }
            // The under-your-control form reads the live entry log; the snapshot doesn't freeze it.
            is StatePredicate.EnteredThisTurn ->
                if (predicate.underYourControl || predicate.castByYou) null else snapshot.enteredOnTurn == state.turnNumber
            StatePredicate.EnteredSinceYourLastTurnEnded ->
                context.controllerId?.let {
                    com.wingedsheep.engine.handlers.effects.PermanentEntryTracker
                        .enteredSinceLastTurnEndedOf(state, snapshot.enteredOnTurn, it)
                }
            // The recipient's record of its damage sources, frozen with the rest of the snapshot —
            // "if a Giant, Wizard, or spell you controlled dealt damage to it this turn" read off a
            // permanent this very damage destroyed (Aegar, the Freezing Flame).
            is StatePredicate.WasDealtDamageThisTurnBy ->
                snapshot.damageSources.any { it.matches(predicate.sourceFilter, context.controllerId, state, context.sourceId) }
            // A departed object is the effect's source only if it is that very object; with no
            // source context the question has no answer.
            StatePredicate.IsSource -> context.sourceId?.let {
                it == snapshot.entityId && isSourceObject(state, snapshot, context)
            }
            // A reference pinned at resolution names its object outright; any other has no answer here.
            is StatePredicate.IsEntity ->
                (predicate.reference as? EffectTarget.SpecificEntity)?.let { it.entityId == snapshot.entityId }
            // Commander-ness belongs to the card (CR 903.3), not to one battlefield visit, so the
            // card's own designation answers it — "if you attacked with your commander" (Neriv).
            StatePredicate.IsCommander -> state.getEntity(snapshot.entityId)
                ?.has<com.wingedsheep.engine.state.components.identity.CommanderComponent>()
            is StatePredicate.Not -> matchesSnapshotState(state, snapshot, predicate.predicate, context, zone)?.not()
            is StatePredicate.And -> {
                val results = predicate.predicates.map { matchesSnapshotState(state, snapshot, it, context, zone) }
                if (false in results) false else if (null in results) null else true
            }
            is StatePredicate.Or -> {
                val results = predicate.predicates.map { matchesSnapshotState(state, snapshot, it, context, zone) }
                if (true in results) true else if (null in results) null else false
            }
            StatePredicate.IsTriggeringEntity -> context.triggeringEntityId == snapshot.entityId
            StatePredicate.IsGrantingPermanent -> context.granterId == snapshot.entityId
            StatePredicate.IsAttachedToSource -> context.sourceId?.let { it == snapshot.attachedTo }
            StatePredicate.IsAttachedToBySource -> context.sourceId?.let { it in snapshot.attachmentIds }
            is StatePredicate.IsEnchantedByAura -> snapshot.attachments.any { aura ->
                aura.hasSubtype(Subtype.AURA) &&
                    aura.controllerId?.let { auraControllerMatches(state, it, predicate, context.controllerId, context) } == true
            }
            in FROZEN_STATUS_WORDS -> snapshot.statusWords?.contains(predicate)
            in NEVER_TRUE_OF_A_PERMANENT -> if (zone == Zone.BATTLEFIELD) false else null
            is StatePredicate.WasCast -> if (zone == Zone.BATTLEFIELD) false else null
            else -> null
        }

    /**
     * Each of [ids] as it is now, with every fact [matchesSnapshot] answers from recorded — what a
     * sacrifice keeps of the permanents it is about to move (CR 608.2h), so "if the sacrificed
     * creature was …" can be asked of them. Take it before the zone change.
     */
    fun lastKnownInformation(state: GameState, ids: List<EntityId>): List<EntitySnapshot> = ids.map { id ->
        captureLastKnown(state, id).copy(statusWords = statusWordsOf(state, id))
    }

    /** Which of [FROZEN_STATUS_WORDS] are true of [entityId] now, for the record it leaves behind (CR 608.2h). */
    fun statusWordsOf(state: GameState, entityId: EntityId): Set<StatePredicate> =
        FROZEN_STATUS_WORDS.filterTo(mutableSetOf()) { matchesStatePredicate(state, entityId, it, null, state.projectedState) }

    /**
     * Whether [snapshot], which shares the source's entity id, is of the source *object*: the same
     * card on an earlier or later visit is a different one (CR 400.7). A leaves-the-battlefield
     * ability's source is the object the permanent became, so the permanent it was counts too.
     * Contexts and snapshots that recorded no identity are matched by id alone.
     */
    private fun isSourceObject(state: GameState, snapshot: EntitySnapshot, context: PredicateContext): Boolean {
        val references = context.objectReferences
        val source = references.source ?: return true
        val seen = snapshot.objectRef ?: return true
        return seen == source || seen == references.origin || references.followed(source) == seen ||
            (state.isCurrentObject(source) && state.successorZone(seen) != null)
    }

    /**
     * Tri-state evaluation of one [CardPredicate] against frozen last-known information:
     * `true`/`false` when [EntitySnapshot] carries the characteristic, **null** when it doesn't.
     *
     * The null arm is what keeps [CardPredicate.Not] honest — negating "I don't know" would turn an
     * unsupported predicate into a match — and it propagates through `And`/`Or` the way an unknown
     * operand should: `And` is false if any operand is false, unknown if any is unknown; `Or` is
     * true if any operand is true, unknown if any is unknown.
     */
    internal fun matchesSnapshotPredicate(
        state: GameState,
        snapshot: EntitySnapshot,
        predicate: CardPredicate,
        context: PredicateContext,
    ): Boolean? {
        val typeLine = snapshot.typeLine
        val manaValue = if (snapshot.wasFaceDown) 0 else snapshot.manaValue
        fun hadSubtype(subtype: Subtype) =
            typeLine?.hasSubtype(subtype) ?: snapshot.subtypes.any { it.equals(subtype.value, ignoreCase = true) }
        fun stats(compare: (Int, Int) -> Boolean): Boolean? {
            return compare(snapshot.power ?: return null, snapshot.toughness ?: return null)
        }
        return when (predicate) {
            CardPredicate.IsCreature -> typeLine?.isCreature
            CardPredicate.IsLand -> typeLine?.isLand
            CardPredicate.IsArtifact -> typeLine?.isArtifact
            CardPredicate.IsEnchantment -> typeLine?.isEnchantment
            CardPredicate.IsInstant -> typeLine?.isInstant
            CardPredicate.IsSorcery -> typeLine?.isSorcery
            CardPredicate.IsPlaneswalker -> typeLine?.cardTypes?.contains(CardType.PLANESWALKER)
            CardPredicate.IsBattle -> typeLine?.isBattle
            CardPredicate.IsKindred -> typeLine?.isKindred
            CardPredicate.IsPermanent -> typeLine?.isPermanent
            CardPredicate.IsLegendary -> typeLine?.isLegendary
            CardPredicate.IsSnow -> typeLine?.isSnow
            CardPredicate.IsBasicLand -> typeLine?.isBasicLand
            CardPredicate.IsNonlegendary -> typeLine?.isLegendary?.not()
            CardPredicate.IsToken -> snapshot.wasToken
            CardPredicate.IsNontoken -> !snapshot.wasToken
            CardPredicate.IsNoncreature -> typeLine?.isCreature?.not()
            CardPredicate.IsNonland -> typeLine?.isLand?.not()
            CardPredicate.IsNonartifact -> typeLine?.isArtifact?.not()
            CardPredicate.IsNonenchantment -> typeLine?.isEnchantment?.not()
            // Colors as projected when it left the battlefield (CR 105, 608.2h).
            is CardPredicate.HasColor -> snapshot.colors?.contains(predicate.color.name)
            CardPredicate.IsColored -> snapshot.colors?.isNotEmpty()
            CardPredicate.IsColorless -> snapshot.colors?.isEmpty()
            CardPredicate.IsMonocolored -> snapshot.colors?.let { it.size == 1 }
            CardPredicate.IsMulticolored -> snapshot.colors?.let { it.size > 1 }
            CardPredicate.SharesColorWithRecipient -> {
                val recipientId = context.recipientId ?: return false
                // A card that returned is another object, even when its entity id is stable.
                val sameObject = recipientId == snapshot.entityId &&
                    (snapshot.objectRef == null || state.objectRef(recipientId) == snapshot.objectRef)
                if (sameObject) false else snapshot.colors?.let { colors ->
                    val recipientColors = state.projectedState.colorsOf(recipientId)
                    colors.any { it in recipientColors }
                }
            }
            // "Of the chosen color": the context source's recorded choice against the frozen colors —
            // a source that died in the combat where it damaged you (Circle of Affliction).
            CardPredicate.SharesChosenColorWithSource -> {
                val sourceId = context.sourceId ?: return false
                snapshot.colors?.let { colors ->
                    com.wingedsheep.engine.state.components.stack.sourceChosenColors(
                        state, sourceId, context.lastKnownSourceSnapshot
                    ).any { it.name in colors }
                }
            }
            CardPredicate.ManaValueIsEven -> manaValue?.let { it % 2 == 0 }
            CardPredicate.ManaValueIsOdd -> manaValue?.let { it % 2 != 0 }
            CardPredicate.HasChosenSubtype -> {
                val sourceId = context.sourceId ?: return false
                val chosen = context.lastKnownSourceSnapshot?.takeIf { it.entityId == sourceId }?.chosenSubtype
                    ?: state.getEntity(sourceId)?.chosenSubtype() ?: return false
                snapshot.subtypes.hasSubtype(chosen)
            }
            is CardPredicate.HasSubtype -> hadSubtype(predicate.subtype)
            is CardPredicate.NotSubtype -> !hadSubtype(predicate.subtype)
            // A face-down permanent has no name (CR 708.2a), so it matches no name — and so passes
            // a negated one ("a creature not named …"). An uncaptured name stays unknown.
            is CardPredicate.NameEquals ->
                if (snapshot.wasFaceDown) false else snapshot.name?.let { ObjectNames.share(it, predicate.name) }
            // A name chosen earlier in this resolution, or durably by the context's source as it
            // entered (Kai Winn) — read off the frozen name, so an ability whose source its own
            // cost sacrificed still matches. Same face-down / uncaptured rules as NameEquals.
            is CardPredicate.NameEqualsChosen -> {
                val chosen = context.chosenValues[predicate.variableName]
                when {
                    chosen == null -> false
                    snapshot.wasFaceDown -> false
                    else -> snapshot.name?.let { ObjectNames.share(it, chosen) }
                }
            }
            is CardPredicate.NameEqualsChosenComponent -> {
                val chosen = chosenComponentText(state, context, predicate.slot)
                when {
                    chosen == null -> false
                    snapshot.wasFaceDown -> false
                    else -> snapshot.name?.let { ObjectNames.share(it, chosen) }
                }
            }
            is CardPredicate.HasKeyword -> snapshot.keywords.matchesKeywordPredicate(predicate.keyword)
            CardPredicate.PowerGreaterThanBase -> {
                val power = snapshot.power
                val basePower = snapshot.basePower
                if (power == null || basePower == null) null else power > basePower
            }
            is CardPredicate.Not -> matchesSnapshotPredicate(state, snapshot, predicate.predicate, context)?.not()
            is CardPredicate.And -> {
                val results = predicate.predicates.map { matchesSnapshotPredicate(state, snapshot, it, context) }
                when {
                    results.any { it == false } -> false
                    results.any { it == null } -> null
                    else -> true
                }
            }
            is CardPredicate.Or -> {
                val results = predicate.predicates.map { matchesSnapshotPredicate(state, snapshot, it, context) }
                when {
                    results.any { it == true } -> true
                    results.any { it == null } -> null
                    else -> false
                }
            }
            is CardPredicate.HasAnyOfSubtypes -> predicate.subtypes.any(::hadSubtype)
            is CardPredicate.HasBasicLandType -> hadSubtype(Subtype(predicate.landType))
            is CardPredicate.HasExactlyColors -> snapshot.colors?.let { it.size == predicate.count }
            is CardPredicate.NotColor -> snapshot.colors?.let { predicate.color.name !in it }
            is CardPredicate.NotKeyword -> !snapshot.keywords.matchesKeywordPredicate(predicate.keyword)
            // Power, toughness and mana value as they last were; null when it had, or froze, none.
            is CardPredicate.PowerAtLeast -> snapshot.power?.let { it >= predicate.min }
            is CardPredicate.PowerAtMost -> snapshot.power?.let { it <= predicate.max }
            is CardPredicate.PowerEquals -> snapshot.power?.let { it == predicate.value }
            is CardPredicate.ToughnessAtLeast -> snapshot.toughness?.let { it >= predicate.min }
            is CardPredicate.ToughnessAtMost -> snapshot.toughness?.let { it <= predicate.max }
            is CardPredicate.ToughnessEquals -> snapshot.toughness?.let { it == predicate.value }
            is CardPredicate.BasePowerEquals -> snapshot.basePower?.let(predicate::matches)
            is CardPredicate.BaseToughnessEquals -> snapshot.baseToughness?.let(predicate::matches)
            is CardPredicate.PowerOrToughnessAtLeast -> stats { power, toughness -> power >= predicate.min || toughness >= predicate.min }
            is CardPredicate.PowerOrToughnessAtMost -> stats { power, toughness -> power <= predicate.max || toughness <= predicate.max }
            is CardPredicate.TotalPowerAndToughnessAtMost -> stats { power, toughness -> power + toughness <= predicate.max }
            CardPredicate.ToughnessGreaterThanPower -> stats { power, toughness -> toughness > power }
            is CardPredicate.ManaValueAtLeast -> manaValue?.let { it >= predicate.min }
            is CardPredicate.ManaValueAtMost -> manaValue?.let { it <= predicate.max }
            is CardPredicate.ManaValueEquals -> manaValue?.let { it == predicate.value }
            // Not frozen on the snapshot, so unknown. A predicate the snapshot *can* answer
            // belongs above; one it can't stays here, which keeps Not from inverting a guess.
            is CardPredicate.AbilitySourceMatches,
            is CardPredicate.CardTypeEqualsChosen,
            is CardPredicate.CardTypeEqualsChosenComponent,
            is CardPredicate.ColoredManaSymbolsAtLeast,
            is CardPredicate.DoesNotShareCreatureTypeWithPermanentYouControl,
            is CardPredicate.DoesNotShareLandTypeWithPermanentYouControl,
            CardPredicate.HasActivatedAbility,
            CardPredicate.HasCycling,
            CardPredicate.HasKicker,
            CardPredicate.CouldProduceColorlessMana,
            CardPredicate.HasAdventure,
            is CardPredicate.InDraftRecord,
            CardPredicate.HasChosenColor,
            CardPredicate.HasNoAbilities,
            CardPredicate.HasNonManaActivatedAbility,
            is CardPredicate.HasSubtypeFromVariable,
            is CardPredicate.HasSubtypeInEachStoredGroup,
            is CardPredicate.HasSubtypeInStoredList,
            is CardPredicate.HasManaSymbolInCost,
            CardPredicate.HasRepeatedManaSymbol,
            is CardPredicate.ManaCostIs,
            CardPredicate.IsActivatedAbility,
            CardPredicate.IsLoyaltyAbility,
            CardPredicate.IsActivatedOrTriggeredAbility,
            CardPredicate.IsDoubleFaced,
            CardPredicate.IsTriggeredAbility,
            is CardPredicate.ManaValueAtMostColorsSpent,
            CardPredicate.ManaCostPayableWithManaSpent,
            is CardPredicate.ManaValueAtMostDynamic,
            is CardPredicate.ManaValueAtMostEntity,
            is CardPredicate.ManaValueAtMostEntityManaSpent,
            is CardPredicate.ManaValueEqualsDynamic,
            CardPredicate.NameNotSharedWithControlledRoom,
            CardPredicate.NotOfSourceChosenType,
            is CardPredicate.OriginallyPrintedInSet,
            is CardPredicate.HasEnchantAbility,
            is CardPredicate.CouldAttachTo,
            is CardPredicate.PowerAtMostEntity,
            is CardPredicate.PowerEqualsDynamic,
            is CardPredicate.PowerAtMostDynamic,
            is CardPredicate.PowerGreaterThanEntity,
            is CardPredicate.PowerLessThanEntity,
            is CardPredicate.CompareNumericProperty,
            is CardPredicate.SharesCardTypeWith,
            CardPredicate.SharesCardTypeWithLinkedExile,
            is CardPredicate.SharesColorWith,
            is CardPredicate.SharesColorWithPermanentYouControl,
            CardPredicate.SharesColorWithTriggeringMana,
            is CardPredicate.SharesCreatureTypeWith,
            CardPredicate.SharesCreatureTypeWithSource,
            CardPredicate.SharesCreatureTypeWithTriggeringEntity,
            CardPredicate.ConvokedSource,
            CardPredicate.ChosenBySource,
            is CardPredicate.SharesManaValueWith,
            is CardPredicate.SharesNameWith,
            CardPredicate.SharesNameWithLinkedExile,
            is CardPredicate.SharesNameWithYourCard,
            is CardPredicate.SharesNameWithAttachment,
            is CardPredicate.TargetsMatching,
            is CardPredicate.TargetsPlayer,
            is CardPredicate.WouldDestroy,
            is CardPredicate.ToughnessEqualsDynamic -> null
        }
    }

    /**
     * The text durably chosen by the context's source permanent as it entered (a card name or card
     * type in its [CastChoicesComponent] [slot]) — null without a source or a choice there. A source
     * that has left answers with the choice it last had (CR 113.7a): Declaration of Naught destroyed
     * in response still counters the spell with the name it chose.
     */
    private fun chosenComponentText(state: GameState, context: PredicateContext, slot: ChoiceSlot): String? {
        val sourceId = context.sourceId ?: return null
        return context.lastKnownSourceSnapshot?.takeIf { it.entityId == sourceId }?.textChoices?.get(slot)
            ?: (state.getEntity(sourceId)?.get<CastChoicesComponent>()?.chosen?.get(slot)
                as? ChoiceValue.TextChoice)?.text
    }

    /**
     * [ControllerPredicate] against a snapshot's frozen [EntitySnapshot.controllerId] and
     * [EntitySnapshot.ownerId]. An unfrozen controller — or owner, for the owner-based predicates —
     * is a non-match, matching [matchesSnapshotPredicate]'s conservative default.
     */
    private fun matchesSnapshotController(
        state: GameState,
        snapshot: EntitySnapshot,
        predicate: ControllerPredicate,
        context: PredicateContext
    ): Boolean {
        val controllerId = snapshot.controllerId ?: return false
        return when (predicate) {
            is ControllerPredicate.And ->
                predicate.predicates.all { matchesSnapshotController(state, snapshot, it, context) }
            is ControllerPredicate.Or ->
                predicate.predicates.any { matchesSnapshotController(state, snapshot, it, context) }
            is ControllerPredicate.Not ->
                !matchesSnapshotController(state, snapshot, predicate.predicate, context)
            ControllerPredicate.ControlledByYou -> controllerId == context.controllerId
            ControllerPredicate.ControlledByOpponent -> state.areOpponents(controllerId, context.controllerId)
            ControllerPredicate.ControlledByAny -> true
            is ControllerPredicate.ControlledByDesignationHolder -> controllerId == state.designationHolder(predicate.designation)
            ControllerPredicate.ControlledByActivePlayer -> controllerId == state.activePlayerId
            ControllerPredicate.ControlledByDefendingPlayer -> isDefendingPlayerFor(state, controllerId, context)
            ControllerPredicate.ControlledByTargetOpponent ->
                context.targetOpponentId?.let { controllerId == it } ?: false
            ControllerPredicate.ControlledByTargetPlayer ->
                context.targetPlayerId?.let { controllerId == it } ?: false
            // Same resolution as the live path in [matchesControllerPredicate].
            ControllerPredicate.ControlledByTriggeringPlayer -> {
                val triggeringPlayer = context.triggeringPlayerId ?: context.triggeringEntityId
                triggeringPlayer != null && controllerId == triggeringPlayer
            }
            is ControllerPredicate.ControlledByReferencedPlayer -> {
                when ((predicate.target as? EffectTarget.PlayerRef)?.player) {
                    Player.EachDefendingPlayer ->
                        return controllerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
                    Player.EachAttackedPlayer ->
                        return controllerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state)
                    else -> {}
                }
                val referenced = context.resolvePlayerTarget(predicate.target)
                    ?: resolveReferencedPlayerFromState(state, state.projectedState, predicate.target, context)
                referenced?.let { if (predicate.opponentOf) state.areOpponents(controllerId, it) else controllerId == it } ?: false
            }
            // Ownership never changes (CR 108.3), so a snapshot that captured its owner answers it
            // the way the live path does; one without an owner can't.
            ControllerPredicate.OwnedByYou -> snapshot.ownerId?.let { it == context.controllerId } ?: false
            ControllerPredicate.OwnedByOpponent -> snapshot.ownerId?.let { state.areOpponents(it, context.controllerId) } ?: false
            ControllerPredicate.OwnedByTargetPlayer ->
                snapshot.ownerId != null && snapshot.ownerId == context.targetPlayerId
            ControllerPredicate.OwnedByTriggeringPlayer -> {
                val triggeringPlayer = context.triggeringPlayerId ?: context.triggeringEntityId
                snapshot.ownerId != null && snapshot.ownerId == triggeringPlayer
            }
            is ControllerPredicate.OwnedByReferencedPlayer -> {
                val referenced = context.resolvePlayerTarget(predicate.target)
                    ?: resolveReferencedPlayerFromState(state, state.projectedState, predicate.target, context)
                snapshot.ownerId != null && snapshot.ownerId == referenced
            }
        }
    }

    /**
     * The last-known information (CR 608.2h) a "shares a type with <reference>" read takes once its
     * reference has left the battlefield — "a permanent that shares a card type with it", where *it*
     * is the permanent sacrificed a moment earlier (Braids, Arisen Nightmare). The departed object
     * is read as it last existed, so an animated land still counts as a creature and a sacrificed
     * token, which has ceased to exist (CR 704.5d), still has types to share.
     *
     * Only references whose policy reads last-known information ([LkiPolicy.LIVE_THEN_LKI], or
     * [LkiPolicy.LIVE_THEN_OWN_MOVE_LKI] for a loop's object this resolution moved off the
     * battlefield — "for each permanent exiled this way", Chaotic Transformation) have a snapshot;
     * a reference still on the battlefield (it has a projection entry) or with none captured
     * returns null and the caller reads it where it is now. A cost-paid object that
     * came to the battlefield since is a new object (CR 400.7): the captured one is still read.
     */
    private fun referenceLastKnown(
        state: GameState,
        projected: ProjectedState,
        reference: EffectTarget.SingleEntity,
        referenceId: EntityId,
        context: PredicateContext?
    ): EntitySnapshot? {
        if (context == null) return null
        if (lkiPolicyFor(reference) == LkiPolicy.LIVE_ONLY) return null
        val onBattlefield = projected.getProjectedValues(referenceId) != null
        if (onBattlefield && !namesCostPaidObject(reference)) return null
        val snapshot = context.toEffectContext().lkiSnapshotFor(reference, referenceId) ?: return null
        return snapshot.takeIf { !onBattlefield || it.objectRef?.let(state::isCurrentObject) == false }
    }

    private fun namesCostPaidObject(reference: EffectTarget.SingleEntity): Boolean = when (reference) {
        is EffectTarget.SacrificedAsCost, is EffectTarget.TappedAsCost, is EffectTarget.ExiledAsCost,
        is EffectTarget.RevealedAsCost, is EffectTarget.PutIntoGraveyardAsCost -> true
        else -> false
    }

    /**
     * A departed triggering creature keeps its last-known types for this comparison.
     * Its new zone may grant different types or the object may no longer exist.
     */
    private fun referenceSubtypes(
        state: GameState,
        projected: ProjectedState,
        referenceId: EntityId,
        context: PredicateContext?
    ): Set<String> {
        if (referenceId == context?.triggeringEntityId) {
            context.resolution?.triggerContext?.lastKnownSubtypes?.let { return it }
        }
        return projected.subtypesOf(state, referenceId)
    }

    /**
     * The entity's **card types** as uppercase [CardType] names, read from projected state with a
     * fall back to base card data.
     *
     * [ProjectedState.getTypes] mixes card types and supertypes into one string set (that is how
     * `Supertype.fromProjectedTypes` recovers the supertypes), so a caller that means "card type"
     * in the CR 205.2a sense has to sieve the set rather than compare it whole — otherwise a
     * legendary permanent would "share a card type" with any other legendary one. Pass
     * [projectedTypes] when the caller already has the projection entry in hand; pass null to look
     * it up (a reference outside the battlefield has no entry and falls through to its printed
     * type line).
     */
    private fun cardTypesOf(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        projectedTypes: Set<String>?
    ): Set<String> {
        val raw = projectedTypes ?: projected.getTypes(entityId)
        val fromProjection = raw.mapNotNullTo(mutableSetOf()) { type ->
            CardType.entries.firstOrNull { it.name.equals(type, ignoreCase = true) }?.name
        }
        if (fromProjection.isNotEmpty()) return fromProjection
        val printed = state.getEntity(entityId)?.get<CardComponent>()?.typeLine?.cardTypes
            ?.mapTo(mutableSetOf()) { it.name }
            ?: return emptySet()
        // A cross-zone GrantCardType (Encroaching Mycosynth) reaches objects off the battlefield.
        return printed + projected.crossZoneGrantedCardTypes(entityId)
    }

    /**
     * A face-down permanent or a spell cast face down has no name (CR 708.2a), so no name
     * predicate matches it.
     */
    private fun nameOf(container: ComponentContainer, projectedValues: ProjectedValues?): String? =
        if (projectedValues?.isFaceDown == true) null else ObjectNames.of(container, projectedValues?.name)

    private fun nameOf(state: GameState, projected: ProjectedState, entityId: EntityId): String? =
        state.getEntity(entityId)?.let { nameOf(it, projected.getProjectedValues(entityId)) }

    private fun matchesDraftRecord(
        state: GameState,
        entityId: EntityId,
        predicate: CardPredicate.InDraftRecord,
        context: PredicateContext?,
        values: ProjectedValues?,
        container: ComponentContainer,
        colors: () -> Set<String>,
        hasSubtype: (String) -> Boolean,
    ): Boolean {
        val draft = context?.controllerId?.let { state.getEntity(it) }
            ?.get<com.wingedsheep.engine.state.components.player.DraftNotesComponent>() ?: return false
        return when (predicate.field) {
            com.wingedsheep.sdk.model.DraftField.NAME -> draft.notes.names[predicate.ability].orEmpty().any {
                sharesName(nameOf(container, values), values, it) ||
                    (values?.hasNonlegendaryCreatureNames == true && it in draft.nonlegendaryCreatureNames)
            }
            com.wingedsheep.sdk.model.DraftField.COLOR -> draft.notes.colors[predicate.ability].orEmpty().any { it.name in colors() }
            com.wingedsheep.sdk.model.DraftField.SUBTYPE -> draft.notes.creatureTypes[predicate.ability].orEmpty().any(hasSubtype)
            com.wingedsheep.sdk.model.DraftField.EXILED -> entityId in draft.exiled[predicate.ability].orEmpty()
        }
    }

    // Keep an open class of additional names symbolic. Neither a projection nor a
    // client-visible name should contain thousands of names from the card registry.
    private fun sharesName(
        first: String?, firstValues: ProjectedValues?,
        second: String?, secondValues: ProjectedValues? = null
    ): Boolean {
        if (ObjectNames.share(first, second)) return true
        fun creatureName(name: String?) = ObjectNames.each(name).any {
            cardRegistry?.getCard(it)?.typeLine?.let { type -> type.isCreature && !type.isLegendary } == true
        }
        return (firstValues?.hasNonlegendaryCreatureNames == true &&
            (secondValues?.hasNonlegendaryCreatureNames == true || creatureName(second))) ||
            (secondValues?.hasNonlegendaryCreatureNames == true && creatureName(first))
    }

    /**
     * Evaluate a CardPredicate against an entity using projected state.
     */
    fun matchesCardPredicate(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        predicate: CardPredicate,
        context: PredicateContext? = null
    ): Boolean {
        val container = state.getEntity(entityId) ?: return false

        // Handle stack item type predicates before CardComponent check
        // since abilities on the stack don't have CardComponent
        if (predicate is CardPredicate.IsActivatedOrTriggeredAbility) {
            return container.has<ActivatedAbilityOnStackComponent>() ||
                container.has<TriggeredAbilityOnStackComponent>()
        }
        if (predicate is CardPredicate.IsTriggeredAbility) {
            return container.has<TriggeredAbilityOnStackComponent>()
        }
        if (predicate is CardPredicate.IsActivatedAbility) {
            return container.has<ActivatedAbilityOnStackComponent>()
        }
        if (predicate is CardPredicate.IsLoyaltyAbility) {
            return container.get<ActivatedAbilityOnStackComponent>()?.activatedAbility?.isPlaneswalkerAbility == true
        }
        // Composite predicates must recurse per-branch *before* the CardComponent null-check below,
        // so a heterogeneous Or/And/Not whose branches mix spell predicates (need a CardComponent)
        // with ability predicates (no CardComponent) evaluates each branch on its own terms. Without
        // this, `Or(IsInstant, IsSorcery, IsActivatedOrTriggeredAbility)` would short-circuit to
        // false for an ability on the stack (the whole composite bails at the missing CardComponent)
        // — breaking "copy/counter target spell or ability" (Return the Favor, Stifle).
        if (predicate is CardPredicate.Or) {
            return predicate.predicates.any { matchesCardPredicate(state, projected, entityId, it, context) }
        }
        if (predicate is CardPredicate.And) {
            return predicate.predicates.all { matchesCardPredicate(state, projected, entityId, it, context) }
        }
        if (predicate is CardPredicate.Not) {
            return !matchesCardPredicate(state, projected, entityId, predicate.predicate, context)
        }
        // Stack-relative targeting predicate: read the stack entity's TargetsComponent
        // and match each chosen target against the subfilter. Works for both spells and
        // activated/triggered abilities (none of which have CardComponent for the
        // permanent-target case, but TargetsComponent is independent of card data).
        if (predicate is CardPredicate.TargetsMatching) return matchesTargets(state, projected, container, predicate, context)
        // The player half of the above: "a spell that targets you" asks whether some chosen
        // target is a player the predicate names, relative to the filter's chooser.
        if (predicate is CardPredicate.TargetsPlayer) return matchesTargetsPlayer(state, projected, container, predicate, context)
        // "A spell that would destroy a land you control" (Equinox): preview what the stack object's
        // effect would destroy if it resolved now, then match those permanents against the subfilter
        // in the outer context, as TargetsMatching does for its chosen targets.
        if (predicate is CardPredicate.WouldDestroy) return matchesWouldDestroy(state, projected, entityId, predicate, context)
        // Ability-source predicate ("copy target ability ... from a creature source"): an ability on
        // the stack is its own object with no characteristics of its own (CR 113.3b/c), so the match
        // is redirected onto the ability's source (CR 113.7) and evaluated there. Handled before the
        // CardComponent null-check for the same reason the ability predicates above are — the
        // ability entity has no CardComponent.
        //
        // Last known information (CR 113.7a): the stack object's `lastKnownSourceSnapshot`, stamped as
        // its source paid itself as a cost or first left the battlefield, answers once there is one —
        // a cracked Clue is still "an artifact source" after CR 704.5d swept the token, and a crewed
        // Vehicle that died in response is still "a creature source". Without one the source is still
        // the object it was, or never was on the battlefield while this ability existed (a dies
        // trigger's source is already in the graveyard), and the live entity answers.
        // A spell on the stack is deliberately not matched: it has no ability-on-stack component,
        // and the clause only ever speaks of abilities.
        if (predicate is CardPredicate.AbilitySourceMatches) return matchesAbilitySource(state, projected, container, predicate, context)

        // A spell cast face down has only its face-down characteristics (CR 708.2), though the stack
        // entity keeps the real card.
        @Suppress("NAME_SHADOWING")
        val state = if (container.get<SpellOnStackComponent>()?.castFaceDown == true) {
            com.wingedsheep.engine.mechanics.FaceDownSpell.proposed(state, entityId)
        } else state
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return false
        val projectedValues = projected.getProjectedValues(entityId)

        fun manaValue() = if (projectedValues?.isFaceDown == true) 0 else ManaValues.of(state, entityId, card)

        fun hasSubtype(type: String) = projected.subtypesOf(state, entityId).hasSubtype(type)

        fun sharesSubtype(types: Collection<String>): Boolean {
            if (types.isEmpty()) return false
            val subtypes = projected.subtypesOf(state, entityId)
            return types.any { type -> subtypes.hasSubtype(type) }
        }

        // Use projected types/colors/keywords if available, otherwise fall back to base.
        // The projected `types` set includes supertypes (LEGENDARY, BASIC, SNOW, ...) baked in
        // by StateProjector — mirror that here so predicates like IsLegendary work for non-
        // battlefield entities (cards in hand/library/graveyard) which have no projection entry.
        // Read on demand: most predicates ask for one of the three, and off the battlefield each is
        // built from the printed card.
        fun types(): Set<String> = projectedValues?.types ?: (
            card.typeLine.cardTypes.map { it.name } + card.typeLine.supertypes.map { it.name } +
                projected.crossZoneGrantedCardTypes(entityId)
        ).toSet()
        fun colors(): Set<String> {
            val colors = projectedValues?.colors ?: projected.offBattlefieldColors(entityId)
                ?: card.colors.map { it.name }.toSet()
            return if (context?.damageSourceId == entityId) projected.damageColors(colors) else colors
        }
        // A graveyard card under "Cards in graveyards lose all abilities" (Yixlid Jailer) has none.
        fun lostInGraveyard() = projectedValues == null && projected.hasLostAbilitiesInGraveyard(entityId)
        fun keywords(): Set<String> = projectedValues?.keywords
            ?: ((if (lostInGraveyard()) emptyList() else card.baseKeywords.map { it.name } + card.baseFlags.map { it.name }) +
                projected.offBattlefieldGrantedKeywords(state, entityId)).toSet()
        fun hasKeyword(keyword: Keyword): Boolean {
            // "Cards with flashback" includes cards given it individually or across a
            // graveyard. Read the same live ability as the graveyard casting offers,
            // including a printed ability's condition. A grant cannot qualify itself.
            if (keyword == Keyword.FLASHBACK && context?.checkingGraveyardGrant != true &&
                state.logicalZone(entityId)?.zoneType == Zone.GRAVEYARD && cardRegistry != null
            ) {
                return FlashbackGrants.effectiveFlashback(
                    state, entityId, cardRegistry.getCard(card.cardDefinitionId),
                    card.ownerId, cardRegistry, this
                ) != null
            }
            if (keywords().matchesKeywordPredicate(keyword)) return true
            if (projectedValues != null || lostInGraveyard()) return false
            val spell = container.get<SpellOnStackComponent>() ?: return false
            if (keyword in spell.castKeywordGrants) return true
            val granted = container.get<com.wingedsheep.engine.state.components.stack.SpellGrantedKeywordsComponent>()
            if (granted?.keywords?.matchesKeywordPredicate(keyword) == true) return true
            val registry = cardRegistry ?: return false
            val definition = registry.getCard(card.cardDefinitionId) ?: return false
            // A still-pending "next spell" grant belongs to a future cast, not a spell already
            // on the stack. Current static grants continue to apply.
            return com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver(registry).findGrant(
                state, spell.casterId, definition, keyword, entityId, includePending = false
            ) != null
        }

        return when (predicate) {
            // Type predicates - use projected types
            CardPredicate.IsCreature -> "CREATURE" in types()
            CardPredicate.IsLand -> "LAND" in types()
            CardPredicate.IsArtifact -> "ARTIFACT" in types()
            CardPredicate.IsEnchantment -> "ENCHANTMENT" in types()
            CardPredicate.IsPlaneswalker -> "PLANESWALKER" in types()
            CardPredicate.IsBattle -> "BATTLE" in types()
            CardPredicate.IsKindred -> "KINDRED" in types()
            CardPredicate.IsInstant -> "INSTANT" in types()
            CardPredicate.IsSorcery -> "SORCERY" in types()
            // Adventure-ness is a static characteristic of the whole card (not a projected type),
            // read straight off the CardComponent flag stamped at entity creation.
            CardPredicate.HasAdventure -> card.hasAdventure
            // Likewise for double-faced-ness (CR 712.1): a whole-card layout characteristic stamped
            // at entity creation, not a projected type, and true on either face.
            CardPredicate.IsDoubleFaced -> card.isDoubleFaced
            CardPredicate.HasNoAbilities ->
                !com.wingedsheep.engine.mechanics.AbilityPresence.hasAny(state, projected, entityId, card, this, cardRegistry)
            CardPredicate.IsBasicLand -> "LAND" in types() && "BASIC" in types()
            CardPredicate.IsPermanent -> types().any { it in com.wingedsheep.sdk.core.CardType.PERMANENT_TYPE_NAMES }
            CardPredicate.IsNonland -> "LAND" !in types()
            CardPredicate.IsNoncreature -> "CREATURE" !in types()
            CardPredicate.IsNonenchantment -> "ENCHANTMENT" !in types()
            CardPredicate.IsNonartifact -> "ARTIFACT" !in types()
            CardPredicate.IsToken -> container.has<TokenComponent>()
            CardPredicate.IsNontoken -> !container.has<TokenComponent>()
            CardPredicate.IsLegendary -> "LEGENDARY" in types()
            CardPredicate.IsSnow -> "SNOW" in types()
            CardPredicate.IsNonlegendary -> "LEGENDARY" !in types()
            CardPredicate.HasNonManaActivatedAbility -> card.hasNonManaActivatedAbility && !lostInGraveyard()
            // A basic land type's mana ability is the land's own (CR 305.6), printed or not.
            CardPredicate.HasActivatedAbility -> {
                val intrinsic = if (projectedValues != null) IntrinsicManaAbilities.forEntity(state, projected, entityId)
                else IntrinsicManaAbilities.forCard(card)
                (card.hasActivatedAbility || intrinsic.isNotEmpty()) && !lostInGraveyard()
            }
            CardPredicate.HasCycling -> card.hasCycling && !lostInGraveyard()
            CardPredicate.HasKicker -> card.hasKicker && !lostInGraveyard()
            // Reads the land's mana abilities off its definition (Naga Vitalist); fails closed with no registry.
            CardPredicate.CouldProduceColorlessMana -> cardRegistry?.takeUnless { lostInGraveyard() }?.let {
                com.wingedsheep.engine.mechanics.mana.LandManaColorInspector
                    .landCouldProduceColorless(state, projected, entityId, it, this)
            } ?: false

            // Color predicates - use projected colors
            is CardPredicate.HasColor -> predicate.color.name in colors()
            is CardPredicate.NotColor -> predicate.color.name !in colors()
            is CardPredicate.InDraftRecord -> matchesDraftRecord(
                state, entityId, predicate, context, projectedValues, container, ::colors, ::hasSubtype
            )
            CardPredicate.HasChosenColor -> context?.chosenColor?.let { it.name in colors() } ?: false
            CardPredicate.IsColorless -> colors().isEmpty()
            CardPredicate.IsColored -> colors().isNotEmpty()
            CardPredicate.IsMulticolored -> colors().size > 1
            CardPredicate.IsMonocolored -> colors().size == 1
            is CardPredicate.HasExactlyColors -> colors().size == predicate.count

            is CardPredicate.HasSubtype -> hasSubtype(predicate.subtype.value)
            is CardPredicate.NotSubtype -> !hasSubtype(predicate.subtype.value)
            is CardPredicate.HasAnyOfSubtypes -> {
                val subtypes = projected.subtypesOf(state, entityId)
                predicate.subtypes.any { subtypes.hasSubtype(it.value) }
            }
            is CardPredicate.HasBasicLandType -> hasSubtype(predicate.landType)

            // Name predicates
            // A face-down permanent has no name (CR 708.2a), so it matches no name predicate —
            // the same masking the subtype/color/mana-value arms above apply. Load-bearing for the
            // batch combat-damage detector, which relies on this evaluator alone to keep a
            // face-down creature out of a name-filtered trigger.
            is CardPredicate.NameEquals -> {
                val name = nameOf(container, projectedValues)
                val extra = predicate.alsoCountsInGraveyard
                sharesName(name, projectedValues, predicate.name) ||
                    (predicate.nonlegendaryCreatureName && projectedValues?.hasNonlegendaryCreatureNames == true) ||
                    (extra != null && ObjectNames.share(name, extra) &&
                        state.logicalZone(entityId)?.zoneType == Zone.GRAVEYARD && !lostInGraveyard())
            }

            // CR 709 + Central Elevator ruling: a Room card may be found only if none of its
            // door names matches an *unlocked* door name of a Room the searcher controls. A Room
            // with no unlocked doors contributes neither of its names; a split Room card carries
            // both door names and is excluded if either matches. Fails open with no controller.
            is CardPredicate.NameNotSharedWithControlledRoom -> matchesNameNotSharedWithControlledRoom(state, projected, card, context)
            // Keyword predicates - use projected keywords
            is CardPredicate.HasKeyword -> hasKeyword(predicate.keyword)
            is CardPredicate.NotKeyword -> !hasKeyword(predicate.keyword)

            // Mana value predicates - face-down has CMC 0 (Rule 708.2)
            is CardPredicate.ManaValueEquals -> {
                val cmc = manaValue()
                cmc == predicate.value
            }
            is CardPredicate.ManaValueAtMost -> {
                val cmc = manaValue()
                cmc <= predicate.max
            }
            is CardPredicate.ManaValueAtLeast -> {
                val cmc = manaValue()
                cmc >= predicate.min
            }
            is CardPredicate.ManaValueAtMostEntity -> matchesManaValueAtMostEntity(state, projected, entityId, card, projectedValues, predicate, context)
            is CardPredicate.ManaValueAtMostEntityManaSpent -> {
                val refEntityId = resolveEntity(state, predicate.reference, context, projected) ?: return false
                val manaSpent = ManaSpentReader.totalSpent(state, refEntityId)
                val cmc = manaValue()
                cmc <= manaSpent
            }
            is CardPredicate.ManaValueAtMostColorsSpent -> {
                val refEntityId = resolveEntity(state, predicate.reference, context, projected) ?: return false
                val colorsSpent = ManaSpentReader.distinctColorsSpent(state, refEntityId)
                val cmc = manaValue()
                cmc <= colorsSpent
            }
            // Illusionary Mask: the resolving ability's recorded payment, allocated exactly against
            // the card's mana cost. A face-down object has no mana cost, and with no recorded
            // payment (not resolving, or a triggered ability) nothing matches. No mana cost at all
            // is an unpayable cost (CR 202.1b); a printed {0} is a one-symbol cost and matches.
            CardPredicate.ManaCostPayableWithManaSpent -> {
                val spent = context?.resolution?.manaSpent ?: return false
                projectedValues?.isFaceDown != true && !card.manaCost.isEmpty() && spent.couldPay(card.manaCost)
            }
            is CardPredicate.ManaValueAtMostDynamic -> {
                val cap = evaluateDynamicCap(state, predicate.amount, context, entityId) ?: return false
                val cmc = manaValue()
                cmc <= cap
            }
            is CardPredicate.ManaValueEqualsDynamic -> {
                val want = evaluateDynamicCap(state, predicate.amount, context, entityId) ?: return false
                val cmc = manaValue()
                cmc == want
            }
            is CardPredicate.PowerEqualsDynamic -> {
                val want = evaluateDynamicCap(state, predicate.amount, context, entityId) ?: return false
                // No power at all (a noncreature spell) never matches — `null == want` is false.
                (projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected)) == want
            }
            is CardPredicate.PowerAtMostDynamic -> {
                val cap = evaluateDynamicCap(state, predicate.amount, context, entityId) ?: return false
                // No power at all (a noncreature spell) never matches.
                val power = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                power <= cap
            }
            is CardPredicate.ToughnessEqualsDynamic -> {
                val want = evaluateDynamicCap(state, predicate.amount, context, entityId) ?: return false
                (projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected)) == want
            }
            CardPredicate.ManaValueIsEven -> {
                val cmc = manaValue()
                cmc % 2 == 0
            }
            CardPredicate.ManaValueIsOdd -> {
                val cmc = manaValue()
                cmc % 2 != 0
            }
            is CardPredicate.HasManaSymbolInCost -> {
                // Inspect the printed cost's symbols, not the computed CMC. Face-down objects
                // (Rule 708.2 — no mana cost) never match.
                if (projectedValues?.isFaceDown == true) false else card.manaCost.has(predicate.kind)
            }
            CardPredicate.HasRepeatedManaSymbol ->
                if (projectedValues?.isFaceDown == true) false else card.manaCost.hasRepeatedSymbol
            is CardPredicate.ManaCostIs ->
                // Printed symbols, not mana value: {U} is not {1}, and no mana cost is not {0}.
                if (projectedValues?.isFaceDown == true) false else card.manaCost == predicate.manaCost
            is CardPredicate.ColoredManaSymbolsAtLeast -> {
                // Printed cost's colored pips (CR 107.4e/f via ManaCost.coloredSymbolCount) — not
                // the object's color, which layer 5 can change. Face-down: no mana cost (CR 708.2).
                if (projectedValues?.isFaceDown == true) false
                else card.manaCost.coloredSymbolCount(predicate.colors.toSet()) >= predicate.min
            }

            // Base P/T — the layer-7b snapshot on the battlefield, the printed value elsewhere.
            is CardPredicate.BasePowerEquals -> {
                val basePower = projectedValues?.basePower ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected, baseOnly = true)
                predicate.matches(basePower)
            }
            is CardPredicate.BaseToughnessEquals -> {
                val baseToughness = projectedValues?.baseToughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected, baseOnly = true)
                predicate.matches(baseToughness)
            }

            // Power/toughness predicates - use projected P/T. An object with no power or toughness
            // (CR 208.3) matches none of them: a land isn't "power 2 or less".
            is CardPredicate.PowerEquals -> {
                val power = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected)
                power == predicate.value
            }
            is CardPredicate.PowerAtMost -> {
                val power = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                power <= predicate.max
            }
            is CardPredicate.PowerAtLeast -> {
                val power = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                power >= predicate.min
            }
            is CardPredicate.ToughnessEquals -> {
                val toughness = projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected)
                toughness == predicate.value
            }
            is CardPredicate.ToughnessAtMost -> {
                val toughness = projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected) ?: return false
                toughness <= predicate.max
            }
            is CardPredicate.ToughnessAtLeast -> {
                val toughness = projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected) ?: return false
                toughness >= predicate.min
            }
            is CardPredicate.PowerOrToughnessAtLeast -> {
                val power = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                val toughness = projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected) ?: return false
                power >= predicate.min || toughness >= predicate.min
            }
            is CardPredicate.PowerOrToughnessAtMost -> {
                val power = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                val toughness = projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected) ?: return false
                power <= predicate.max || toughness <= predicate.max
            }
            is CardPredicate.TotalPowerAndToughnessAtMost -> {
                val power = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                val toughness = projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected) ?: return false
                (power + toughness) <= predicate.max
            }
            CardPredicate.ToughnessGreaterThanPower -> {
                val power = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                val toughness = projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected) ?: return false
                toughness > power
            }

            is CardPredicate.CompareNumericProperty -> matchesCompareNumericProperty(state, projected, entityId, container, card, projectedValues, types(), colors(), predicate, context)

            is CardPredicate.PowerGreaterThanEntity -> {
                val refPower = referencePower(state, projected, predicate.reference, context) ?: return false
                val candidatePower = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                candidatePower > refPower
            }

            is CardPredicate.HasEnchantAbility -> !lostInGraveyard() &&
                (cardRegistry?.getCard(card.cardDefinitionId)?.script?.auraTarget as? TargetObject)?.filter ==
                    TargetFilter(predicate.host)

            // "An Aura card that could enchant it" (Auratouched Mage). Reads the candidate's printed
            // enchant restriction off its definition and evaluates it against the referenced
            // permanent — the same reading the enchant SBA uses. Fails closed with no registry.
            is CardPredicate.CouldAttachTo -> {
                val ref = resolveEntity(state, predicate.reference, context, projected) ?: return false
                val registry = cardRegistry ?: return false
                if (predicate.candidateIsHost && projectedValues == null) return false
                val attachmentId = if (predicate.candidateIsHost) ref else entityId
                val hostId = if (predicate.candidateIsHost) entityId else ref
                val attachment = if (predicate.candidateIsHost) {
                    state.getEntity(ref)?.get<CardComponent>() ?: return false
                } else card
                com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachmentMover.couldAttachCard(
                    state, this, registry, attachmentId, attachment, hostId,
                    controllerId = context?.controllerId ?: return false
                )
            }

            is CardPredicate.PowerAtMostEntity -> {
                val refPower = referencePower(state, projected, predicate.reference, context) ?: return false
                val candidatePower = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                candidatePower <= refPower
            }

            is CardPredicate.PowerLessThanEntity -> {
                val refPower = referencePower(state, projected, predicate.reference, context) ?: return false
                val candidatePower = projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                candidatePower < refPower
            }

            CardPredicate.PowerGreaterThanBase -> {
                // Self-relative: current (projected) power vs the object's own effective base power
                // — the layer-7b snapshot, so a CDA, a copy or a "base power is N" effect sets the
                // base, while a +1/+1 counter, an anthem or a temporary pump raises power above it.
                // An intermediate projection built before layer 7 has no snapshot yet and falls back
                // to the printed base. No projection entry (off-battlefield) → not greater.
                val values = projectedValues ?: return false
                val currentPower = values.power ?: return false
                val basePower = values.basePower ?: card.baseStats?.basePower ?: return false
                currentPower > basePower
            }

            // Source-relative predicates
            CardPredicate.NotOfSourceChosenType -> {
                val sourceId = context?.sourceId ?: return true
                val chosenType = state.getEntity(sourceId)
                    ?.chosenCreatureType()
                    ?: return true
                !hasSubtype(chosenType)
            }

            // CR 702.51c: tapped to pay for the source's convoke — and still that same object
            // (CR 400.7), which the entry stamp recorded at the tap tells apart from a blink.
            CardPredicate.ConvokedSource -> matchesConvokedSource(state, entityId, context)

            // "The chosen permanent" — the same object the source picked as it entered (CR 400.7).
            CardPredicate.ChosenBySource -> {
                val sourceId = context?.sourceId ?: return false
                state.chosenCreatureOf(sourceId) == entityId
            }

            CardPredicate.SharesCreatureTypeWithSource -> {
                val sourceId = context?.sourceId ?: return false
                sharesSubtype(projected.subtypesOf(state, sourceId))
            }

            CardPredicate.SharesCreatureTypeWithTriggeringEntity -> {
                val triggeringId = context?.triggeringEntityId ?: return false
                sharesSubtype(referenceSubtypes(state, projected, triggeringId, context))
            }

            CardPredicate.HasChosenSubtype -> {
                val sourceId = context?.sourceId ?: return false
                // Once the source has left (a self-sacrifice cost — Dawn-Blessed Pennant), its
                // cast-choices bag is stripped; read the choice as it last existed (CR 113.7a).
                val chosenType = context.lastKnownSourceSnapshot
                    ?.takeIf { it.entityId == sourceId }
                    ?.chosenSubtype
                    ?: state.getEntity(sourceId)?.chosenSubtype()
                    ?: return false
                hasSubtype(chosenType)
            }

            is CardPredicate.SharesCreatureTypeWith -> {
                val referenceId = resolveEntity(state, predicate.entity, context, projected) ?: return false
                val lastKnown = referenceLastKnown(state, projected, predicate.entity, referenceId, context)
                sharesSubtype(
                    lastKnown?.subtypes ?: referenceSubtypes(state, projected, referenceId, context)
                )
            }

            is CardPredicate.SharesCardTypeWith -> matchesSharesCardTypeWith(state, projected, entityId, card, projectedValues, types(), predicate, context)

            // "shares a card type with a card exiled with this creature" (Cemetery Illuminator).
            // The pile-wide sibling of SharesCardTypeWith: reads *every* card still in the source's
            // linked-exile pile, because the Illuminator keeps exiling on each enter and attack and
            // "a card exiled with this creature" means any of them. Printed type lines on both
            // sides — a card in exile and a card in a library have no battlefield projection whose
            // types a continuous effect could have changed (the same reading CostCalculator's
            // SharedCardTypesWithLinkedExile takes). Fails closed with no source in context.
            CardPredicate.SharesCardTypeWithLinkedExile -> matchesSharesCardTypeWithLinkedExile(state, projected, entityId, card, projectedValues, types(), context)

            // "with the same name as a card exiled with this permanent" (Circu, Dimir Lobotomist).
            // The name axis of the branch above, and pile-wide for the same reason: Circu keeps
            // exiling on every blue and every black spell, so no single index names "a card exiled
            // with Circu". Printed names on both sides — a card in exile and a card in a hand or
            // library have no battlefield projection a Layer-3 rename could have touched. Fails
            // closed with no source in context. A split card off the stack has both halves' names,
            // so names compare half by half: an exiled "Spite // Malice" shares a name with a
            // "Spite" half being cast (Ashiok's Erasure's split-card ruling), and vice versa.
            CardPredicate.SharesNameWithLinkedExile -> matchesSharesNameWithLinkedExile(state, container, card, projectedValues, context)

            is CardPredicate.SharesNameWith ->
                matchesSharesNameWith(state, projected, container, projectedValues, predicate, context)

            // "With the same name as a <filter> you control / in your <zone>" (Key to the Side-Door,
            // Frostpyre Arcanist); under Not, the
            // "doesn't have the same name as a token / another permanent you control" restrictions
            // (The Apprentice's Folly, Yenna). Names on both sides come from the projection, so a
            // Layer 3 rename is honored. A face-down permanent or exiled card has no name (CR 708.2a), and a
            // nameless object shares no name with anything (CR 201.2a) — on either side.
            is CardPredicate.SharesNameWithYourCard -> matchesSharesNameWithYourCard(state, projected, entityId, container, projectedValues, predicate, context)

            // "With the same name as a <filter> attached to <host>" — under Not, Curse of
            // Misfortunes' "a Curse card that doesn't have the same name as a Curse attached to
            // enchanted player". The host may be a player or a permanent; its attachments are
            // compared whoever controls them. Names come from the projection on both sides.
            is CardPredicate.SharesNameWithAttachment -> matchesSharesNameWithAttachment(state, projected, entityId, container, projectedValues, predicate, context)

            is CardPredicate.SharesColorWith -> matchesSharesColorWith(state, projected, colors(), predicate, context)

            is CardPredicate.SharesManaValueWith -> matchesSharesManaValueWith(state, projected, entityId, card, predicate, context)

            is CardPredicate.SharesColorWithPermanentYouControl -> matchesSharesColorWithPermanentYouControl(state, projected, colors(), predicate, context)

            is CardPredicate.DoesNotShareCreatureTypeWithPermanentYouControl -> matchesDoesNotShareCreatureTypeWithPermanentYouControl(state, projected, entityId, predicate, context)

            is CardPredicate.DoesNotShareLandTypeWithPermanentYouControl -> matchesDoesNotShareLandTypeWithPermanentYouControl(state, projected, card, projectedValues, types(), predicate, context)

            CardPredicate.SharesChosenColorWithSource -> {
                val sourceId = context?.sourceId ?: return false
                // "Of the chosen color", or with several chosen ("choose two colors") "at least
                // one of the chosen colors" (Tablet of the Guilds).
                com.wingedsheep.engine.state.components.stack.sourceChosenColors(
                    state, sourceId, context.lastKnownSourceSnapshot
                ).any { it.name in colors() }
            }

            CardPredicate.SharesColorWithRecipient -> matchesSharesColorWithRecipient(projected, entityId, colors(), context)

            CardPredicate.SharesColorWithTriggeringMana -> matchesSharesColorWithTriggeringMana(colors(), context)

            // Context-relative predicates (pipeline variable references)
            is CardPredicate.NameEqualsChosen -> {
                val chosenName = context?.chosenValues?.get(predicate.variableName) ?: return false
                // Nameless while face down (CR 708.2a) — see [CardPredicate.NameEquals] above.
                sharesName(nameOf(container, projectedValues), projectedValues, chosenName)
            }

            // Source-component name reference: the name durably chosen by the source permanent as it
            // entered (Petrified Hamlet). Read from the source's CastChoicesComponent[slot] — works
            // in static/projection contexts where there is no pipeline, as long as the predicate
            // context supplies the granting permanent as the source.
            is CardPredicate.NameEqualsChosenComponent -> {
                val chosenName = context?.let { chosenComponentText(state, it, predicate.slot) } ?: return false
                // Nameless while face down, on the battlefield or as a face-down spell (CR 708.2a) —
                // a morph cast face down is no "spell with the chosen name" (Declaration of Naught).
                sharesName(nameOf(container, projectedValues), projectedValues, chosenName)
            }

            // Pipeline-variable card-type reference (Alrund): the type chosen earlier in this resolution.
            is CardPredicate.CardTypeEqualsChosen -> matchesCardTypeEqualsChosen(card, types(), predicate, context)

            // Source-component card-type reference: the card type durably chosen by the source
            // permanent as it entered (Arachne). Read from the source's CastChoicesComponent[slot];
            // works at cost-calculation / projection time as long as the predicate context supplies
            // the choosing permanent as the source. The card-type analogue of NameEqualsChosenComponent.
            is CardPredicate.CardTypeEqualsChosenComponent -> matchesCardTypeEqualsChosenComponent(state, card, predicate, context)

            is CardPredicate.OriginallyPrintedInSet ->
                card.originalSetCode?.equals(predicate.setCode, ignoreCase = true) == true

            is CardPredicate.HasSubtypeFromVariable -> {
                val chosenType = context?.chosenValues?.get(predicate.variableName) ?: return false
                hasSubtype(chosenType)
            }

            is CardPredicate.HasSubtypeInStoredList -> {
                val storedTypes = context?.storedStringLists?.get(predicate.listName) ?: return false
                sharesSubtype(storedTypes)
            }

            is CardPredicate.HasSubtypeInEachStoredGroup -> matchesHasSubtypeInEachStoredGroup(state, projected, entityId, predicate, context)

            // Composite predicates
            is CardPredicate.And -> {
                predicate.predicates.all { matchesCardPredicate(state, projected, entityId, it, context) }
            }
            is CardPredicate.Or -> {
                predicate.predicates.any { matchesCardPredicate(state, projected, entityId, it, context) }
            }
            is CardPredicate.Not -> {
                !matchesCardPredicate(state, projected, entityId, predicate.predicate, context)
            }

            // Handled before CardComponent check above — unreachable here
            CardPredicate.IsActivatedOrTriggeredAbility -> false
            CardPredicate.IsTriggeredAbility -> false
            CardPredicate.IsActivatedAbility -> false
            CardPredicate.IsLoyaltyAbility -> false
            is CardPredicate.TargetsMatching -> false
            is CardPredicate.TargetsPlayer -> false
            is CardPredicate.WouldDestroy -> false
            is CardPredicate.AbilitySourceMatches -> false
        }
    }

    // Branches of [matchesCardPredicate], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
    // compilation (see MethodSizeTest).

    private fun matchesTargets(
        state: GameState,
        projected: ProjectedState,
        container: ComponentContainer,
        predicate: CardPredicate.TargetsMatching,
        context: PredicateContext?,
    ): Boolean {
        val chosenTargets = container.get<TargetsComponent>() ?: return false
        val targets = chosenTargets.targets
        if (targets.isEmpty()) return false
        val subContext = context?.forSpellTargets() ?: return false
        // "Targets only …" counts the different objects and players chosen, legal now or not
        // (CR 115.9c), before reading the one left.
        if (predicate.only && targets.distinctBy { it.entityId() }.size != 1) return false
        return targets.any { chosen ->
            val targetEntityId = when (chosen) {
                // A permanent that left and came back isn't the one targeted (CR 115.9b, 400.7).
                is ChosenTarget.Permanent -> chosen.entityId.takeUnless {
                    TargetsComponent.isDifferentObject(state, it, chosenTargets.targetEntryStamps)
                } ?: return@any false
                is ChosenTarget.Card -> chosen.cardId
                is ChosenTarget.Spell -> chosen.spellEntityId
                is ChosenTarget.Player -> return@any predicate.includePlayers
            }
            if (predicate.includePlayers && predicate.subfilter == GameObjectFilter.Permanent &&
                chosen !is ChosenTarget.Permanent) return@any false
            matchesChosenTarget(state, projected, targetEntityId, predicate.subfilter, subContext)
        }
    }

    private fun matchesTargetsPlayer(
        state: GameState,
        projected: ProjectedState,
        container: ComponentContainer,
        predicate: CardPredicate.TargetsPlayer,
        context: PredicateContext?,
    ): Boolean {
        val targets = container.get<TargetsComponent>()?.targets ?: return false
        val subContext = context?.forSpellTargets() ?: return false
        return targets.any { chosen ->
            chosen is ChosenTarget.Player &&
                matchesPlayer(state, projected, predicate.player, chosen.playerId, subContext)
        }
    }

    private fun matchesWouldDestroy(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        predicate: CardPredicate.WouldDestroy,
        context: PredicateContext?,
    ): Boolean {
        val subContext = context ?: return false
        return com.wingedsheep.engine.handlers.predicates.stackObjectWouldDestroy(state, entityId, this, cardRegistry)
            .any { matches(state, projected, it, predicate.subfilter, subContext) }
    }

    private fun matchesAbilitySource(
        state: GameState,
        projected: ProjectedState,
        container: ComponentContainer,
        predicate: CardPredicate.AbilitySourceMatches,
        context: PredicateContext?,
    ): Boolean {
        val activated = container.get<ActivatedAbilityOnStackComponent>()
        val triggered = container.get<TriggeredAbilityOnStackComponent>()
        val sourceId = activated?.sourceId ?: triggered?.sourceId ?: return false
        // A missing context is a non-match rather than a context-free evaluation of the
        // subfilter, deliberately and in step with the `TargetsMatching` branch above: the
        // subfilter may carry a controller predicate ("from a creature source you control")
        // that has no answer without one, and every live call site always supplies a context.
        val subContext = context ?: return false
        val snapshot = (activated?.lastKnownSourceSnapshot ?: triggered?.lastKnownSourceSnapshot)
            ?.takeIf { it.entityId == sourceId }
        return if (snapshot != null) {
            matchesSnapshot(state, snapshot, predicate.subfilter, subContext, activated?.activatedFrom)
        } else matches(state, projected, sourceId, predicate.subfilter, subContext)
    }

    private fun matchesNameNotSharedWithControlledRoom(
        state: GameState,
        projected: ProjectedState,
        card: CardComponent,
        context: PredicateContext?,
    ): Boolean {
        val controllerId = context?.controllerId
        return if (controllerId == null) {
            true
        } else {
            val controlledDoorNames = state.getBattlefield().flatMapTo(mutableSetOf<String>()) { id ->
                val room = state.getEntity(id)?.roomDoors
                if (room == null || projected.getController(id) != controllerId) {
                    emptyList()
                } else {
                    room.faces.filter { it.id in room.unlocked }.map { it.name }
                }
            }
            ObjectNames.each(card.name).none { it in controlledDoorNames }
        }
    }

    private fun matchesManaValueAtMostEntity(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        projectedValues: ProjectedValues?,
        predicate: CardPredicate.ManaValueAtMostEntity,
        context: PredicateContext?,
    ): Boolean {
        val refEntityId = resolveEntity(state, predicate.reference, context, projected) ?: return false
        val refManaValue = state.getEntity(refEntityId)?.get<CardComponent>()?.let { ManaValues.of(state, refEntityId, it) } ?: return false
        val cmc = if (projectedValues?.isFaceDown == true) 0 else ManaValues.of(state, entityId, card)
        return cmc <= refManaValue
    }

    private fun matchesCompareNumericProperty(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        container: ComponentContainer,
        card: CardComponent,
        projectedValues: ProjectedValues?,
        types: Set<String>,
        colors: Set<String>,
        predicate: CardPredicate.CompareNumericProperty,
        context: PredicateContext?,
    ): Boolean {
        val value = when (predicate.property) {
            CardNumericProperty.POWER -> {
                if (entityId in state.getBattlefield() && "CREATURE" !in types) return false
                projectedValues?.power ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
            }
            CardNumericProperty.TOUGHNESS -> {
                if (entityId in state.getBattlefield() && "CREATURE" !in types) return false
                projectedValues?.toughness ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected) ?: return false
            }
            CardNumericProperty.MANA_VALUE ->
                if (projectedValues?.isFaceDown == true) 0 else ManaValues.of(state, entityId, card)
            CardNumericProperty.COUNTERS ->
                container.get<CountersComponent>()?.counters?.values?.sum() ?: 0
            CardNumericProperty.COLOR_COUNT -> colors.size
            CardNumericProperty.STICKER_POWER ->
                state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.totalPower ?: 0
            CardNumericProperty.STICKER_TOUGHNESS ->
                state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.totalToughness ?: 0
            CardNumericProperty.TOTAL_POWER_AND_TOUGHNESS, CardNumericProperty.POWER_MINUS_TOUGHNESS -> {
                if (entityId in state.getBattlefield() && "CREATURE" !in types) return false
                val power = projectedValues?.power
                    ?: amounts.offBattlefieldStat(state, entityId, isPower = true, projected) ?: return false
                val toughness = projectedValues?.toughness
                    ?: amounts.offBattlefieldStat(state, entityId, isPower = false, projected) ?: return false
                if (predicate.property == CardNumericProperty.POWER_MINUS_TOUGHNESS) power - toughness else power + toughness
            }
        }
        if (predicate.amount == DynamicAmount.XValue) {
            // X still unbound outside a resolution is legal-action enumeration, which runs
            // before the player picks X: match permissively so "target creature with power X"
            // (Ent-Draught Basin) or "card with mana value X or less" is offered at all — the
            // chosen X is enforced at activation/cast-time validation and at the CR 608.2b
            // resolution re-check. Inside a resolution an unbound X is a lost value, and a
            // permissive match there would turn "destroy each creature with power X or
            // greater" into a board wipe, so it matches nothing.
            val x = context?.xValue ?: return context?.resolution == null
            return compareAmounts(value, predicate.operator, x)
        }
        // The candidate's controller is Player.Candidate, as in [evaluateDynamicCap].
        val effectContext = context?.toEffectContext()
            ?.copy(candidatePlayerId = TargetResolutionUtils.controllerOf(state, entityId, projected))
            ?: return false
        val amount = amounts.evaluate(state, predicate.amount, effectContext, projected)
        return compareAmounts(value, predicate.operator, amount)
    }

    private fun matchesConvokedSource(
        state: GameState,
        entityId: EntityId,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId ?: return false
        val source = state.getEntity(sourceId) ?: return false
        val convoked = source.entitiesChoice(ChoiceSlot.CONVOKED_CREATURES)?.entryStamps
            ?: source.get<SpellOnStackComponent>()?.convokedCreatures
            ?: return false
        val stamp = convoked[entityId] ?: return false
        val current = state.getEntity(entityId)
            ?.get<BattlefieldEntryTimestampComponent>()?.timestamp ?: 0L
        return entityId in state.getBattlefield() && current == stamp
    }

    private fun matchesSharesCardTypeWith(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        projectedValues: ProjectedValues?,
        types: Set<String>,
        predicate: CardPredicate.SharesCardTypeWith,
        context: PredicateContext?,
    ): Boolean {
        val referenceId = resolveEntity(state, predicate.entity, context, projected) ?: return false
        val lastKnown = referenceLastKnown(state, projected, predicate.entity, referenceId, context)
        val referenceTypes = lastKnown?.typeLine?.cardTypes?.mapTo(mutableSetOf()) { it.name }
            ?: cardTypesOf(state, projected, referenceId, null)
        if (referenceTypes.isEmpty()) return false
        val entityTypes = cardTypesOf(state, projected, entityId, projectedValues?.types)
            .ifEmpty { card.typeLine.cardTypes.mapTo(mutableSetOf()) { it.name } }
        return entityTypes.any { it in referenceTypes && (predicate.among.isEmpty() || predicate.among.any { t -> t.name == it }) }
    }

    private fun matchesSharesCardTypeWithLinkedExile(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        projectedValues: ProjectedValues?,
        types: Set<String>,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId ?: return false
        val exiledTypes = com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileLookup
            .exiledCards(state, sourceId)
            .mapNotNull { state.getEntity(it)?.get<CardComponent>()?.typeLine?.cardTypes }
            .flatMapTo(mutableSetOf()) { types -> types.map { it.name } }
        if (exiledTypes.isEmpty()) return false
        val entityTypes = cardTypesOf(state, projected, entityId, projectedValues?.types)
            .ifEmpty { card.typeLine.cardTypes.mapTo(mutableSetOf()) { it.name } }
        return entityTypes.any { it in exiledTypes }
    }

    private fun matchesSharesNameWith(
        state: GameState,
        projected: ProjectedState,
        container: ComponentContainer,
        projectedValues: ProjectedValues?,
        predicate: CardPredicate.SharesNameWith,
        context: PredicateContext?,
    ): Boolean {
        if (predicate.splicedOnto) {
            val id = resolveEntity(state, predicate.entity, context, projected) ?: return false
            // A countered spell still supplies the names it acquired as it was cast.
            val names = state.spellOrLastKnown(id)?.get<SpellOnStackComponent>()?.splicedCardNames
                ?: return false
            return names.any { sharesName(nameOf(container, projectedValues), projectedValues, it) }
        }
        // "The same name as that spell": the name it was cast with, wherever its card is now.
        if (predicate.entity == EffectTarget.TriggeringEntity) {
            context?.resolution?.triggerContext?.triggeringSpellName?.let {
                return sharesName(nameOf(container, projectedValues), projectedValues, it)
            }
        }
        val referenceId = resolveEntity(state, predicate.entity, context, projected) ?: return false
        // The triggering permanent may have left before this trigger resolved. A token
        // can even have ceased to exist (Eye of Singularity). A face-down snapshot keeps
        // a private name for its controller, but has no name for comparisons.
        val lastKnown = referenceLastKnown(state, projected, predicate.entity, referenceId, context)
        if (lastKnown?.wasFaceDown == true) return false
        val referenceName = lastKnown?.name ?: nameOf(state, projected, referenceId) ?: return false
        return sharesName(nameOf(container, projectedValues), projectedValues, referenceName, projected.getProjectedValues(referenceId))
    }

    private fun matchesSharesNameWithLinkedExile(
        state: GameState,
        container: ComponentContainer,
        card: CardComponent,
        projectedValues: ProjectedValues?,
        context: PredicateContext?,
    ): Boolean {
        // Read through the resolution's source visit: Mindreaver sacrificed as a cost still
        // names the pile it exiled, even if the card is back on the battlefield by then.
        if (context?.sourceId == null) return false
        val exiledNames = com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileLookup
            .exiledCards(state, context.toEffectContext())
            .mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name?.takeIf { n -> n.isNotBlank() } }
            .flatMap { ObjectNames.each(it) }
            .toSet()
        if (exiledNames.isEmpty()) return false
        return exiledNames.any { sharesName(nameOf(container, projectedValues), projectedValues, it) }
    }

    private fun matchesSharesNameWithYourCard(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        container: ComponentContainer,
        projectedValues: ProjectedValues?,
        predicate: CardPredicate.SharesNameWithYourCard,
        context: PredicateContext?,
    ): Boolean {
        val name = nameOf(container, projectedValues) ?: return false
        val controllerId = context?.controllerId ?: return false
        // On the battlefield "yours" is control (or every permanent, for "a permanent");
        // every other zone is keyed by owner.
        val compared = if (predicate.zone == Zone.BATTLEFIELD) {
            state.getBattlefield().asSequence()
                .filter { predicate.anyController || projected.getController(it) == controllerId }
        } else {
            state.getZone(controllerId, predicate.zone).asSequence()
        }
        return compared.any { otherId ->
            (!predicate.excludeSelf || otherId != entityId) &&
                sharesName(name, projectedValues, nameOf(state, projected, otherId), projected.getProjectedValues(otherId)) &&
                matches(state, projected, otherId, predicate.filter, context)
        }
    }

    private fun matchesSharesNameWithAttachment(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        container: ComponentContainer,
        projectedValues: ProjectedValues?,
        predicate: CardPredicate.SharesNameWithAttachment,
        context: PredicateContext?,
    ): Boolean {
        val name = nameOf(container, projectedValues) ?: return false
        val ctx = context ?: return false
        val hostId = TargetResolutionUtils.resolveTarget(predicate.host, ctx.toEffectContext(), state)
            ?: return false
        val attached = state.getEntity(hostId)?.get<AttachmentsComponent>()?.attachedIds.orEmpty()
        return attached.any { otherId ->
            otherId != entityId && otherId in state.getBattlefield() &&
                sharesName(name, projectedValues, nameOf(state, projected, otherId), projected.getProjectedValues(otherId)) &&
                matches(state, projected, otherId, predicate.filter, ctx)
        }
    }

    private fun matchesSharesColorWith(
        state: GameState,
        projected: ProjectedState,
        colors: Set<String>,
        predicate: CardPredicate.SharesColorWith,
        context: PredicateContext?,
    ): Boolean {
        val referenceId = resolveEntity(state, predicate.entity, context, projected) ?: return false
        // A creature sacrificed as a cost may have had different colors on the battlefield.
        val referenceColors = referenceLastKnown(state, projected, predicate.entity, referenceId, context)?.colors
            ?: projected.colorsOf(referenceId)
        if (referenceColors.isEmpty()) return false
        return colors.any { it in referenceColors }
    }

    private fun matchesSharesManaValueWith(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        predicate: CardPredicate.SharesManaValueWith,
        context: PredicateContext?,
    ): Boolean {
        val referenceId = resolveEntity(state, predicate.entity, context, projected) ?: return false
        // Mana value is not a projected characteristic — no layer changes it — so both sides
        // read their card component directly. That is also what lets the reference be a card
        // outside the battlefield (an Imprint pile's exiled card), and a spell on the stack
        // counts its chosen X (CR 202.3e).
        val referenceManaValue = state.getEntity(referenceId)?.get<CardComponent>()
            ?.let { ManaValues.of(state, referenceId, it) }
            ?: return false
        return ManaValues.of(state, entityId, card) == referenceManaValue
    }

    private fun matchesSharesColorWithPermanentYouControl(
        state: GameState,
        projected: ProjectedState,
        colors: Set<String>,
        predicate: CardPredicate.SharesColorWithPermanentYouControl,
        context: PredicateContext?,
    ): Boolean {
        if (colors.isEmpty()) return false
        val controllerId = context?.controllerId ?: return false
        return state.getBattlefield().any { otherId ->
            projected.getController(otherId) == controllerId &&
                matches(state, projected, otherId, predicate.filter, context) &&
                projected.getColors(otherId).any { it in colors }
        }
    }

    private fun matchesDoesNotShareCreatureTypeWithPermanentYouControl(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        predicate: CardPredicate.DoesNotShareCreatureTypeWithPermanentYouControl,
        context: PredicateContext?,
    ): Boolean {
        val controllerId = context?.controllerId ?: return false
        val subtypes = projected.subtypesOf(state, entityId)
        return state.getBattlefield().none { otherId ->
            projected.getController(otherId) == controllerId &&
                matches(state, projected, otherId, predicate.filter, context) &&
                projected.getSubtypes(otherId).any { subtypes.hasSubtype(it) }
        }
    }

    private fun matchesDoesNotShareLandTypeWithPermanentYouControl(
        state: GameState,
        projected: ProjectedState,
        card: CardComponent,
        projectedValues: ProjectedValues?,
        types: Set<String>,
        predicate: CardPredicate.DoesNotShareLandTypeWithPermanentYouControl,
        context: PredicateContext?,
    ): Boolean {
        val controllerId = context?.controllerId ?: return false
        val entityLandTypes = (projectedValues?.subtypes ?: card.typeLine.subtypes.map { it.value }.toSet())
            .filter { it in Subtype.ALL_BASIC_LAND_TYPES }
        // A candidate with no land types of its own shares none, so it matches trivially.
        if (entityLandTypes.isEmpty()) return true
        // No shared type when no permanent you control shares any land type with the candidate.
        return state.getBattlefield().none { otherId ->
            projected.getController(otherId) == controllerId &&
                matches(state, projected, otherId, predicate.filter, context) &&
                projected.getSubtypes(otherId).any { otherSubtype ->
                    entityLandTypes.any { it.equals(otherSubtype, ignoreCase = true) }
                }
        }
    }

    private fun matchesSharesColorWithRecipient(
        projected: ProjectedState,
        entityId: EntityId,
        colors: Set<String>,
        context: PredicateContext?,
    ): Boolean {
        val recipientId = context?.recipientId ?: return false
        if (recipientId == entityId) return false
        val recipientColors = projected.colorsOf(recipientId)
        if (recipientColors.isEmpty() || colors.isEmpty()) return false
        return colors.any { it in recipientColors }
    }

    private fun matchesSharesColorWithTriggeringMana(
        colors: Set<String>,
        context: PredicateContext?,
    ): Boolean {
        // The colors of the mana the triggering land produced; colorless mana has none.
        val manaColors = context?.resolution?.triggerContext?.producedManaColors ?: return false
        return manaColors.any { it.name in colors }
    }

    private fun matchesCardTypeEqualsChosen(
        card: CardComponent,
        types: Set<String>,
        predicate: CardPredicate.CardTypeEqualsChosen,
        context: PredicateContext?,
    ): Boolean {
        val chosenType = context?.chosenValues?.get(predicate.variableName) ?: return false
        // Projected types (plus off-battlefield grants), so a card made a creature by an
        // effect counts; supertypes in the set can't equal a chosen card-type name.
        return types.any { it.equals(chosenType, ignoreCase = true) }
    }

    private fun matchesCardTypeEqualsChosenComponent(
        state: GameState,
        card: CardComponent,
        predicate: CardPredicate.CardTypeEqualsChosenComponent,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId ?: return false
        val chosenType = (state.getEntity(sourceId)
            ?.get<CastChoicesComponent>()?.chosen?.get(predicate.slot)
            as? ChoiceValue.TextChoice)?.text ?: return false
        return card.typeLine.cardTypes.any { it.displayName.equals(chosenType, ignoreCase = true) }
    }

    private fun matchesHasSubtypeInEachStoredGroup(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        predicate: CardPredicate.HasSubtypeInEachStoredGroup,
        context: PredicateContext?,
    ): Boolean {
        val groups = context?.storedSubtypeGroups?.get(predicate.groupName) ?: return false
        val subtypes = projected.subtypesOf(state, entityId)
        if (predicate.anyGroup) return groups.any { group -> group.any { subtypes.hasSubtype(it) } }
        return groups.isNotEmpty() && groups.all { group -> group.any { subtypes.hasSubtype(it) } }
    }

    /**
     * Evaluate a ControllerPredicate using projected state (for controller-changing effects).
     */
    private fun matchesControllerPredicate(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        predicate: ControllerPredicate,
        context: PredicateContext
    ): Boolean {
        val container = state.getEntity(entityId) ?: return false

        // Ownership predicates still apply to cards without a controller.
        return when (predicate) {
            is ControllerPredicate.And -> predicate.predicates.all {
                matchesControllerPredicate(state, projected, entityId, it, context)
            }
            is ControllerPredicate.Or -> predicate.predicates.any {
                matchesControllerPredicate(state, projected, entityId, it, context)
            }
            is ControllerPredicate.Not ->
                !matchesControllerPredicate(state, projected, entityId, predicate.predicate, context)
            ControllerPredicate.OwnedByYou -> {
                val card = container.get<CardComponent>()
                card?.ownerId == context.controllerId
            }
            ControllerPredicate.OwnedByOpponent -> {
                val ownerId = container.get<CardComponent>()?.ownerId
                ownerId != null && state.areOpponents(ownerId, context.controllerId)
            }
            ControllerPredicate.OwnedByTargetPlayer -> {
                val card = container.get<CardComponent>()
                val targetPlayer = context.targetPlayerId
                card?.ownerId != null && targetPlayer != null && card.ownerId == targetPlayer
            }
            ControllerPredicate.OwnedByTriggeringPlayer -> {
                val card = container.get<CardComponent>()
                // Mirror TargetResolutionUtils' Player.TriggeringPlayer resolution: for a damage
                // trigger the damaged player rides on triggeringEntityId (triggeringPlayerId is only
                // set by triggers that name a distinct player), so fall back to it. A non-player
                // triggeringEntityId (e.g. a creature) can never equal a card's owner, so it's safe.
                val triggeringPlayer = context.triggeringPlayerId ?: context.triggeringEntityId
                card?.ownerId != null && triggeringPlayer != null && card.ownerId == triggeringPlayer
            }
            // "with the same owner as this" — PlayerRef(OwnerOfSource) for a mutating spell's target.
            is ControllerPredicate.OwnedByReferencedPlayer -> {
                val owner = container.get<CardComponent>()?.ownerId
                val referenced = context.resolvePlayerTarget(predicate.target)
                    ?: resolveReferencedPlayerFromState(state, projected, predicate.target, context)
                owner != null && owner == referenced
            }
            ControllerPredicate.ControlledByYou,
            ControllerPredicate.ControlledByOpponent,
            ControllerPredicate.ControlledByAny,
            is ControllerPredicate.ControlledByDesignationHolder,
            ControllerPredicate.ControlledByActivePlayer,
            ControllerPredicate.ControlledByDefendingPlayer,
            ControllerPredicate.ControlledByTargetOpponent,
            ControllerPredicate.ControlledByTargetPlayer,
            ControllerPredicate.ControlledByTriggeringPlayer,
            is ControllerPredicate.ControlledByReferencedPlayer -> {
                if (state.logicalZone(entityId)?.zoneType == Zone.EXILE) {
                    // A card dealing damage from exile has no controller (CR 108.4). A departed
                    // damage source instead uses matchesSnapshot. A resolving effect can still
                    // ask who controlled a permanent it just exiled (CR 608.2h).
                    if (context.damageSourceId == entityId) return false
                    val lastController = container.get<LastKnownPermanentComponent>()?.snapshot?.controllerId
                        ?: return false
                    return playerMatchesControlLeaf(state, projected, lastController, predicate, context)
                }
                // Entry replacements see the player the spell will enter under. Before resolution
                // the caster controls the spell, even when its owner still owns the card in hand.
                val controllerId = container.get<EntryControllerComponent>()?.playerId
                    ?: projected.getController(entityId)
                    ?: TargetResolutionUtils.stackObjectController(state, entityId)
                    ?: container.get<ControllerComponent>()?.playerId
                    // An object that has left the battlefield answers with the controller it had
                    // there (CR 608.2h) — "a source you control" for a creature sacrificed to pay
                    // for its own damage ability (Fanatical Firebrand), which deals that damage
                    // from the graveyard.
                    ?: container.get<LastKnownPermanentComponent>()?.snapshot?.controllerId
                    ?: return false
                playerMatchesControlLeaf(state, projected, controllerId, predicate, context)
            }
        }
    }

    /**
     * Whether [playerId] is the player a control-based [ControllerPredicate] leaf names — the shared
     * leaf semantics for "controller of the candidate" ([matchesControllerPredicate]) and "protector of
     * the battle" ([StatePredicate.IsProtectedBy]). Combinators recurse; owner-based leaves say
     * nothing about a player standing in for a controller and never match.
     */
    internal fun playerMatchesControlLeaf(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        predicate: ControllerPredicate,
        context: PredicateContext
    ): Boolean = when (predicate) {
        is ControllerPredicate.And ->
            predicate.predicates.all { playerMatchesControlLeaf(state, projected, playerId, it, context) }
        is ControllerPredicate.Or ->
            predicate.predicates.any { playerMatchesControlLeaf(state, projected, playerId, it, context) }
        is ControllerPredicate.Not ->
            !playerMatchesControlLeaf(state, projected, playerId, predicate.predicate, context)
        ControllerPredicate.ControlledByYou -> playerId == context.controllerId
        ControllerPredicate.ControlledByOpponent -> state.areOpponents(playerId, context.controllerId)
        ControllerPredicate.ControlledByAny -> true
        is ControllerPredicate.ControlledByDesignationHolder -> playerId == state.designationHolder(predicate.designation)
        ControllerPredicate.ControlledByActivePlayer -> playerId == state.activePlayerId
        ControllerPredicate.ControlledByDefendingPlayer -> isDefendingPlayerFor(state, playerId, context)
        ControllerPredicate.ControlledByTargetOpponent ->
            context.targetOpponentId?.let { playerId == it } ?: false
        ControllerPredicate.ControlledByTargetPlayer ->
            context.targetPlayerId?.let { playerId == it } ?: false
        ControllerPredicate.ControlledByTriggeringPlayer -> {
            // Mirror OwnedByTriggeringPlayer's resolution: the damaged player rides on
            // triggeringEntityId for a damage trigger (triggeringPlayerId is only set by
            // triggers that name a distinct player), so fall back to it. A non-player
            // triggeringEntityId (e.g. a creature) can never equal a playerId.
            val triggeringPlayer = context.triggeringPlayerId ?: context.triggeringEntityId
            triggeringPlayer != null && playerId == triggeringPlayer
        }
        is ControllerPredicate.ControlledByReferencedPlayer -> {
            when ((predicate.target as? EffectTarget.PlayerRef)?.player) {
                Player.EachDefendingPlayer ->
                    playerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
                Player.EachAttackedPlayer ->
                    playerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state)
                else -> {
                    val referenced = context.resolvePlayerTarget(predicate.target)
                        ?: resolveReferencedPlayerFromState(state, projected, predicate.target, context)
                    referenced?.let { if (predicate.opponentOf) state.areOpponents(playerId, it) else playerId == it } ?: false
                }
            }
        }
        ControllerPredicate.OwnedByYou, ControllerPredicate.OwnedByOpponent,
        ControllerPredicate.OwnedByTargetPlayer, ControllerPredicate.OwnedByTriggeringPlayer,
        is ControllerPredicate.OwnedByReferencedPlayer -> false
    }

    /**
     * Resolve an [EffectTarget] player reference that needs [GameState] (so it can't be
     * answered by [PredicateContext.resolvePlayerTarget] alone): the controller of the entity that
     * caused the trigger (e.g. Tectonic Instability: "tap all lands its controller controls"), the
     * controller of the first chosen target, and the defending player of an attacking source.
     */
    private fun resolveReferencedPlayerFromState(
        state: GameState,
        projected: ProjectedState,
        target: EffectTarget,
        context: PredicateContext,
    ): EntityId? = when (target) {
        is EffectTarget.AttackedBy -> resolveEntity(state, target, context, projected)
        EffectTarget.IterationEntity -> context.iterationEntityId?.takeIf { it in state.turnOrder }
        EffectTarget.ControllerOfTriggeringEntity -> {
            val triggeringId = context.triggeringEntityId ?: return null
            projected.getController(triggeringId)
                ?: TargetResolutionUtils.stackObjectController(state, triggeringId)
                ?: state.getEntity(triggeringId)?.get<ControllerComponent>()?.playerId
                ?: state.getEntity(triggeringId)
                    ?.get<LastKnownPermanentComponent>()?.snapshot?.controllerId
        }
        // The controller of the spell/ability's first chosen target — lets a filter scope to
        // "creatures with the same controller as the target" (Fear, Fire, Foes!). A target the
        // effect itself has already moved off the battlefield reads its last-known controller
        // (CR 608.2h).
        EffectTarget.TargetController -> {
            val targetId = when (val first = context.targets.firstOrNull()) {
                is ChosenTarget.Permanent -> first.entityId
                is ChosenTarget.Card -> first.cardId
                else -> null
            } ?: return null
            projected.getController(targetId)
                ?: state.getEntity(targetId)?.get<ControllerComponent>()?.playerId
                ?: state.getEntity(targetId)
                    ?.get<LastKnownPermanentComponent>()?.snapshot?.controllerId
        }
        // "target creature defending player controls" (Necrite) — the filter is evaluated while the
        // trigger is choosing targets, so the defending player has to be resolvable *here* and not
        // only at resolution. Without it every candidate fails the controller predicate, the
        // trigger finds no legal targets, and it is removed from the stack without ever asking its
        // "you may" question. Reads combat off the source, with the same removed-from-combat
        // fallback the resolution-time path uses (CR 802.2a). The triggering attacker comes first,
        // in the same order as TargetResolutionUtils.resolveDefendingPlayer (CR 508.5): "whenever a
        // creature you control attacks, … target creature defending player controls" names that
        // creature's defender, whether or not the source is attacking too.
        is EffectTarget.PlayerRef -> when (val player = target.player) {
            Player.ChosenOpponent -> context.sourceId?.let { state.getEntity(it)?.chosenOpponent() }
            Player.DefendingPlayer -> TargetResolutionUtils
                .defendingPlayerOfTriggerOrSource(state, context.triggeringEntityId, context.sourceId, projected)
            // "…deals combat damage to a player, [that player] …" (Balefire Dragon). A self-bound
            // damage trigger carries the damaged player on `triggeringEntityId` and sets no
            // distinct `triggeringPlayerId` (see DamageTriggerDetector), which is exactly the
            // fallback TargetResolutionUtils.resolvePlayerTarget and the sibling
            // ControlledByTriggeringPlayer / OwnedByTriggeringPlayer predicates already apply.
            // PredicateContext can't do it alone — it has no state to tell a player id from a
            // creature's — so the turn-order guard lives here.
            Player.TriggeringPlayer ->
                context.triggeringEntityId?.takeIf { it in state.turnOrder }
            Player.ChosenPlayer -> context.sourceId?.let { state.getEntity(it)?.chosenPlayer() }
            // "the player to your left" (Barroom Brawl, Bowie Base One): seats come from the state.
            Player.TargetedByLinkedAbility, is Player.Neighbor ->
                TargetResolutionUtils.resolvePlayerRef(player, context.toEffectContext(), state, projected)
            // "you", read off the source rather than off the context's controller — which a
            // per-player loop rebinds to the iterated player. "Each player chooses a creature you
            // don't control" (Sadistic Shell Game) is `Not(ControlledByReferencedPlayer(this))`
            // evaluated with each chooser as `Player.You`. A spell or ability on the stack answers
            // with its caster / controller, a permanent with its projected controller.
            Player.ControllerOfSource -> context.resolution?.effectControllerId ?: context.sourceId
                ?.let { TargetResolutionUtils.controllerOf(state, it, projected) }
            // "the same owner as this" — the source card's immutable owner, in any zone.
            is Player.OwnerOf -> if (player.entity == EffectTarget.Self) context.sourceId?.let { state.getEntity(it) }?.let {
                it.get<com.wingedsheep.engine.state.components.identity.OwnerComponent>()?.playerId
                    ?: it.get<CardComponent>()?.ownerId
            } else TargetResolutionUtils.resolvePlayerRef(player, context.toEffectContext(), state, projected)
            // "creatures enchanted player controls" (Radiant Restraints) — the controller scope a
            // Curse needs, and the only one that reads the *source's* attachment rather than the
            // ability's controller. The `in state.turnOrder` guard keeps a permanent host out, so
            // an Aura on a creature never matches; a departed Aura answers with the player it was
            // last attached to (CR 608.2h), the same resolver effect player references use.
            Player.EnchantedPlayer ->
                TargetResolutionUtils.enchantedPlayer(context.sourceId, state)
            else -> null
        }
        // A player an earlier step of the same resolution chose ("choose an opponent at random …
        // a planeswalker that player controls" — Vial Smasher the Fierce). Only a player id counts.
        is EffectTarget.PipelineTarget ->
            context.storedCollections[target.collectionName]?.getOrNull(target.index)
                ?.takeIf { it in state.turnOrder }
        else -> null
    }

    /**
     * Resolve a [DynamicAmount] cap for [CardPredicate.ManaValueAtMostDynamic]. The amount is
     * evaluated through [DynamicAmountEvaluator] against a minimal [EffectContext] reconstructed
     * from the predicate context's controller/source/X. Returns null when there is no controller
     * to resolve player-scoped amounts against (e.g. legal-action enumeration with no context), so
     * the predicate fails closed rather than treating the cap as 0 and silently matching only
     * mana-value-0 cards.
     *
     * [PredicateContext.lastKnownSourceSnapshot] is carried onto the reconstructed context so a
     * source-relative amount keeps reading last-known information after the source has left the
     * battlefield (CR 608.2h / 113.7a). [DynamicAmountEvaluator] already owns that rule for every
     * [com.wingedsheep.engine.handlers.effects.LkiPolicy.LIVE_THEN_LKI] reference; without the
     * snapshot threaded through, its LKI branch found nothing here and fell through to base
     * characteristics — a pending "copy your next spell" rider capped on its dead source's power
     * read the printed value instead of the pumped one.
     *
     * The controller of the [candidate] being matched is bound as the candidate player, so a cap
     * phrased relative to the object under test reads *that* object's controller — "target spell
     * with mana value less than or equal to the number of cards in **its controller's** graveyard"
     * (Drown in the Loch) is `cardsInYourGraveyard(Player.Candidate)`, evaluated once per candidate.
     */
    private fun evaluateDynamicCap(
        state: GameState,
        amount: DynamicAmount,
        context: PredicateContext?,
        candidate: EntityId,
    ): Int? {
        context ?: return null
        val candidatePlayer = TargetResolutionUtils.controllerOf(state, candidate)
        return amounts.evaluate(state, amount, context.toEffectContext().copy(candidatePlayerId = candidatePlayer))
    }

    /**
     * The power a relative-power predicate ([CardPredicate.PowerGreaterThanEntity],
     * [CardPredicate.PowerAtMostEntity], [CardPredicate.PowerLessThanEntity]) compares against: the
     * referenced entity's projected power, read through the same
     * [DynamicAmount.EntityProperty] path every other power read takes. That path owns the
     * last-known-information rule (CR 113.7a / 608.2b), so a [EffectTarget.Self] reference to a source
     * that has left the battlefield — Mentor's "target attacking creature with lesser power" with the
     * mentor creature killed in response — compares against the power it last had there, not its
     * printed power. Null (no match) when the reference doesn't resolve or there's no context.
     */
    private fun referencePower(
        state: GameState,
        projected: ProjectedState,
        reference: EffectTarget.SingleEntity,
        context: PredicateContext?,
    ): Int? {
        resolveEntity(state, reference, context, projected) ?: return null
        val effectContext = context?.toEffectContext() ?: return null
        return amounts.evaluate(
            state,
            DynamicAmount.EntityProperty(reference, EntityNumericProperty.Power),
            effectContext,
            projected,
        )
    }

    /**
     * The entity a characteristic-comparing predicate compares against ("shares a color with
     * it", "power greater than the sacrificed creature's"). A value read, so it resolves through
     * [TargetResolutionUtils.resolveEntity] — the same mapping effects use — and names nothing
     * without a context (target enumeration outside any resolution).
     */
    private fun resolveEntity(
        state: GameState,
        reference: EffectTarget.SingleEntity,
        context: PredicateContext?,
        projected: ProjectedState
    ): EntityId? = if (reference is EffectTarget.SpecificEntity) {
        // A reference pinned at resolution (ResolutionFilterBaker) names its object outright —
        // including in projection, which carries no context.
        reference.entityId
    } else context?.let {
        when (reference) {
            EffectTarget.EquippedCreature, EffectTarget.EnchantedCreature, EffectTarget.EnchantedPermanent ->
                it.targetingAttachmentHost
            else -> null
        } ?: com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
            .resolveEntity(reference, it.toEffectContext(), state, projected)
    }

    /**
     * Evaluate a StatePredicate against an entity.
     */
    fun matchesStatePredicate(
        state: GameState,
        entityId: EntityId,
        predicate: StatePredicate,
        context: PredicateContext? = null,
        /**
         * Projection to consult for the branches that need continuous effects (attachment host
         * type/control, relative power). Defaults to the canonical lazy [GameState.projectedState]
         * for external callers (trigger matching, targeting). During layer projection the caller
         * passes the empty-fallback [ProjectedState] instead, so an `Exists`/attachment predicate
         * evaluated *while* the projection is being built does not re-enter the lazy delegate on the
         * same thread and recurse until the stack overflows (two Auras/Equipment whose conditional
         * statics reference each other, e.g. Bride's Gown ↔ Groom's Finery).
         */
        projected: ProjectedState = state.projectedState
    ): Boolean {
        val container = state.getEntity(entityId) ?: return false

        return when (predicate) {
            // Zone. Deliberately a *live* read with no last-known fallback — this predicate exists
            // to cancel the fallbacks the combat predicates below carry.
            StatePredicate.HasManaAbility -> if (entityId in manaAbilityQueries) false else cardRegistry?.let {
                com.wingedsheep.engine.mechanics.mana.ManaAbilityPresence.hasAbility(
                    state, projected, entityId, it, this
                )
            } ?: false
            // Shares HasManaAbility's re-entry guard: a static grant gated on this very predicate
            // would otherwise re-ask for the same object's granted abilities forever.
            is StatePredicate.HasActivatedAbilities -> if (entityId in manaAbilityQueries) false else cardRegistry?.let {
                com.wingedsheep.engine.mechanics.ActivatedAbilityPresence.count(
                    state, projected, entityId, it, this, predicate.excludeManaAbilities, predicate.tapInCost
                ) >= predicate.atLeast
            } ?: false
            StatePredicate.IsOnBattlefield -> entityId in state.getBattlefield()
            // The object's current zone — a resolving spell still reads STACK until it has finished
            // resolving, which is when a spell deals its damage.
            is StatePredicate.InZone -> state.logicalZone(entityId)?.zoneType == predicate.zone

            // Tap state
            // Off the battlefield the live component is gone, so a permanent that has left answers
            // from its frozen last-known tap state (CR 608.2h) — "if Voodoo Doll is untapped" after
            // it was destroyed. The snapshot only exists outside the battlefield, so live reads are
            // unchanged.
            StatePredicate.IsTapped ->
                container.has<TappedComponent>() ||
                    container.get<LastKnownPermanentComponent>()?.snapshot?.wasTapped == true
            StatePredicate.IsUntapped ->
                !container.has<TappedComponent>() &&
                    container.get<LastKnownPermanentComponent>()?.snapshot?.wasTapped != true
            StatePredicate.IsPrepared -> container.has<PreparedComponent>()

            // Combat state.
            //
            // On the battlefield this is the live "declared as attacker this combat" check. Once
            // the permanent has left, the live component is gone (the exit's combat cleanup tears
            // down the attack), so we fall back to the frozen last-known snapshot (CR 608.2h) —
            // that is exactly what "draw a card if it was attacking" (Garna, Bloodfist of Keld)
            // needs from a dies trigger that resolves after the death. The fallback can only fire
            // for an entity outside the battlefield, so live battlefield reads are unchanged.
            StatePredicate.IsAttacking ->
                container.get<AttackingComponent>() != null ||
                    container.get<LastKnownPermanentComponent>()?.snapshot?.wasAttacking == true
            // CR 506.5. A live read with no last-known fallback: "attacking alone" is a fact about
            // the current attacking set, and the snapshot records only that *this* creature was
            // attacking, never how many others were.
            StatePredicate.AttackingOrBlockingAlone -> com.wingedsheep.engine.state.components.stack.attackingOrBlockingAlone(state, entityId)
            StatePredicate.IsAttackingAlone ->
                container.has<AttackingComponent>() &&
                    state.getBattlefield().none {
                        it != entityId && state.getEntity(it)?.has<AttackingComponent>() == true
                    }
            // "Attacking one of your opponents": the defender has to be an opponent *player* of
            // the asking ability's controller — `getOpponents` only ever yields players, so an
            // attacker pointed at a planeswalker or battle never matches. No last-known fallback:
            // the frozen snapshot records only *that* the permanent was attacking, not whom.
            StatePredicate.IsAttackingAnOpponentOrTheirPlaneswalkers -> {
                val defender = container.get<AttackingComponent>()?.defenderId
                val opponents = context?.controllerId?.let { state.getOpponents(it) }.orEmpty()
                defender != null && (defender in opponents ||
                    (projected.isPlaneswalker(defender) && projected.getController(defender) in opponents))
            }
            StatePredicate.IsAttackingAnOpponent -> {
                val you = context?.controllerId
                val defenderId = container.get<AttackingComponent>()?.defenderId
                you != null && defenderId != null && defenderId in state.getOpponents(you)
            }
            // "Attacking a battle": the declared defender is a battle in projected state (CR 310).
            // Same no-last-known policy as IsAttackingAnOpponent.
            StatePredicate.IsAttackingABattle -> {
                val defenderId = container.get<AttackingComponent>()?.defenderId
                defenderId != null && projected.isBattle(defenderId)
            }
            // "Attacking you and/or planeswalkers you control": the defender is either the asking
            // ability's controller themself, or a planeswalker that player controls. Battles are
            // excluded — a battle's protector is a player, not its controller, so `defendingPlayerOf`
            // would wrongly fold "attacking a battle you protect" into this. Same no-last-known
            // policy as IsAttackingAnOpponent.
            is StatePredicate.IsAttackingDefenderOf -> context != null &&
                com.wingedsheep.engine.handlers.predicates.isAttackingDefenderOf(
                    state, projected, entityId, predicate, context
                )
            // "Attacking that player": the declared defender is the referenced player themself
            // (Echoing Assault's per-attacked-player trigger binds it as TriggeringPlayer). A
            // planeswalker or battle that player controls is a different defender and never
            // matches. Same no-last-known policy as IsAttackingAnOpponent.
            is StatePredicate.IsAttackingPlayer -> isAttackingPlayer(state, projected, container, predicate, context)
            StatePredicate.IsAttackingYouOrYourPlaneswalkers -> matchesIsAttackingYouOrYourPlaneswalkers(state, container, context, projected)
            // "Attacking enchanted player": the defender has to be the player the *source* Aura is
            // attached to (Curse of Hospitality). Scoped by attachment rather than by controller,
            // so unlike the two predicates above it reads `context.sourceId`: a planeswalker or battle the
            // enchanted player controls never matches (only a player id survives `in state.turnOrder`).
            // No last-known fallback, for
            // IsAttackingAnOpponent's reason.
            StatePredicate.IsAttackingEnchantedPlayer -> matchesIsAttackingEnchantedPlayer(state, container, context)
            // Same last-known fallback as IsAttacking: a blocker the damage killed has left the
            // battlefield (and combat) by the time a trigger resolves (CR 608.2h).
            StatePredicate.IsBlocking ->
                container.has<BlockingComponent>() ||
                    container.get<LastKnownPermanentComponent>()?.snapshot?.wasBlocking == true
            StatePredicate.IsBlocked -> CombatStatusQueries.isBlockedAttacker(state, entityId, container)
            StatePredicate.IsUnblocked ->
                CombatStatusQueries.isUnblockedAttacker(state, entityId, container, projected::getController)

            // Same combat band as the effect's source (CR 702.22). Resolves against
            // context.sourceId: matches the source creature itself, or a creature sharing the
            // source's non-null band id. Yields false when there's no source context or the
            // source isn't attacking, so it's inert outside combat / damage-prevention contexts.
            StatePredicate.InSameBandAsSource -> matchesInSameBandAsSource(state, entityId, container, context)

            // CR 608.2b uses the ability source's last-known information when checking a
            // target after sacrificing the source (Urborg Panther, Wall of Corpses). Other
            // combat changes still use the live pairing while the source remains in play.
            StatePredicate.IsBlockingSource, StatePredicate.IsBlockedBySource, StatePredicate.IsCombatPairedWithSource -> {
                val sourceId = context?.sourceId ?: return false
                val snapshot = context.lastKnownSourceSnapshot?.takeIf { it.entityId == sourceId }
                if (snapshot != null) {
                    entityId in snapshot.blockingOrBlockedByIds && when (predicate) {
                        StatePredicate.IsBlockingSource -> snapshot.wasAttacking
                        StatePredicate.IsBlockedBySource -> snapshot.wasBlocking
                        else -> true
                    }
                } else when (predicate) {
                    StatePredicate.IsBlockingSource -> CombatStatusQueries.isBlockingSource(container, sourceId)
                    StatePredicate.IsBlockedBySource -> CombatStatusQueries.isBlockedBySource(state, entityId, sourceId)
                    else -> CombatStatusQueries.isCombatPairedWithSource(state, entityId, container, sourceId)
                }
            }

            // "…creatures you control blocking *that creature*" (Tidal Flats) — the same check as
            // IsBlockingSource but against the ForEach loop's current entity, which is what "that
            // creature" refers to inside the loop.
            StatePredicate.IsBlockingIterationEntity -> {
                val iterated = context?.iterationEntityId
                iterated != null &&
                    container.get<BlockingComponent>()?.blockedAttackerIds?.contains(iterated) == true
            }

            // "…each creature blocking *it*" where "it" is a named role (Ib Halfheart's triggering
            // Goblin). Live like IsBlockingSource; a reference resolving to nothing matches nothing.
            is StatePredicate.IsBlockingEntity -> {
                val referenced = resolveEntity(state, predicate.reference, context, projected)
                referenced != null && (
                    container.get<BlockingComponent>()?.blockedAttackerIds?.contains(referenced) == true ||
                        (predicate.eitherDirection &&
                            state.getEntity(referenced)?.get<BlockingComponent>()?.blockedAttackerIds?.contains(entityId) == true)
                )
            }

            // Identity with a named reference — negated, "another … other than its target"
            // (Torment of Venom). A reference resolving to nothing matches nothing.
            is StatePredicate.IsEntity ->
                resolveEntity(state, predicate.reference, context, projected) == entityId

            // Token created by the effect's source permanent (CR 111). Source-relative: the
            // candidate's stamped CreatedByComponent.creatorId equals context.sourceId. Inert with
            // no source context or for tokens with no recorded creator.
            StatePredicate.CreatedBySource -> {
                val sourceId = context?.sourceId
                val origin = context?.objectReferences?.origin?.takeIf { it.entityId == sourceId }
                val stamp = container.get<com.wingedsheep.engine.state.components.identity.CreatedByComponent>()
                sourceId != null && stamp?.creatorId == sourceId &&
                    (origin == null || stamp.creatorGeneration == null || origin.generation == stamp.creatorGeneration)
            }

            // Goblin Artisans: the candidate object isn't the target of an ability on the stack whose
            // source is another battlefield permanent sharing the effect source's name.
            StatePredicate.NotTargetedByAbilityFromSameNamedSource -> matchesNotTargetedByAbilityFromSameNamedSource(state, entityId, context)

            // Crewed/saddled the effect's source permanent this turn (CR 702.122 / 702.171).
            // Source-relative: reads the source's CrewSaddleContributorsComponent and checks
            // membership. Inert with no source context.
            StatePredicate.CrewedOrSaddledSourceThisTurn -> matchesCrewedOrSaddledSourceThisTurn(state, entityId, context)
            StatePredicate.CrewedOrSaddledBySourceThisTurn -> {
                // Mirror of CrewedOrSaddledSourceThisTurn: the candidate (entityId) is the Vehicle,
                // the source is the crewer. Read the candidate's contributors and ask whether the
                // source is among them.
                val sourceId = context?.sourceId
                val contributors = state.getEntity(entityId)?.get<CrewSaddleContributorsComponent>()
                sourceId != null && contributors != null && sourceId in contributors.creatureIds
            }

            // Summoning sickness / ETB
            // Live marker on the battlefield; once the permanent has left, the marker is gone and
            // the frozen last-known snapshot answers (CR 608.2h) — "unless this creature entered
            // this turn" (Moon-Circuit Hacker) after the Ninja was bounced in response.
            // The under-your-control form asks the source controller's entry log instead.
            is StatePredicate.EnteredThisTurn ->
                if (predicate.castByYou) {
                    com.wingedsheep.engine.handlers.effects.PermanentEntryTracker
                        .castThisTurnBy(state, entityId, context?.controllerId)
                } else if (predicate.underYourControl) {
                    com.wingedsheep.engine.handlers.effects.PermanentEntryTracker
                        .enteredThisTurnUnderControlOf(state, entityId, context?.controllerId)
                } else {
                    container.has<EnteredThisTurnComponent>() ||
                        container.get<LastKnownPermanentComponent>()?.snapshot?.enteredOnTurn == state.turnNumber
                }
            // The live entry turn on the battlefield, else the frozen one (CR 608.2h).
            StatePredicate.EnteredSinceYourLastTurnEnded ->
                com.wingedsheep.engine.handlers.effects.PermanentEntryTracker.enteredSinceLastTurnEndedOf(
                    state,
                    com.wingedsheep.engine.handlers.effects.PermanentEntryTracker.enteredOnTurn(state, container)
                        ?: container.get<LastKnownPermanentComponent>()?.snapshot?.enteredOnTurn,
                    context?.controllerId
                )
            StatePredicate.ActivatedThisTurn ->
                container.get<AbilityActivatedThisTurnComponent>()?.anyActivated == true

            // Counter history — "one or more counters were put on it this turn", optionally scoped
            // to a kind and to placements by the permanent's own controller. Reads the per-turn
            // marker rather than the live counters, so it survives their removal. Also the engine
            // side of Conditions.SourceReceivedCounterThisTurn (SourceMatches over this predicate).
            is StatePredicate.ReceivedCounterThisTurn ->
                receivedCounterThisTurn(container, predicate)

            // Tap history — "it's the first time it has become tapped this turn", read live off the
            // tap counter so CR 603.4's resolution-time re-check can differ from the trigger-time one.
            StatePredicate.BecameTappedOnlyOnceThisTurn ->
                becameTappedOnlyOnceThisTurn(container, state.turnNumber)

            StatePredicate.SharesNameWithSpellCastThisTurn ->
                com.wingedsheep.engine.handlers.predicates.sharesNameWithSpellCastThisTurn(
                    state, nameOf(container, projected.getProjectedValues(entityId))
                )

            // Damage state
            is StatePredicate.WasDealtDamageThisTurn ->
                container.get<WasDealtDamageThisTurnComponent>()?.matches(predicate.damageType) == true
            // Damage history, active voice. One marker, two windows — presence for the lifetime
            // reading, its turn stamp against the current turn for "…this turn".
            is StatePredicate.HasDealtDamage ->
                hasDealtDamage(container, state.turnNumber, predicate)

            // Dealt combat damage this turn to the player who controls the effect's source.
            // Source-relative: resolves context.sourceId's controller and checks the candidate's
            // per-turn recipient marker. "...a creature that dealt combat damage to you this turn"
            // (Witch-king of Angmar). Inert with no source context.
            StatePredicate.DealtCombatDamageToSourceControllerThisTurn -> matchesDealtCombatDamageToSourceControllerThisTurn(state, projected, container, context)

            // Mirror of the above: the *source* is the damage dealer and the candidate is any
            // permanent. Reads the source's per-turn recipient marker and asks whether the
            // candidate's current controller is among them ("destroy each nonland permanent whose
            // controller was dealt combat damage by this creature this turn" — Steel Hellkite).
            // Controller is read from the projected state so control-changing effects count.
            StatePredicate.ControllerDealtCombatDamageBySourceThisTurn -> matchesControllerDealtCombatDamageBySourceThisTurn(state, entityId, container, context)

            // Any-damage sibling of DealtCombatDamageToSourceControllerThisTurn ("exile target
            // creature that dealt damage to you this turn" — Reciprocate). Reads the candidate's
            // per-recipient damage memory, stamped with the turn of its latest damage to each
            // player and stripped on a zone change (CR 400.7). The source may be a spell on the
            // stack, so fall back to its caster.
            StatePredicate.DealtDamageToSourceControllerThisTurn -> matchesDealtDamageToSourceControllerThisTurn(state, container, context)

            // Dealt damage this turn by the effect's source: the source's per-turn record of the
            // creatures it damaged. Dropped when the source changes zones (CR 400.7). Inert with no
            // source context.
            StatePredicate.WasDealtDamageBySourceThisTurn -> matchesWasDealtDamageBySourceThisTurn(state, entityId, context)

            // Dealt damage this turn *to* the effect's source: the candidate's own per-turn record
            // of the creatures it damaged, so it still answers after the source has died (Brine
            // Hag's dies trigger). Inert with no source context.
            StatePredicate.DealtDamageToSourceThisTurn -> matchesDealtDamageToSourceThisTurn(container, context)

            // Dealt damage this turn by a matching source: the candidate's own record of its damage
            // sources, each frozen as it dealt the damage. Inert with no source context.
            is StatePredicate.WasDealtDamageThisTurnBy -> {
                val you = context?.controllerId
                you != null && container.get<DamagedBySourcesThisTurnComponent>()
                    ?.matchesAny(predicate.sourceFilter, you, state, context?.sourceId) == true
            }

            StatePredicate.StartedTurnUntapped ->
                com.wingedsheep.engine.core.ControlHistory.startedTurnUntapped(state, entityId)

            is StatePredicate.ControlledContinuouslySince ->
                com.wingedsheep.engine.core.ControlHistory.controlledSince(state, projected, entityId, predicate.since)

            StatePredicate.AttackedYouThisTurn ->
                container.get<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()
                    ?.attackedPlayersFor(state.turnNumber, state.objectRef(entityId))?.contains(context?.controllerId) == true
            StatePredicate.AttackedThisTurn -> matchesAttackedThisTurn(state, entityId)
            // The battle-scoped sibling, read from the same records. Every player's: the creature
            // attacked whoever controls it now.
            StatePredicate.AttackedABattleThisTurn -> matchesAttackedABattleThisTurn(state, entityId)

            // "Creatures that couldn't attack" (Season of the Witch). The clause spares a creature
            // that had no say in staying home, so it asks a cut-down version of the declare-attackers
            // checks. Two of the three come from CR 508.1a — who may be declared, and by whom:
            //  - only the active player declares attackers, so a creature its controller couldn't
            //    have attacked *with* — anything an opponent controls on this turn — is spared.
            //    Asked through `isActiveTurnFor`, so a shared team turn (CR 805.10b) counts both
            //    teammates' creatures as able to attack;
            //  - summoning sickness (entered this turn without haste);
            // and the third from CR 508.1c, the attack *restrictions*: defender (CR 702.3b) or a
            // projected "can't attack" (Pacifism). All of them read from projection where they can,
            // so granted/removed keywords count.
            //
            // The controller clause asks whose turn it is, which answers "was this player the one
            // declaring?" but not "did a declaration happen at all". AttackersDeclaredThisTurn is
            // the second half: an effect that skips the combat phase (False Peace, Fatespinner)
            // means nobody reached a Declare Attackers Step, so no creature stayed home by choice.
            //
            // Not the full declare-attackers legality check — that needs a chosen defending player
            // and a card registry, neither of which predicate evaluation has — so a creature kept
            // home only by a "can't attack unless …" restriction is still destroyed, as is one that
            // came under its controller's control this turn without entering the battlefield (the
            // sickness half reads EnteredThisTurn, not the sickness marker itself).
            StatePredicate.CouldNotHaveAttackedThisTurn -> matchesCouldNotHaveAttackedThisTurn(state, entityId, container, projected)

            // The same read one turn back: PlayerAttackersLastTurnComponent is the this-turn set as
            // it stood at the end of the controller's own most recent turn. "Your last turn" is
            // relative to a player, so only the current controller's record is read.
            StatePredicate.FoughtThisTurn -> container.has<com.wingedsheep.engine.state.components.combat.FoughtThisTurnComponent>()
            StatePredicate.AttackedLastTurn -> matchesAttackedLastTurn(state, entityId, container, projected)

            // Whether this creature was declared as an attacker / blocker this combat — backed by the
            // per-entity AttackedThisCombatComponent / BlockedThisCombatComponent markers, stamped at
            // declaration time and cleared only when the combat phase ends (so they survive deaths and
            // removal-from-combat that clear the live AttackingComponent/BlockingComponent).
            StatePredicate.AttackedThisCombat -> {
                container.has<AttackedThisCombatComponent>()
            }

            is StatePredicate.CombatSinceYourLastUpkeep ->
                com.wingedsheep.engine.core.ControlHistory.didSinceLastUpkeep(state, context?.controllerId, entityId, predicate.deeds)
            StatePredicate.BlockedThisTurn -> {
                container.has<BlockedThisTurnComponent>()
            }

            StatePredicate.BlockedThisCombat -> {
                container.has<BlockedThisCombatComponent>()
            }

            // "Put there this turn" filter for graveyard-zone targets (Abyssal Harvester — FDN).
            // Reads the marker ZoneTransitionService stamps on every graveyard arrival,
            // regardless of the zone it came from. The marker is stripped when the card leaves
            // the graveyard (so it can't outlive the arrival it describes) AND at the start of
            // every turn by BeginningPhaseManager (so the "this turn" window matches MTG's
            // per-turn semantics, not the engine's per-round turn counter).
            StatePredicate.PutIntoGraveyardThisTurn -> {
                container.has<PutIntoGraveyardThisTurnComponent>()
            }

            // The zone-restricted sibling: same marker, but the arrival must have been from
            // the battlefield (Samwise the Stouthearted, Lobelia Sackville-Baggins — LTR).
            StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn -> {
                container.get<PutIntoGraveyardThisTurnComponent>()?.fromBattlefield == true
            }

            // The mill-restricted sibling: the arrival was a mill (Raul, Trouble Shooter; Tato
            // Farmer — PIP). Flagged by ZoneTransitionService.trackMill after the mill's move.
            StatePredicate.PutIntoGraveyardFromLibraryThisTurn ->
                container.get<PutIntoGraveyardThisTurnComponent>()?.fromLibrary == true
            StatePredicate.TurnedFaceUpThisTurn -> container.has<com.wingedsheep.engine.state.components.identity.TurnedFaceUpThisTurnComponent>()
            StatePredicate.SurveilledThisTurn ->
                container.get<PutIntoGraveyardThisTurnComponent>()?.surveilledBy == (context?.controllerId ?: return false)
            StatePredicate.MilledThisTurn -> {
                container.get<PutIntoGraveyardThisTurnComponent>()?.milled == true
            }

            // "Cards in your graveyard that you discarded this turn" (Shadow of the Grave — AKH). The
            // discarder's CardsDiscardedThisTurnComponent names the discarded objects that are still
            // that object (pruned on any later moveToZone or cast, CR 400.7 — but kept for an uncast
            // madness card that went exile → graveyard, CR 400.7k).
            StatePredicate.DiscardedThisTurn -> matchesDiscardedThisTurn(state, entityId)

            // The combat-restricted sibling: the arrival happened during the current combat
            // phase (Storrev, Devkarin Lich — WAR). CombatManager.endCombat clears the flag.
            StatePredicate.PutIntoGraveyardThisCombat -> {
                container.get<PutIntoGraveyardThisTurnComponent>()?.duringCombat == true
            }

            // "Cards in your hand drawn this turn" (Sylvan Library). The stamp names the hand
            // object the draw produced; any later zone change mints a new generation (CR 400.7).
            StatePredicate.DrawnThisTurn -> {
                val stamp = container.get<DrawnThisTurnComponent>()
                stamp != null && state.logicalZone(entityId)?.zoneType == com.wingedsheep.sdk.core.Zone.HAND &&
                    state.objectRef(entityId)?.generation == stamp.generation
            }

            // "Blocked or was blocked by a legendary creature / a Zombie this turn" (You Cannot
            // Pass! — LTR, Time to Reflect — AKH). Reads the partners' characteristics frozen at
            // block declaration, so it survives the partner leaving or stopping to match.
            is StatePredicate.BlockPairedWithMatchingThisTurn -> matchesBlockPairedWithMatchingThisTurn(state, entityId, container, predicate, context, projected)

            // "…that blocked or were blocked by it this turn" (Gaze of the Gorgon) / "…that were
            // blocked by that creature this turn" (Glyph of Doom) / "each creature it blocked this
            // combat" (Cathedral Membrane) — the candidate's own turn- or combat-scoped partner
            // record, so it still matches after the referenced creature has left the battlefield.
            is StatePredicate.BlockPairedWithEntity -> matchesBlockPairedWithEntity(state, container, predicate, context, projected)

            // Face-down state
            StatePredicate.IsFaceDown -> container.isFaceDownObject
            StatePredicate.IsFaceUp -> !container.isFaceDownObject

            // Commander designation (CR 903.3) — an attribute of the card, carried on the entity
            // across zones. Tokens and copies never carry it.
            StatePredicate.IsCommander ->
                container.has<com.wingedsheep.engine.state.components.identity.CommanderComponent>()

            // Transformed permanent (CR 701.27g) — back face up *on the battlefield*. A card cast
            // transformed also carries a back-face `DoubleFacedComponent` while it is a spell, but
            // a spell isn't a permanent; every battlefield permanent has a projection entry and a
            // stack object never does, so the entry is the zone test. MDFCs don't carry the
            // component at all (their faces live in `cardFaces`), so they never match.
            StatePredicate.IsTransformed ->
                container.get<com.wingedsheep.engine.state.components.identity.DoubleFacedComponent>()?.isBack == true &&
                    projected.getProjectedValues(entityId) != null

            // Morph ability — check both the runtime turn-up data (face-down permanents) and the
            // card definition tag (cards in hand/library/graveyard). Manifested, cloaked and
            // disguised permanents carry turn-up data too, so the runtime check asks whether one
            // of the procedures actually came from morph.
            StatePredicate.HasDoctorsCompanion -> container.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.hasDoctorsCompanion == true
            StatePredicate.HasMorphAbility ->
                container.has<HasMorphAbilityComponent>() ||
                container.get<MorphDataComponent>()?.hasMorphProcedure == true

            // Disguise ability (CR 702.168) — the printed keyword only, read off the card in any
            // zone. No MorphDataComponent fallback: the turn-up data exists only while the
            // permanent is face down, and "creatures with disguise" asks about face-up ones.
            StatePredicate.HasDisguiseAbility ->
                container.has<com.wingedsheep.engine.state.components.identity.HasDisguiseAbilityComponent>()

            // Ring-bearer designation (CR 701.54e): only while it has the component AND is controlled
            // by the player who designated it.
            StatePredicate.IsRingBearer -> {
                val bearer = container.get<com.wingedsheep.engine.state.components.identity.RingBearerComponent>()
                bearer != null && projected.getController(entityId) == bearer.ownerId
            }

            // Soulbond pairing (CR 702.95b) — via the shared read, which re-checks the link rather
            // than trusting the component, so a half that has already left the battlefield counts as
            // unpaired immediately instead of at the next SBA pass (CR 702.95e).
            StatePredicate.IsPaired ->
                com.wingedsheep.engine.mechanics.SoulbondPairing.isPaired(state, entityId)

            // "Paired with a creature with soulbond" (Flowering Lumberknot) / "the creature paired
            // with the target" (Joint Assault, partner = IsEntity(reference)). The partner is matched
            // with the asking ability's context; without one the candidate's controller stands in.
            is StatePredicate.IsPairedWith -> {
                val partnerId = com.wingedsheep.engine.mechanics.SoulbondPairing.partnerOf(state, entityId)
                val asking = context ?: projected.getController(entityId)?.let { PredicateContext(controllerId = it) }
                partnerId != null && asking != null && matches(state, projected, partnerId, predicate.partner, asking)
            }

            // Counter state
            is StatePredicate.HasSticker ->
                container.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.has(predicate.kind) == true
            is StatePredicate.HasCounter -> {
                val countersComponent = container.get<CountersComponent>()
                countersComponent != null && countersComponent.getCount(predicate.counterType) >= predicate.minCount
            }
            is StatePredicate.CanReceiveCounter -> projected.canReceiveCounters(entityId, predicate.counterType)
            StatePredicate.HasAnyCounter -> {
                val countersComponent = container.get<CountersComponent>()
                countersComponent != null && countersComponent.counters.values.any { it > 0 }
            }

            // Equipment state
            StatePredicate.IsEquipped -> matchesIsEquipped(state, container)

            // Aura state — "enchanted". Mirrors IsEquipped over the Aura subtype instead of
            // Equipment, so a permanent carrying only Equipment (or only counters) is not enchanted.
            StatePredicate.IsEnchanted -> matchesIsEnchanted(state, container, projected)

            // Aura state scoped by who controls the Aura — "enchanted by Auras you control"
            // (Archon of the Wild Rose). "You" is this evaluation's controller.
            is StatePredicate.IsEnchantedByAura -> matchesIsEnchantedByAura(state, container, predicate, context, projected)

            // "a battle an opponent protects" — the protector (CR 310.9) stands in for the controller
            // in the reused ControllerPredicate. Fail closed with no context (no "you") or no
            // protector (a non-battle, or a battle the protector SBA hasn't assigned yet).
            is StatePredicate.IsProtectedBy -> {
                val ctx = context ?: return false
                val protector = com.wingedsheep.engine.mechanics.battle.Battles.protectorOf(state, entityId)
                    ?: return false
                playerMatchesControlLeaf(state, projected, protector, predicate.protector, ctx)
            }

            // Live on the battlefield; once the permanent has left, the frozen last-known snapshot
            // (CR 608.2h) answers, as for IsAttacking — Ian the Reckless's "if it's modified" is
            // rechecked on resolution against the creature as it last existed (ruling 2024-03-08).
            StatePredicate.IsModified ->
                com.wingedsheep.engine.handlers.predicates.isModified(state, projected, entityId) ||
                    container.get<LastKnownPermanentComponent>()?.snapshot?.wasModified == true

            // Attached-to-type — entity has an AttachedToComponent and the referenced
            // permanent currently has the requested CardType (Pyramids: "Aura attached
            // to a land"). Reads the attached-to permanent's projected types so that a
            // permanent animated into a different type via continuous effects (e.g. a
            // land turned into a creature) is matched correctly.
            is StatePredicate.AttachedToCardType -> {
                val attached = container.get<AttachedToComponent>() ?: return false
                projected.hasType(attached.targetId, predicate.cardType.name)
            }

            // General attachment match — entity is attached to a host that matches the nested
            // filter, evaluated against projected battlefield state so the host's control ("a
            // creature you control"), card type, keywords, P/T all compose (Stolen Uniform's
            // "attached to a creature you control"). The "you" of any controller predicate is the
            // controllerId carried in this evaluation context.
            is StatePredicate.AttachedTo -> matchesAttachedTo(state, container, predicate, context, projected)

            // Inverse attachment match — the candidate is the host, and the nested filter runs
            // against each permanent attached to it. With `attachedToBySource()` inside, this
            // reaches the host of the source's own host (Artificer's Hex: the creature its
            // enchanted Equipment is attached to).
            is StatePredicate.HasAttached -> matchesHasAttached(state, entityId, container, predicate, context, projected)

            // "whose controller controls an Island" (Seasinger), "whose controller has eight or
            // more cards in their graveyard" (Lullmage's Domination). The condition is evaluated
            // with its "you" rebound to the candidate's controller — not to the ability's
            // controller — because the clause describes the creature's own side of the table.
            is StatePredicate.ControllerMeets -> matchesControllerMeets(state, entityId, container, predicate, context, projected)

            // Source-relative — the candidate IS the effect's source permanent itself
            // (GameObjectFilter counterpart of GroupFilter's Scope.Self). Backs the granted
            // PreventActivatedAbilities form (Braided Net), where the activation-legality
            // check supplies the grant's holder as the source. False with no source context.
            StatePredicate.IsSource -> context != null && context.sourceId == entityId &&
                context.objectReferences.isCurrent(context.objectReferences.source, state) &&
                (context.objectReferences.captured || context.sourceBattlefieldTimestamp == null || state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()
                    ?.timestamp == context.sourceBattlefieldTimestamp)
            StatePredicate.IsGrantingPermanent -> context?.granterId != null && context.granterId == entityId
            StatePredicate.IsTriggeringEntity -> context?.triggeringEntityId != null && context.triggeringEntityId == entityId

            // Source-relative — the candidate is the permanent the effect's source is attached
            // to (its enchanted/equipped creature). Read the source's AttachedToComponent and
            // compare its targetId to the candidate. False with no source or an unattached source.
            // Negated via StatePredicate.Not for "other than enchanted creature" edicts
            // (Sporogenic Infection).
            StatePredicate.PhasedOutBySource -> state.wasPhasedOutBy(entityId, context?.sourceId)
            StatePredicate.IsAttachedToBySource -> {
                val sourceId = context?.sourceId ?: return false
                val attachedTo = state.getEntity(sourceId)?.get<AttachedToComponent>()?.targetId
                attachedTo == entityId
            }

            // Mirror of IsAttachedToBySource: the candidate is an Aura/Equipment attached TO the
            // source (static on the host, e.g. Cloud's "an Equipment attached to it").
            StatePredicate.IsAttachedToSource -> {
                val sourceId = context?.sourceId ?: return false
                val attachedTo = state.getEntity(entityId)?.get<AttachedToComponent>()?.targetId
                attachedTo == sourceId
            }

            is StatePredicate.InStoredCollection -> entityId in context?.storedCollections?.get(predicate.key).orEmpty()

            // Source-relative: the candidate card was exiled by the effect's source permanent, i.e.
            // its id is recorded in the source's LinkedExileComponent. Backs "target card exiled
            // with ~" reanimation (The Darkness Crystal). From an emblem, "~" is the object that
            // created it (Tibalt, Cosmic Impostor's emblem), even after that object has left.
            // Inert with no source context.
            StatePredicate.ExiledWithSource -> {
                val sourceId = context?.sourceId ?: return false
                entityId in com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileLookup.exiledWith(state, sourceId)
            }

            // Player-relative: the card sits in exile and the effect that put it there was
            // controlled by the asking player (Evelyn, the Covetous). The stamp outlives the card's
            // stay only in name — it is meaningful only while the card is actually in exile.
            StatePredicate.ExiledByYou -> matchesExiledByYou(state, entityId, container, context)

            // Saddled marker — set by BecomeSaddledExecutor when a Saddle ability resolves
            // (CR 702.171b). Cleared at end-of-turn cleanup or when the permanent leaves play.
            StatePredicate.IsSaddled -> container.has<SaddledComponent>()
            // Solved marker — set by BecomeSolvedExecutor when a Case's "To solve" trigger
            // resolves (CR 719.3b). Sticky until the permanent leaves the battlefield.
            StatePredicate.IsSolved -> container.has<SolvedComponent>()
            // Renowned marker — set by BecomeRenownedExecutor when a renown trigger resolves
            // (CR 702.112b). Sticky until the permanent leaves the battlefield.
            is StatePredicate.InSector -> state.sectorOf(entityId) == predicate.sector
            StatePredicate.IsRenowned -> container.has<RenownedComponent>()
            // Monstrous marker — set by BecomeMonstrousExecutor when a monstrosity ability
            // resolves (CR 701.37b). Sticky until the permanent leaves the battlefield; once it
            // has left, the frozen last-known snapshot answers, as for IsModified — Polis
            // Crusher's "if this creature is monstrous" rechecked on resolution (CR 603.4) after
            // the creature is gone (ruling 2013-09-15).
            StatePredicate.IsMonstrous ->
                container.has<MonstrousComponent>() ||
                    container.get<LastKnownPermanentComponent>()?.snapshot?.wasMonstrous == true
            // Embalmed — a token created by a resolving embalm ability (CR 702.128b).
            StatePredicate.IsEmbalmed -> container.has<com.wingedsheep.engine.state.components.identity.EmbalmedComponent>()

            // Suspected designation (CR 701.60a) — a Layer-ability floating effect, so the answer
            // lives in the projection rather than on a component. Unlike saddled it never expires.
            StatePredicate.IsSuspected -> projected.isSuspected(entityId)
            StatePredicate.IsGoaded ->
                container.has<com.wingedsheep.engine.state.components.combat.GoadedComponent>() ||
                    container.get<LastKnownPermanentComponent>()?.snapshot?.wasGoaded == true ||
                    cardRegistry?.let {
                        com.wingedsheep.engine.mechanics.combat.GoadRules(state, it, this).isGoaded(entityId)
                    } == true

            // Zone-specific marker — set by WarpExileExecutor when a warped
            // permanent is exiled at end of turn (CR 702.185b).
            StatePredicate.IsWarpExiled ->
                container.has<com.wingedsheep.engine.state.components.identity.WarpExiledComponent>()

            // Foretold card (CR 702.143) — set by ForetellCardHandler, stripped when the card
            // leaves exile, so only a card still foretold in exile matches.
            StatePredicate.IsForetold ->
                container.has<com.wingedsheep.engine.state.components.identity.ForetoldComponent>()

            // Suspended card (CR 702.62b) — in exile, carrying the suspend marker that drives its
            // countdown, with at least one time counter left.
            StatePredicate.IsSuspended ->
                container.has<com.wingedsheep.engine.state.components.battlefield.SuspendedComponent>() &&
                    (container.get<CountersComponent>()?.getCount(com.wingedsheep.sdk.core.CounterType.TIME) ?: 0) > 0 &&
                    state.logicalZone(entityId)?.zoneType == Zone.EXILE

            // Battlefield marker — set when a warped spell resolves (CR 702.185).
            StatePredicate.WasCastForWarp ->
                container.has<com.wingedsheep.engine.state.components.battlefield.WarpedComponent>()

            // Whether (and from where) a spell on the stack was cast — reads the engine-stamped
            // SpellOnStackComponent.castFromZone, which a copy put onto the stack never has
            // (Wash Away's "wasn't cast from its owner's hand", Errant's "wasn't cast").
            is StatePredicate.WasCast -> {
                val spell = container.get<SpellOnStackComponent>()
                val castFrom = spell?.castFromZone
                castFrom != null && (predicate.fromZone == null || castFrom == predicate.fromZone) &&
                    (predicate.nthSpellThisTurn == null || spell.castOrdinalThisTurn == predicate.nthSpellThisTurn)
            }

            // "With a single target" — counts the chosen targets, legal or not (see the predicate).
            StatePredicate.HasSingleTarget ->
                container.get<TargetsComponent>()?.targets?.size == 1

            StatePredicate.HasTargets ->
                container.get<TargetsComponent>()?.targets?.isNotEmpty() == true

            // Relative power
            StatePredicate.HasGreatestPower -> matchesHasGreatestPower(state, entityId, container, projected)

            // Global least power: the minimum power among *all* creatures on the battlefield,
            // regardless of controller. Ties leave every minimum-power creature matching, so a
            // downstream "choose one" selection breaks them (Drop of Honey).
            StatePredicate.HasLeastPowerAmongAllCreatures -> matchesHasLeastPowerAmongAllCreatures(state, entityId, projected)

            // Global greatest mana value among every creature on the battlefield. Mana value is
            // a printed characteristic (no projection entry), so it is read off CardComponent; a
            // face-down creature has no mana cost and counts as 0, mirroring the least-mana-value
            // reading below. Ties leave every maximum-mana-value creature matching.
            StatePredicate.HasGreatestManaValueAmongAllCreatures -> matchesHasGreatestManaValueAmongAllCreatures(state, entityId, container, projected)

            is StatePredicate.HasLeastManaValueAmong -> matchesHasLeastManaValueAmong(state, entityId, container, predicate, context, projected)

            StatePredicate.HasLeastPower -> matchesHasLeastPower(state, entityId, container, projected)

            // Rooms: has at least one locked door (CR 709.5c). The unlock-a-door targeting
            // restriction — a fully-unlocked Room (or any non-Room) has no door to unlock.
            StatePredicate.HasLockedDoor ->
                container.roomDoors?.lockedFaces?.isNotEmpty() == true

            // Composite / logical combinators
            is StatePredicate.Or -> predicate.predicates.any { matchesStatePredicate(state, entityId, it, context, projected) }
            is StatePredicate.And -> predicate.predicates.all { matchesStatePredicate(state, entityId, it, context, projected) }
            is StatePredicate.Not -> !matchesStatePredicate(state, entityId, predicate.predicate, context, projected)
        }
    }

    private fun isAttackingPlayer(
        state: GameState,
        projected: ProjectedState,
        container: com.wingedsheep.engine.state.ComponentContainer,
        predicate: StatePredicate.IsAttackingPlayer,
        context: PredicateContext?,
    ): Boolean {
        val player = context?.let {
            it.resolvePlayerTarget(predicate.player)
                ?: resolveReferencedPlayerFromState(state, projected, predicate.player, it)
        }
        val defenderId = container.get<AttackingComponent>()?.defenderId
        return player != null && defenderId != null && (defenderId == player ||
            predicate.orTheirPermanents && projected.getController(defenderId) == player)
    }

    // Branches of [matchesStatePredicate], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
    // compilation (see MethodSizeTest).

    private fun matchesIsAttackingYouOrYourPlaneswalkers(
        state: GameState,
        container: ComponentContainer,
        context: PredicateContext?,
        projected: ProjectedState,
    ): Boolean {
        val you = context?.controllerId
        val defenderId = container.get<AttackingComponent>()?.defenderId
        return you != null && defenderId != null && (
            defenderId == you ||
                (projected.getController(defenderId) == you && projected.isPlaneswalker(defenderId))
            )
    }

    private fun matchesIsAttackingEnchantedPlayer(
        state: GameState,
        container: ComponentContainer,
        context: PredicateContext?,
    ): Boolean {
        // A Curse destroyed in response still names the player it enchanted (CR 608.2h).
        val enchanted = com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.enchantedPlayer(context?.sourceId, state)
        val defenderId = container.get<AttackingComponent>()?.defenderId
        return enchanted != null && defenderId == enchanted
    }

    private fun matchesInSameBandAsSource(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId
        val sourceAttacking = sourceId?.let { state.getEntity(it)?.get<AttackingComponent>() }
        return when {
            sourceAttacking == null -> false
            entityId == sourceId -> true
            sourceAttacking.bandId == null -> false
            else -> container.get<AttackingComponent>()?.bandId == sourceAttacking.bandId
        }
    }

    private fun matchesNotTargetedByAbilityFromSameNamedSource(
        state: GameState,
        entityId: EntityId,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId
        val sourceName = sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
        return if (sourceId == null || sourceName == null) {
            true
        } else {
            val battlefield = state.getBattlefield()
            val targetedByOtherSameNamed = state.stack.any { stackId ->
                val stackContainer = state.getEntity(stackId) ?: return@any false
                // Only abilities (not spells) count — "an ability from another creature named …".
                val abilitySourceId = stackContainer.get<ActivatedAbilityOnStackComponent>()?.sourceId
                    ?: stackContainer.get<TriggeredAbilityOnStackComponent>()?.sourceId
                    ?: return@any false
                if (abilitySourceId == sourceId) return@any false // not "another" source
                if (abilitySourceId !in battlefield) return@any false
                val otherName = state.getEntity(abilitySourceId)?.get<CardComponent>()?.name
                if (otherName != sourceName) return@any false
                // Does this ability target the candidate object?
                val targets = stackContainer.get<TargetsComponent>()?.targets ?: emptyList()
                targets.any { t ->
                    when (t) {
                        is ChosenTarget.Spell -> t.spellEntityId == entityId
                        is ChosenTarget.Permanent -> t.entityId == entityId
                        is ChosenTarget.Card -> t.cardId == entityId
                        else -> false
                    }
                }
            }
            !targetedByOtherSameNamed
        }
    }

    private fun matchesCrewedOrSaddledSourceThisTurn(
        state: GameState,
        entityId: EntityId,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId
        val contributors = sourceId
            ?.let { state.getEntity(it)?.get<CrewSaddleContributorsComponent>() }
        return contributors != null && entityId in contributors.creatureIds
    }

    private fun matchesDealtCombatDamageToSourceControllerThisTurn(
        state: GameState,
        projected: ProjectedState?,
        container: ComponentContainer,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId
        val sourceController = sourceId?.let {
            projected?.getController(it) ?: state.getEntity(it)?.get<ControllerComponent>()?.playerId
        }
        return sourceController != null &&
            container.get<DealtCombatDamageToPlayersThisTurnComponent>()
                ?.playerIds?.contains(sourceController) == true
    }

    private fun matchesControllerDealtCombatDamageBySourceThisTurn(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId
        val damagedPlayers = sourceId
            ?.let { state.getEntity(it)?.get<DealtCombatDamageToPlayersThisTurnComponent>() }
            ?.playerIds ?: emptySet()
        val candidateController = state.projectedState.getController(entityId)
            ?: container.get<ControllerComponent>()?.playerId
        return candidateController != null && candidateController in damagedPlayers
    }

    private fun matchesDealtDamageToSourceControllerThisTurn(
        state: GameState,
        container: ComponentContainer,
        context: PredicateContext?,
    ): Boolean {
        val sourceController = context?.sourceId?.let { sourceId ->
            val source = state.getEntity(sourceId)
            source?.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()?.casterId
                ?: source?.get<ControllerComponent>()?.playerId
        }
        return sourceController != null &&
            container.get<com.wingedsheep.engine.state.components.battlefield.DealtDamageToThisGameComponent>()
                ?.dealtDamageToOnTurn(sourceController, state.turnNumber) == true
    }

    private fun matchesWasDealtDamageBySourceThisTurn(
        state: GameState,
        entityId: EntityId,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId
        val damaged = state.getEntity(sourceId ?: return false)?.get<DamageDealtToCreaturesThisTurnComponent>()?.creatureIds
            ?: context.lastKnownSourceSnapshot?.takeIf { it.entityId == sourceId }?.damagedCreatureIds
        return damaged != null && entityId in damaged
    }

    private fun matchesDealtDamageToSourceThisTurn(
        container: ComponentContainer,
        context: PredicateContext?,
    ): Boolean {
        val sourceId = context?.sourceId
        return sourceId != null && container.get<DamageDealtToCreaturesThisTurnComponent>()
            ?.creatureIds?.contains(sourceId) == true
    }

    private fun matchesAttackedThisTurn(
        state: GameState,
        entityId: EntityId,
    ): Boolean {
        return state.turnOrder.any { playerId ->
            state.getEntity(playerId)?.get<PlayerAttackersThisTurnComponent>()
                ?.includes(state, entityId) == true
        }
    }

    private fun matchesAttackedABattleThisTurn(
        state: GameState,
        entityId: EntityId,
    ): Boolean {
        return state.turnOrder.any { playerId ->
            state.getEntity(playerId)?.get<PlayerAttackersThisTurnComponent>()
                ?.attackedABattle(state, entityId) == true
        }
    }

    private fun matchesCouldNotHaveAttackedThisTurn(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projected: ProjectedState,
    ): Boolean {
        val controllerId = projected.getController(entityId)
            ?: container.get<ControllerComponent>()?.playerId
        return controllerId == null ||
            !state.isActiveTurnFor(controllerId) ||
            state.getEntity(controllerId)
                ?.has<AttackersDeclaredThisTurnComponent>() != true ||
            projected.hasKeyword(entityId, Keyword.DEFENDER) ||
            projected.cantAttack(entityId) ||
            (
                container.has<EnteredThisTurnComponent>() &&
                    !projected.hasKeyword(entityId, Keyword.HASTE)
                )
    }

    private fun matchesAttackedLastTurn(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projected: ProjectedState,
    ): Boolean {
        val controllerId = projected.getController(entityId)
            ?: container.get<ControllerComponent>()?.playerId
            ?: return false
        return state.getEntity(controllerId)?.get<PlayerAttackersLastTurnComponent>()
            ?.includes(state, entityId) == true
    }

    private fun matchesDiscardedThisTurn(
        state: GameState,
        entityId: EntityId,
    ): Boolean {
        return state.logicalZone(entityId)?.zoneType == com.wingedsheep.sdk.core.Zone.GRAVEYARD &&
            state.turnOrder.any { playerId ->
                state.getEntity(playerId)
                    ?.get<com.wingedsheep.engine.state.components.player.CardsDiscardedThisTurnComponent>()
                    ?.cardIds?.contains(entityId) == true
            }
    }

    private fun matchesBlockPairedWithMatchingThisTurn(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        predicate: StatePredicate.BlockPairedWithMatchingThisTurn,
        context: PredicateContext?,
        projected: ProjectedState,
    ): Boolean {
        val partners = container.get<com.wingedsheep.engine.state.components.combat.CombatPartnersThisTurnComponent>()
        if (predicate.direction == BlockDirection.BLOCKED_BY && predicate.partner == GameObjectFilter.Any) {
            return if (projected.getProjectedValues(entityId) != null) partners?.becameBlocked == true
            else container.get<LastKnownPermanentComponent>()?.snapshot?.wasBlockedThisTurn == true
        }
        // "You" in the partner filter is the asking ability's controller; without a context
        // the candidate's controller stands in (no current card asks it that way).
        val asking = context ?: projected.getController(entityId)?.let { PredicateContext(controllerId = it) }
        return partners != null && asking != null && partners.partnerSnapshots.any { snapshot ->
            val id = snapshot.entityId
            val paired = when (predicate.direction) {
                BlockDirection.BLOCKED -> id in partners.blockedIds
                BlockDirection.BLOCKED_BY -> id in partners.blockedByIds
                BlockDirection.EITHER -> true
            }
            paired && matchesSnapshot(state, snapshot, predicate.partner, asking)
        }
    }

    private fun matchesBlockPairedWithEntity(
        state: GameState,
        container: ComponentContainer,
        predicate: StatePredicate.BlockPairedWithEntity,
        context: PredicateContext?,
        projected: ProjectedState,
    ): Boolean {
        val referenced = resolveEntity(state, predicate.reference, context, projected)
            ?: return false
        val (blocked, blockedBy) = when (predicate.window) {
            com.wingedsheep.sdk.scripting.predicates.BlockHistoryWindow.THIS_TURN ->
                container.get<com.wingedsheep.engine.state.components.combat.CombatPartnersThisTurnComponent>()
                    ?.let { it.blockedIds to it.blockedByIds }
            com.wingedsheep.sdk.scripting.predicates.BlockHistoryWindow.THIS_COMBAT ->
                container.get<com.wingedsheep.engine.state.components.combat.CombatPartnersThisCombatComponent>()
                    ?.let { it.blockedIds to it.blockedByIds }
        } ?: return false
        return when (predicate.direction) {
            BlockDirection.BLOCKED -> referenced in blocked
            BlockDirection.BLOCKED_BY -> referenced in blockedBy
            BlockDirection.EITHER -> referenced in blocked || referenced in blockedBy
        }
    }

    private fun matchesIsEquipped(
        state: GameState,
        container: ComponentContainer,
    ): Boolean {
        val attachments = container.get<AttachmentsComponent>() ?: return false
        return attachments.attachedIds.any { isAttachedEquipment(state, it) }
    }

    private fun matchesIsEnchanted(
        state: GameState,
        container: ComponentContainer,
        projected: ProjectedState,
    ): Boolean {
        val attachments = container.get<AttachmentsComponent>()
        if (attachments == null || attachments.attachedIds.isEmpty()) return false
        return attachments.attachedIds.any { attachId ->
            com.wingedsheep.engine.handlers.predicates.isAura(state, projected, attachId)
        }
    }

    private fun matchesIsEnchantedByAura(
        state: GameState,
        container: ComponentContainer,
        predicate: StatePredicate.IsEnchantedByAura,
        context: PredicateContext?,
        projected: ProjectedState,
    ): Boolean {
        val attachments = container.get<AttachmentsComponent>()
        if (attachments == null || attachments.attachedIds.isEmpty()) return false
        // Fail closed with no context: "Auras you control" has no meaning without a "you",
        // and matching every Aura would silently widen the filter.
        val you = context?.controllerId ?: return false
        return attachments.attachedIds.any { attachId ->
            if (!com.wingedsheep.engine.handlers.predicates.isAura(state, projected, attachId)) return@any false
            val auraController = projected.getController(attachId) ?: return@any false
            auraControllerMatches(state, auraController, predicate, you, context)
        }
    }

    private fun auraControllerMatches(
        state: GameState, auraController: EntityId, predicate: StatePredicate.IsEnchantedByAura, you: EntityId, context: PredicateContext,
    ): Boolean = predicate.auraController.evaluateWith { leaf ->
        when (leaf) {
            ControllerPredicate.ControlledByYou -> auraController == you
            ControllerPredicate.ControlledByOpponent -> state.areOpponents(auraController, you)
            ControllerPredicate.ControlledByAny -> true
            ControllerPredicate.ControlledByDefendingPlayer -> isDefendingPlayerFor(state, auraController, context)
            is ControllerPredicate.ControlledByDesignationHolder -> auraController == state.designationHolder(leaf.designation)
            ControllerPredicate.ControlledByActivePlayer -> auraController == state.activePlayerId
            else -> null
        }
    }

    private fun matchesAttachedTo(
        state: GameState,
        container: ComponentContainer,
        predicate: StatePredicate.AttachedTo,
        context: PredicateContext?,
        projected: ProjectedState,
    ): Boolean {
        val attached = container.get<AttachedToComponent>() ?: return false
        // A controller predicate in the nested filter needs a "you"; without an evaluation
        // context fall back to the host's actual controller so the match can still run.
        // Use base ControllerComponent under the empty-fallback projection (where
        // getController is null) so mid-projection evaluation still resolves a "you".
        val ctx = context ?: PredicateContext(
            controllerId = projected.getController(attached.targetId)
                ?: state.getEntity(attached.targetId)?.get<ControllerComponent>()?.playerId
                ?: return false
        )
        return matches(state, projected, attached.targetId, predicate.filter, ctx)
    }

    private fun matchesHasAttached(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        predicate: StatePredicate.HasAttached,
        context: PredicateContext?,
        projected: ProjectedState,
    ): Boolean {
        val attachments = container.get<AttachmentsComponent>() ?: return false
        val ctx = context ?: PredicateContext(
            controllerId = projected.getController(entityId)
                ?: container.get<ControllerComponent>()?.playerId
                ?: return false
        )
        return attachments.attachedIds.any { matches(state, projected, it, predicate.filter, ctx) }
    }

    private fun matchesControllerMeets(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        predicate: StatePredicate.ControllerMeets,
        context: PredicateContext?,
        projected: ProjectedState,
    ): Boolean {
        val candidateController = projected.getController(entityId)
            ?: container.get<ControllerComponent>()?.playerId
            ?: return false
        val effectContext = EffectContext(
            sourceId = context?.sourceId,
            controllerId = candidateController,
            sourceBattlefieldTimestamp = context?.sourceBattlefieldTimestamp,
            objectReferences = context?.objectReferences ?: ObjectReferenceEnvironment(),
        )
        return conditions.evaluate(state, predicate.condition, effectContext, projected)
    }

    private fun matchesExiledByYou(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        context: PredicateContext?,
    ): Boolean {
        val playerId = context?.controllerId ?: return false
        val exiledBy = container
            .get<com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent>()
            ?.exiledBy ?: return false
        return exiledBy == playerId && state.turnOrder.any { entityId in state.getExile(it) }
    }

    private fun matchesHasGreatestPower(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projected: ProjectedState,
    ): Boolean {
        val entityController = projected.getController(entityId)
            ?: container.get<ControllerComponent>()?.playerId
            ?: return false
        val entityPower = projected.getPower(entityId) ?: return false
        val maxPower = state.getBattlefield()
            .filter { id ->
                val ctrl = projected.getController(id)
                    ?: state.getEntity(id)?.get<ControllerComponent>()?.playerId
                ctrl == entityController && projected.isCreature(id)
            }
            .maxOfOrNull { projected.getPower(it) ?: Int.MIN_VALUE }
            ?: return false
        return entityPower >= maxPower
    }

    private fun matchesHasLeastPowerAmongAllCreatures(
        state: GameState,
        entityId: EntityId,
        projected: ProjectedState,
    ): Boolean {
        if (!projected.isCreature(entityId)) return false
        val entityPower = projected.getPower(entityId) ?: return false
        val minPower = state.getBattlefield()
            .filter { projected.isCreature(it) }
            .minOfOrNull { projected.getPower(it) ?: Int.MAX_VALUE }
            ?: return false
        return entityPower <= minPower
    }

    private fun matchesHasGreatestManaValueAmongAllCreatures(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projected: ProjectedState,
    ): Boolean {
        if (!projected.isCreature(entityId)) return false
        val entityManaValue = if (projected.getProjectedValues(entityId)?.isFaceDown == true) 0
        else container.get<CardComponent>()?.manaValue ?: return false
        val maxManaValue = state.getBattlefield()
            .asSequence()
            .filter { projected.isCreature(it) }
            .mapNotNull { candidateId ->
                val candidate = state.getEntity(candidateId) ?: return@mapNotNull null
                if (projected.getProjectedValues(candidateId)?.isFaceDown == true) 0
                else candidate.get<CardComponent>()?.manaValue
            }
            .maxOrNull()
            ?: return false
        return entityManaValue >= maxManaValue
    }

    private fun matchesHasLeastManaValueAmong(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        predicate: StatePredicate.HasLeastManaValueAmong,
        context: PredicateContext?,
        projected: ProjectedState,
    ): Boolean {
        val predicateContext = context ?: return false
        val entityManaValue = if (projected.getProjectedValues(entityId)?.isFaceDown == true) {
            0
        } else {
            container.get<CardComponent>()?.manaValue ?: return false
        }
        val minManaValue = state.getBattlefield()
            .asSequence()
            .filter { matches(state, projected, it, predicate.candidates, predicateContext) }
            .mapNotNull { candidateId ->
                val candidate = state.getEntity(candidateId) ?: return@mapNotNull null
                if (projected.getProjectedValues(candidateId)?.isFaceDown == true) 0
                else candidate.get<CardComponent>()?.manaValue
            }
            .minOrNull()
            ?: return false
        return entityManaValue == minManaValue
    }

    private fun matchesHasLeastPower(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projected: ProjectedState,
    ): Boolean {
        val entityController = projected.getController(entityId)
            ?: container.get<ControllerComponent>()?.playerId
            ?: return false
        val entityPower = projected.getPower(entityId) ?: return false
        val minPower = state.getBattlefield()
            .filter { id ->
                val ctrl = projected.getController(id)
                    ?: state.getEntity(id)?.get<ControllerComponent>()?.playerId
                ctrl == entityController && projected.isCreature(id)
            }
            .minOfOrNull { projected.getPower(it) ?: Int.MAX_VALUE }
            ?: return false
        return entityPower <= minPower
    }

    // =========================================================================
    // CastSpellRecord matching (for retroactive spell-type queries)
    // =========================================================================

    /**
     * Evaluate a GameObjectFilter against a CastSpellRecord (a snapshot of a spell's
     * characteristics at cast time). Used for "did you cast a historic spell this turn?" etc.
     *
     * Of the state predicates, face down / face up and "was cast (from a zone)" are read off the
     * record; the rest describe a permanent, which the record isn't, and are ignored. Of the
     * controller predicates only "you own" is read: whose spells are looked at is the caller's.
     *
     * A spell cast face down is matched as what it was: a nameless, colorless 2/2 creature spell
     * with mana value 0 (CR 708.2, 708.4). The record keeps the real card's characteristics.
     *
     * [state] is needed by the source-relative chosen-color predicate ("a spell of the chosen
     * color", read off [PredicateContext.sourceId]'s recorded choice) and by "you own"; without it
     * both read false. [stackObject] supplies the triggering spell's targets for a condition that
     * checks them as the trigger resolves. Historical cast records alone have no such information.
     */
    fun matchesFilter(
        record: CastSpellRecord,
        filter: GameObjectFilter,
        context: PredicateContext? = null,
        state: GameState? = null,
        stackObject: ComponentContainer? = null,
    ): Boolean {
        if (filter == GameObjectFilter.Any) return true
        val judged = if (record.isFaceDown) com.wingedsheep.engine.mechanics.FaceDownSpell.characteristics(record) else record

        // Test the zone and face at announcement, even when the card has since changed zones.
        return filter.matchesFilterTree { node ->
            node.cardPredicates.all { matchesRecordPredicate(judged, it, context, state, stackObject) } &&
                node.statePredicates.all { predicate ->
                    when (predicate) {
                        StatePredicate.IsFaceDown -> record.isFaceDown
                        StatePredicate.IsFaceUp -> !record.isFaceDown
                        is StatePredicate.WasCast -> predicate.fromZone == null || predicate.fromZone == record.castFromZone
                        else -> true
                    }
                } && (node.controllerPredicate != ControllerPredicate.OwnedByYou ||
                    context == null || record.sourceEntityId?.let { state?.getEntity(it)?.get<CardComponent>()?.ownerId } == context.controllerId)
        }
    }

    private fun matchesRecordPredicate(
        record: CastSpellRecord,
        predicate: CardPredicate,
        context: PredicateContext?,
        state: GameState?,
        stackObject: ComponentContainer?,
    ): Boolean {
        val typeLine = record.typeLine
        return when (predicate) {
            // Type predicates
            CardPredicate.IsCreature -> typeLine.isCreature
            CardPredicate.IsLand -> typeLine.isLand
            CardPredicate.IsArtifact -> typeLine.isArtifact
            CardPredicate.IsEnchantment -> typeLine.isEnchantment
            CardPredicate.IsPlaneswalker -> com.wingedsheep.sdk.core.CardType.PLANESWALKER in typeLine.cardTypes
            CardPredicate.IsBattle -> typeLine.isBattle
            CardPredicate.IsKindred -> typeLine.isKindred
            CardPredicate.IsInstant -> typeLine.isInstant
            CardPredicate.IsSorcery -> typeLine.isSorcery
            // A cast-spell record stores only the resolved characteristics, not the card's layout,
            // so adventure-ness can't be recovered here. No in-scope card queries it against cast
            // history; fall through to the safe default.
            CardPredicate.HasAdventure -> false
            // Same limitation as HasAdventure above — the record keeps no layout, and no in-scope
            // card asks about double-faced-ness against cast history.
            CardPredicate.IsDoubleFaced -> false
            CardPredicate.HasNoAbilities -> false
            CardPredicate.IsBasicLand -> typeLine.isBasicLand
            CardPredicate.IsPermanent -> typeLine.isPermanent
            CardPredicate.IsNonland -> !typeLine.isLand
            CardPredicate.IsNoncreature -> !typeLine.isCreature
            CardPredicate.IsNonenchantment -> !typeLine.isEnchantment
            CardPredicate.IsNonartifact -> !typeLine.isArtifact
            CardPredicate.IsToken -> false // cast spells are never tokens
            CardPredicate.IsNontoken -> true
            CardPredicate.IsLegendary -> typeLine.isLegendary
            CardPredicate.IsSnow -> typeLine.isSnow
            CardPredicate.IsNonlegendary -> !typeLine.isLegendary

            // Color predicates
            is CardPredicate.HasColor -> predicate.color in record.colors
            is CardPredicate.NotColor -> predicate.color !in record.colors
            CardPredicate.IsColorless -> record.colors.isEmpty()
            CardPredicate.IsColored -> record.colors.isNotEmpty()
            CardPredicate.IsMulticolored -> record.colors.size > 1
            CardPredicate.IsMonocolored -> record.colors.size == 1
            is CardPredicate.HasExactlyColors -> record.colors.size == predicate.count

            // Subtype predicates
            is CardPredicate.HasSubtype -> typeLine.hasSubtype(predicate.subtype)
            is CardPredicate.NotSubtype -> !typeLine.hasSubtype(predicate.subtype)
            is CardPredicate.HasAnyOfSubtypes -> predicate.subtypes.any { typeLine.hasSubtype(it) }
            is CardPredicate.HasBasicLandType -> typeLine.hasSubtype(Subtype(predicate.landType))

            // Mana value predicates
            is CardPredicate.ManaValueEquals -> record.manaValue == predicate.value
            is CardPredicate.ManaValueAtMost -> record.manaValue <= predicate.max
            is CardPredicate.ManaValueAtLeast -> record.manaValue >= predicate.min
            // Entity-relative — no entity context for cast records
            is CardPredicate.ManaValueAtMostEntity -> false
            is CardPredicate.ManaValueAtMostEntityManaSpent -> false
            is CardPredicate.ManaValueAtMostColorsSpent -> false
            CardPredicate.ManaCostPayableWithManaSpent -> false
            is CardPredicate.ManaValueAtMostDynamic -> false
            is CardPredicate.ManaValueEqualsDynamic -> false
            is CardPredicate.PowerEqualsDynamic -> false
            is CardPredicate.PowerAtMostDynamic -> false
            is CardPredicate.ToughnessEqualsDynamic -> false
            CardPredicate.ManaValueIsEven -> record.manaValue % 2 == 0
            CardPredicate.ManaValueIsOdd -> record.manaValue % 2 != 0
            // X is a printed symbol even when the player chose zero.
            is CardPredicate.HasManaSymbolInCost -> !record.isFaceDown && record.manaCost?.has(predicate.kind) == true
            CardPredicate.HasRepeatedManaSymbol -> false
            is CardPredicate.ManaCostIs -> false
            is CardPredicate.ColoredManaSymbolsAtLeast -> false

            // Power/toughness — not meaningful for cast records
            is CardPredicate.PowerEquals, is CardPredicate.PowerAtMost, is CardPredicate.PowerAtLeast,
            is CardPredicate.ToughnessEquals, is CardPredicate.ToughnessAtMost, is CardPredicate.ToughnessAtLeast,
            is CardPredicate.PowerOrToughnessAtLeast,
            is CardPredicate.PowerOrToughnessAtMost,
            is CardPredicate.TotalPowerAndToughnessAtMost,
            is CardPredicate.PowerGreaterThanEntity,
            is CardPredicate.HasEnchantAbility,
            is CardPredicate.CouldAttachTo,
            is CardPredicate.PowerAtMostEntity,
            is CardPredicate.PowerLessThanEntity,
            is CardPredicate.CompareNumericProperty,
            CardPredicate.PowerGreaterThanBase,
            is CardPredicate.BasePowerEquals,
            is CardPredicate.BaseToughnessEquals,
            CardPredicate.ToughnessGreaterThanPower -> false

            // Name predicates — matched against the record's card name; a record without a
            // name (predating name tracking) is unknown and never equals a given name.
            is CardPredicate.NameEquals -> ObjectNames.share(record.name, predicate.name)
            // A name captured into the pipeline earlier in this same resolution — the searched-out
            // card of Grim Reminder's "each opponent who cast a spell this turn with the same name
            // as that card". Matched case-insensitively, exactly as the entity-matching path does.
            // Without a context (a static/projection evaluation, which has no pipeline) there is no
            // captured name and nothing can match.
            is CardPredicate.NameEqualsChosen -> {
                val chosenName = context?.chosenValues?.get(predicate.variableName)
                ObjectNames.share(record.name, chosenName)
            }
            is CardPredicate.CardTypeEqualsChosen -> {
                val chosenType = context?.chosenValues?.get(predicate.variableName)
                chosenType != null && typeLine.cardTypes.any { it.displayName.equals(chosenType, ignoreCase = true) }
            }
            CardPredicate.NameNotSharedWithControlledRoom -> false
            is CardPredicate.OriginallyPrintedInSet -> false

            // Keyword predicates — not stored in record
            is CardPredicate.HasKeyword, is CardPredicate.NotKeyword -> false

            // The color chosen in this resolution ("for each of the chosen colors it is").
            is CardPredicate.InDraftRecord -> false
            CardPredicate.HasChosenColor -> context?.chosenColor?.let { it in record.colors } ?: false
            // "A spell of the chosen color" / "at least one of the chosen colors" — the source's
            // recorded choice (Tablet of the Guilds' intervening "if").
            CardPredicate.SharesChosenColorWithSource -> {
                val sourceId = context?.sourceId
                sourceId != null && state != null &&
                    com.wingedsheep.engine.state.components.stack.sourceChosenColors(
                        state, sourceId, context?.lastKnownSourceSnapshot
                    ).any { it in record.colors }
            }

            // Source-relative and context predicates — not applicable
            CardPredicate.NotOfSourceChosenType, CardPredicate.SharesCreatureTypeWithSource,
            CardPredicate.SharesCreatureTypeWithTriggeringEntity,
            CardPredicate.ConvokedSource, CardPredicate.ChosenBySource, CardPredicate.HasChosenSubtype,
            CardPredicate.SharesColorWithRecipient,
            CardPredicate.SharesColorWithTriggeringMana,
            is CardPredicate.SharesCreatureTypeWith,
            is CardPredicate.SharesCardTypeWith,
            CardPredicate.SharesCardTypeWithLinkedExile,
            CardPredicate.SharesNameWithLinkedExile,
            is CardPredicate.SharesColorWith,
            is CardPredicate.SharesManaValueWith,
            is CardPredicate.SharesNameWith,
            is CardPredicate.SharesColorWithPermanentYouControl,
            is CardPredicate.SharesNameWithYourCard,
            is CardPredicate.SharesNameWithAttachment,
            is CardPredicate.DoesNotShareCreatureTypeWithPermanentYouControl,
            is CardPredicate.DoesNotShareLandTypeWithPermanentYouControl -> false
            is CardPredicate.HasSubtypeFromVariable, is CardPredicate.HasSubtypeInStoredList,
            is CardPredicate.HasSubtypeInEachStoredGroup -> false
            // Source-component name/card-type references are permanent-static predicates, not
            // meaningful for a cast-spell record.
            is CardPredicate.NameEqualsChosenComponent -> false
            is CardPredicate.CardTypeEqualsChosenComponent -> false

            // Stack ability check — cast spells are not abilities
            CardPredicate.IsActivatedOrTriggeredAbility -> false
            CardPredicate.IsTriggeredAbility -> false
            CardPredicate.IsActivatedAbility -> false
            CardPredicate.IsLoyaltyAbility -> false

            // A cast-spell record has no battlefield permanent to inspect for activated abilities.
            CardPredicate.HasNonManaActivatedAbility -> false
            CardPredicate.HasActivatedAbility -> false
            CardPredicate.HasCycling -> false
            CardPredicate.HasKicker -> false
            CardPredicate.CouldProduceColorlessMana -> false

            is CardPredicate.TargetsMatching -> state != null && stackObject != null &&
                matchesTargets(state, state.projectedState, stackObject, predicate, context)
            is CardPredicate.TargetsPlayer -> state != null && stackObject != null &&
                matchesTargetsPlayer(state, state.projectedState, stackObject, predicate, context)
            is CardPredicate.WouldDestroy -> false

            // Ability-source predicate — a cast-spell record is not an ability and has no source
            // object to inspect.
            is CardPredicate.AbilitySourceMatches -> false

            // Composite predicates
            is CardPredicate.And -> predicate.predicates.all { matchesRecordPredicate(record, it, context, state, stackObject) }
            is CardPredicate.Or -> predicate.predicates.any { matchesRecordPredicate(record, it, context, state, stackObject) }
            is CardPredicate.Not ->
                !com.wingedsheep.engine.handlers.predicates.LiveBattlefieldPredicates.answerableOnlyLive(predicate.predicate) &&
                    !matchesRecordPredicate(record, predicate.predicate, context, state, stackObject)
        }
    }
}

private fun Set<String>.hasSubtype(type: String): Boolean =
    type in this || any { it.equals(type, ignoreCase = true) }

/**
 * Context for predicate evaluation, providing player references.
 */
data class PredicateContext(
    val controllerId: EntityId,
    val targetOpponentId: EntityId? = null,
    val targetPlayerId: EntityId? = null,
    val sourceId: EntityId? = null,
    /** Original source visit for resolution-time source/exclusion predicates. */
    val sourceBattlefieldTimestamp: Long? = null,
    val objectReferences: ObjectReferenceEnvironment = ObjectReferenceEnvironment(),
    /** Owner of the entity being evaluated (for graveyard targeting) */
    val ownerId: EntityId? = null,
    /**
     * The permanent whose static ability granted the resolving ability (the Equipment/Aura bearing
     * a `GrantActivatedAbility`/`GrantTriggeredAbility`). Lets a target filter resolve
     * [StatePredicate.IsGrantingPermanent] — e.g. "an artifact other than [this granting Equipment]"
     * (Dire Blunderbuss). Null for ungranted abilities.
     */
    val granterId: EntityId? = null,
    /** The entity that caused the trigger to fire (for SharesCreatureTypeWithTriggeringEntity) */
    val triggeringEntityId: EntityId? = null,
    /**
     * The player associated with the trigger (the damaged player for damage triggers, the player
     * whose event fired otherwise). Lets a target filter resolve
     * [EffectTarget.PlayerRef] of [Player.TriggeringPlayer] — e.g. "target creature **that player**
     * controls" on Fear of Burning Alive's "deals noncombat damage to an opponent" trigger.
     */
    val triggeringPlayerId: EntityId? = null,
    /**
     * The event context of the trigger whose targets are being chosen, so a target filter's dynamic
     * cap can read the event's own numbers at targeting time — Venerable Warsinger's "target creature
     * card with mana value X or less, where X is the amount of damage it dealt to that player"
     * (`manaValueAtMostDynamic(triggerDamageAmount())`). Resolution contexts carry it on
     * [resolution] instead; null outside trigger targeting.
     */
    val triggerContext: com.wingedsheep.engine.event.TriggerContext? = null,
    /**
     * The entity a continuous effect is being applied to during projection (e.g. the creature an
     * Aura is enchanting). Lets filters resolve [EffectTarget.AffectedEntity] — needed by
     * `AggregateBattlefield(filter = ...sharingCreatureTypeWith(AffectedEntity))` for Alpha Status.
     * Only set during projection-time evaluation; null otherwise.
     */
    val affectedEntityId: EntityId? = null,
    /** Named values chosen by the player during pipeline execution (e.g., creature type, color). */
    val chosenValues: Map<String, String> = emptyMap(),
    /** Named string lists stored by pipeline effects (e.g., chosen creature types). */
    val storedStringLists: Map<String, List<String>> = emptyMap(),
    /**
     * Named numbers stored by pipeline effects ([com.wingedsheep.engine.handlers.PipelineState.storedNumbers]).
     * Lets a target filter's dynamic cap read a value a reflexive trigger's action half stored when
     * the trigger's targets are chosen — Unleash the Inferno's "mana value less than or equal to that
     * amount of excess damage" (`manaValueAtMostDynamic(VariableReference("excess"))`).
     */
    val storedNumbers: Map<String, Int> = emptyMap(),
    /**
     * Named lists of subtype sets stored by pipeline effects — one `Set<String>` per
     * source entity. Populated by `GatherSubtypesEffect`. Used by
     * [CardPredicate.HasSubtypeInEachStoredGroup] to implement "shares a subtype with
     * each of" semantics.
     */
    val storedSubtypeGroups: Map<String, List<Set<String>>> = emptyMap(),
    /**
     * Named lists of entity ids stored by pipeline effects — e.g. the amassed Army under
     * [EffectTarget.AmassedArmy.STORAGE_KEY], or a cost-chosen entity under its `storeAs` key.
     * Lets a target/affected-entity filter resolve [EffectTarget.AmassedArmy] /
     * [EffectTarget.PipelineTarget] and compare against the stored entity's projected
     * characteristics ("power <= the amassed Army's power" — Grishnákh, Brash Instigator).
     * Threaded from `EffectContext.pipeline.storedCollections`; empty when no pipeline state exists.
     */
    val storedCollections: Map<String, List<EntityId>> = emptyMap(),
    /** Ordered targets chosen for the effect; used to resolve explicit EffectTarget references. */
    val targets: List<ChosenTarget> = emptyList(),
    /** Named targets bound via the DSL, mapped by name. */
    val namedTargets: Map<String, ChosenTarget> = emptyMap(),
    /**
     * The X chosen for the source spell/ability (cast-time selection or snapshot from
     * SpellOnStackComponent at resolution). Read by [CardPredicate.CompareNumericProperty] over
     * [DynamicAmount.XValue] — "mana value X or less", "power X".
     */
    val xValue: Int? = null,
    /**
     * The color chosen during the current effect's resolution (e.g. via `ChooseColorThen`).
     * Read by [CardPredicate.HasChosenColor] so filters can match "permanents of that color".
     */
    val chosenColor: Color? = null,
    /**
     * The recipient of the in-flight damage, when evaluating a damage replacement's source
     * filter. Read by [CardPredicate.SharesColorWithRecipient] so a source filter can be
     * relative to what's being damaged (Well-Laid Plans).
     */
    val recipientId: EntityId? = null,
    /** Source whose colors and control are being tested by a damage replacement. */
    val damageSourceId: EntityId? = null,
    /**
     * Last-known information for [sourceId] when the source has left the battlefield, threaded into
     * the [EffectContext] that [PredicateEvaluator.evaluateDynamicCap] reconstructs so a
     * source-relative [DynamicAmount] cap resolves against the characteristics the source last had
     * (CR 608.2h / 113.7a) instead of falling through to its base characteristics.
     *
     * A live source reads projection. Once its captured object identity has departed, the
     * snapshot wins even if the same card has returned as a new battlefield object.
     */
    val lastKnownSourceSnapshot: EntitySnapshot? = null,
    /**
     * The resolution context this predicate context was taken from ([fromEffectContext]), kept so
     * [toEffectContext] can hand a predicate's dynamic amount *everything* the resolution knows —
     * the pipeline's stored numbers, the sacrificed permanents, the trigger's damage amount — not
     * only the fields mirrored here. Null for a context built directly (targeting, projection).
     */
    val resolution: EffectContext? = null,
    /**
     * Set only for the resolution re-check of targets (CR 608.2b): the permanent the source
     * Aura/Equipment was attached to when the targets were chosen
     * ([com.wingedsheep.engine.state.components.stack.TargetsComponent.targetingAttachmentHost]).
     * A filter naming the source's host — "creature that's blocking equipped creature" — reads
     * this creature rather than wherever the attachment is now, so the target stays judged against
     * the creature it was chosen for (Plasma Caster's rulings).
     */
    val targetingAttachmentHost: EntityId? = null,
    /** In a cast trigger, “targets you” refers to the observer, even when the caster is an opponent. */
    val spellTargetObserverId: EntityId? = null,
    /** Grant eligibility uses the card before the graveyard cast keywords under consideration. */
    val checkingGraveyardGrant: Boolean = false,
) {
    fun forSpellTargets(): PredicateContext =
        if (spellTargetObserverId == null || spellTargetObserverId == controllerId) this
        else copy(controllerId = spellTargetObserverId, spellTargetObserverId = null)

    /**
     * The entity an enclosing `ForEachInGroup` is currently iterating over, carried in
     * [objectReferences]. Lets a filter inside such a loop talk about *that* creature — Tidal
     * Flats' "creatures you control blocking that creature" — where a source-relative predicate
     * would read the enchantment instead.
     */
    val iterationEntityId: EntityId?
        get() = objectReferences.iteration?.entityId

    /**
     * Resolve an [EffectTarget] reference to a concrete player [EntityId].
     *
     * Supports [EffectTarget.BoundVariable] (maps by target name), [EffectTarget.ContextTarget]
     * (maps by position in [targets]), and [EffectTarget.Controller]. Returns `null` when the
     * reference doesn't resolve to a player — filters that depend on a player target will then
     * match nothing, which is the safe default.
     */
    fun resolvePlayerTarget(target: EffectTarget): EntityId? {
        val chosen: ChosenTarget? = when (target) {
            is EffectTarget.BoundVariable -> namedTargets[target.name]
            is EffectTarget.ContextTarget -> targets.getOrNull(target.index)
            EffectTarget.Controller -> return controllerId
            // A player baked into a lasting effect when it was created — the player The Black
            // Gate chose, frozen into the "can't be blocked by creatures that player controls"
            // grant by GrantStaticAbilityExecutor. Only a player id resolves; anything else
            // matches no controller.
            is EffectTarget.SpecificEntity -> return target.entityId
            is EffectTarget.PlayerRef -> return when (target.player) {
                Player.You -> controllerId
                Player.TriggeringPlayer -> triggeringPlayerId
                Player.TargetPlayer, Player.TargetOpponent -> targetPlayerId
                else -> null
            }
            else -> null
        }
        return (chosen as? ChosenTarget.Player)?.playerId
    }

    /**
     * The resolution context this predicate context was taken from — the inverse of
     * [fromEffectContext]. Lets a predicate hand an entity reference or a dynamic amount to the
     * resolvers effects use instead of keeping its own copy of them. This context's own fields win
     * (a caller may have rebound the controller or the source); everything it doesn't mirror comes
     * from [resolution] when there is one, so a `manaValueAtMostDynamic(VariableReference(…))`
     * collection filter reads the pipeline's stored number exactly as the effect would.
     */
    fun toEffectContext(): EffectContext {
        val base = resolution ?: EffectContext(sourceId = sourceId, controllerId = controllerId)
        return base.copy(
            sourceId = sourceId,
            controllerId = controllerId,
            granterId = granterId,
            sourceBattlefieldTimestamp = sourceBattlefieldTimestamp,
            objectReferences = objectReferences,
            targets = targets,
            xValue = xValue,
            lastKnownSourceSnapshot = lastKnownSourceSnapshot,
            triggeringEntityId = triggeringEntityId,
            triggeringPlayerId = triggeringPlayerId,
            triggerContext = triggerContext ?: base.triggerContext,
            chosenColor = chosenColor,
            affectedEntityId = affectedEntityId,
            pipeline = base.pipeline.copy(
                storedCollections = storedCollections,
                namedTargets = namedTargets,
                chosenValues = chosenValues,
                storedStringLists = storedStringLists,
                storedSubtypeGroups = storedSubtypeGroups,
                storedNumbers = storedNumbers,
            ),
        )
    }

    companion object {
        /**
         * Create from EffectContext for compatibility.
         */
        fun fromEffectContext(context: EffectContext): PredicateContext {
            // "Target opponent" / "target player" predicates read the concretely chosen
            // player target — never a turn-order-derived opponent.
            val chosenPlayerTarget = context.targets.firstNotNullOfOrNull { target ->
                (target as? ChosenTarget.Player)?.playerId
            }
            return PredicateContext(
                controllerId = context.controllerId,
                targetOpponentId = chosenPlayerTarget,
                targetPlayerId = chosenPlayerTarget,
                sourceId = context.sourceId,
                sourceBattlefieldTimestamp = context.sourceBattlefieldTimestamp,
            objectReferences = context.objectReferences,
                granterId = context.granterId,
                triggeringEntityId = context.triggeringEntityId,
                triggeringPlayerId = context.triggeringPlayerId,
                affectedEntityId = context.affectedEntityId,
                chosenValues = context.pipeline.chosenValues,
                storedStringLists = context.pipeline.storedStringLists,
                storedSubtypeGroups = context.pipeline.storedSubtypeGroups,
                storedNumbers = context.pipeline.storedNumbers,
                storedCollections = context.pipeline.storedCollections,
                targets = context.targets,
                namedTargets = context.pipeline.namedTargets,
                xValue = context.xValue,
                chosenColor = context.chosenColor,
                lastKnownSourceSnapshot = context.lastKnownSourceSnapshot,
                resolution = context,
            )
        }
    }
}

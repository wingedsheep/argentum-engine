package com.wingedsheep.engine.state.permissions

import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * Add a permission to the game state's [GameState.mayPlayPermissions] list.
 */
fun GameState.addMayPlayPermission(permission: MayPlayPermission): GameState =
    copy(mayPlayPermissions = mayPlayPermissions + permission)

/**
 * Remove a permission by id. No-op if absent.
 */
fun GameState.removeMayPlayPermission(id: EntityId): GameState =
    copy(mayPlayPermissions = mayPlayPermissions.filterNot { it.id == id })

/**
 * Revoke every [MayPlayPermission.supersededBySameSource] permission granted by [sourceId].
 * Called when that source grants a new such permission (exiles another card), so only its
 * most-recently-exiled card stays playable — models "until you exile another card with this
 * permanent" (Superior Foes of Spider-Man). The superseded cards remain in exile; they simply
 * lose their play permission.
 */
fun GameState.revokeSupersededPermissionsFromSource(sourceId: EntityId): GameState =
    copy(
        mayPlayPermissions = mayPlayPermissions.filterNot {
            it.supersededBySameSource && it.sourceId == sourceId
        }
    )

/**
 * Drop [cardId] from every permission's `cardIds`. Used when a card moves to a zone where
 * the permission is no longer meaningful (e.g., on resolve), to keep the list compact.
 *
 * Multi-card permissions (e.g., Etali / Narset / Mind's Desire grant a single permission
 * spanning all exiled cards) MUST keep authorising the remaining cards after one of them
 * is cast. Removing the whole permission would silently revoke "any number of spells"
 * after the first cast.
 *
 * A permission with a live filter can pick up cards later, even if its initial pool is empty.
 */
fun GameState.removeMayPlayPermissionsForCard(cardId: EntityId): GameState =
    copy(
        mayPlayPermissions = mayPlayPermissions.mapNotNull { permission ->
            if (cardId !in permission.cardIds) permission
            else {
                val remaining = permission.cardIds - cardId
                if (remaining.isEmpty() && permission.includeMatchingExiledCards == null) null
                else permission.copy(cardIds = remaining)
            }
        }
    )

/**
 * Spend one play from a capped ([MayPlayPermission.playsRemaining]) permission [playerId] holds
 * over [cardId]: the card was just cast or played through it. A grant left with plays drops the
 * card that was played; one whose last play this was is revoked for the rest of its group too
 * ("cast a spell from among those cards" — one spell, not one each). Call only at a play site,
 * never when a card merely leaves exile.
 *
 * A play is made through **one** permission, so only one capped grant pays for it even when
 * several cover the card — two activations of Idol of Endurance's "you may cast a creature spell
 * from among cards exiled with this" are two casts, not one. The player would spend the grant
 * that costs them least: the one covering the fewest cards, then the oldest. A live exile pool counts as the
 * widest: it covers cards it doesn't list, including ones exiled later.
 *
 * When an ordinary, unconditional stored grant also covers the card, the play is attributed to
 * that one and the capped grant is left untouched. With live exile grants, [matchedExileGrants]
 * is the set of stored permissions that actually authorized this play before it moved. Otherwise
 * a conditional grant cannot shield a capped grant since its gate has not been checked.
 */
fun GameState.spendCappedMayPlayFor(
    cardId: EntityId,
    playerId: EntityId,
    castTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
    freeCast: Boolean = false,
    matchedExileGrants: Set<EntityId>? = null,
): GameState {
    // The same card may have an unlimited paid permission and a shared free cast. Only the
    // grant that supplies the chosen alternative cost is spent. Paying for it saves the waiver.
    fun applies(permission: MayPlayPermission) = permission.controllerId == playerId &&
        (if (matchedExileGrants == null) cardId in permission.cardIds else permission.id in matchedExileGrants)
    val useWaiver = freeCast && mayPlayPermissions.any { applies(it) && it.withoutPayingManaCost }
    fun covers(permission: MayPlayPermission) = applies(permission) && permission.withoutPayingManaCost == useWaiver
    fun capped(permission: MayPlayPermission) = permission.playsRemaining != null || permission.castTypeHistory != null
    if (mayPlayPermissions.none { capped(it) && covers(it) }) return this
    if (mayPlayPermissions.any { !capped(it) && (matchedExileGrants != null || it.condition == null) && covers(it) }) return this
    val spent = mayPlayPermissions
        .filter { capped(it) && covers(it) && (it.castTypeHistory == null || castTypes.isNotEmpty()) }
        .minWithOrNull(compareBy<MayPlayPermission>(
            { it.includeMatchingExiledCards != null }, { it.cardIds.size }, { it.timestamp }
        )) ?: return this
    val plays = spent.playsRemaining
    return copy(
        mayPlayPermissions = mayPlayPermissions.mapNotNull { permission ->
            when {
                permission !== spent -> permission
                plays != null && plays <= 1 -> null
                else -> permission.copy(
                    playsRemaining = plays?.minus(1),
                    cardIds = permission.cardIds - cardId,
                    castTypeHistory = permission.castTypeHistory?.plus(listOf(permission.nonlandTypes(castTypes))),
                )
            }
        }
    )
}

/**
 * The granter whose once-per-turn allowance ([MayPlayPermission.oncePerTurn]) playing [cardId]
 * spends, or null when the play spends none. Read against the state *before* the play, while the
 * card is still in exile and its grants can still be found.
 *
 * As with [spendCappedMayPlayFor], an unlimited grant covering the card wins: the player
 * chooses which permission they use, and burning the scarce one would never be their choice.
 * Unlike the stored grants there, every candidate here was already gate-checked by
 * [activeMayPlayFor], so a conditional unlimited grant shields the allowance too. A shield must
 * offer the same mana relaxation, though: when the once-per-turn grant carries an any-color/any-type
 * rider the cast may have leaned on, a rider-less unlimited grant couldn't have paid for it alone.
 */
fun GameState.oncePerTurnGranterToSpend(
    cardId: EntityId,
    playerId: EntityId,
    conditionEvaluator: ConditionEvaluator,
    cardRegistry: CardRegistry
): EntityId? {
    val active = activeMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry)
    val limited = active.firstOrNull { it.oncePerTurn } ?: return null
    fun relaxesMana(p: MayPlayPermission) = p.withAnyManaType || p.withAnyManaColor || p.spendAsAnyColor != null
    val shielded = active.any { !it.oncePerTurn && (!relaxesMana(limited) || relaxesMana(it)) }
    return if (shielded) null else limited.sourceId
}

/**
 * Find every active permission that authorizes [playerId] to play [cardId], with the gate
 * condition currently open. Multiple permissions can stack (e.g., a conditional grant and
 * an unconditional one); each read site picks how to combine them.
 *
 * Covers both permissions *stored* on the state (granted by a resolving effect) and permissions
 * *derived* from a [com.wingedsheep.sdk.scripting.MayPlayCardsFromExile] static ability on the
 * battlefield (Tinybones, Bauble Burglar) — see [StaticMayPlayGrants] for why the latter can't be
 * stored. Callers therefore need the [cardRegistry] to read the granting permanent's script.
 */
fun GameState.activeMayPlayFor(
    cardId: EntityId,
    playerId: EntityId,
    conditionEvaluator: ConditionEvaluator,
    cardRegistry: CardRegistry
): List<MayPlayPermission> = (
    mayPlayPermissions.filter { permission ->
        permission.controllerId == playerId && (cardId in permission.cardIds ||
            permission.matchesLiveExileCard(this, cardId, conditionEvaluator.predicates))
    } + StaticMayPlayGrants.forCard(this, cardId, playerId, cardRegistry, predicateEvaluator = conditionEvaluator.predicates)
    ).filter { permission -> permission.gateOpen(this, cardId, conditionEvaluator) }

/** A land and a spell draw from the same play budget. Read before the card leaves exile. */
internal fun GameState.matchingExileGrantsFor(
    cardId: EntityId,
    playerId: EntityId,
    predicates: PredicateEvaluator,
    authorizes: (MayPlayPermission) -> Boolean,
): Set<EntityId>? {
    if (mayPlayPermissions.none { it.controllerId == playerId && it.includeMatchingExiledCards != null }) return null
    return mayPlayPermissions.mapNotNullTo(mutableSetOf()) { grant ->
        grant.id.takeIf {
            grant.controllerId == playerId &&
                (cardId in grant.cardIds || grant.matchesLiveExileCard(this, cardId, predicates)) &&
                grant.gateOpen(this, cardId, predicates.conditions) && authorizes(grant)
        }
    }
}

/** Test the live part of a grant before the card moves and loses its exile characteristics. */
private fun MayPlayPermission.matchesLiveExileCard(
    state: GameState, cardId: EntityId, predicates: PredicateEvaluator,
): Boolean {
    val filter = includeMatchingExiledCards ?: return false
    return state.logicalZone(cardId)?.zoneType == Zone.EXILE && predicates.matches(
        state, state.projectedState, cardId, filter, PredicateContext(controllerId = controllerId, sourceId = sourceId),
    )
}

/**
 * The `entersTapped` riders a play of [cardId] through its may-play permissions is bound by, or
 * null when it is bound by none: some active permission authorizes the play, and every one that
 * does carries an [MayPlayPermission.entersTapped] filter. The rider belongs to the permission a
 * play goes through, so a rider-free permission covering the same card is the one the player plays
 * it with. [authorizes] narrows to the permissions that could authorize this particular play (a
 * land play skips `nonLandOnly` grants; a cast skips grants for another face or colour). Read while
 * the card is still in the zone it is played from; the filters are matched against the permanent
 * as it enters (see [matchesEntersTappedRiders]), so a modal DFC is judged by the face played.
 */
fun GameState.mayPlayEntersTappedRiders(
    cardId: EntityId,
    playerId: EntityId,
    conditionEvaluator: ConditionEvaluator,
    cardRegistry: CardRegistry,
    authorizes: (MayPlayPermission) -> Boolean,
): List<GameObjectFilter>? {
    val authorizing = activeMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry).filter(authorizes)
    if (authorizing.isEmpty()) return null
    return authorizing.map { it.entersTapped ?: return null }
}

/** True when the entering permanent [entityId] matches every rider filter, so it enters tapped. */
fun GameState.matchesEntersTappedRiders(
    entityId: EntityId,
    controllerId: EntityId,
    riders: List<GameObjectFilter>,
    predicates: PredicateEvaluator,
): Boolean {
    if (riders.isEmpty()) return false
    val context = PredicateContext(controllerId = controllerId)
    return riders.all { predicates.matches(this, projectedState, entityId, it, context) }
}

/**
 * True when at least one active permission authorizes [playerId] to play [cardId].
 */
fun GameState.hasMayPlayFor(
    cardId: EntityId,
    playerId: EntityId,
    conditionEvaluator: ConditionEvaluator,
    cardRegistry: CardRegistry
): Boolean = activeMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry).isNotEmpty()

/**
 * Re-evaluate the optional condition gate at the read site. Conditions on permissions
 * (Possibility Technician's "you control a Kavu") must be checked at every query, not
 * just at the moment the permission was created.
 *
 * Supported condition shapes: ambient state (`Exists`, `Compare`, life totals, hand sizes,
 * …) and anything keyed off [EffectContext.controllerId]. Source-referencing conditions
 * (`SourceHas*`, `SourceIs*`) work only when [MayPlayPermission.sourceId] is set; otherwise
 * the source falls back to [cardId] and source-keyed conditions misfire silently. If a card
 * needs a source-keyed gate, set `sourceId` on the permission at grant time.
 */
fun MayPlayPermission.gateOpen(
    state: GameState,
    cardId: EntityId,
    conditionEvaluator: ConditionEvaluator
): Boolean {
    // Match the cleanup deadline even across extra or skipped turns (CR 611.2a).
    if (onlyOnClosingTurn && (expiresAfterTurn == null || state.turnNumber < expiresAfterTurn ||
            !state.isActiveTurnFor(expiryControllerId ?: controllerId))) return false
    val condition = condition ?: return true
    // A source that left and came back is a new object (CR 400.7), not the one that granted this,
    // so the gate names its source by identity wherever the grant recorded one.
    val context = EffectContext(
        sourceId = sourceId ?: cardId,
        controllerId = controllerId,
        sourceReferenceLost = sourceObject?.let(state::isCurrentObject) == false,
        objectReferences = sourceObject?.let {
            ObjectReferenceEnvironment(captured = true, origin = it, source = it)
        } ?: ObjectReferenceEnvironment(),
    )
    return conditionEvaluator.evaluate(state, condition, context)
}

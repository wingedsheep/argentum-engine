package com.wingedsheep.engine.view

import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.mechanics.HandObjectRestrictions
import com.wingedsheep.engine.state.components.battlefield.liveStaticAbilities
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.faceDownDisplayName
import com.wingedsheep.engine.state.faceDownZone
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.playerWhoMayLookAtFaceDown
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.ForetoldComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.identity.MayLookAtInExileComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.state.components.player.isRevealedCompanion
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.permissions.hasMayPlayFor
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.LookAtFaceDownCreatures
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.engine.legalactions.utils.LibraryTopGrants
import com.wingedsheep.sdk.scripting.OpponentsPlayWithHandsRevealed
import com.wingedsheep.sdk.scripting.PlayersPlayWithHandsRevealed
import com.wingedsheep.sdk.scripting.PlayWithHandRevealed
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayersRevealTopOfLibrary
import com.wingedsheep.sdk.scripting.RevealTopOfLibrary
import com.wingedsheep.sdk.scripting.StaticAbility

/**
 * The engine's single source of truth for which card identities a player may see.
 *
 * This covers both identities in hidden zones and face-down objects in otherwise public zones.
 * Client state and decision masking, AI determinization, and Gym observations deliberately share
 * this service. Adding a reveal rule to one without the others would either leak information or
 * hide information a perspective is legally entitled to use. Consumers still own their
 * representations: knowing an identity does not prescribe a client card DTO, a Gym feature vector,
 * or opaque zone slots.
 */
class Visibility(
    private val cardRegistry: CardRegistry,
    private val debugMode: Boolean = false,
    private val conditionEvaluator: ConditionEvaluator
) {
    fun isZoneVisibleTo(
        state: GameState,
        zoneKey: ZoneKey,
        viewingPlayerId: EntityId,
        isSpectator: Boolean = false,
    ): Boolean = when (zoneKey.zoneType) {
        Zone.LIBRARY -> false
        // A symmetric reveal is public, so spectators receive it too.
        Zone.HAND -> debugMode || revealsAllHands(state) || playsWithHandRevealed(state, zoneKey.ownerId) || (!isSpectator && (
            zoneKey.ownerId == viewingPlayerId ||
                state.actorFor(zoneKey.ownerId) == viewingPlayerId ||
                zoneKey.ownerId in state.teammatesOf(viewingPlayerId) ||
                (zoneKey.ownerId != viewingPlayerId && revealsOpponentHandsTo(state, viewingPlayerId))
            ))
        Zone.SIDEBOARD -> debugMode || (!isSpectator && (
            zoneKey.ownerId == viewingPlayerId ||
                state.getEntity(zoneKey.ownerId)?.get<com.wingedsheep.engine.state.components.player.HotseatControlComponent>()?.controllerId == viewingPlayerId
            ))
        Zone.BATTLEFIELD,
        Zone.GRAVEYARD,
        Zone.STACK,
        Zone.EXILE,
        Zone.COMMAND,
        // Cards in the ante may be examined by any player at any time (CR 407.2).
        Zone.ANTE -> true
    }

    /**
     * Whether [viewingPlayerId] may know the identity of [entityId], which sits in [zoneType].
     *
     * Use this where the caller has an entity but no honest [ZoneKey] to pass: the stack is not
     * part of [GameState.zones] at all, and a battlefield key names the *controller*, not the
     * owner. Deriving the key here keeps those callers from inventing one — defaulting the owner
     * to the viewer reads as "my own zone", and is only ever harmless because the public zones
     * where it happens ignore the owner entirely.
     */
    fun isCardIdentityVisibleTo(
        state: GameState,
        zoneType: Zone,
        entityId: EntityId,
        viewingPlayerId: EntityId,
        isSpectator: Boolean = false,
    ): Boolean = isCardIdentityVisibleTo(
        state,
        // A dangling reference — a target whose object has already left — has no zone to key on.
        // The viewer's own key is the harmless choice: it can only make a public zone public.
        ZoneKey(zoneOwnerOf(state, entityId, zoneType) ?: viewingPlayerId, zoneType),
        entityId,
        viewingPlayerId,
        isSpectator,
    )

    /**
     * The name [viewingPlayerId] may read for [entityId], or null when it has no card name at all.
     *
     * This is the one place a card's name is rendered for a viewer: a face-down object on the
     * stack, the battlefield or in exile reads as its face-down label unless this viewer may look
     * under it, and every other card reads as itself. Text built for one viewer — a decision, a
     * prompt, a badge — goes through here instead of copying [CardComponent.name].
     *
     * A card in a hidden zone is deliberately *not* masked here. A decision that shows a library
     * or hand card is the effect showing it to its chooser (a search, a "look at the top N"), so
     * whether it may be named depends on who the decision is for, which the producer decides.
     */
    fun cardNameFor(
        state: GameState,
        entityId: EntityId,
        viewingPlayerId: EntityId,
        isSpectator: Boolean = false,
    ): String? {
        val name = state.getEntity(entityId)?.get<CardComponent>()?.name ?: return null
        return if (isCardIdentityHiddenFrom(state, entityId, viewingPlayerId, isSpectator)) {
            faceDownDisplayName(state, entityId)
        } else {
            name
        }
    }

    /**
     * Whether [entityId] is a face-down object whose identity [viewingPlayerId] may not see. The
     * predicate behind [cardNameFor], for consumers that mask more than the name (art, mana cost).
     */
    fun isCardIdentityHiddenFrom(
        state: GameState,
        entityId: EntityId,
        viewingPlayerId: EntityId,
        isSpectator: Boolean = false,
    ): Boolean {
        val zone = faceDownZone(state, entityId) ?: return false
        return !isCardIdentityVisibleTo(state, zone, entityId, viewingPlayerId, isSpectator)
    }

    /**
     * Whether a recipient can carry [entityId]'s identity through the transition from its cast
     * origin in [beforeCast] to the spell in [onStack].
     *
     * Looking only at the resulting stack object loses legitimate history: a card cast face down
     * from face-up exile was public immediately before it became a nameless spell. Conversely, an
     * individual [RevealedToComponent] on a card in an unordered hand does not prove which card
     * left that hand face down. Existing cast handling deliberately clears those stale per-card
     * hand reveals. Whole-hand visibility is different: while that effect remains active, the
     * viewer sees the card actually leave.
     *
     * Keeping this distinction here makes [Visibility] the authority for both point-in-time
     * identity and the one transition whose event presentation must retain it.
     */
    fun isCardIdentityVisibleThroughCast(
        beforeCast: GameState,
        onStack: GameState,
        castFromZone: Zone?,
        entityId: EntityId,
        viewingPlayerId: EntityId,
        isSpectator: Boolean = false,
    ): Boolean {
        val visibleOnStack = isCardIdentityVisibleTo(
            state = onStack,
            zoneType = Zone.STACK,
            entityId = entityId,
            viewingPlayerId = viewingPlayerId,
            isSpectator = isSpectator,
        )
        if (visibleOnStack) return true

        val origin = castFromZone ?: return false
        if (origin == Zone.HAND) {
            val ownerId = zoneOwnerOf(beforeCast, entityId, origin) ?: return false
            return isZoneVisibleTo(
                state = beforeCast,
                zoneKey = ZoneKey(ownerId, origin),
                viewingPlayerId = viewingPlayerId,
                isSpectator = isSpectator,
            )
        }

        return isCardIdentityVisibleTo(
            state = beforeCast,
            zoneType = origin,
            entityId = entityId,
            viewingPlayerId = viewingPlayerId,
            isSpectator = isSpectator,
        )
    }

    /**
     * Whether [viewingPlayerId] may know the identity of [entityId] in [zoneKey].
     *
     * A hidden zone is not all-or-nothing: [RevealedToComponent], a card played with revealed
     * ([HandObjectRestrictions]) and top-of-library effects can expose one card while the rest stays
     * hidden. Conversely, a public zone does not make the
     * identity under a face-down object public. This query combines those identity facts while
     * leaving ordered hidden-zone structure and consumer-specific presentation to the caller.
     */
    fun isCardIdentityVisibleTo(
        state: GameState,
        zoneKey: ZoneKey,
        entityId: EntityId,
        viewingPlayerId: EntityId,
        isSpectator: Boolean = false,
    ): Boolean {
        // A revealed companion waits outside the game, in its owner's otherwise private sideboard,
        // and stays revealed to everyone — spectators included (CR 103.2b, 702.139a).
        if (zoneKey.zoneType == Zone.SIDEBOARD && state.isRevealedCompanion(zoneKey.ownerId, entityId)) return true
        if (zoneKey.zoneType == Zone.LIBRARY && isUnknownInLibrary(state, zoneKey.ownerId, entityId)) return false
        if (isCardIdentityVisibleToBaseline(state, zoneKey, entityId, viewingPlayerId, isSpectator)) return true
        if (isSpectator || zoneKey.zoneType == Zone.SIDEBOARD) return false
        // Player control shares every in-game permission, including private library looks and
        // face-down exile access. Baseline calls avoid recursion for mutually controlled seats.
        return state.turnOrder.any { seat ->
            seat != viewingPlayerId && state.actorFor(seat) == viewingPlayerId &&
                isCardIdentityVisibleToBaseline(state, zoneKey, entityId, seat, false)
        }
    }

    /**
     * Whether [entityId] is an ordinary card below the top of [ownerId]'s library: shown to nobody and
     * not face down. No library is a visible zone, so no viewer knows it. Every view asks about every
     * library card, which makes this worth settling before anyone's permissions are looked up.
     */
    private fun isUnknownInLibrary(state: GameState, ownerId: EntityId, entityId: EntityId): Boolean {
        val container = state.getEntity(entityId) ?: return false
        return !container.has<RevealedToComponent>() && !container.has<FaceDownComponent>() &&
            state.getLibrary(ownerId).firstOrNull() != entityId
    }

    private fun isCardIdentityVisibleToBaseline(
        state: GameState,
        zoneKey: ZoneKey,
        entityId: EntityId,
        viewingPlayerId: EntityId,
        isSpectator: Boolean = false,
    ): Boolean {
        // Public-zone visibility does not reveal what is underneath a face-down object.
        if (faceDownDisplayName(state, entityId) != null) {
            if (debugMode) return true
            if (isSpectator) return false
            // CR 708.5: "At any time, you may look at a face-down spell you control on the stack or
            // a face-down permanent you control … You can't look at face-down cards in any other
            // zone." Exile therefore gets no controller baseline: a card put there by a plain
            // "exile face down" rider is hidden from its owner too. Only an effect that grants
            // access opens one, and every such effect names its grantee — see below.
            // Private state is projected to the connection currently acting for a seat as well as
            // to the seat itself, matching hand/sideboard visibility above. Spectator projection
            // has already returned false, so acting authority never leaks into the public view.
            val playerWhoMayLook = playerWhoMayLookAtFaceDown(state, entityId)
            if (zoneKey.zoneType != Zone.EXILE && playerWhoMayLook != null &&
                (playerWhoMayLook == viewingPlayerId ||
                    state.actorFor(playerWhoMayLook) == viewingPlayerId)
            ) return true
            if (isCardRevealedTo(state, entityId, viewingPlayerId)) return true
            if (zoneKey.zoneType == Zone.BATTLEFIELD &&
                hasLookAtFaceDownCreatures(state, viewingPlayerId)
            ) return true
            if (zoneKey.zoneType == Zone.EXILE &&
                grantsFaceDownExileAccessTo(state, entityId, viewingPlayerId)
            ) return true
            return false
        }

        if (isZoneVisibleTo(state, zoneKey, viewingPlayerId, isSpectator)) return true

        // A reveal cost shows just the objects in hand at payment, even to spectators. Cards
        // drawn later or returned after a zone change aren't part of that reveal.
        if (zoneKey.zoneType == Zone.HAND && state.stack.any { id ->
                state.getEntity(id)?.get<ActivatedAbilityOnStackComponent>()?.revealedHand?.any {
                    it.entityId == entityId && state.isCurrentObject(it)
                } == true
            }) return true

        // A spectator receives public reveals but never a player's private reveal memory.
        val isTopCard = zoneKey.zoneType == Zone.LIBRARY &&
            state.getLibrary(zoneKey.ownerId).firstOrNull() == entityId
        if (isTopCard && revealsTopOfLibraryPublicly(state, zoneKey.ownerId)) return true
        if (zoneKey.zoneType == Zone.HAND && HandObjectRestrictions.isPinnedRevealed(state, entityId)) return true
        if (isSpectator) return false

        if (isCardRevealedTo(state, entityId, viewingPlayerId)) return true
        return isTopCard && hasLookAtTopOfLibrary(state, viewingPlayerId, zoneKey.ownerId)
    }

    /**
     * Whether an effect entitles [viewingPlayerId] to look under face-down [entityId] in exile.
     *
     * CR 708.5 grants nothing here, so this is the whole permission, and each granting effect
     * names the player it grants to:
     *
     * - **Foretell** (CR 702.143a) — "That player may look at that card as long as it remains in
     *   exile." The engine stamps [FaceDownComponent] on a foretold card purely to mask it from
     *   *opponents*, so reading [ForetoldComponent] is what keeps the foreteller's own view.
     * - **May-play grants** — Gonti's "you may look at that card for as long as it remains
     *   exiled", and the filter-defined grants [hasMayPlayFor] derives. Keyed on the same check
     *   that drives castability, so a card the viewer may cast is never one they cannot see.
     * - **Looked at, then exiled face down** — a player the exiling effect told to look at the card
     *   keeps that look (CR 406.3), stamped as [MayLookAtInExileComponent] too. Any older knowledge
     *   of the card ended when it was exiled.
     * - **A bare look grant** — [MayLookAtInExileComponent], stamped by an effect whose text
     *   grants the look and nothing else (Jacob Hauken, Inspector: "exile a card from your hand
     *   face down. You may look at that card for as long as it remains exiled", with no permission
     *   to play it until the card transforms). Kept separate from the may-play check above
     *   precisely because seeing and playing are different grants.
     *
     * - **A linked-exile look static** — [com.wingedsheep.sdk.scripting.MayLookAtLinkedExile]
     *   (Bane Alley Broker: "You may look at cards exiled with this creature"). Read off the
     *   permanent rather than stamped on the card, so the current controller of that permanent may look;
     *   [com.wingedsheep.engine.mechanics.sba.permanent.LinkedExileLookLatchCheck] keeps
     *   the look for a player who loses control (Broker ruling: once allowed to look at a face-down
     *   exiled card, you may keep looking for as long as it stays exiled).
     *
     * A card exiled face down by a plain rider grants none of these, and stays hidden from
     * everyone.
     */
    private fun grantsFaceDownExileAccessTo(
        state: GameState,
        entityId: EntityId,
        viewingPlayerId: EntityId,
    ): Boolean {
        val container = state.getEntity(entityId)
        if (container?.get<ForetoldComponent>()?.controllerId == viewingPlayerId) return true
        if (container?.get<MayLookAtInExileComponent>()?.mayLook(viewingPlayerId) == true) return true
        if (entityId in LinkedExileLook.cardsVisibleTo(state, viewingPlayerId, cardRegistry)) return true
        return state.hasMayPlayFor(entityId, viewingPlayerId, conditionEvaluator, cardRegistry)
    }

    /**
     * Which player's [ZoneKey] holds [entityId] while it is in [zoneType].
     *
     * The battlefield is keyed by controller and the stack — which lives outside
     * [GameState.zones] — by caster. Every other zone is keyed by owner: CR 401.1 and 402.1 give
     * each player their own library and hand, and a card can only ever be in its owner's.
     */
    private fun zoneOwnerOf(state: GameState, entityId: EntityId, zoneType: Zone): EntityId? {
        val container = state.getEntity(entityId) ?: return null
        val keyedByController = when (zoneType) {
            Zone.BATTLEFIELD -> state.projectedState.getController(entityId)
                ?: container.get<ControllerComponent>()?.playerId
            Zone.STACK -> container.get<SpellOnStackComponent>()?.casterId
            else -> null
        }
        return keyedByController
            ?: container.get<CardComponent>()?.ownerId
            ?: container.get<OwnerComponent>()?.playerId
    }

    // The ingredients below are deliberately private. This class exists because four subsystems
    // each grew their own answer to "may this perspective know this identity?"; handing those
    // ingredients back out is how a fifth local approximation gets built. Consumers ask
    // [isCardIdentityVisibleTo] or [isZoneVisibleTo] and encode the answer however they like.

    private fun isCardRevealedTo(
        state: GameState,
        entityId: EntityId,
        viewingPlayerId: EntityId,
    ): Boolean = state.getEntity(entityId)
        ?.get<RevealedToComponent>()
        ?.isRevealedTo(viewingPlayerId) == true

    private fun hasLookAtFaceDownCreatures(state: GameState, playerId: EntityId): Boolean =
        hasActiveStaticAbility(state, playerId) { it is LookAtFaceDownCreatures }

    /**
     * Whether the top card of [playerId]'s library is face up to everyone. Two shapes reach this:
     * a self-scoped static that [playerId] themselves controls — [PlayFromTopOfLibrary] (Future
     * Sight) or [RevealTopOfLibrary] (Goblin Spy) — or a symmetric
     * [PlayersRevealTopOfLibrary] (Wizened Snitches) controlled by *any* player, which opens every
     * library including the libraries of players who control nothing.
     */
    internal fun revealsTopOfLibraryPublicly(state: GameState, playerId: EntityId): Boolean =
        hasActiveStaticAbility(state, playerId) {
            it is PlayFromTopOfLibrary || it is RevealTopOfLibrary
        } ||
            state.turnOrder.any { controllerId ->
                hasActiveStaticAbility(state, controllerId) { it is PlayersRevealTopOfLibrary }
            }

    /**
     * Whether [playerId] may look at the top card of [libraryOwnerId]'s library: a
     * [LookAtTopOfLibrary] they hold that names that library — their own (Lens of Clarity), or
     * another player's under a granted copy (Xanathar, Guild Kingpin).
     */
    private fun hasLookAtTopOfLibrary(state: GameState, playerId: EntityId, libraryOwnerId: EntityId): Boolean =
        hasActiveStaticAbility(state, playerId) {
            it is LookAtTopOfLibrary && LibraryTopGrants.libraryOwnerId(it.libraryOwner, playerId) == libraryOwnerId
        }

    private fun revealsOpponentHandsTo(state: GameState, playerId: EntityId): Boolean =
        hasActiveStaticAbility(state, playerId) { it is OpponentsPlayWithHandsRevealed }

    /**
     * Whether [handOwnerId] plays with their own hand revealed to everyone — a
     * [PlayWithHandRevealed] they hold, printed on a permanent they control or granted onto them
     * for a duration (Sen Triplets' "that player … plays with their hand revealed").
     */
    private fun playsWithHandRevealed(state: GameState, handOwnerId: EntityId): Boolean =
        hasActiveStaticAbility(state, handOwnerId) { it is PlayWithHandRevealed }

    /**
     * Whether every hand is face up to everyone: *any* player controls a symmetric
     * [PlayersPlayWithHandsRevealed] (Revelation), which opens every player's hand, including the
     * hands of players who control nothing.
     */
    private fun revealsAllHands(state: GameState): Boolean =
        state.turnOrder.any { controllerId ->
            hasActiveStaticAbility(state, controllerId) { it is PlayersPlayWithHandsRevealed }
        }

    private fun hasActiveStaticAbility(
        state: GameState,
        playerId: EntityId,
        predicate: (StaticAbility) -> Boolean,
    ): Boolean {
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
            if (cardDef.liveStaticAbilities(state, entityId).any { ability ->
                    isActive(state, ability, entityId, playerId, predicate)
                }
            ) return true
        }
        // Also scan durationally granted statics (e.g. Gwenom, Remorseless grants LookAtTopOfLibrary
        // to itself on attack until end of turn). These live in `grantedStaticAbilities` anchored to
        // the granting permanent, never in `cardDef.script.staticAbilities`. Mirrors the printed-or-
        // granted scan the cast-legality path already uses (CastPermissionUtils.playFromTopAlternativeCost),
        // so visibility and castability stay in lockstep — otherwise the top card is castable but the
        // controller never sees it, so there is nothing to play.
        for (grant in state.projectedState.liveStaticGrants) {
            // The same holder the cast-legality scan reads (LibraryTopGrants.holderOf), so
            // visibility and castability stay in lockstep — including a grant anchored to the
            // player themself (Xanathar, Guild Kingpin's turn-long peek).
            if (LibraryTopGrants.holderOf(state, grant) != playerId) continue
            if (isActive(state, grant.ability, grant.entityId, playerId, predicate)) return true
        }
        return false
    }

    /** Whether [ability] is one [predicate] is after and its condition holds, asked in that order: most are not. */
    private inline fun isActive(
        state: GameState,
        ability: StaticAbility,
        sourceId: EntityId,
        controllerId: EntityId,
        predicate: (StaticAbility) -> Boolean,
    ): Boolean = predicate((ability as? ConditionalStaticAbility)?.ability ?: ability) &&
        activeStaticAbility(state, ability, sourceId, controllerId) != null

    fun activeStaticAbility(
        state: GameState,
        ability: StaticAbility,
        sourceId: EntityId,
        controllerId: EntityId,
    ): StaticAbility? = when (ability) {
        is ConditionalStaticAbility -> {
            val context = EffectContext(sourceId = sourceId, controllerId = controllerId)
            if (conditionEvaluator.evaluate(state, ability.condition, context)) ability.ability else null
        }
        else -> ability
    }
}

package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.mechanics.GraveyardPlay
import com.wingedsheep.engine.mechanics.withCastingCostsOf
import com.wingedsheep.engine.state.permissions.oncePerTurnGranterToSpend
import com.wingedsheep.engine.state.components.battlefield.controlledActiveStaticAbilities
import com.wingedsheep.engine.state.components.battlefield.liveStaticAbilities
import com.wingedsheep.engine.legalactions.utils.LibraryTopGrants
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GraveyardCastRiderSelection
import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.mechanics.BeamMeUp
import com.wingedsheep.engine.mechanics.BestowCasts
import com.wingedsheep.engine.mechanics.DisturbCasts
import com.wingedsheep.engine.mechanics.FaceDownSpell
import com.wingedsheep.engine.mechanics.FlashTypeGrants
import com.wingedsheep.engine.mechanics.FlashbackGrants
import com.wingedsheep.engine.mechanics.EscapeCasts
import com.wingedsheep.engine.mechanics.HarmonizeGrants
import com.wingedsheep.engine.mechanics.ModalDfcCasts
import com.wingedsheep.engine.mechanics.WarpGrants
import com.wingedsheep.engine.mechanics.SneakWindow
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CastFromTopOfLibraryUsesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.GraveyardPlayPermissionUsedComponent
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.components.battlefield.MayCastFromGraveyardUsedThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.state.permissions.activeMayPlayFor
import com.wingedsheep.engine.state.permissions.hasMayPlayFor
import com.wingedsheep.engine.state.permissions.mayPlayEntersTappedRiders
import com.wingedsheep.engine.state.components.player.MayCastCreaturesFromGraveyardWithForageComponent
import com.wingedsheep.engine.state.components.player.ProwlDamageTypesThisTurnComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.CastThisWayExile
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.engine.state.components.identity.emblemStaticAbilitiesOf
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition

/**
 * Resolves where a card can be cast from and what permissions apply.
 *
 * Handles the complex logic of determining whether a card can be cast from
 * non-hand zones (library top, exile, graveyard) based on static abilities
 * and components on the game state.
 */
class CastZoneResolver(
    private val cardRegistry: CardRegistry,
    private val conditionEvaluator: ConditionEvaluator,
    private val legality: LegalityKernel
) {
    private val predicateEvaluator = conditionEvaluator.predicates

    /**
     * Check if a card is on top of the player's library and the player controls
     * a permanent with PlayFromTopOfLibrary (e.g., Future Sight) or
     * CastSpellTypesFromTopOfLibrary (e.g., Precognition Field).
     */
    fun isOnTopOfLibraryWithPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val library = state.getLibrary(playerId)
        if (library.isEmpty() || library.first() != cardId) {
            // Another player's top card, under a permission scoped to their library (Xanathar,
            // Guild Kingpin's "you may play the top card of their library").
            return topOfLibraryAlternativeGrant(state, playerId, cardId) != null
        }
        if (hasPlayFromTopOfLibrary(state, playerId)) return true
        return hasCastFromTopOfLibraryPermission(state, playerId, cardId)
    }

    /**
     * The route [action] casts its card by from outside the caster's hand (CR 601.2a), or null when
     * nothing lets it. The routes are tried in a fixed order, so a card two of them could authorize is
     * attributed to the first. A permission has to cover the spell that is cast, which face down is
     * a 2/2 creature whatever the card is (CR 708.4).
     */
    internal fun routeOutsideHand(announced: GameState, action: CastSpell): CastSourceRoute? {
        val state = FaceDownSpell.asCast(announced, action)
        val playerId = action.playerId
        val cardId = action.cardId
        val card = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        return when {
            isOnTopOfLibraryWithPermission(state, playerId, cardId) -> CastSourceRoute.TOP_OF_LIBRARY
            state.turnOrder.any { cardId in state.getGraveyard(it) } -> graveyardCastRoute(state, action, card)
            isInExileWithPlayPermission(state, playerId, cardId) -> CastSourceRoute.EXILE_PERMISSION
            hasMayCastSelfFromZonePermission(state, playerId, cardId, action) -> CastSourceRoute.SELF_ZONE_PERMISSION
            hasCommanderCastPermission(state, playerId, cardId) -> CastSourceRoute.COMMANDER
            else -> null
        }
    }

    /**
     * Whether the effect letting [playerId] cast [cardId] says what is paid for it: nothing, or a
     * fixed cost. Morph and disguise are alternative costs too, and a spell takes only one
     * (CR 118.9a), so such a card can't be cast face down for {3}.
     */
    internal fun castOnlyForAnotherCost(state: GameState, playerId: EntityId, cardId: EntityId): Boolean {
        if (topOfLibraryAlternativeGrant(state, playerId, cardId)?.withoutPayingManaCost == true) return true
        if (findLinkedExileGranter(state, playerId, cardId)?.withoutPayingManaCost == true) return true
        return hasOwnFreeCastPermission(state, playerId, cardId) ||
            state.getEntity(cardId)?.get<PlayWithFixedAlternativeManaCostComponent>()?.appliesTo(state, playerId) == true &&
            state.hasMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry)
    }

    /** Whether [action] goes through an effect that has the card cast face down (Illusionary Mask). */
    internal fun toldToCastFaceDown(state: GameState, action: CastSpell): Boolean = state.mayPlayPermissions.any {
        it.castFaceDown && it.controllerId == action.playerId && action.cardId in it.cardIds
    }

    /**
     * Whether the may-play permissions on the card, if it has any, cover casting it face down: a
     * colorless creature spell, not the card's other face, and not only for free.
     */
    internal fun mayPlayCoversFaceDown(state: GameState, action: CastSpell, cardDef: CardDefinition): Boolean {
        val permissions = state.activeMayPlayFor(action.cardId, action.playerId, conditionEvaluator, cardRegistry)
        if (permissions.isEmpty()) return true
        val colors = state.projectedState.spellColors(action.playerId, emptySet(), action.cardId)
        return permissions.any { !it.withoutPayingManaCost } && permissions.any { it.authorizesFace(null, cardDef) } &&
            permissions.any { it.authorizesSpell(colors, setOf(CardType.CREATURE)) }
    }

    /**
     * Check if a card is in a non-hand "other" zone and has an active `MayPlayPermission`
     * granting the player permission to play it.
     *
     * Covers exile / graveyard / library / sideboard:
     * - Exile + graveyard: free-cast grants like Etali, Mind's Desire, Malcolm.
     * - Library: cards revealed by an effect like Sunbird's Invocation, where the oracle
     *   text leaves the cards in the library while permitting a free cast directly from
     *   among the revealed pile. CR semantics treat reveal-then-cast as casting from the
     *   library; the MayPlayPermission gates which specific cards qualify.
     * - Sideboard: "you may play a card you own from outside the game this turn" (Wish) grants
     *   the player's own sideboard cards, capped at one play.
     *
     * Checks all players' exile/graveyard zones because cards like Villainous Wealth
     * exile from an opponent's library (cards remain in their owner's zone but are
     * castable by the spell's controller). Library coverage is restricted to the
     * controller's own library — there's no current effect that grants free cast from
     * an opponent's library while it stays there.
     *
     * Also checks for permanents with `GrantMayCastFromLinkedExile` static ability
     * (e.g., Rona, Disciple of Gix) that link exiled cards via `LinkedExileComponent`.
     */
    fun isInExileWithPlayPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val inOtherZone = state.turnOrder.any { pid ->
            cardId in state.getZone(ZoneKey(pid, Zone.EXILE)) ||
                cardId in state.getZone(ZoneKey(pid, Zone.GRAVEYARD))
        } || cardId in state.getZone(ZoneKey(playerId, Zone.LIBRARY)) ||
            // "You may play a card you own from outside the game this turn" (Wish): the player's
            // own sideboard (CR 400.11a), under a stored per-card permission.
            cardId in state.getZone(ZoneKey(playerId, Zone.SIDEBOARD))
        if (!inOtherZone) return false

        // Check direct MayPlayPermission. When the grant carries a runtime condition
        // (Possibility Technician's "if you control a Kavu"), fall through to linked-exile
        // granters when the gate is closed — those are independent permission sources and
        // may still apply.
        if (state.hasMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry)) return true

        // Check for GrantMayCastFromLinkedExile static abilities on battlefield permanents
        return hasLinkedExileCastPermission(state, playerId, cardId)
    }

    /**
     * True iff the card is in [playerId]'s command zone with `CommanderComponent` whose owner is
     * [playerId] (CR 903.8 — only the commander's owner can cast it from the command zone).
     */
    fun hasCommanderCastPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
    ): Boolean {
        val commandZone = ZoneKey(playerId, Zone.COMMAND)
        if (cardId !in state.getZone(commandZone)) return false
        val container = state.getEntity(cardId) ?: return false
        val commanderComponent = container.get<CommanderComponent>() ?: return false
        return commanderComponent.ownerId == playerId
    }

    /**
     * Check if a card has an intrinsic MayCastSelfFromZones static ability
     * that permits casting from its current zone (e.g., Squee, the Immortal).
     * [action] is the cast being made; without one, only unrestricted permissions count.
     */
    fun hasMayCastSelfFromZonePermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        action: CastSpell? = null
    ): Boolean = findMayCastSelfFromZoneAbility(state, playerId, cardId, action) != null

    /**
     * Locate the [MayCastSelfFromZones] ability (if any) that currently permits casting [cardId]
     * from its present zone for [playerId] — honoring the zone match and optional [Condition] gate.
     * Callers that need the ability's [MayCastSelfFromZones.additionalCost] (e.g. Alien Symbiosis'
     * "by discarding a card") use this overload; [hasMayCastSelfFromZonePermission] is the boolean
     * convenience wrapper.
     */
    fun findMayCastSelfFromZoneAbility(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        action: CastSpell? = null
    ): MayCastSelfFromZones? {
        // Only the unmarked offer uses this permission and pays its tax. A chosen
        // graveyard grant or per-type allowance carries the cast on its own terms.
        if (action != null && (action.graveyardCastRider != null || action.graveyardLifeCost != 0)) return null
        val container = state.getEntity(cardId) ?: return null
        // A card exiled face down has no characteristics (CR 406.3a): its own cast permission is
        // gone with them, whatever the hidden card says — mirrors the enumerator gate.
        if (container.has<FaceDownComponent>()) return null
        val cardComponent = container.get<CardComponent>() ?: return null
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return null

        // A permission applies if the card is currently in one of its named zones for this player
        // AND its optional condition (e.g. Undead Sprinter's "a non-Zombie creature died this turn")
        // holds — mirroring the enumerator gate so the authorization can't outlive the permission.
        return com.wingedsheep.engine.mechanics.StickerGrants
            .castingPermissions(state, cardId, cardDef)
            .firstOrNull { ability ->
                val inNamedZone = ability.zones.any { zone ->
                    if (zone == Zone.GRAVEYARD) GraveyardPlay.contains(state, playerId, cardId)
                    else cardId in state.getZone(ZoneKey(playerId, zone))
                }
                // A whileSearching permission exists only inside a search (LibrarySearchCasts).
                !ability.whileSearching && inNamedZone && castsUsing(action, ability.castUsing) &&
                    // A permission priced as an alternative cost carries only a cast that announces
                    // it, so a plain cast from the same zone can still go through another permission
                    // (Muldrotha) at the printed cost — and never one announcing a different
                    // alternative cost (only one alternative cost per spell).
                    (ability.alternativeManaCost == null || announcesSelfZoneCost(action)) &&
                    (ability.condition == null ||
                    conditionEvaluator.evaluate(
                        state,
                        ability.condition!!,
                        EffectContext(sourceId = cardId, controllerId = playerId)
                    ))
            }
    }

    private fun announcesSelfZoneCost(action: CastSpell?): Boolean =
        action != null && action.useAlternativeCost && action.altAllows(AlternativeCostType.SELF_ZONE)

    /**
     * Whether [action] casts the card using the [keyword] casting ability a
     * `MayCastSelfFromZones.castUsing` restricts its permission to. Fails closed: a keyword this
     * engine can't cast with authorizes nothing, and with no action only unrestricted permissions
     * apply.
     */
    private fun castsUsing(action: CastSpell?, keyword: Keyword?): Boolean = when (keyword) {
        null -> true
        Keyword.BESTOW -> action != null && BestowCasts.selected(action)
        Keyword.BLITZ -> action != null && action.useAlternativeCost &&
            action.alternativeCostType == AlternativeCostType.BLITZ
        Keyword.MUTATE -> action != null && com.wingedsheep.engine.mechanics.MutateCasts.selected(action)
        else -> false
    }

    /**
     * The `entersTapped` riders of the may-play permissions this cast goes through (see
     * [mayPlayEntersTappedRiders]) — Kaldring, the Rimestaff's "if you do, it enters tapped" — or
     * empty when it owes none. Only grants that authorize this face and its colours count. A card in
     * hand is cast from hand, never through a grant on it, and a card the player casts by a
     * graveyard route of its own (flashback, escape, Muldrotha, …) never uses the grant either.
     * Read before the cast moves the card.
     */
    fun castEntersTappedRiders(
        state: GameState,
        action: CastSpell,
        cardComponent: CardComponent
    ): List<GameObjectFilter> {
        val playerId = action.playerId
        val cardId = action.cardId
        if (cardId in state.getHand(playerId)) return emptyList()
        if (castGoesThroughOwnRoute(state, action, cardComponent)) return emptyList()
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
        val modalBack = action.useAlternativeCost && action.altAllows(AlternativeCostType.MODAL_BACK_FACE)
        val castColors = state.projectedState.spellColors(
            playerId,
            (if (modalBack) cardDef?.backFace?.colors else null)
                ?: action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.manaCost?.colors }
                ?: cardDef?.colors
                ?: cardComponent.manaCost.colors,
            cardId,
        )
        val castTypes = ((if (modalBack) cardDef?.backFace?.typeLine else null)
            ?: action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.typeLine }
            ?: cardDef?.typeLine
            ?: cardComponent.typeLine).cardTypes
        return state.mayPlayEntersTappedRiders(cardId, playerId, conditionEvaluator, cardRegistry) {
            (if (modalBack) it.authorizesModalBack else it.authorizesFace(action.faceIndex, cardDef)) &&
                it.authorizesSpell(castColors, castTypes)
        } ?: emptyList()
    }

    /**
     * Pick a single permission before payment. The cost, entry rider and allowance all follow
     * that choice. Explicit offers stay distinct even if a creature can also cast itself.
     * With no choice supplied, prefer an intrinsic permission over a per-type allowance and
     * require forage only if no other permission covers the cast.
     */
    internal fun graveyardCastRoute(
        state: GameState, action: CastSpell, card: CardComponent,
    ): CastSourceRoute? {
        val playerId = action.playerId
        val cardId = action.cardId
        if (state.turnOrder.none { cardId in state.getGraveyard(it) }) return null
        val selection = action.graveyardCastRider
        if (action.useAlternativeCost) {
            fun announced(type: AlternativeCostType) = action.altAllows(type)
            val keyword = when {
                announced(AlternativeCostType.FLASHBACK) && hasFlashbackPermission(state, playerId, cardId) -> CastSourceRoute.FLASHBACK
                action.alternativeCostType == AlternativeCostType.BEAM_ME_UP &&
                    BeamMeUp.selected(state, action, cardRegistry, predicateEvaluator) != null -> CastSourceRoute.BEAM_ME_UP
                announced(AlternativeCostType.HARMONIZE) && hasHarmonizePermission(state, playerId, cardId) -> CastSourceRoute.HARMONIZE
                announced(AlternativeCostType.MAYHEM) && hasMayhemPermission(state, playerId, cardId) -> CastSourceRoute.MAYHEM
                announced(AlternativeCostType.ESCAPE) && hasEscapePermission(state, playerId, cardId) -> CastSourceRoute.ESCAPE
                announced(AlternativeCostType.WARP) && hasWarpPermission(state, playerId, cardId) -> CastSourceRoute.WARP_FROM_GRAVEYARD
                announced(AlternativeCostType.DISTURB) && disturbCastFace(state, playerId, cardId) != null -> CastSourceRoute.DISTURB
                announced(AlternativeCostType.SNEAK) && card.typeLine.isCreature && GraveyardPlay.contains(state, playerId, cardId) &&
                    SneakWindow.graveyardSneakGrantCost(state, playerId, cardRegistry, cardId) != null -> CastSourceRoute.GRAVEYARD_SNEAK
                else -> null
            }
            if (keyword != null) return keyword.takeIf { selection == null }
        }

        fun forage() = CastSourceRoute.FORAGE_FROM_GRAVEYARD.takeIf {
            hasMayCastCreaturesFromGraveyardWithForage(state, playerId, cardId, card)
        }
        fun grant() = CastSourceRoute.GRAVEYARD_PERMISSION.takeIf {
            selectedGraveyardGrant(state, action, card) != null
        }
        selection?.oncePerTurnPlaySource?.let { source ->
            return CastSourceRoute.EXILE_PERMISSION.takeIf {
                selection == GraveyardCastRiderSelection(oncePerTurnPlaySource = source) &&
                    state.oncePerTurnGranterToSpend(cardId, playerId, conditionEvaluator, cardRegistry) == source
            }
        }
        if (selection?.forage == true) return forage()?.takeIf { selection.permanentType == null }
        selection?.permanentType?.let { type ->
            return CastSourceRoute.PERMANENT_FROM_GRAVEYARD.takeIf {
                type.isPermanent && type in card.typeLine.cardTypes && state.isActiveTurnFor(playerId) &&
                    GraveyardPlay.contains(state, playerId, cardId) &&
                    GraveyardPlay.permissionSource(state, playerId, type.name, cardRegistry) != null
            }
        }
        if (selection != null || action.graveyardLifeCost != 0) return grant()
        if (hasMayCastSelfFromZonePermission(state, playerId, cardId, action)) return CastSourceRoute.SELF_ZONE_PERMISSION
        if (com.wingedsheep.engine.mechanics.AftermathCasts.graveyardCastFace(
                state, playerId, cardRegistry.getCard(card.cardDefinitionId), action
            ) != null) return CastSourceRoute.AFTERMATH
        // For an unspecified cast, use a free play (e.g. a card milled with permission)
        // before a per-type allowance, and save a shared once-per-turn play for last.
        val perType = hasMayPlayPermanentFromGraveyardPermission(state, playerId, cardId, card)
        if (isInExileWithPlayPermission(state, playerId, cardId)) {
            if (freeGraveyardGrantCovers(state, playerId, cardId, land = false)) grant()?.let { return it }
            if (!perType || state.oncePerTurnGranterToSpend(cardId, playerId, conditionEvaluator, cardRegistry) == null) {
                return CastSourceRoute.EXILE_PERMISSION
            }
        }
        if (perType) return CastSourceRoute.PERMANENT_FROM_GRAVEYARD
        return grant() ?: forage()
    }

    /** The announced life payment must match the grant, including when a client omits it. */
    fun selectedGraveyardGrant(state: GameState, action: CastSpell, card: CardComponent): MayCastFromGraveyard? =
        findMayCastFromGraveyardGrant(state, action.playerId, action.cardId, card, action.graveyardCastRider, action.graveyardLifeCost)

    /** Only casts using a may-play permission take its riders and spend its allowance. */
    private fun castGoesThroughOwnRoute(state: GameState, action: CastSpell, cardComponent: CardComponent): Boolean =
        if (state.turnOrder.any { action.cardId in state.getGraveyard(it) }) {
            graveyardCastRoute(state, action, cardComponent) != CastSourceRoute.EXILE_PERMISSION
        } else hasMayCastSelfFromZonePermission(state, action.playerId, action.cardId, action)

    /**
     * Check if a permanent spell can be cast from the graveyard via a MayPlayPermanentsFromGraveyard
     * static ability (e.g., Muldrotha, the Gravetide).
     */
    fun hasMayPlayPermanentFromGraveyardPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        cardComponent: CardComponent
    ): Boolean {
        if (!GraveyardPlay.contains(state, playerId, cardId)) return false

        // Card must be a permanent type (not instant/sorcery)
        if (!cardComponent.typeLine.isPermanent) return false

        // Only works on controller's turn
        if (!state.isActiveTurnFor(playerId)) return false

        // Find a Muldrotha-like permanent with available permission for any of this card's types
        val permanentTypes = cardComponent.typeLine.cardTypes.filter { it.isPermanent }
        for (typeName in permanentTypes.map { it.name }) {
            if (GraveyardPlay.permissionSource(state, playerId, typeName, cardRegistry) != null) {
                return true
            }
        }
        return false
    }

    /**
     * Check if a card can be cast from the graveyard via a [MayCastFromGraveyard] static
     * ability (e.g., Festival of Embers' life-cost casting, or Yawgmoth's Agenda's free
     * "cast spells from your graveyard"). Matches the granting permanent's spell filter and
     * its optional during-your-turn restriction. The optional life cost is paid separately
     * (carried on the action's `graveyardLifeCost`), so it is not checked here.
     */
    fun hasMayCastFromGraveyardPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        cardComponent: CardComponent
    ): Boolean = findMayCastFromGraveyardGrant(state, playerId, cardId, cardComponent) != null

    /**
     * Every [MayCastFromGraveyard] grant (printed or durationally granted) that authorizes casting
     * [cardId] from [playerId]'s graveyard right now. Empty if none applies. The graveyard-cast
     * enumerator uses this to offer one legal action per *distinct* grant (by life cost + entry
     * rider), so the player picks the permission — and thus its rider — up front (CR 601.2b).
     */
    fun applicableMayCastFromGraveyardGrants(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        cardComponent: CardComponent
    ): List<MayCastFromGraveyard> {
        // A land is played, never cast (CR 305.9 — even one with another card type). A `playsLands` grant's filter admits land cards;
        // its land half is `graveyardLandPlayGrant`, so the cast half must refuse them here — the
        // action is client-supplied, and nothing later in the cast path rejects a land.
        if (cardComponent.typeLine.isLand) return emptyList()
        // Any graveyard, not just the caster's: a `fromAnyGraveyard` grant (The Great Work) reaches
        // other players' graveyards too. Grants without it are held to the caster's own graveyard
        // by `mayCastFromGraveyardGrantApplies`.
        if (state.turnOrder.none { cardId in state.getZone(ZoneKey(it, Zone.GRAVEYARD)) }) return emptyList()
        return mayCastFromGraveyardGrantsWithSources(state, playerId, cardId).map { it.grant }
    }

    /**
     * One applicable [MayCastFromGraveyard] grant: the permission, the object its `oncePerTurn`
     * allowance is tracked against, and — for a one-shot durational grant
     * ([Duration.NextUse], Chainer, Nightmare Adept's "you may cast a creature spell from your
     * graveyard this turn") — the granted record itself, which the cast that uses it removes.
     */
    private data class GraveyardCastGrant(
        val sourceId: EntityId,
        val grant: MayCastFromGraveyard,
        val oneShot: GrantedStaticAbility? = null
    ) {
        /** Authorizes any number of casts: neither once-per-turn nor a one-shot permission. */
        val unlimited: Boolean get() = !grant.oncePerTurn && oneShot == null
    }

    /**
     * What a graveyard cast through a [MayCastFromGraveyard] grant uses up, if anything — see
     * [graveyardCastAllowanceToSpend].
     */
    sealed interface GraveyardCastAllowance {
        /** Mark this granter's once-per-turn allowance used. */
        data class OncePerTurn(val sourceId: EntityId) : GraveyardCastAllowance

        /** Remove this one-shot ([Duration.NextUse]) grant: its single permission is spent. */
        data class OneShot(val grant: GrantedStaticAbility) : GraveyardCastAllowance
    }

    /**
     * Every applicable [MayCastFromGraveyard] grant paired with the permanent it hangs off — the
     * source-aware form of [applicableMayCastFromGraveyardGrants]. The source id is what an
     * `oncePerTurn` grant's per-turn allowance is tracked against, so both the applies-check and
     * [graveyardCastAllowanceToSpend] read the grant through this one enumeration.
     */
    private fun mayCastFromGraveyardGrantsWithSources(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): List<GraveyardCastGrant> {
        val matches = mutableListOf<GraveyardCastGrant>()
        val battlefield = state.getBattlefield()
        // Resolved through `controlledActiveStaticAbilities`, so a grant behind a condition
        // (Exploration Broodship's station 8+ threshold) counts only while it holds. Kept in step
        // with `enumerateGraveyardCast`.
        for ((permId, sa) in state.controlledActiveStaticAbilities(playerId, cardRegistry, conditionEvaluator) { it is MayCastFromGraveyard }) {
            if (sa is MayCastFromGraveyard && mayCastFromGraveyardGrantApplies(state, playerId, cardId, sa, permId)) {
                matches.add(GraveyardCastGrant(permId, sa))
            }
        }
        // An emblem the player has (Wrenn and Realmbreaker's −7) holds the grant from outside every
        // zone; the emblem entity is its source. Kept in step with `enumerateGraveyardCast`.
        for ((emblemId, sa) in state.emblemStaticAbilitiesOf(playerId)) {
            if (sa is MayCastFromGraveyard && mayCastFromGraveyardGrantApplies(state, playerId, cardId, sa, emblemId)) {
                matches.add(GraveyardCastGrant(emblemId, sa))
            }
        }
        // Durational grants recorded in grantedStaticAbilities, in three anchorings. Anchored to
        // a permanent the player controls, the grant is a player-wide permission (Forgotten
        // Cellar's "cast spells from your graveyard this turn", The Tomb of Aclazotz's per-turn
        // creature-cast grant). Anchored to the player themselves, it is the same player-wide
        // permission with no permanent to outlive — The Great Work's chapter III grant survives the
        // Saga exiling itself on the same resolution. Anchored to the graveyard card itself, it is
        // that one card's own permission — "creature cards in your graveyard gain 'You may cast
        // this card from your graveyard'" (Case of the Uneaten Feast), whose affected set is fixed
        // when the ability resolves (CR 611.2c), so a card that arrives later this turn is not
        // covered. Kept in step with the same split in `CastFromZoneEnumerator.enumerateGraveyardCast`.
        for (grant in state.projectedState.liveStaticGrants) {
            val sa = grant.ability
            if (sa !is MayCastFromGraveyard) continue
            val controller = state.projectedState.getController(grant.entityId)
            // Player-wide only when the anchor is a battlefield permanent — a graveyard card keeps
            // the ControllerComponent it was minted with if it was milled or discarded rather than
            // dying, and a controller-only test would read its own per-card grant as covering every
            // creature card in the yard. Kept in step with `enumerateGraveyardCast`.
            val playerWide = grant.entityId == playerId || (grant.entityId in battlefield && controller == playerId)
            if (!playerWide && grant.entityId != cardId) continue
            if (mayCastFromGraveyardGrantApplies(state, playerId, cardId, sa, grant.entityId)) {
                matches.add(GraveyardCastGrant(grant.entityId, sa, oneShot = grant.takeIf { it.duration is Duration.NextUse }))
            }
        }
        return matches
    }

    /**
     * The [MayCastFromGraveyard] grant — paired with the permanent it hangs off — that a *land play*
     * of [cardId] from [playerId]'s graveyard goes through, or null when no `playsLands` grant
     * applies (Serra Paragon's "play a land … from your graveyard"). Shares the applies-check with
     * the cast path, so the per-turn allowance, during-your-turn window and filter are one gate for
     * both halves of the grant. The grant determines which graveyards are legal.
     *
     * When several apply, an unlimited riderless grant wins (no use spent, nothing attached), then
     * any unlimited one, then the first once-per-turn source — the same "burn a use only when
     * nothing unlimited could have authorized it" rule as [graveyardCastAllowanceToSpend].
     * `PlayLandHandler` asks only after every other graveyard land permission (Crucible of Worlds,
     * Muldrotha, a per-card may-play, mayhem) has declined, so those never spend this allowance.
     */
    fun graveyardLandPlayGrant(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Pair<EntityId, MayCastFromGraveyard>? {
        if (state.turnOrder.none { cardId in state.getGraveyard(it) }) return null
        // A one-shot (NextUse) grant is a cast permission only — no card hands out a one-shot land
        // play, and `PlayLandHandler` has no path to spend one — so it never authorizes a land.
        val grants = mayCastFromGraveyardGrantsWithSources(state, playerId, cardId)
            .filter { it.grant.playsLands && it.oneShot == null }
        val chosen = grants.firstOrNull { it.unlimited && !it.grant.hasEntryRider }
            ?: grants.firstOrNull { it.unlimited }
            ?: grants.firstOrNull()
        return chosen?.let { it.sourceId to it.grant }
    }

    /**
     * After a graveyard cast authorized by a [MayCastFromGraveyard] grant, the allowance it uses up —
     * or null when an unlimited grant authorized the cast, so nothing is spent.
     *
     * Only grants equal to [authorized] — the permission the cast went through
     * ([findMayCastFromGraveyardGrant], honouring the player's choice) — can pay, so casting through
     * Chainer, Nightmare Adept's free one-shot permission spends that permission rather than Kotis,
     * Sibsig Champion's once-per-turn allowance, whose exile-three cost the cast never paid. Among
     * equal grants an unlimited one pays nothing, then the first once-per-turn source pays (as in
     * [com.wingedsheep.engine.mechanics.mana.CostCalculator.oncePerTurnFreeCastSourceToConsume]),
     * then a one-shot ([Duration.NextUse]) grant is removed. With [authorized] null every
     * applicable grant is a candidate.
     */
    fun graveyardCastAllowanceToSpend(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        authorized: MayCastFromGraveyard?
    ): GraveyardCastAllowance? {
        val applicable = mayCastFromGraveyardGrantsWithSources(state, playerId, cardId)
        val grants = applicable.filter { authorized == null || it.grant == authorized }.ifEmpty { applicable }
        if (grants.any { it.unlimited }) return null
        grants.firstOrNull { it.grant.oncePerTurn }?.let { return GraveyardCastAllowance.OncePerTurn(it.sourceId) }
        return grants.firstNotNullOfOrNull { it.oneShot }?.let { GraveyardCastAllowance.OneShot(it) }
    }

    /**
     * Find the [MayCastFromGraveyard] grant that authorizes casting [cardId] from [playerId]'s
     * graveyard, or null if none applies. The returned grant's cast-this-way entry rider is frozen
     * onto the stack spell at cast time (see `CastSpellHandler`), which is why the decision is here.
     *
     * When several grants apply, [selection] (the permission the player chose at cast time, carried
     * on `CastSpell.graveyardCastRider`) disambiguates: the grant whose entry rider matches it is
     * returned, honoring the player's CR 601.2b announcement — including an explicit *no-rider*
     * choice (a free grant, when a rider-bearing one also applies). Falls back to a rider-preferring
     * auto-pick when [selection] is null (unspecified) **or** names a rider that doesn't match any
     * applicable grant — so a client can't dodge a mandatory rider by claiming a permission it lacks.
     */
    fun findMayCastFromGraveyardGrant(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        cardComponent: CardComponent,
        selection: GraveyardCastRiderSelection? = null,
        lifeCost: Int? = null,
    ): MayCastFromGraveyard? {
        val matches = applicableMayCastFromGraveyardGrants(state, playerId, cardId, cardComponent)
            .filter { lifeCost == null || it.lifeCost == lifeCost }
        if (selection != null) {
            matches.firstOrNull {
                it.entersWithCounter == selection.entersWithCounter &&
                    it.addedSubtypeOnEntry == selection.addedSubtype &&
                    it.exileCastThisWay == selection.exileCastThisWay &&
                    it.additionalCost == selection.additionalCost &&
                    it.grantedAbilityOnEntry == selection.grantedAbilityOnEntry &&
                    it.withAnyManaColor == selection.withAnyManaColor &&
                    it.exileOnLeave == selection.exileOnLeave &&
                    it.entersTapped == selection.entersTapped
            }?.let { return it }
        }
        // Unspecified: a mandatory rider still wins, and among the rest a grant that owes no extra
        // cost — choosing the cheaper permission is always the player's right, so this never lets a
        // client dodge anything. A selection naming a cost no applicable grant carries lands here
        // too, so claiming "no cost" when only a retrace grant applies still owes the discard.
        return matches.firstOrNull { it.hasEntryRider }
            ?: matches.firstOrNull { it.additionalCost == null }
            ?: matches.firstOrNull()
    }

    /**
     * The additional cost a [MayCastFromGraveyard] grant attaches to this cast (Six's continuous
     * retrace: "discard a land card"), or null when the cast doesn't go through such a grant.
     *
     * Owed only when the grant is the permission the cast actually uses. The earlier graveyard routes
     * of `CastValidator.castSource` — a self-zone permission, a Muldrotha-style permanent permission,
     * flashback, harmonize, and the alternative-cost routes the caster announced (mayhem, escape,
     * warp, sneak, disturb) — authorize the cast without it, so each one waives the grant's cost.
     * Kept in step with that route order.
     */
    fun graveyardGrantAdditionalCost(
        state: GameState,
        action: CastSpell,
    ): AdditionalCost? {
        val card = state.getEntity(action.cardId)?.get<CardComponent>() ?: return null
        if (graveyardCastRoute(state, action, card) != CastSourceRoute.GRAVEYARD_PERMISSION) return null
        return selectedGraveyardGrant(state, action, card)?.additionalCost
    }

    private fun mayCastFromGraveyardGrantApplies(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        sa: com.wingedsheep.sdk.scripting.StaticAbility,
        grantSourceId: EntityId
    ): Boolean {
        if (sa !is MayCastFromGraveyard) return false
        if (sa.duringYourTurnOnly && !state.isActiveTurnFor(playerId)) return false
        if (sa.topOnly) {
            if (cardId !in GraveyardPlay.cards(state, playerId, sa.fromAnyGraveyard, topOnly = true)) return false
        } else if (!sa.fromAnyGraveyard && !GraveyardPlay.contains(state, playerId, cardId)) return false
        // A `oncePerTurn` grant (Gisa and Geralf) stops authorizing casts once this specific
        // granter has been used this turn; the marker is cleared at cleanup.
        if (sa.oncePerTurn) {
            val source = state.getEntity(grantSourceId)
            val separateLand = sa.separateLandAllowance && state.getEntity(cardId)?.get<CardComponent>()?.isLand == true
            if (separateLand) {
                if (source?.get<GraveyardPlayPermissionUsedComponent>()?.hasUsedType("LAND") == true) return false
            } else if (source?.has<MayCastFromGraveyardUsedThisTurnComponent>() == true) return false
        }
        return predicateEvaluator.matches(
            state, state.projectedState, cardId, sa.filter,
            graveyardGrantFilterContext(playerId, grantSourceId)
        )
    }

    /**
     * Check if a card in the graveyard has a Flashback keyword ability — printed on the card or
     * granted at runtime (Archmage's Newt) — allowing it to be cast from the graveyard for its
     * flashback cost (and exiled on resolution).
     */
    fun hasFlashbackPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        if (!GraveyardPlay.contains(state, playerId, cardId)) return false
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId)
        return FlashbackGrants.effectiveFlashback(
            state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator
        ) != null
    }

    /**
     * The back face a card in [playerId]'s graveyard would be cast as through disturb (CR 702.146a),
     * or null when it isn't there, has no disturb keyword, or has no permanent back face.
     *
     * Returning the face rather than a boolean is deliberate: every disturb caller immediately needs
     * the back face's characteristics (timing from its card types, its target requirements /
     * `auraTarget`), so the permission check and the face lookup are the same question.
     */
    fun disturbCastFace(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): CardDefinition? {
        if (!GraveyardPlay.contains(state, playerId, cardId)) return null
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        if (state.projectedState.hasLostAbilitiesInGraveyard(cardId)) return null
        return DisturbCasts.castFace(cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId))
    }

    /**
     * The back face a card would be cast as through a **transformed** may-play permission
     * ([com.wingedsheep.engine.state.permissions.MayPlayPermission.castTransformed]), or null when
     * no such permission covers it or the card has no permanent back face.
     *
     * The permission-granted sibling of [disturbCastFace], and it returns the face for the same
     * reason: every caller needs the back face's characteristics (timing, targets, `auraTarget`)
     * because that is the face the spell has on the stack (CR 712.8c). Backs CR 310.12b's "exile
     * it, then you may cast it transformed"; unlike disturb the permission — not a printed keyword
     * — is what authorizes the cast, so the zone the card sits in is the permission's business, not
     * this lookup's.
     */
    fun permissionTransformedCastFace(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): CardDefinition? {
        val transformedGrant = state.mayPlayPermissions.any { permission ->
            permission.castTransformed &&
                permission.controllerId == playerId &&
                cardId in permission.cardIds
        }
        if (!transformedGrant) return null
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        return cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId)?.backFace
    }

    /**
     * The back face a card would be cast as through the modal-DFC face choice (CR 712.11b), or null
     * when it isn't a modal DFC with a permanent back face or [playerId] can't cast it from where it
     * is: their **hand**, or anywhere a may-play permission covering the back face reaches
     * ([com.wingedsheep.engine.state.permissions.MayPlayPermission.authorizesModalBack] — "you may
     * cast that card" lets either face be cast).
     *
     * Mirrors [disturbCastFace] — same "hand back the face, not a boolean" contract, because every
     * caller needs the face's characteristics (timing, targets, name) right away.
     */
    fun modalBackCastFace(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): CardDefinition? {
        // A hand: the caster's own, or another player's opened by a PlayFromHandOf (Sen Triplets).
        val inHand = cardId in state.getZone(ZoneKey(playerId, Zone.HAND)) ||
            com.wingedsheep.engine.legalactions.utils.HandPlayGrants.isInOpenHand(state, playerId, cardId)
        if (!inHand && !isInExileWithPlayPermission(state, playerId, cardId)) return null
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        val back = ModalDfcCasts.castFace(cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId)) ?: return null
        if (!inHand && state.activeMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry).none { it.authorizesModalBack }) {
            return null
        }
        return back
    }

    /**
     * Check if a card in the graveyard has a Harmonize keyword ability — printed on the card or
     * granted at runtime (Songcrafter Mage) — allowing it to be cast from the graveyard for its
     * harmonize cost (and exiled on resolution).
     */
    fun hasHarmonizePermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        if (!GraveyardPlay.contains(state, playerId, cardId)) return false
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
        return HarmonizeGrants.effectiveHarmonize(state, cardId, cardDef) != null
    }

    /**
     * Check if a card in the graveyard has a Mayhem keyword ability — printed or granted (Green
     * Goblin's Goblin Formula) — AND you discarded it this turn (CR 702.187b), allowing it to be
     * cast from the graveyard for its mayhem cost. Unlike flashback/harmonize the spell is NOT
     * exiled on resolution.
     */
    fun hasMayhemPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        if (!GraveyardPlay.contains(state, playerId, cardId)) return false
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        // Lands use the no-cost "play from graveyard" form (CR 702.187c), not the cast path.
        if (cardComponent.typeLine.isLand) return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
        if (com.wingedsheep.engine.mechanics.MayhemGrants.effectiveMayhem(
                state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator
            ) == null
        ) return false
        // The Mayhem gate: you must have discarded this card this turn.
        return state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.CardsDiscardedThisTurnComponent>()
            ?.cardIds?.contains(cardId) == true
    }

    /**
     * Check if a card in [playerId]'s graveyard has an escape ability (CR 702.138a), allowing it to
     * be cast from there for its escape cost. Not exiled on resolution.
     */
    fun hasEscapePermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        if (!GraveyardPlay.contains(state, playerId, cardId)) return false
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        return EscapeCasts.effectiveEscape(
            state, cardId, cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId),
            playerId, cardRegistry, predicateEvaluator
        ) != null
    }

    /**
     * Check if a card has an active Warp keyword ability that can be used from
     * its current zone. By default warp is hand-only (CR 702.185a); a Warp whose
     * `fromGraveyard` flag is set (e.g., Timeline Culler) also lets the card be
     * cast for its warp cost from the caster's graveyard. A battlefield static
     * ability ([com.wingedsheep.sdk.scripting.GrantWarpToCardsInHand]) can also
     * grant warp to a card currently in the controller's hand.
     */
    fun hasWarpPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId) ?: return false
        val warp = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Warp>().firstOrNull()
        if (warp != null) {
            if (cardId in state.getZone(ZoneKey(playerId, Zone.HAND))) return true
            if (warp.fromGraveyard && GraveyardPlay.contains(state, playerId, cardId) &&
                !state.projectedState.hasLostAbilitiesInGraveyard(cardId)) return true
        }
        return WarpGrants.hasGrantedWarpInHand(state, cardId, playerId, cardRegistry, predicateEvaluator)
    }

    /**
     * Check if a card has an active Dash keyword ability that can be used from its current
     * zone. Hand-only (CR 702.109a) — printed only for now, no granted-dash resolver exists yet
     * (mirrors [hasWarpPermission]'s shape, minus the graveyard/grant branches Warp alone has).
     */
    fun hasDashPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return false
        if (cardDef.keywordAbilities.none { it is KeywordAbility.Dash }) return false
        return cardId in state.getZone(ZoneKey(playerId, Zone.HAND))
    }

    /**
     * Check if a card can be cast for its surge cost (CR 702.117a): it has a printed Surge, it is in
     * its caster's hand, and the caster or one of their teammates has already cast another spell
     * this turn. Read before the spell is counted (the cast being priced is not "another spell"),
     * and from the turn's per-player cast counts, so a spell that was countered still enables it.
     * Hand-only like [hasDashPermission] — an engine limit, not the rule's (CR 702.117a names no
     * zone): the zone-cast permissions (exile, library top) don't offer keyword alternative costs.
     */
    fun hasSurgePermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return false
        if (cardDef.keywordAbilities.none { it is KeywordAbility.Surge }) return false
        if (cardId !in state.getZone(ZoneKey(playerId, Zone.HAND))) return false
        return surgeEnabled(state, playerId)
    }

    /**
     * Check if a card can be cast for its prowl cost (CR 702.76a): it has a printed Prowl, it is in
     * its caster's hand, and a player was dealt combat damage this turn by a source that, at the
     * time it dealt that damage, was under the caster's control and had any of the spell's creature
     * types. The source's types were recorded as they were when it dealt the damage
     * ([ProwlDamageTypesThisTurnComponent]), so a source that has since died or changed types still
     * counts as it was. The spell's types are its own printed ones, plus every creature type for a
     * changeling card (changeling works in every zone). Hand-only, like [hasSurgePermission].
     */
    fun hasProwlPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return false
        if (cardDef.keywordAbilities.none { it is KeywordAbility.Prowl }) return false
        if (cardId !in state.getZone(ZoneKey(playerId, Zone.HAND))) return false
        return prowlEnabled(state, playerId, cardId, cardComponent)
    }

    /**
     * CR 702.76a's gate: a recorded combat-damage source of [playerId]'s shares a creature type with
     * the card — its printed types, every type for changeling, after any cross-zone type grant the card
     * has in hand (Maskwood Nexus, Conspiracy).
     */
    fun prowlEnabled(state: GameState, playerId: EntityId, cardId: EntityId, cardComponent: CardComponent): Boolean {
        val dealt = state.getEntity(playerId)?.get<ProwlDamageTypesThisTurnComponent>()?.creatureTypes
        if (dealt.isNullOrEmpty()) return false
        val spellTypes = state.projectedState
            .withCrossZoneSubtypes(state, cardId, com.wingedsheep.engine.mechanics.mana.paymentSubtypesOf(cardComponent))
            .filter { CardType.CREATURE in Subtype.correlatedCardTypes(it) }
        return spellTypes.any { type -> dealt.any { it.equals(type, ignoreCase = true) } }
    }

    /** CR 702.117a's "you or one of your teammates has cast another spell this turn". */
    fun surgeEnabled(state: GameState, playerId: EntityId): Boolean =
        state.teamOf(playerId).any { (state.playerSpellsCastThisTurn[it] ?: 0) > 0 }

    /**
     * Check if a card can be cast for its blitz cost (CR 702.152a) from its current zone: from the
     * hand, or from wherever a `MayCastSelfFromZones(castUsing = Keyword.BLITZ)` permission reaches
     * ("You may cast this card from your graveyard using its blitz ability", Tenacious Underdog).
     */
    fun hasBlitzPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId) ?: return false
        if (com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver(cardRegistry).blitz(state, playerId, cardDef, cardId) == null) return false
        if (cardId in state.getZone(ZoneKey(playerId, Zone.HAND))) return true
        val blitzCast = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.BLITZ)
        return findMayCastSelfFromZoneAbility(state, playerId, cardId, blitzCast)?.castUsing == Keyword.BLITZ
    }

    /**
     * Check if a creature card in the graveyard can be cast via the forage permission
     * granted by `MayCastCreaturesFromGraveyardWithForageComponent` (e.g. Osteomancer Adept).
     */
    fun hasMayCastCreaturesFromGraveyardWithForage(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        cardComponent: CardComponent
    ): Boolean {
        if (!GraveyardPlay.contains(state, playerId, cardId)) return false
        if (!cardComponent.typeLine.isCreature) return false
        val playerEntity = state.getEntity(playerId) ?: return false
        return playerEntity.has<MayCastCreaturesFromGraveyardWithForageComponent>()
    }

    /**
     * Check if a card has PlayWithoutPayingCostComponent granting
     * the player permission to play it without paying its mana cost.
     *
     * Also returns true when the cast is permitted by a linked-exile granter
     * whose [GrantMayCastFromLinkedExile.withoutPayingManaCost] is set
     * (e.g., Maralen, Fae Ascendant) — the granter waives the mana cost without
     * needing a per-card component.
     */
    fun hasPlayWithoutPayingCost(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val component = state.getEntity(cardId)?.get<PlayWithoutPayingCostComponent>()
        if (component?.controllerId == playerId) return true
        val granter = findLinkedExileGranter(state, playerId, cardId)
        if (granter?.withoutPayingManaCost == true) return true
        // Gwenom: a spell cast from the top of the library under a PlayFromTopWithAlternativeCost
        // permission whose withoutPayingManaCost is set pays no mana (it pays life instead).
        return topOfLibraryAlternativeGrant(state, playerId, cardId)?.withoutPayingManaCost == true
    }

    /**
     * Check if a card has been granted flash by a [GrantFlashToSpellType] static ability on any
     * permanent on the battlefield (any player's battlefield) — including one gated behind a
     * `ConditionalStaticAbility` — by a turn-scoped player grant, or by its own conditionalFlash
     * condition. Delegates to [FlashTypeGrants], the shared decision
     * `CastPermissionUtils.hasGrantedFlash` also uses, so this authoritative cast-time re-check can
     * never disagree with what enumeration offered. [xValue] is the announced X, read by a
     * `conditionalFlash` over X (Silver Scrutiny). [castFaceDown] asks about casting it face down, [castAs] about
     * casting another of its faces.
     */
    fun hasGrantedFlash(
        state: GameState, spellCardId: EntityId, casterId: EntityId, xValue: Int? = null, castFaceDown: Boolean = false,
        castAs: CardDefinition? = null,
        allowFlashSacrifice: Boolean = true,
    ): Boolean =
        FlashTypeGrants.hasGrantedFlash(
            allowFlashSacrifice = allowFlashSacrifice,
            castFaceDown = castFaceDown,
            castAs = castAs,
            state = state,
            spellCardId = spellCardId,
            casterId = casterId,
            cardRegistry = cardRegistry,
            predicateEvaluator = predicateEvaluator,
            conditionEvaluator = conditionEvaluator,
            xValue = xValue,
        )

    /**
     * Choose which permanent type to consume for graveyard casting.
     * If a card has multiple permanent types, pick the first type with available permission.
     */
    fun choosePermanentTypeForGraveyardPermission(
        state: GameState,
        playerId: EntityId,
        cardComponent: CardComponent
    ): String? {
        val permanentTypes = cardComponent.typeLine.cardTypes.filter { it.isPermanent }
        for (type in permanentTypes) {
            if (GraveyardPlay.permissionSource(state, playerId, type.name, cardRegistry) != null) {
                return type.name
            }
        }
        return null
    }

    /**
     * Record that a Muldrotha-like permanent's graveyard play permission was used for a type.
     */
    fun recordGraveyardPlayPermissionUsage(
        state: GameState,
        playerId: EntityId,
        typeName: String
    ): GameState {
        val sourceId = GraveyardPlay.permissionSource(state, playerId, typeName, cardRegistry) ?: return state
        return state.updateEntity(sourceId) { c ->
            val tracker = c.get<GraveyardPlayPermissionUsedComponent>() ?: GraveyardPlayPermissionUsedComponent()
            c.with(tracker.withUsedType(typeName))
        }
    }

    // --- Private helpers ---

    /** Whether [filter], in a static ability of [playerId]'s permanent [sourceId], covers the card [cardId]. */
    private fun admits(
        state: GameState, playerId: EntityId, sourceId: EntityId, filter: GameObjectFilter, cardId: EntityId,
    ): Boolean = predicateEvaluator.matches(
        state, state.projectedState, cardId, filter,
        PredicateContext(controllerId = playerId, sourceId = sourceId),
    )

    private fun hasCastFromTopOfLibraryPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            for (ability in cardDef.liveStaticAbilities(state, entityId)) {
                // Honor a conditional gate (e.g. The Lunar Whale's "as long as it attacked this
                // turn") against the granting permanent before allowing the cast from top.
                val unwrapped = if (ability is ConditionalStaticAbility) {
                    val ctx = EffectContext(sourceId = entityId, controllerId = playerId)
                    if (!conditionEvaluator.evaluate(state, ability.condition, ctx)) continue
                    ability.ability
                } else ability
                if (unwrapped is CastSpellTypesFromTopOfLibrary) {
                    val uses = state.getEntity(entityId)
                        ?.get<CastFromTopOfLibraryUsesThisTurnComponent>()?.uses ?: 0
                    val maxCasts = unwrapped.maxCastsPerTurn
                    val hasUse = maxCasts == null || uses < maxCasts
                    if (hasUse && admits(state, playerId, entityId, unwrapped.filter, cardId)) return true
                }
                if (unwrapped is PlayLandsAndCastFilteredFromTopOfLibrary) {
                    // A null spellFilter is a lands-only permission: nothing is castable.
                    val spellFilter = unwrapped.spellFilter
                    if (spellFilter != null && !unwrapped.isSpent(state, entityId) &&
                        admits(state, playerId, entityId, spellFilter, cardId)) return true
                }
            }
        }
        return false
    }

    /**
     * Returns the limited top-of-library permission source that should consume a use for this cast.
     * An unlimited matching source wins without consuming a limited source. Otherwise each source
     * has its own allowance, matching the identity of the granting permanent.
     */
    fun findLimitedTopLibraryCastSourceToConsume(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): EntityId? {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        // A card-specific MayPlayPermission (for example, a reveal-then-cast effect whose card
        // remains in the library) can authorize the cast independently of a battlefield source.
        if (state.hasMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry)) return null
        var limitedSource: EntityId? = null
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            for (ability in cardDef.liveStaticAbilities(state, entityId)) {
                val unwrapped = if (ability is ConditionalStaticAbility) {
                    val ctx = EffectContext(sourceId = entityId, controllerId = playerId)
                    if (!conditionEvaluator.evaluate(state, ability.condition, ctx)) continue
                    ability.ability
                } else ability
                if (unwrapped is PlayFromTopOfLibrary) return null
                if (unwrapped is PlayLandsAndCastFilteredFromTopOfLibrary && !unwrapped.isSpent(state, entityId) &&
                    unwrapped.spellFilter?.let { admits(state, playerId, entityId, it, cardId) } == true
                ) {
                    if (!unwrapped.oncePerTurn) return null
                    if (limitedSource == null) limitedSource = entityId
                    continue
                }
                if (unwrapped !is CastSpellTypesFromTopOfLibrary ||
                    !admits(state, playerId, entityId, unwrapped.filter, cardId)
                ) continue
                // An unlimited cost-free grant wins outright. An unlimited *costed* one (Falco Spara)
                // doesn't: a limited free grant covering the card is what waives that cost, so its
                // use must be spent.
                val maxCasts = unwrapped.maxCastsPerTurn
                    ?: if (unwrapped.additionalCost == null) return null else continue
                val uses = state.getEntity(entityId)
                    ?.get<CastFromTopOfLibraryUsesThisTurnComponent>()?.uses ?: 0
                if (uses < maxCasts && limitedSource == null) limitedSource = entityId
            }
        }
        return limitedSource
    }

    /**
     * The cast-this-way riders of the live top-of-library permissions that cover a cast of [cardId] —
     * Thundermane Dragon's "If you cast a creature spell this way, it gains haste until end of turn",
     * Mikey & Don's "that creature enters with an additional +1/+1 counter on it". Read while the
     * card is still in the library; which of them the spell gets is settled once it is on the stack
     * (`CastTriggers.applyTopLibraryRider`). When several permissions cover the card the caster
     * chooses which one the cast goes through, and a rider only ever helps, so a covering
     * rider-bearing permission is the one chosen — unless the engine routes the cast elsewhere: a
     * card-specific MayPlay, or a play-from-top grant that changes how the spell is paid (Bolas's
     * Citadel, Gwenom), which the cost path applies unless the card itself may be cast free.
     */
    internal fun findTopLibraryCastRiders(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): List<TopLibraryCastRider> {
        if (state.getLibrary(playerId).firstOrNull() != cardId) return emptyList()
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return emptyList()
        if (state.hasMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry)) return emptyList()
        val alternative = topOfLibraryAlternativeGrant(state, playerId, cardId)
        if (alternative != null && (alternative.withoutPayingManaCost || alternative.additionalCost != null)) return emptyList()
        val riders = mutableListOf<TopLibraryCastRider>()
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            for (ability in cardDef.liveStaticAbilities(state, entityId)) {
                val unwrapped = if (ability is ConditionalStaticAbility) {
                    val ctx = EffectContext(sourceId = entityId, controllerId = playerId)
                    if (!conditionEvaluator.evaluate(state, ability.condition, ctx)) continue
                    ability.ability
                } else ability
                val (filter, rider) = when (unwrapped) {
                    is CastSpellTypesFromTopOfLibrary -> unwrapped.filter to unwrapped.castThisWayRider
                    is PlayLandsAndCastFilteredFromTopOfLibrary -> unwrapped.spellFilter to unwrapped.castThisWayRider
                    else -> continue
                }
                if (filter == null || rider == null) continue
                if (!admits(state, playerId, entityId, filter, cardId)) continue
                riders.add(TopLibraryCastRider(rider, filter, entityId))
            }
        }
        return riders
    }

    /**
     * The additional cost a top-of-library cast of [cardId] owes through a costed
     * [CastSpellTypesFromTopOfLibrary] permission — Falco Spara, Pactweaver's "by removing a counter
     * from a creature you control in addition to paying their other costs" — or null. A cost-free
     * permission covering the same card (Future Sight, Gwenom, a costless grant, a card-specific
     * MayPlay) is the one the cast goes through, so nothing is owed then. Mirrors the enumerator's
     * `topGrantAdditionalCost`.
     */
    fun topOfLibraryGrantAdditionalCost(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): AdditionalCost? {
        if (state.getLibrary(playerId).firstOrNull() != cardId) return null
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        if (state.hasMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry)) return null
        if (hasPlayFromTopOfLibrary(state, playerId)) return null
        var owed: AdditionalCost? = null
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            for (ability in cardDef.liveStaticAbilities(state, entityId)) {
                val unwrapped = if (ability is ConditionalStaticAbility) {
                    val ctx = EffectContext(sourceId = entityId, controllerId = playerId)
                    if (!conditionEvaluator.evaluate(state, ability.condition, ctx)) continue
                    ability.ability
                } else ability
                if (unwrapped is PlayLandsAndCastFilteredFromTopOfLibrary && !unwrapped.isSpent(state, entityId) &&
                    unwrapped.spellFilter?.let { admits(state, playerId, entityId, it, cardId) } == true
                ) return null
                if (unwrapped !is CastSpellTypesFromTopOfLibrary ||
                    !admits(state, playerId, entityId, unwrapped.filter, cardId)
                ) continue
                val maxCasts = unwrapped.maxCastsPerTurn
                val uses = state.getEntity(entityId)
                    ?.get<CastFromTopOfLibraryUsesThisTurnComponent>()?.uses ?: 0
                if (maxCasts != null && uses >= maxCasts) continue
                val cost = unwrapped.additionalCost ?: return null
                if (owed == null) owed = cost
            }
        }
        return owed
    }

    private fun hasPlayFromTopOfLibrary(state: GameState, playerId: EntityId): Boolean {
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            if (cardDef.liveStaticAbilities(state, entityId).any { it is PlayFromTopOfLibrary }) {
                return true
            }
        }
        return LibraryTopGrants.playFromTop(state, playerId, playerId, cardRegistry) != null
    }

    /**
     * The [com.wingedsheep.sdk.scripting.PlayFromTopWithAlternativeCost] covering [cardId] when it is
     * the top card of a library [playerId] holds the permission over — their own (Gwenom) or another
     * player's (Xanathar, Guild Kingpin) — and the grant's filter matches; else null. Used by
     * `CastSpellHandler` to inject the grant's additional cost (Gwenom's pay-life) into a
     * top-of-library cast, and by `CastCostPayer` for its any-color mana rider.
     */
    fun topOfLibraryAlternativeGrant(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): com.wingedsheep.sdk.scripting.PlayFromTopWithAlternativeCost? {
        val libraryOwnerId = LibraryTopGrants.libraryTopOwner(state, cardId) ?: return null
        val grant = LibraryTopGrants.playFromTop(state, playerId, libraryOwnerId, cardRegistry) ?: return null
        val filter = grant.filter ?: return grant
        return if (predicateEvaluator.matches(state, state.projectedState, cardId, filter, PredicateContext(controllerId = playerId))) grant else null
    }

    /**
     * Whether [cardId] itself may be cast free by [playerId]: a may-play permission plus the waiver
     * of its mana cost. The waiver alone isn't enough, since it can outlast the permission it came with.
     */
    internal fun hasOwnFreeCastPermission(state: GameState, playerId: EntityId, cardId: EntityId): Boolean =
        state.getEntity(cardId)?.get<PlayWithoutPayingCostComponent>()?.controllerId == playerId &&
            state.hasMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry)

    private fun hasLinkedExileCastPermission(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): Boolean = findLinkedExileGranter(state, playerId, cardId) != null

    /**
     * Locate the battlefield permanent (controlled by [playerId]) whose
     * [GrantMayCastFromLinkedExile] ability currently permits casting [cardId] from exile,
     * honoring the ability's timing restriction and card filter. Returns null if no such
     * granter exists.
     */
    fun findLinkedExileGranter(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): GrantMayCastFromLinkedExile? = findLinkedExileGranterEntry(state, playerId, cardId)?.ability

    /**
     * Like [findLinkedExileGranter] but also returns the granter permanent's [EntityId].
     * Callers that need to mark the granter (e.g. for once-per-turn tracking on a
     * successful cast) use this overload. The answer is the legality kernel's, the same one the
     * enumerators and the client view read.
     */
    fun findLinkedExileGranterEntry(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId
    ): LegalityKernel.LinkedExileGranter? = legality.linkedExileGranterFor(state, playerId, cardId)

    /**
     * The permanent whose `MayPlayCardsFromExile(oncePerTurn = true)` allowance this cast spends —
     * Evelyn, the Covetous from exile; The Holodeck from the caster's graveyard or sideboard — or
     * null. Read before the card leaves its zone.
     *
     * A cast that goes through a route of the card's own (flashback, escape, Muldrotha's per-type
     * allowance, …) is charged to that route instead: those routes record their own use, and
     * charging both would burn two allowances for one cast.
     *
     * A graveyard card a `MayCastFromGraveyard` grant also covers (Serra Paragon) goes through the
     * permission the player picked. [graveyardCastRoute] handles explicit choices and spares
     * the allowance when an unlimited, rider-free graveyard grant could carry an unspecified cast.
     */
    fun findOncePerTurnPlayGranter(
        state: GameState,
        action: CastSpell,
        cardComponent: CardComponent,
    ): EntityId? {
        val playerId = action.playerId
        val cardId = action.cardId
        val inGraveyard = GraveyardPlay.contains(state, playerId, cardId)
        val reachable = inGraveyard ||
            state.turnOrder.any { cardId in state.getExile(it) } ||
            cardId in state.getZone(ZoneKey(playerId, Zone.SIDEBOARD))
        if (!reachable) return null
        if (castGoesThroughOwnRoute(state, action, cardComponent)) return null
        return state.oncePerTurnGranterToSpend(cardId, playerId, conditionEvaluator, cardRegistry)
    }

    /**
     * True when an unlimited `MayCastFromGraveyard` grant with no rider, cost or life payment
     * (Yawgmoth's Agenda, Crucible-style `playsLands`) covers [cardId] in [playerId]'s graveyard —
     * a play it could carry for free, so a once-per-turn may-play allowance is never spent on it.
     * [land] asks about a land play (only `playsLands` grants count) rather than a cast.
     */
    fun freeGraveyardGrantCovers(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        land: Boolean,
    ): Boolean = mayCastFromGraveyardGrantsWithSources(state, playerId, cardId).any {
        it.unlimited && (!land || it.grant.playsLands) &&
            !it.grant.hasEntryRider && it.grant.exileCastThisWay == CastThisWayExile.NONE &&
            it.grant.additionalCost == null && it.grant.lifeCost == 0
    }

    companion object {
        /**
         * The predicate context a [MayCastFromGraveyard] grant's filter is judged in: "you" is the
         * caster, and the grant's own source — the permanent printing it, the emblem holding it, or
         * the anchor of a durational grant — is the filter's `Self`. That makes source-relative caps
         * read the granting object, not nothing: Arcade Gannon's "mana value less than or equal to
         * the number of quest counters on Arcade Gannon" is
         * `manaValueAtMost(DynamicAmounts.countersOnSelf(QUEST))`. A grant anchored to the player
         * (The Great Work) has no object to be `Self`, so source-relative predicates fail closed.
         * Shared by the handler-side resolver and `CastFromZoneEnumerator` so the two stay in step.
         */
        fun graveyardGrantFilterContext(playerId: EntityId, grantSourceId: EntityId): PredicateContext =
            PredicateContext(controllerId = playerId, sourceId = grantSourceId.takeIf { it != playerId })
    }
}

/**
 * Whether this top-of-library permission of [source] lets [playerId] play the card [cardId] as a
 * land — its `landFilter` (Isu the Abominable: snow lands). The default every-land filter is not
 * evaluated: a modal DFC whose land face is its back has a nonland front, and it was always
 * playable from the top through this permission.
 */
internal fun PlayLandsAndCastFilteredFromTopOfLibrary.allowsLand(
    predicates: PredicateEvaluator,
    state: GameState,
    playerId: EntityId,
    source: EntityId,
    cardId: EntityId,
): Boolean = !isSpent(state, source) && (landFilter == GameObjectFilter.Land ||
    predicates.matches(
        state, state.projectedState, cardId, landFilter,
        PredicateContext(controllerId = playerId, sourceId = source),
    ))

/** Whether a "once each turn" top-of-library permission of [source] has been used this turn. */
internal fun PlayLandsAndCastFilteredFromTopOfLibrary.isSpent(state: GameState, source: EntityId): Boolean =
    oncePerTurn && state.getEntity(source)?.has<CastFromTopOfLibraryUsesThisTurnComponent>() == true

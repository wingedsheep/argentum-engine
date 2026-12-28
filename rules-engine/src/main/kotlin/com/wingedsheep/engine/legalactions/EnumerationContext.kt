package com.wingedsheep.engine.legalactions

import com.wingedsheep.engine.handlers.actions.spell.CastAdditionalCosts
import com.wingedsheep.engine.handlers.actions.spell.CastZoneResolver
import com.wingedsheep.engine.mechanics.GraveyardPlay
import com.wingedsheep.engine.handlers.actions.spell.Assist
import com.wingedsheep.engine.legalactions.enumerators.asFace
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.mechanics.mana.spellSubtypesOf
import com.wingedsheep.engine.mechanics.mana.spellPaymentContextFor
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.core.TurnManager
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.legalactions.utils.CastPermissionUtils
import com.wingedsheep.engine.legalactions.utils.CostEnumerationUtils
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver
import com.wingedsheep.engine.mechanics.mana.ManaSource
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.ManaStaticsIndex
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.forcedPlayFor
import com.wingedsheep.engine.state.components.player.CantActivateLoyaltyAbilitiesComponent
import com.wingedsheep.engine.state.components.player.bindingCastBans
import com.wingedsheep.engine.state.components.player.CantCastFromNonHandZonesComponent
import com.wingedsheep.engine.state.components.player.PlayerCantPlayFromHandComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.engine.legality.abilitiesSharedByOthers
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId

/**
 * Controls what data is computed during enumeration.
 *
 * [FULL] computes everything including auto-tap previews for the UI.
 * [ACTIONS_ONLY] skips auto-tap preview solve() calls — used by MCTS/simulation
 * where only the GameAction matters, not which lands to highlight.
 */
enum class EnumerationMode {
    FULL,
    ACTIONS_ONLY
}

/**
 * Shared precomputed state for a single enumeration pass.
 *
 * Cross-cutting values are computed lazily at most once. All enumerators
 * share this context, avoiding redundant computation.
 */
class EnumerationContext(
    val state: GameState,
    val playerId: EntityId,
    val cardRegistry: CardRegistry,
    val manaSolver: ManaSolver,
    val costCalculator: CostCalculator,
    val predicateEvaluator: PredicateEvaluator,
    val conditionEvaluator: ConditionEvaluator,
    val turnManager: TurnManager,
    val mode: EnumerationMode = EnumerationMode.FULL,
    /** The pass this one reprices: what doesn't depend on prices is read from it, not recomputed. */
    private val repriced: EnumerationContext? = null,
) {
    /** This pass again, pricing every spell for one way of paying its either/or additional costs. */
    fun withCostLeg(leg: Int): EnumerationContext = EnumerationContext(
        state, playerId, cardRegistry, manaSolver, costCalculator.withCostLeg(leg), predicateEvaluator,
        conditionEvaluator, turnManager, mode, repriced = this,
    )

    val reservedLife: Int by lazy {
        costCalculator.optionalCostPayments.sumOf { costCalculator.optionalModifier(state, it)?.optionalLifePayment ?: 0 }
    }
    /** Whether the caster can pay [amount] more life toward a spell they are casting. */
    fun canPayLife(amount: Int): Boolean = state.canPayLife(playerId, amount + reservedLife, LifePaymentPurpose.CAST_SPELL)

    val skipAutoTapPreview: Boolean get() = mode == EnumerationMode.ACTIONS_ONLY
    // Granted-keyword resolver (e.g., convoke granted by Eirdu via GrantKeywordToOwnSpells)
    val grantedKeywordResolver by lazy { GrantedKeywordResolver(cardRegistry) }
    // Utility classes (lazy initialized)
    val targetUtils by lazy { TargetEnumerationUtils(predicateEvaluator) }
    val costUtils by lazy { CostEnumerationUtils(manaSolver, costCalculator, predicateEvaluator, cardRegistry) }
    val castPermissionUtils by lazy { CastPermissionUtils(cardRegistry, predicateEvaluator, conditionEvaluator) }
    // The one legality kernel the handlers' `validate` also asks, so what is offered is what is accepted.
    val legality by lazy { LegalityKernel(cardRegistry, conditionEvaluator) }
    /** The additional costs a cast owes, as its handler will charge them. */
    val additionalCosts by lazy {
        CastAdditionalCosts(cardRegistry, costCalculator, CastZoneResolver(cardRegistry, conditionEvaluator, legality), predicateEvaluator)
    }
    // Special-action (CR 116.2) cost modification — plot, unlock, foretell ("plotting cards costs
    // {N} less"). Kept in lockstep with each action handler's own reducer.
    val specialActionCostReducer by lazy { com.wingedsheep.engine.mechanics.mana.SpecialActionCostReducer(cardRegistry) }

    // Projected state
    val projected: ProjectedState by lazy { state.projectedState }

    // Battlefield permanents controlled by player (via projected state)
    val battlefieldPermanents: List<EntityId> by lazy {
        projected.getBattlefieldControlledBy(playerId)
    }

    // Both the mana and regular action menus need the same scan of other players' permanents.
    val otherPlayersSharedAbilities: Map<EntityId, List<ActivatedAbility>> by lazy {
        abilitiesSharedByOthers(state, playerId, cardRegistry)
    }

    // Available mana sources (cached per enumeration pass — avoids redundant battlefield scans)
    val availableManaSources: List<ManaSource> by lazy {
        repriced?.availableManaSources ?: manaSolver.findAvailableManaSources(state, playerId)
    }

    // Mana-relevant battlefield statics (aura color overrides, mana-ability grants, tap bonuses).
    // Built once per pass instead of once per permanent being labelled — see ManaStaticsIndex.
    val manaStatics: ManaStaticsIndex by lazy {
        repriced?.manaStatics ?: ManaStaticsIndex.build(state, cardRegistry, conditionEvaluator)
    }

    // Timing flags. CR 805.5a — on a shared team turn either teammate may take sorcery-speed
    // actions, so this is gated on the active *team*, not the single active player.
    val canPlaySorcerySpeed: Boolean by lazy {
        state.forcedPlayFor(playerId) != null ||
            (state.step.isMainPhase && state.stack.isEmpty() && state.isActiveTurnFor(playerId))
    }

    // Whether some land may be playable outside sorcery timing: a "cards you play" flash grant
    // (Scout's Warning). Cached so [landTimingAllows] stays O(1) in the common case.
    private val landPlayFlashPresent: Boolean by lazy {
        com.wingedsheep.engine.mechanics.FlashTypeGrants.anyLandPlayFlash(state, playerId)
    }

    /**
     * Land drop availability (accounts for static ability bonuses like GrantAdditionalLandDrop).
     * True outside sorcery timing too while a flash grant may cover a land, so every PlayLand offer
     * also asks [landTimingAllows] about its own card.
     */
    val canPlayLand: Boolean by lazy {
        (canPlaySorcerySpeed || landPlayFlashPresent) && state.isActiveTurnFor(playerId) && castPermissionUtils.hasLandPlayLeft(state, playerId) &&
            // Worms of the Earth's "players can't play lands". Mirrored in PlayLandHandler: a
            // legal-action list that offers a land drop the handler will refuse is worse than
            // either check alone.
            !com.wingedsheep.engine.legalactions.utils.LandDropUtils
                .playerCantPlayLands(state, playerId, cardRegistry, conditionEvaluator = conditionEvaluator)
    }

    /**
     * Whether the land [cardId] may be played at this moment: any land at sorcery speed, otherwise
     * only one that may be played as though it had flash. `PlayLandHandler` makes the same check.
     */
    fun landTimingAllows(cardId: EntityId, asBackFace: Boolean = false): Boolean =
        canPlaySorcerySpeed || (landPlayFlashPresent &&
            com.wingedsheep.engine.mechanics.FlashTypeGrants.hasLandPlayFlash(
                state, cardId, playerId, asBackFace, cardRegistry, predicateEvaluator
            ))

    /**
     * Whether the timing rules let [cardId] be cast right now: any spell at sorcery speed, otherwise
     * an instant or one with flash, printed or granted. [castAs] is the face being cast when it isn't
     * the card's own characteristics; only that face is judged. `CastValidator` makes the same check.
     */
    fun castTimingAllows(cardId: EntityId, castAs: CardDefinition? = null): Boolean {
        if (canPlaySorcerySpeed) return true
        val card = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        return (castAs?.typeLine ?: card.typeLine).isInstant ||
            com.wingedsheep.engine.mechanics.FlashTypeGrants.hasPrintedFlash(
                state, cardId, castAs ?: cardRegistry.getCard(card.cardDefinitionId)
            ) ||
            castPermissionUtils.hasGrantedFlash(state, cardId, playerId, castAs = castAs)
    }

    // Whether any battlefield permanent carries a *filtered* land-play lock at all — a cheap guard
    // so [cantPlayLand] stays O(1) when none exists (the common case). The land-play mirror of
    // [perSpellCastRestrictionPresent], and it matters more here: land enumeration reaches every
    // card in hand on every priority pass and every AI/MCTS node.
    private val filteredLandLockPresent: Boolean by lazy {
        state.bindingCastBans(playerId).any { it.includesLandPlays } ||
            com.wingedsheep.engine.legalactions.utils.LandDropUtils.anyFilteredLandLockPresent(state, cardRegistry)
    }

    /**
     * Whether a *filtered* [com.wingedsheep.sdk.scripting.PlayersCantPlayLands] lock forbids this
     * player from playing the specific land [cardId] (City in a Bottle's "players can't … play
     * lands with a name originally printed in the Arabian Nights expansion").
     *
     * The per-card sibling of [canPlayLand]'s blanket probe, mirroring how [cantCastSpell] sits
     * beside [cantCastSpells]: the blanket flag suppresses the land drop wholesale, this one only
     * removes the lands the lock actually names. Consulted by every PlayLand enumeration branch,
     * and mirrored in `PlayLandHandler` so the offered list and the handler agree.
     */
    fun cantPlayLand(cardId: EntityId, asBackFace: Boolean = false): Boolean =
        GraveyardPlay.prohibited(state, playerId, cardId) ||
            com.wingedsheep.engine.mechanics.HandObjectRestrictions.isCantBePlayed(state, cardId) ||
            (filteredLandLockPresent &&
                com.wingedsheep.engine.legalactions.utils.LandDropUtils
                    .playerCantPlayLands(state, playerId, cardRegistry, conditionEvaluator, cardId, asBackFace))

    // Cast restrictions — blanket, spell-independent locks (a Silence-style CantCastSpellsComponent
    // or a RestrictSpellsCastPerTurn per-turn limit). Cached once per enumeration pass.
    val cantCastSpells: Boolean by lazy {
        repriced?.cantCastSpells ?: (state.bindingCastBans(playerId)
            .any { it.spellFilter == com.wingedsheep.sdk.scripting.GameObjectFilter.Any } ||
            castPermissionUtils.hasReachedSpellCastLimit(state, playerId))
    }

    // Loyalty-activation restriction (Revel in Silence etc.)
    val cantActivateLoyaltyAbilities: Boolean by lazy {
        state.getEntity(playerId)?.has<CantActivateLoyaltyAbilitiesComponent>() == true
    }

    /** Candidates shared by land and spell permissions that say "from your graveyard". */
    internal val graveyardForPlay: List<EntityId> by lazy { GraveyardPlay.cards(state, playerId) }

    // Hand-scoped play restriction (Memory Vessel's "they can't play cards from their hand").
    // Blocks casting spells and playing lands from the hand zone only — cards in exile/graveyard
    // with a may-play permission are unaffected. Read by CastSpellEnumerator + PlayLandEnumerator.
    val cantPlayCardsFromHand: Boolean by lazy {
        state.getEntity(playerId)?.has<PlayerCantPlayFromHandComponent>() == true
    }

    // Hand-only casting restriction (Avatar's Wrath's "your opponents can't cast spells from
    // anywhere other than their hands"). The inverse of [cantPlayCardsFromHand]: blocks casts
    // from every zone EXCEPT the hand. Read by the non-hand CastFromZoneEnumerator to suppress
    // graveyard/exile/library-top/command-zone casts; hand casts stay available.
    val restrictedToHandCasting: Boolean by lazy {
        state.getEntity(playerId)?.has<CantCastFromNonHandZonesComponent>() == true
    }

    internal val announcedCharacteristicsOffered: Set<com.wingedsheep.engine.legalactions.enumerators.CharacteristicsAnnouncement> by lazy {
        com.wingedsheep.engine.legalactions.enumerators.CharacteristicsAnnouncement.offeredIn(this)
    }

    // Whether any per-spell cast restriction (Mana Maze, PlayersCantCastSpells) is in play at all —
    // a cheap guard so cantCastSpell() stays O(1) when none exists (the common case).
    val perSpellCastRestrictionPresent: Boolean by lazy {
        repriced?.perSpellCastRestrictionPresent ?: castPermissionUtils.anyPerSpellCastRestrictionPresent(state)
    }

    /**
     * Whether this player can't cast the specific card [cardId] right now, whichever of its faces it
     * would be cast as — the blanket lock or a blanket [PlayersCantCastSpells]. Every
     * cast-enumeration site that has a candidate card consults this, so the prohibitions are
     * honoured across every casting zone. Whatever reads the spell itself (a filtered
     * [PlayersCantCastSpells] or per-turn cap, Mana Maze's color sharing, CR 205.4e's legendary
     * sorceries) depends on the face being cast, so it is applied to the final offers instead
     * (`CastPermissionUtils.blockedByResolvedCastRestriction`).
     */
    fun cantCastSpell(cardId: EntityId): Boolean =
        cantCastSpells ||
            // "… and can't play it" on this very hand object (Firestorm Phoenix) — one component
            // lookup, so it stays cheap on the per-card enumeration path.
            com.wingedsheep.engine.mechanics.HandObjectRestrictions.isCantBePlayed(state, cardId) ||
            (perSpellCastRestrictionPresent &&
                castPermissionUtils.spellSpecificallyRestricted(state, playerId, cardId))

    // A battlefield [MayCastWithoutPayingManaCost] source is granting the player permission to
    // cast a spell without paying its mana cost (e.g., Weftwalking on the first spell of the
    // player's own turn). Surfaced as its own [CastSpell.useWithoutPayingManaCost] action
    // variant in CastSpellEnumerator, distinct from [alternativeCastingCosts] so the player can
    // choose between this free cast and any Jodah-style alternative (CR 118.9a — only one
    // alternative cost can apply to a cast, and which one is the player's choice).
    val freeCastPermissionAvailable: Boolean by lazy {
        costCalculator.hasFreeCastPermission(state, playerId)
    }

    /**
     * Whether a battlefield [MayCastWithoutPayingManaCost] source grants this player permission to
     * cast the specific card [cardId] for free. Unlike [freeCastPermissionAvailable] (a generic
     * "any free-cast source exists?" probe), this honors a source's spell filter — e.g.
     * Dracogenesis only frees Dragon spells. The filter judges the face being cast, [castAs], when there
     * is one: As Foretold frees a split half by that half's mana value, not the card's (CR 709.3a).
     */
    fun freeCastPermissionFor(
        cardId: EntityId,
        castFromZone: com.wingedsheep.sdk.core.Zone = com.wingedsheep.sdk.core.Zone.HAND,
        castAs: com.wingedsheep.sdk.model.CardDefinition? = null,
    ): Boolean {
        val cardDef = castAs ?: state.getEntity(cardId)
            ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) }
            ?: return costCalculator.hasFreeCastPermission(state, playerId, null, castFromZone)
        return costCalculator.hasFreeCastPermission(state, playerId, cardDef, castFromZone)
    }

    /**
     * The mana a cast of [cardDef] "without paying its mana cost" from [fromZone] still owes: {0}
     * unless a cost increase applies to it (CR 601.2f) — see [CostCalculator.calculateFreeCastCost].
     */
    fun freeCastCost(
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        fromZone: com.wingedsheep.sdk.core.Zone,
        spellId: EntityId? = null,
    ): com.wingedsheep.sdk.core.ManaCost =
        cardDef?.let { costCalculator.calculateFreeCastCost(state, it, playerId, fromZone = fromZone, spellId = spellId) }
            ?: com.wingedsheep.sdk.core.ManaCost.ZERO

    /** [freeCastCost], open to the taxes and discounts the offer still has to add. */
    internal fun freeCastPricing(
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        fromZone: com.wingedsheep.sdk.core.Zone,
        spellId: EntityId? = null,
    ): CostCalculator.TargetPricedCost = costCalculator.openPrice(state, playerId, spellId) { calculator ->
        cardDef?.let { calculator.calculateFreeCastCost(state, it, playerId, fromZone = fromZone, spellId = spellId) }
            ?: com.wingedsheep.sdk.core.ManaCost.ZERO
    }

    /**
     * What conditional mana ("spend this mana only to …") is judged against when it pays for [cardId]
     * cast from where it is now. The enumerators' half of `CastCostPayer.spellPaymentContext`: a price
     * checked without it leaves restricted mana out, and the cast it could pay for is never offered.
     * [spell] and [colors] are the card's, or those of the face of it being cast.
     */
    fun paymentFor(
        cardId: EntityId,
        colors: Set<Color> = state.projectedState.colorSetOf(cardId),
        isKicked: Boolean = false,
        isDisturbCast: Boolean = false,
        isFlashbackCast: Boolean = false,
    ): SpellPaymentContext? = state.getEntity(cardId)?.get<CardComponent>()
        ?.let { paymentFor(cardId, it, colors, isKicked, isDisturbCast, isFlashbackCast) }

    /** [paymentFor] the card cast as its other face, [face]. */
    fun paymentForFace(cardId: EntityId, face: com.wingedsheep.sdk.model.CardDefinition): SpellPaymentContext? =
        state.getEntity(cardId)?.get<CardComponent>()
            ?.let { paymentFor(cardId, it.asFace(face), state.projectedState.spellColors(playerId, face.colors, cardId)) }

    /** [paymentFor] the card as the face or form in [spell], when the caster announces other than its own. */
    fun paymentFor(
        cardId: EntityId,
        spell: CardComponent,
        colors: Set<Color> = state.projectedState.colorSetOf(cardId),
        isKicked: Boolean = false,
        isDisturbCast: Boolean = false,
        isFlashbackCast: Boolean = false,
    ): SpellPaymentContext {
        fun isIn(zone: Zone) = state.turnOrder.any { cardId in state.getZone(ZoneKey(it, zone)) }
        return spellPaymentContextFor(
            spell, caster = playerId, subtypes = spellSubtypesOf(state, playerId, spell), colors = colors,
            isOwnCommander = state.getEntity(cardId)?.get<CommanderComponent>()?.ownerId == playerId,
            hasGrantedAbility = {
                cardRegistry.getCard(spell.cardDefinitionId)
                    ?.let { grantedKeywordResolver.findGrant(state, playerId, it, null, cardId) } != null
            },
            isKicked = isKicked || costCalculator.stickerKicks > 0, isDisturbCast = isDisturbCast, isFlashbackCast = isFlashbackCast,
            spellCard = state.objectRef(cardId), isFromExile = isIn(Zone.EXILE), isFromHand = isIn(Zone.HAND),
            isFromGraveyard = cardId in state.getGraveyard(playerId), isFromAnyGraveyard = isIn(Zone.GRAVEYARD),
        )
    }

    private val grantsAssist by lazy { Assist.grants(state, playerId, cardRegistry).isNotEmpty() }
    private val helperMana by lazy { Assist.reach(state, playerId, manaSolver) }

    /** Only the spell being priced can contribute its printed assist to the offer. */
    fun assistReach(payment: SpellPaymentContext?): Int =
        if (payment?.keywords?.contains(Keyword.ASSIST) == true || grantsAssist) helperMana else 0

    /**
     * Whether the player, helped by one other player if the spell has assist, can pay [cost] for a spell.
     * [payingIn] is the state the caster pays in, which can allow fewer mana sources than [state]
     * ("Spend only mana produced by creatures to cast this spell").
     */
    fun canPayForSpell(
        payingIn: GameState,
        cost: com.wingedsheep.sdk.core.ManaCost,
        payment: SpellPaymentContext?,
        assistLimit: Int = cost.genericAmount,
    ): Boolean {
        fun canPay(price: com.wingedsheep.sdk.core.ManaCost) =
            manaSolver.canPay(payingIn, playerId, price, spellContext = payment, precomputedSources = availableManaSources)
        if (canPay(cost)) return true
        val help = if (assistLimit > 0) minOf(assistReach(payment), assistLimit) else 0
        return help > 0 && canPay(cost.reduceGeneric(help))
    }

    /** Whether the player can pay [cost] from their available sources — trivially true for {0}. */
    fun canPayMana(
        cost: com.wingedsheep.sdk.core.ManaCost,
        spellContext: com.wingedsheep.engine.mechanics.mana.SpellPaymentContext? = null,
    ): Boolean = cost.isEmpty() ||
        manaSolver.canPay(state, playerId, cost, spellContext = spellContext, precomputedSources = availableManaSources)

    // Alternative casting costs from battlefield permanents (e.g., Jodah's WUBRG, or Conspiracy
    // Unraveler's "collect evidence 10" in the grant's non-mana half).
    val alternativeCastingCosts: List<CostCalculator.AlternativeCastingCostGrant> by lazy {
        costCalculator.findAlternativeCastingCosts(state, playerId)
    }

    // Cycling prevention
    val cyclingPrevented by lazy {
        castPermissionUtils.isCyclingPrevented(state)
    }
}

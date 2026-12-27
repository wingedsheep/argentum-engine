package com.wingedsheep.engine.legalactions.utils

import com.wingedsheep.engine.mechanics.commandZoneActivatedGrants
import com.wingedsheep.engine.mechanics.forEachCommandZoneRule
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.mechanics.GraveyardPlay
import com.wingedsheep.engine.mechanics.cost.ManaSymbolCosts
import com.wingedsheep.engine.mechanics.forEachStackStatic
import com.wingedsheep.engine.mechanics.matchesStaticGroup
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.mechanics.optout.StaticEffectOptOuts
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.engine.state.components.battlefield.liveStaticAbilities
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.manaAbilitySourceAllowed
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.handlers.actions.spell.CastZoneResolver
import com.wingedsheep.engine.handlers.actions.spell.altAllows
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.mechanics.CastCharacteristics
import com.wingedsheep.engine.handlers.effects.permanent.types.buildCardComponentForDfcFace
import com.wingedsheep.engine.handlers.effects.permanent.types.dfcBackFaceManaValue
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.engine.state.ZoneKey

import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.engine.mechanics.layers.LayerTimestamps
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.mana.anyTargetInGroup
import com.wingedsheep.engine.mechanics.mana.isSelfManaGrant
import com.wingedsheep.engine.mechanics.mana.selfGrantedManaAbilities
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.PendingOneSpellAnyManaType
import com.wingedsheep.engine.state.components.battlefield.CastFromTopOfLibraryUsesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.LoyaltyAllowance
import com.wingedsheep.engine.state.components.battlefield.TimestampComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.player.CantCastSpellsComponent
import com.wingedsheep.engine.state.components.player.bindingCastBans
import com.wingedsheep.engine.state.components.player.CantCastFromNonHandZonesComponent
import com.wingedsheep.engine.state.components.player.EquipActivationsThisTurnComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.manaCostOrNull
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ActivatedAbilityReach
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.CantCastSpellsSharingColorWithLastCast
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.LoyaltyActivationPermission
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.EquipAbilitiesAtInstantSpeed
import com.wingedsheep.sdk.scripting.FreeCyclingCosts
import com.wingedsheep.sdk.scripting.FreeFirstEquipEachTurn
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary
import com.wingedsheep.engine.handlers.actions.spell.allowsLand
import com.wingedsheep.sdk.scripting.PlotFromTopOfLibrary
import com.wingedsheep.engine.mechanics.FlashTypeGrants
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.PreventCycling
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.RestrictSpellsCastPerTurn
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.OnceOnlyAbilityKind
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition

/**
 * Extracted permission-checking helpers from LegalActionsCalculator: per-player cast locks, flash
 * grants, cost modifiers, play-from-zone permissions, etc. Whether an ability's own
 * [ActivationRestriction]s or a spell's own cast restrictions hold is the
 * [com.wingedsheep.engine.legality.LegalityKernel]'s question, not this class's.
 */
class CastPermissionUtils(
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator,
    private val conditionEvaluator: ConditionEvaluator
) {
    private val castZones by lazy {
        CastZoneResolver(cardRegistry, conditionEvaluator, LegalityKernel(cardRegistry, conditionEvaluator))
    }

    /**
     * Whether [playerId] has already cast as many spells this turn as an *unfiltered*
     * [RestrictSpellsCastPerTurn] permanent allows — the blanket lock that blocks every spell.
     * Filtered caps (Phyrexian Censor's "non-Phyrexian") depend on which spell is being cast and
     * live in [reachedFilteredSpellCaps]. Which caps bind [playerId] is the
     * [RestrictSpellsCastPerTurn.affected] who-axis, read relative to each source's controller
     * (Yawgmoth's Agenda binds only its controller, High Noon every player, Curse of Exhaustion
     * the enchanted player).
     *
     * When several such permanents apply, the most restrictive (smallest
     * [RestrictSpellsCastPerTurn.maxPerTurn]) applies. Returns false when no permanent restricts
     * [playerId].
     */
    fun hasReachedSpellCastLimit(state: GameState, playerId: EntityId): Boolean {
        val limit = spellCastCapsBinding(state, playerId)
            .filter { it.spellFilter == GameObjectFilter.Any }
            .minOfOrNull { it.maxPerTurn } ?: return false
        val castThisTurn = state.playerSpellsCastThisTurn[playerId] ?: 0
        return castThisTurn >= limit
    }

    /**
     * The per-spell half of the [RestrictSpellsCastPerTurn] cap: the filters of the *filtered* caps
     * binding [playerId] under which they have already cast [RestrictSpellsCastPerTurn.maxPerTurn]
     * spells this turn (read off the turn's cast records). Another spell can't be cast if it matches
     * one of them; a spell none of them matches is never blocked.
     */
    private fun reachedFilteredSpellCaps(state: GameState, playerId: EntityId): List<GameObjectFilter> {
        val caps = spellCastCapsBinding(state, playerId).filter { it.spellFilter != GameObjectFilter.Any }
        if (caps.isEmpty()) return emptyList()
        val records = state.spellsCastThisTurnByPlayer[playerId] ?: emptyList()
        val context = PredicateContext(controllerId = playerId)
        return caps.filter { cap ->
            records.count { predicateEvaluator.matchesFilter(it, cap.spellFilter, context, state) } >= cap.maxPerTurn
        }.map { it.spellFilter }
    }

    /**
     * Every [RestrictSpellsCastPerTurn] binding [playerId]: those whose
     * [RestrictSpellsCastPerTurn.affected] group, read relative to the source's (projected)
     * controller, includes [playerId].
     */
    private fun spellCastCapsBinding(state: GameState, playerId: EntityId): List<RestrictSpellsCastPerTurn> {
        val projected = state.projectedState
        return projected.staticAbilityHolders(state, cardRegistry).flatMap { entityId ->
            val container = state.getEntity(entityId) ?: return@flatMap emptyList()
            val cardDef = container.faceUpCardDefinition(cardRegistry) ?: return@flatMap emptyList()
            val caps = cardDef.liveStaticAbilities(state, entityId).filterIsInstance<RestrictSpellsCastPerTurn>()
            if (caps.isEmpty()) return@flatMap emptyList()
            val controller = projected.getController(entityId)
                ?: container.get<ControllerComponent>()?.playerId
                ?: return@flatMap emptyList()
            caps.filter { affectedPlayerMatches(it.affected, controller, playerId, state, entityId) }
        }
    }

    /**
     * Mana Maze ([CantCastSpellsSharingColorWithLastCast]): the colors no spell may share right now —
     * those of the spell most recently cast this turn ([GameState.lastCastSpellColors]) while some
     * permanent on the battlefield has that static ability. Empty when nothing is locked, so a
     * colorless spell, which shares no color, is always castable.
     */
    private fun colorsLockedByMostRecentCast(state: GameState): Set<Color> {
        val lastColors = state.lastCastSpellColors
        if (lastColors.isNullOrEmpty()) return emptySet()
        val restrictionActive = state.getBattlefield().any { permanentId ->
            val cardDef = state.faceUpCardDefinition(permanentId, cardRegistry)
            cardDef?.liveStaticAbilities(state, permanentId)?.any { it is CantCastSpellsSharingColorWithLastCast } == true
        }
        return if (restrictionActive) lastColors else emptySet()
    }

    /**
     * The reason [playerId] can't cast [spellCardId] right now, or `null` if they can. The single
     * cast-legality chokepoint: every cast enumerator (via [EnumerationContext.cantCastSpell]) and
     * [com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler] route through here, so a new
     * cast restriction is enforced uniformly across every casting zone (hand, flashback, harmonize,
     * exile, top of library) by adding a case here — not by sprinkling checks at each site.
     *
     * Folds the blanket per-player locks (a [CantCastSpellsComponent] from a Silence-style effect,
     * the [RestrictSpellsCastPerTurn] per-turn limit) and the per-spell static restrictions
     * (Mana Maze's [CantCastSpellsSharingColorWithLastCast], any [PlayersCantCastSpells]).
     */
    fun reasonCannotCast(
        state: GameState, playerId: EntityId, spellCardId: EntityId,
        action: CastSpell = CastSpell(playerId, spellCardId)
    ): String? = castFaceZoneFailure(state, action) ?: castProhibition(state, playerId, spellCardId, action)

    /**
     * [reasonCannotCast] without the face/zone shape of the proposed cast: only the prohibitions —
     * bans, [PlayersCantCastSpells], hand-only casting, per-turn limits, Mana Maze, the legendary
     * sorcery rule. A cast an effect makes while resolving asks this before its half or face is
     * chosen, so a split card or Room is still offered when nothing forbids it.
     */
    fun castProhibition(
        state: GameState, playerId: EntityId, spellCardId: EntityId,
        action: CastSpell = CastSpell(playerId, spellCardId)
    ): String? {
        proposedSpellRestriction(state, action)?.let { return it }
        // "… and can't play it" on this very hand object (Firestorm Phoenix).
        if (com.wingedsheep.engine.mechanics.HandObjectRestrictions.isCantBePlayed(state, spellCardId)) {
            return "That card can't be played right now"
        }
        // Avatar's Wrath: "your opponents can't cast spells from anywhere other than their hands"
        // for a duration — any non-hand cast (flashback, foretell, cascade from exile, …).
        if (state.getEntity(playerId)?.has<CantCastFromNonHandZonesComponent>() == true &&
            spellCardId !in state.getZone(ZoneKey(playerId, Zone.HAND))
        ) {
            return "You can't cast spells from anywhere other than your hand right now"
        }
        if (hasReachedSpellCastLimit(state, playerId)) {
            return "You can't cast another spell this turn"
        }
        return null
    }

    /**
     * Why the half [action] names can't be cast from the zone its card is in, or null. Today that is
     * aftermath (CR 702.127a): "this half of this split card can't be cast from any zone other than
     * a graveyard". Like [blockedByResolvedCastRestriction] it depends on the chosen face, so the
     * legal-action enumerator applies it to its final offers and the cast validator reaches it here.
     */
    fun castFaceZoneFailure(state: GameState, action: CastSpell): String? {
        val card = state.getEntity(action.cardId)?.get<CardComponent>() ?: return null
        com.wingedsheep.engine.mechanics.SplitSpellCasts.choiceFailure(state, cardRegistry.getCard(card.cardDefinitionId), action)?.let { return it }
        if (action.faceIndex == null) return null
        return com.wingedsheep.engine.mechanics.AftermathCasts.zoneFailure(
            state, cardRegistry.getCard(card.cardDefinitionId), action
        )
    }

    /**
     * Whether [action]'s proposed spell is prohibited by a restriction that reads the spell itself:
     * a resolved ban on the player ([CantCastSpellsComponent]), a [PlayersCantCastSpells] static, a
     * filtered [RestrictSpellsCastPerTurn] cap, Mana Maze's color lock, or the legendary sorcery
     * rule (CR 205.4e). All are checked after the cast's face/alternative cost has been chosen
     * (CR 601.2e: legality is judged on the spell as proposed), so a prohibited front never hides a
     * legal Adventure, Omen, split half, back face or face-down cast — Codie's "can't cast permanent
     * spells" leaves an Adventure's instant half castable, and Deafening Silence leaves the creature
     * castable when the Adventure no longer is. In enumeration this runs on the final offers; pass
     * [staticRestrictionPresent] from the per-pass cache there so an empty board skips the scan.
     */
    fun blockedByResolvedCastRestriction(
        state: GameState, action: CastSpell,
        staticRestrictionPresent: Boolean = true,
    ): Boolean = proposedSpellRestriction(state, action, staticRestrictionPresent) != null

    private fun announcedFace(state: GameState, action: CastSpell, current: CardComponent): CardComponent {
        val definition = cardRegistry.getCard(current.cardDefinitionId)
        val face = action.faceIndex?.let { definition?.cardFaces?.getOrNull(it) }
        val back = (if (action.useAlternativeCost && action.altAllows(AlternativeCostType.DISTURB)) {
            castZones.disturbCastFace(state, action.playerId, action.cardId)
        } else null) ?: (if (action.useAlternativeCost && action.altAllows(AlternativeCostType.MODAL_BACK_FACE)) {
            castZones.modalBackCastFace(state, action.playerId, action.cardId)
        } else null) ?: castZones.permissionTransformedCastFace(state, action.playerId, action.cardId)
        return when {
            action.castFaceDown -> com.wingedsheep.engine.mechanics.FaceDownSpell.characteristics(current)
            face != null -> current.copy(
                name = face.name, manaCost = face.manaCost, typeLine = face.typeLine,
                colors = face.manaCost.colors, baseStats = null, baseKeywords = face.keywords,
                baseFlags = emptySet(), manaValueOverride = null
            )
            back != null && definition != null -> buildCardComponentForDfcFace(current, back, dfcBackFaceManaValue(definition, current.manaValue))
            else -> current
        }
    }

    private fun proposedSpellRestriction(
        state: GameState, action: CastSpell,
        staticRestrictionPresent: Boolean = true,
    ): String? {
        if (GraveyardPlay.prohibited(state, action.playerId, action.cardId)) {
            return "You can't cast spells from your graveyard"
        }
        val bans = state.bindingCastBans(action.playerId)
        if (bans.any { it.spellFilter == GameObjectFilter.Any }) return BANNED
        val statics = if (staticRestrictionPresent) {
            applicablePlayersCantCastSpells(state, action.playerId, action.cardId)
        } else emptyList()
        val reachedCaps = if (staticRestrictionPresent) reachedFilteredSpellCaps(state, action.playerId) else emptyList()
        val lockedColors = if (staticRestrictionPresent) colorsLockedByMostRecentCast(state) else emptySet()
        val mayBeLegendary = state.getEntity(action.cardId)?.get<CardComponent>()?.let { card ->
            card.typeLine.isLegendary || cardRegistry.getCard(card.cardDefinitionId)?.cardFaces?.any { it.typeLine.isLegendary } == true
        } == true
        if (bans.isEmpty() && statics.isEmpty() && reachedCaps.isEmpty() && lockedColors.isEmpty() && !mayBeLegendary) return null
        statics.firstOrNull { it.second.spellFilter == GameObjectFilter.Any }?.let { return PROHIBITED }
        val announced = CastCharacteristics.announce(state, action, cardRegistry)
        val current = announced.getEntity(action.cardId)?.get<CardComponent>() ?: return null
        val castCard = announcedFace(state, action, current)
        if (lockedColors.isNotEmpty() &&
            state.projectedState.spellColors(action.playerId, castCard.colors, action.cardId).any { it in lockedColors }
        ) return SHARES_COLOR
        if (mayBeLegendary && lacksLegendaryControlForLegendarySpell(state, action.playerId, castCard)) return NEEDS_LEGENDARY
        // CR 202.3e: the proposed spell's mana value counts the X chosen for it (CR 601.2b precedes
        // the 601.2e legality check), so a mana-value restriction reads it. An enumerated offer has
        // no X yet: it is withheld only when the restriction holds at X = 0 and at an arbitrarily
        // large X, so a single-value or capped one leaves the offer up and validation rejects a
        // prohibited X.
        val xCount = if (castCard.manaValueOverride == null && castCard.manaCost.hasX) castCard.manaCost.xCount else 0
        fun restrictionWith(card: CardComponent): String? {
            // The marker hides a card in exile. A face-up spell proposed from there has a
            // name, even though viewers must keep seeing the hidden card until it is cast.
            val faceUp = !action.castFaceDown && announced.getEntity(action.cardId)?.has<FaceDownComponent>() == true
            val matchingState = if (card == current && !faceUp) announced else announced.updateEntity(action.cardId) {
                if (faceUp) it.without<FaceDownComponent>().with(card) else it.with(card)
            }
            // The candidate is outside the battlefield; the existing projection is sufficient and
            // its absence for this entity makes the predicate read the announced CardComponent.
            val banned = bans.any { ban ->
                predicateEvaluator.matches(
                    matchingState, state.projectedState, action.cardId, ban.spellFilter,
                    PredicateContext(controllerId = ban.controllerId ?: action.playerId, sourceId = ban.sourceId)
                )
            }
            if (banned) return BANNED
            // `sourceId` is the *granting* permanent, not the spell: a source-relative predicate in
            // a continuous cast prohibition can only mean "relative to the permanent printing it"
            // (Circu, Dimir Lobotomist's CardPredicate.SharesNameWithLinkedExile).
            val prohibited = statics.any { (permanentId, sa) ->
                predicateEvaluator.matches(
                    matchingState, state.projectedState, action.cardId, sa.spellFilter,
                    PredicateContext(controllerId = action.playerId, sourceId = permanentId)
                )
            }
            if (prohibited) return PROHIBITED
            val capped = reachedCaps.any { filter ->
                predicateEvaluator.matches(
                    matchingState, state.projectedState, action.cardId, filter, PredicateContext(controllerId = action.playerId)
                )
            }
            return if (capped) CAPPED else null
        }
        if (xCount == 0) return restrictionWith(castCard)
        fun withX(x: Int) = castCard.copy(manaValueOverride = castCard.manaValue + x * xCount)
        val chosenX = action.xValue
        if (chosenX != null) return restrictionWith(withX(chosenX))
        val atZero = restrictionWith(withX(0)) ?: return null
        return if (restrictionWith(withX(UNBOUNDED_X)) != null) atZero else null
    }

    /**
     * CR 205.4e: an instant or sorcery spell with the "legendary" supertype can be cast only if its
     * controller controls a legendary creature or a legendary planeswalker. Returns true when the
     * proposed [spell] is one and [playerId] controls neither — i.e. the cast must be blocked.
     */
    private fun lacksLegendaryControlForLegendarySpell(state: GameState, playerId: EntityId, spell: CardComponent): Boolean {
        val typeLine = spell.typeLine
        if (!typeLine.isLegendary) return false
        if (!typeLine.isInstant && !typeLine.isSorcery) return false
        return !controlsLegendaryCreatureOrPlaneswalker(state, playerId)
    }

    /**
     * Whether [playerId] controls at least one legendary creature or legendary planeswalker, read
     * from projected state (CR 205.4e). Type, supertype, and control can all be altered by
     * continuous effects, so this must go through the projection rather than base components.
     */
    fun controlsLegendaryCreatureOrPlaneswalker(state: GameState, playerId: EntityId): Boolean {
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).any { id ->
            projected.isLegendary(id) && (projected.isCreature(id) || projected.isPlaneswalker(id))
        }
    }

    /**
     * The slice of [reasonCannotCast] that the enumerators prune on before pricing a card: a blanket
     * [PlayersCantCastSpells] such as Grand Abolisher's, which no face escapes. Everything that reads
     * the spell itself depends on the face being cast, so it is left to
     * [blockedByResolvedCastRestriction] on the final offers. Separated from the blanket
     * per-player locks so enumeration can cache the latter once per pass and only pay the
     * per-card scan when [anyPerSpellCastRestrictionPresent] says a relevant static is in play.
     */
    fun spellSpecificallyRestricted(state: GameState, playerId: EntityId, spellCardId: EntityId): Boolean =
        applicablePlayersCantCastSpells(state, playerId, spellCardId)
            .any { it.second.spellFilter == GameObjectFilter.Any }

    /**
     * Cheap guard: does any battlefield permanent (or emblem, or card in the command zone) carry a
     * per-spell cast restriction ([CantCastSpellsSharingColorWithLastCast], [PlayersCantCastSpells],
     * a filtered [RestrictSpellsCastPerTurn])? Lets enumeration skip the per-card
     * [spellSpecificallyRestricted] scan entirely in the common case where none is in play. Cached
     * once per enumeration pass by [EnumerationContext].
     */
    fun anyPerSpellCastRestrictionPresent(state: GameState): Boolean {
        state.forEachCommandZoneRule<PlayersCantCastSpells> { _, _, _ -> return true }
        return state.getBattlefield().any { id ->
            val cardDef = state.faceUpCardDefinition(id, cardRegistry)
            cardDef?.liveStaticAbilities(state, id)?.any {
                it is CantCastSpellsSharingColorWithLastCast || it is PlayersCantCastSpells ||
                    (it is RestrictSpellsCastPerTurn && it.spellFilter != GameObjectFilter.Any)
            } == true
        } || state.emblemStaticHolders.any { emblemId ->
            state.getEntity(emblemId)?.get<EmblemStaticAbilityComponent>()
                ?.abilities?.any { it is PlayersCantCastSpells } == true
        }
    }

    /**
     * The [PlayersCantCastSpells] statics that apply to [castingPlayerId] casting [spellCardId],
     * paired with the source granting each — every ability of a battlefield permanent, an emblem or
     * a card it functions on in the command zone whose
     * [affected][PlayersCantCastSpells.affected] group (relative to the granter's controller)
     * includes the caster, whose [condition][PlayersCantCastSpells.condition] holds in the
     * controller's context (the caster's, with [conditionFromCaster][PlayersCantCastSpells.conditionFromCaster]),
     * and whose [fromZones][PlayersCantCastSpells.fromZones] include the zone the card is cast from.
     * The [spellFilter][PlayersCantCastSpells.spellFilter] is left to [proposedSpellRestriction],
     * which matches it against the face actually being cast. Control is read from projected
     * state; face-down permanents (no abilities) are skipped.
     */
    private fun applicablePlayersCantCastSpells(
        state: GameState,
        castingPlayerId: EntityId,
        spellCardId: EntityId
    ): List<Pair<EntityId, PlayersCantCastSpells>> {
        val projected = state.projectedState
        var applicable: MutableList<Pair<EntityId, PlayersCantCastSpells>>? = null
        fun consider(sourceId: EntityId, sa: PlayersCantCastSpells, controller: EntityId) {
            if (StaticEffectOptOuts.ignored(state, castingPlayerId, sourceId)) return
            if (!affectedPlayerMatches(sa.affected, controller, castingPlayerId, state, sourceId)) return
            // The "where" axis (Soulless Jailer's "from graveyards or exile"): the card is read
            // in the zone it is being cast from — this check runs before it moves to the stack.
            val fromZones = sa.fromZones
            if (fromZones != null) {
                val castFrom = state.zones.entries.firstOrNull { spellCardId in it.value }?.key?.zoneType
                if (castFrom !in fromZones) return
            }
            val condition = sa.condition
            if (condition != null) {
                // A caster-relative gate (Dosan's "during their own turns") reads the
                // condition from the restricted player's seat, not the granter's.
                val ctx = EffectContext(
                    sourceId = sourceId,
                    controllerId = if (sa.conditionFromCaster) castingPlayerId else controller,
                    candidatePlayerId = castingPlayerId,
                )
                if (!conditionEvaluator.evaluate(state, condition, ctx)) return
            }
            (applicable ?: mutableListOf<Pair<EntityId, PlayersCantCastSpells>>().also { applicable = it })
                .add(sourceId to sa)
        }
        for (permanentId in projected.staticAbilityHolders(state, cardRegistry)) {
            val container = state.getEntity(permanentId) ?: continue
            if (container.has<FaceDownComponent>()) continue
            val cardDef = container.get<CardComponent>()
                ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: continue
            for (sa in cardDef.liveStaticAbilities(state, permanentId)) {
                if (sa !is PlayersCantCastSpells) continue
                val controller = projected.getController(permanentId)
                    ?: container.get<ControllerComponent>()?.playerId
                    ?: continue
                consider(permanentId, sa, controller)
            }
        }
        // An emblem's own static (Narset Transcendent's "Your opponents can't cast noncreature
        // spells") reads exactly like one printed on a permanent its controller controls (CR 114.4:
        // emblem abilities function in the command zone). Emblems sit in no zone, so the
        // battlefield walk above never reaches them.
        for (emblemId in state.emblemStaticHolders) {
            val container = state.getEntity(emblemId) ?: continue
            val statics = container.get<EmblemStaticAbilityComponent>() ?: continue
            val controller = container.get<ControllerComponent>()?.playerId ?: continue
            for (sa in statics.abilities) {
                if (sa is PlayersCantCastSpells) consider(emblemId, sa, controller)
            }
        }
        state.forEachCommandZoneRule<PlayersCantCastSpells> { source, owner, sa -> consider(source, sa, owner) }
        return applicable ?: emptyList()
    }

    /**
     * Whether [castingPlayerId] is in a prohibition's [affected] group, read relative to the
     * controller of [sourcePermanentId], the permanent carrying the static. [Player.EnchantedPlayer]
     * is the player that permanent (an Aura) is attached to — Overwhelming Splendor.
     */
    private fun affectedPlayerMatches(
        affected: Player,
        controllerId: EntityId,
        castingPlayerId: EntityId,
        state: GameState,
        sourcePermanentId: EntityId
    ): Boolean =
        when (affected) {
            is Player.You -> castingPlayerId == controllerId
            is Player.EachOpponent -> state.areOpponents(castingPlayerId, controllerId)
            is Player.ControllerOf -> when (affected.entity) {
                EffectTarget.EnchantedCreature, EffectTarget.EnchantedPermanent ->
                    state.getEntity(sourcePermanentId)?.get<AttachedToComponent>()?.targetId
                        ?.let(state.projectedState::getController) == castingPlayerId
                else -> false
            }
            is Player.EnchantedPlayer ->
                TargetResolutionUtils.enchantedPlayer(sourcePermanentId, state) == castingPlayerId
            // The player the source creature is attacking (a planeswalker's controller, a battle's
            // protector) — Wardscale Dragon. A source that isn't attacking has no defending player.
            is Player.DefendingPlayer ->
                TargetResolutionUtils.defendingPlayerOfAttacker(state, sourcePermanentId) == castingPlayerId
            is Player.Each, is Player.Any, is Player.ActivePlayerFirst, is Player.EachStartingWithYou,
            is Player.EachStartingWithNextOpponent -> true
            // Target-bound references (TargetPlayer, …) have no meaning for a continuous static.
            else -> false
        }

    fun hasPlayFromTopOfLibrary(state: GameState, playerId: EntityId): Boolean {
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            if (cardDef.liveStaticAbilities(state, entityId).any { it is PlayFromTopOfLibrary }) {
                return true
            }
        }
        // An alternative-cost play-from-top permission (Gwenom, Remorseless) also lets any card be
        // played from the top — printed or granted durationally.
        return playFromTopAlternativeCost(state, playerId) != null
    }

    /**
     * The effective [com.wingedsheep.sdk.scripting.PlayFromTopWithAlternativeCost] permission
     * [playerId] holds over [libraryOwnerId]'s library (Gwenom's "play from the top; pay life equal
     * to a spell's mana value rather than its mana cost" over their own; Xanathar, Guild Kingpin's
     * over a target opponent's), or null. See [LibraryTopGrants.playFromTop].
     */
    fun playFromTopAlternativeCost(
        state: GameState,
        playerId: EntityId,
        libraryOwnerId: EntityId = playerId,
    ): com.wingedsheep.sdk.scripting.PlayFromTopWithAlternativeCost? =
        LibraryTopGrants.playFromTop(state, playerId, libraryOwnerId, cardRegistry)

    /**
     * Resolve a static ability that may be gated by a [com.wingedsheep.sdk.scripting.ConditionalStaticAbility]
     * (e.g. The Lunar Whale's "as long as it attacked this turn, you may play the top card of your
     * library"). Returns the underlying ability when it is currently active: unconditional abilities
     * pass through unchanged, while a conditional one is honored only while its condition holds
     * against the granting permanent ([sourceId], controlled by [playerId]). Returns null when a
     * conditional gate is currently false.
     */
    private fun activeStaticAbility(
        state: GameState,
        ability: com.wingedsheep.sdk.scripting.StaticAbility,
        sourceId: EntityId,
        playerId: EntityId
    ): com.wingedsheep.sdk.scripting.StaticAbility? = when (ability) {
        is com.wingedsheep.sdk.scripting.ConditionalStaticAbility -> {
            val context = EffectContext(sourceId = sourceId, controllerId = playerId)
            if (conditionEvaluator.evaluate(state, ability.condition, context)) ability.ability else null
        }
        else -> ability
    }

    /**
     * Whether [playerId] may play [landCardId] — the land on top of their library — through a
     * [PlayLandsAndCastFilteredFromTopOfLibrary] permission whose `landFilter` it matches (Isu the
     * Abominable: snow lands only), or through Gwenom's play-anything permission.
     */
    fun hasPlayLandsFromTopOfLibrary(state: GameState, playerId: EntityId, landCardId: EntityId): Boolean {
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            if (cardDef.liveStaticAbilities(state, entityId).any {
                    val active = activeStaticAbility(state, it, entityId, playerId)
                    active is PlayLandsAndCastFilteredFromTopOfLibrary && 
                        active.allowsLand(predicateEvaluator, state, playerId, entityId, landCardId)
                }) {
                return true
            }
        }
        // "You may play cards from the top of your library" (Gwenom) also permits land plays from top.
        return playFromTopAlternativeCost(state, playerId) != null
    }

    /**
     * Every live [PlayLandsAndCastFilteredFromTopOfLibrary] spell filter [playerId] controls. A list,
     * not the first match: Isu's snow spells and Glarb's mana value 4+ spells are separate
     * permissions, and a lands-only grant (a null `spellFilter`) contributes nothing.
     */
    fun getCastFilteredFromTopOfLibraryFilters(state: GameState, playerId: EntityId): List<GameObjectFilter> {
        val filters = mutableListOf<GameObjectFilter>()
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            for (ability in cardDef.liveStaticAbilities(state, entityId)) {
                val active = activeStaticAbility(state, ability, entityId, playerId)
                if (active is PlayLandsAndCastFilteredFromTopOfLibrary &&
                    !(active.oncePerTurn && state.getEntity(entityId)?.has<com.wingedsheep.engine.state.components.battlefield.CastFromTopOfLibraryUsesThisTurnComponent>() == true)
                ) {
                    active.spellFilter?.let { filters += it }
                }
            }
        }
        return filters
    }

    /**
     * If [playerId] controls a permanent granting [PlotFromTopOfLibrary] (Fblthp), the filter the
     * top card must match to be plottable from the library; null if no such permission is active.
     */
    fun getPlotFromTopOfLibraryFilter(state: GameState, playerId: EntityId): GameObjectFilter? {
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            for (ability in cardDef.liveStaticAbilities(state, entityId)) {
                if (ability is PlotFromTopOfLibrary) return ability.filter
            }
        }
        return null
    }

    /**
     * Every live [CastSpellTypesFromTopOfLibrary] permission [playerId] controls, paired with the
     * permanent granting it. One entry per granting permanent rather than a single OR'd filter,
     * because a filter can be *source-relative* — Cemetery Illuminator's "shares a card type with a
     * card exiled with this creature" reads the granting permanent's own linked-exile pile, and
     * folding two permanents' filters into one loses which pile to read. The caller matches the top
     * card against each pair in turn; matching any of them is permission enough. Each entry carries
     * the permission's additional cost (Falco Spara's "by removing a counter from a creature you
     * control"), owed only when no cost-free permission also covers the card.
     */
    fun getCastFromTopOfLibraryGrants(
        state: GameState,
        playerId: EntityId
    ): List<TopOfLibraryCastGrant> = buildList {
        for (entityId in state.controlledBattlefield(playerId)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            for (wrapped in cardDef.liveStaticAbilities(state, entityId)) {
                // Honour a conditional gate (Zefram Cochrane's "during each of your turns") against
                // the granting permanent, exactly as CastZoneResolver's cast-time re-check does.
                val ability = activeStaticAbility(state, wrapped, entityId, playerId) ?: continue
                if (ability is CastSpellTypesFromTopOfLibrary) {
                    val uses = state.getEntity(entityId)
                        ?.get<CastFromTopOfLibraryUsesThisTurnComponent>()?.uses ?: 0
                    val maxCasts = ability.maxCastsPerTurn
                    if (maxCasts != null && uses >= maxCasts) continue
                    add(TopOfLibraryCastGrant(entityId, ability.filter, ability.additionalCost))
                }
            }
        }
    }

    /**
     * Whether [spellCardId] may be cast at instant speed by something other than a printed flash
     * keyword. Delegates to [FlashTypeGrants] — the shared decision `CastZoneResolver.hasGrantedFlash`
     * also uses, so enumeration and the authoritative cast-time re-check can never disagree.
     * [castFaceDown] asks about casting it face down (CR 708.4), [castAs] about casting another of
     * its faces.
     */
    fun hasGrantedFlash(
        state: GameState, spellCardId: EntityId, casterId: EntityId, castFaceDown: Boolean = false,
        castAs: CardDefinition? = null,
    ): Boolean =
        FlashTypeGrants.hasGrantedFlash(
            castFaceDown = castFaceDown,
            castAs = castAs,
            state = state,
            spellCardId = spellCardId,
            casterId = casterId,
            cardRegistry = cardRegistry,
            predicateEvaluator = predicateEvaluator,
            conditionEvaluator = conditionEvaluator,
        )

    /**
     * The largest X in `0..maxX` at which [spellCardId] may be cast at instant speed by something
     * other than a printed flash keyword, or null when none — see [FlashTypeGrants.maxFlashX].
     */
    fun maxFlashX(state: GameState, spellCardId: EntityId, casterId: EntityId, maxX: Int): Int? =
        FlashTypeGrants.maxFlashX(
            state = state,
            spellCardId = spellCardId,
            casterId = casterId,
            maxX = maxX,
            cardRegistry = cardRegistry,
            predicateEvaluator = predicateEvaluator,
            conditionEvaluator = conditionEvaluator,
        )

    /**
     * True when [playerId] controls a permanent granting [EquipAbilitiesAtInstantSpeed]
     * (Forge Anew, Leonin Shikari) whose condition — if wrapped in [ConditionalStaticAbility]
     * (Forge Anew's "During your turn") — currently holds. Equip is otherwise sorcery-speed.
     */
    fun canEquipAtInstantSpeed(state: GameState, playerId: EntityId): Boolean =
        hasActiveControllerPermission(state, playerId) { it is EquipAbilitiesAtInstantSpeed }

    /**
     * True when [playerId] holds an instant-speed loyalty permission
     * ([com.wingedsheep.engine.state.components.player.LoyaltyActivationPermissionsComponent] —
     * Jace's Machinations) whose planeswalker filter matches [sourceId], read on projected state
     * from [playerId]'s perspective — or controls [sourceId] while an active instant-speed
     * [LoyaltyActivationPermission] static covers it (The Wandering Emperor, the turn she entered).
     * Lifts only the sorcery-timing half of CR 606.3; the caller still enforces the once-per-turn
     * limit.
     */
    fun canActivateLoyaltyAtInstantSpeed(state: GameState, playerId: EntityId, sourceId: EntityId): Boolean {
        val grants = state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.LoyaltyActivationPermissionsComponent>()
            ?.grants.orEmpty()
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        if (grants.any { grant ->
                grant.instantSpeed &&
                    predicateEvaluator.matches(state, state.projectedState, sourceId, grant.filter, context)
            }) return true
        if (state.projectedState.getController(sourceId) != playerId) return false
        var instantSpeed = false
        forEachStaticLoyaltyPermission(state, sourceId) { if (it.instantSpeed) instantSpeed = true }
        return instantSpeed
    }

    /**
     * True when [playerId] controls a permanent granting [FreeFirstEquipEachTurn] whose
     * condition (if any) currently holds. The caller still gates the discount on
     * `EquipActivationsThisTurnComponent.count == 0` so only the turn's *first* equip is free.
     */
    fun hasFreeFirstEquip(state: GameState, playerId: EntityId): Boolean =
        hasActiveControllerPermission(state, playerId) { it is FreeFirstEquipEachTurn }

    /**
     * The cycling cost [playerId] pays before cost increases and reductions: {0} when they control
     * an active [FreeCyclingCosts] grant (New Perspectives, condition holding), otherwise [printed]
     * with X substituted. The {0} is an alternative cost (CR 601.2f via CR 602.2b), so the caller
     * still applies [applyActivatedAbilityCostReduction] on top. An `{X}` cycling cost is free only
     * for X = 0 — an alternative cost without X sets X to 0 (CR 107.3), so announcing a larger X
     * opts out of the {0} and pays the printed cost. Shared by the enumerator and both cycling
     * handlers so the offered and paid costs agree; typecycling is cycling (CR 702.29e).
     */
    fun cyclingBaseCost(
        printed: ManaCost, xValue: Int?, state: GameState, playerId: EntityId, payPrintedCost: Boolean = false
    ): ManaCost {
        val x = xValue ?: 0
        if (!payPrintedCost && (!printed.hasX || x == 0) && hasFreeCycling(state, playerId)) return ManaCost.ZERO
        return printed.withXAs(x)
    }

    /**
     * The non-mana half of a cycling cost [playerId] still owes: [printed], or null when a
     * [FreeCyclingCosts] grant replaces the whole cycling cost with {0} — the same waiver
     * [cyclingBaseCost] makes for the mana half.
     */
    fun cyclingNonManaCost(
        printed: CostAtom?, state: GameState, playerId: EntityId, mana: ManaCost, payPrintedCost: Boolean = false
    ): CostAtom? {
        // An additional symbol cost is not part of the printed payment waived by New Perspectives.
        return ManaSymbolCosts.cycling(state, mana) ?: printed?.takeUnless { !payPrintedCost && hasFreeCycling(state, playerId) }
    }

    /** True when [playerId] controls a [FreeCyclingCosts] grant whose condition (if any) holds. */
    fun hasFreeCycling(state: GameState, playerId: EntityId): Boolean =
        hasActiveControllerPermission(state, playerId) { it is FreeCyclingCosts }

    /**
     * True when [playerId] controls a [com.wingedsheep.sdk.scripting.FreeKeywordCosts] grant for
     * [keyword] whose condition (if any) holds — Thick-Skinned Goblin lets them pay {0} rather than
     * an echo cost. Read by `PayOrSufferExecutor` as a keyword-cost payment resolves.
     */
    fun hasFreeKeywordCost(state: GameState, playerId: EntityId, keyword: com.wingedsheep.sdk.core.Keyword): Boolean =
        hasActiveControllerPermission(state, playerId) {
            it is com.wingedsheep.sdk.scripting.FreeKeywordCosts && it.keyword == keyword
        }

    /**
     * Total generic-mana reduction [playerId] has for activating equip abilities, summed across
     * every controlled [ReduceEquipCost] grant whose condition (if any) currently holds
     * (Éowyn, Lady of Rohan). Multiple sources stack additively. Returns 0 when none apply.
     */
    fun equipCostReduction(
        state: GameState,
        playerId: EntityId,
        equipTargetId: EntityId? = null,
        abilitySourceId: EntityId? = null
    ): Int =
        sumActiveEquipReductions(state, playerId, equipTargetId, abilitySourceId)

    /**
     * Reduce the generic portion of [cost] when [ability] is an equip ability and [playerId] has
     * one or more active [ReduceEquipCost] grants. Floors at {0} and leaves colored pips intact.
     * Shared by the enumerator (offered/displayed cost) and [ActivateAbilityHandler] (paid cost)
     * so the two always agree. Applied before [applyFreeFirstEquipDiscount].
     *
     * [equipTargetId] is the creature the equip ability targets, when known. A target-restricted
     * grant ([ReduceEquipCost.targetFilter]) only reduces the cost when the equip's target matches
     * its filter. Pass the chosen target at payment time so the paid cost is
     * exact; pass `null` at enumeration (before the target is chosen) to offer the discount
     * optimistically.
     *
     * [abilitySourceId] is the permanent whose equip ability is being activated. A self-restricted
     * grant ([ReduceEquipCost.onlyOwnEquip], Firion's token) only reduces its own bearer's equip
     * abilities, so it counts only when its bearer equals [abilitySourceId]; an others-restricted
     * grant ([ReduceEquipCost.onlyOtherEquip], Bladehold War-Whip) counts only when it doesn't.
     * Pass the ability's
     * source at both enumeration and payment.
     */
    fun applyEquipCostReduction(
        cost: AbilityCost,
        ability: ActivatedAbility,
        state: GameState,
        playerId: EntityId,
        equipTargetId: EntityId? = null,
        abilitySourceId: EntityId? = null
    ): AbilityCost {
        if (!ability.isEquipAbility) return cost
        val reduction = equipCostReduction(state, playerId, equipTargetId, abilitySourceId)
        if (reduction <= 0) return cost
        return when (cost) {
            is AbilityCost.Atom -> cost.manaCostOrNull
                ?.let { AbilityCost.Atom(CostAtom.Mana(it.reduceGeneric(reduction))) } ?: cost
            is AbilityCost.Composite -> {
                var applied = false
                AbilityCost.Composite(cost.costs.map { sub ->
                    val subMana = sub.manaCostOrNull
                    if (!applied && subMana != null) {
                        applied = true
                        AbilityCost.Atom(CostAtom.Mana(subMana.reduceGeneric(reduction)))
                    } else sub
                })
            }
            else -> cost
        }
    }

    /**
     * Replace [cost] with {0} when [ability] is an equip ability, [playerId] has an active
     * [FreeFirstEquipEachTurn] grant (Forge Anew), and this is their first equip this turn
     * (`EquipActivationsThisTurnComponent.count == 0`). Shared by the enumerator (offered/displayed
     * cost) and [ActivateAbilityHandler] (paid cost) so the two always agree. "Pay {0} rather than
     * pay the equip cost" is an alternative cost for the activation, so it replaces every part of
     * the equip cost, including nonmana costs such as paying life.
     */
    fun applyFreeFirstEquipDiscount(
        cost: AbilityCost,
        ability: ActivatedAbility,
        state: GameState,
        playerId: EntityId
    ): AbilityCost {
        if (!ability.isEquipAbility) return cost
        val activations = state.getEntity(playerId)?.get<EquipActivationsThisTurnComponent>()?.count ?: 0
        if (activations > 0) return cost
        if (!hasFreeFirstEquip(state, playerId)) return cost
        return AbilityCost.Atom(CostAtom.Mana(ManaCost.ZERO))
    }

    /**
     * Scan the permanents [playerId] controls (projected control, so a stolen New Perspectives or
     * Forge Anew grants its new controller) for a static ability matching [predicate], unwrapping a
     * [ConditionalStaticAbility] and evaluating its condition against the granting permanent. A
     * permanent that has lost all its abilities (Humility, Turn to Frog) grants nothing.
     */
    private fun hasActiveControllerPermission(
        state: GameState,
        playerId: EntityId,
        predicate: (com.wingedsheep.sdk.scripting.StaticAbility) -> Boolean
    ): Boolean {
        val projected = state.projectedState
        for (entityId in state.getBattlefield()) {
            if (projected.getController(entityId) != playerId) continue
            if (projected.hasNoPrintedAbilities(entityId)) continue
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            val classLevel = state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent>()?.currentLevel
            for (ability in cardDef.script.effectiveStaticAbilities(classLevel).withTextChangesOf(state, entityId)) {
                when (ability) {
                    is com.wingedsheep.sdk.scripting.ConditionalStaticAbility -> {
                        if (!predicate(ability.ability)) continue
                        val context = com.wingedsheep.engine.handlers.EffectContext(
                            sourceId = entityId,
                            controllerId = playerId,
                        )
                        if (conditionEvaluator.evaluate(state, ability.condition, context)) return true
                    }
                    else -> if (predicate(ability)) return true
                }
            }
        }
        return false
    }

    /**
     * Sum the [ReduceEquipCost] amounts across [playerId]'s battlefield, unwrapping a
     * [ConditionalStaticAbility] and evaluating its condition against the granting permanent.
     * Mirrors [hasActiveControllerPermission] but accumulates an amount instead of short-circuiting.
     */
    private fun sumActiveEquipReductions(
        state: GameState,
        playerId: EntityId,
        equipTargetId: EntityId?,
        abilitySourceId: EntityId? = null
    ): Int {
        var total = 0
        for (entityId in state.controlledBattlefield(playerId)) {
            // A self-restricted grant (onlyOwnEquip) only discounts its own bearer's equip
            // abilities; an others-restricted grant (onlyOtherEquip, Bladehold War-Whip) only
            // discounts every *other* permanent's. At enumeration the source is known (the
            // permanent whose ability is listed), so both stay exact.
            fun countsForSource(ability: com.wingedsheep.sdk.scripting.ReduceEquipCost): Boolean = when {
                abilitySourceId == null -> true
                ability.onlyOwnEquip -> entityId == abilitySourceId
                ability.onlyOtherEquip -> entityId != abilitySourceId
                else -> true
            }
            // Printed static abilities (from the card definition), plus any granted to this entity
            // (tokens have no CardDefinition — Firion's copy).
            val printed = state.functioningPrintedStatics(entityId, cardRegistry)
            val granted = state.projectedState.liveStaticGrantsOn(entityId)
            for (ability in printed + granted) {
                when (ability) {
                    is com.wingedsheep.sdk.scripting.ConditionalStaticAbility -> {
                        val inner = ability.ability as? com.wingedsheep.sdk.scripting.ReduceEquipCost ?: continue
                        if (!countsForSource(inner)) continue
                        if (!equipReductionApplies(state, playerId, entityId, inner, equipTargetId)) continue
                        val context = com.wingedsheep.engine.handlers.EffectContext(
                            sourceId = entityId,
                            controllerId = playerId
                        )
                        if (conditionEvaluator.evaluate(state, ability.condition, context)) total += inner.amount
                    }
                    is com.wingedsheep.sdk.scripting.ReduceEquipCost ->
                        if (countsForSource(ability) &&
                            equipReductionApplies(state, playerId, entityId, ability, equipTargetId)) total += ability.amount
                    else -> {}
                }
            }
        }
        return total
    }

    /**
     * Whether a [ReduceEquipCost] grant borne by [sourceId] applies to an equip activation.
     * Unrestricted grants (Éowyn) always apply. A target-restricted grant
     * ([ReduceEquipCost.targetFilter] — Cloud's "that target ~", Strong Back's "that target
     * enchanted creature") applies only when the equip's target matches the filter, evaluated
     * relative to the grant's bearer: at payment ([equipTargetId] known) the chosen target must
     * match; at enumeration ([equipTargetId] null) it applies optimistically whenever some creature
     * [playerId] controls — a permanent they could choose as the equip's target — matches, so the
     * discounted cost is never withheld before the target is chosen.
     */
    private fun equipReductionApplies(
        state: GameState,
        playerId: EntityId,
        sourceId: EntityId,
        grant: com.wingedsheep.sdk.scripting.ReduceEquipCost,
        equipTargetId: EntityId?
    ): Boolean {
        val filter = grant.targetFilter ?: return true
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        fun matches(id: EntityId) = predicateEvaluator.matches(state, projected, id, filter, context)
        return if (equipTargetId != null) matches(equipTargetId)
        else state.controlledBattlefield(playerId).any { projected.isCreature(it) && matches(it) }
    }

    /**
     * The value of an ability's `{X}` when its own text defines it (CR 107.3c) — Soul Foundry's
     * "X is the mana value of that card." — or null when X is the controller's choice (CR 107.3a),
     * which is every other ability.
     *
     * Evaluated against the source permanent, so a [DynamicAmount] that reads the source's
     * linked-exile pile, its counters, or the board resolves the way it would inside the ability's
     * effect. A negative amount is clamped to 0: `{X}` can never be a refund.
     */
    fun definedXValue(
        state: GameState,
        ability: ActivatedAbility,
        sourceId: EntityId?,
        controllerId: EntityId,
        xChoiceId: EntityId? = null,
    ): Int? {
        val amount = ability.xDefinedAs ?: return null
        fun price(player: EntityId, card: EntityId? = null): Int {
            val pipeline = card?.let {
                PipelineState(storedCollections = mapOf(ActivatedAbility.X_EXILED_CARD to listOf(it)))
            } ?: PipelineState.EMPTY
            return predicateEvaluator.amounts.evaluate(
                state, amount, EffectContext(sourceId = sourceId, controllerId = player, pipeline = pipeline)
            ).coerceAtLeast(0)
        }
        // Before announcement, the lowest price determines whether any activation is possible.
        if (ability.xExiledCardChoices != null) {
            if (xChoiceId != null) return price(controllerId, xChoiceId)
            return cardsDefiningX(state, ability, controllerId).minOfOrNull { price(controllerId, it) } ?: 0
        }
        if (ability.xPlayerChoices == null) return price(controllerId)
        if (xChoiceId != null) return price(xChoiceId)
        return playersDefiningX(state, ability, controllerId).minOfOrNull { price(it) }
    }

    fun cardsDefiningX(state: GameState, ability: ActivatedAbility, controllerId: EntityId): List<EntityId> {
        val filter = ability.xExiledCardChoices ?: return emptyList()
        val context = PredicateContext(controllerId = controllerId)
        return state.getExile(controllerId).filter {
            predicateEvaluator.matches(state, state.projectedState, it, filter, context)
        }
    }

    fun playersDefiningX(state: GameState, ability: ActivatedAbility, controllerId: EntityId): List<EntityId> =
        when (ability.xPlayerChoices) {
            Player.EachOpponent -> state.getOpponents(controllerId)
            Player.Each -> state.activePlayers
            else -> emptyList()
        }

    /**
     * The amount an activated ability's announced division divides ([AnnouncedDivision] — damage, or
     * counters), as known when the ability is activated, the moment its controller announces the
     * division (CR 601.2d). A fixed total is itself; a dynamic one is evaluated against the source
     * with the activation's X bound, so an X the text defines "as you activate this ability" (Lukka,
     * Bound to Ruin — `xDefinedAs` plus `dynamicTotal = XValue`, CR 107.3c) is the number offered,
     * validated and later dealt: the definition is bound onto the stack object as its X, so the
     * executor reads the same value. [chosenX] is the controller-announced X for an ability whose
     * cost has one.
     */
    fun divisionTotalAtActivation(
        state: GameState,
        division: Effect,
        ability: ActivatedAbility,
        sourceId: EntityId,
        controllerId: EntityId,
        chosenX: Int? = null
    ): Int {
        val x = definedXValue(state, ability, sourceId, controllerId) ?: chosenX
        val context = EffectContext(sourceId = sourceId, controllerId = controllerId, xValue = x)
        return AnnouncedDivision.total(state, division, context, predicateEvaluator.amounts)
    }

    /**
     * Substitute an ability's *defined* X (CR 107.3c) into the `{X}` symbols of its [cost], turning
     * `{X}, {T}` into `{3}, {T}` for an imprinted three-drop.
     *
     * This is the first step of the shared effective-cost pipeline — before the generic reductions,
     * the equip discounts and the colour relaxation — for two reasons. It has to run before them so
     * a reduction or a tax applies to the *resolved* total the way CR 601.2f expects (CR 602.2b
     * routes an activation cost through that same total-cost step), and it has to
     * run before anything reads the cost so that the X-choice pause, the affordability check and
     * the payment all see an ordinary fixed cost. That is what keeps a defined X out of the ~70
     * `CostAtom.Mana` read sites: none of them ever meets one.
     *
     * A cost with no mana component is returned unchanged — there are no `{X}` symbols to define,
     * and unlike a tax ([applyActivatedAbilityCostReduction]) a definition has nothing to add.
     */
    fun applyDefinedXValue(
        cost: AbilityCost,
        ability: ActivatedAbility,
        state: GameState,
        sourceId: EntityId?,
        controllerId: EntityId,
        xChoiceId: EntityId? = null,
    ): AbilityCost {
        val x = definedXValue(state, ability, sourceId, controllerId, xChoiceId) ?: return cost
        fun priceCounters(c: AbilityCost): AbilityCost = when (c) {
            is AbilityCost.Atom -> {
                val atom = c.atom as? CostAtom.PayPlayerCounters
                if (atom?.amount is DynamicAmount.XValue)
                    AbilityCost.Atom(atom.copy(amount = DynamicAmount.Fixed(x.coerceAtLeast(0))))
                else c
            }
            is AbilityCost.ExileXFromGraveyard -> if (c.linkToSource) c else
                com.wingedsheep.sdk.dsl.Costs.ExileFromGraveyard(x, c.filter)
            is AbilityCost.Composite -> c.copy(costs = c.costs.map(::priceCounters))
            else -> c
        }
        return priceCounters(mapFirstManaComponent(cost) { it.withXAs(x) } ?: cost)
    }

    /**
     * Whether [activatorId] may pay {0} for an ability of [onceOnlyKind]: they have a
     * [com.wingedsheep.sdk.scripting.FreeFirstOnceOnlyAbilityEachTurn] for it and have activated none
     * this turn. Paying either cost uses up the turn's first activation.
     */
    fun mayPayZeroForFirst(
        state: GameState,
        activatorId: EntityId,
        onceOnlyKind: OnceOnlyAbilityKind?,
    ): Boolean = onceOnlyKind != null &&
        state.getEntity(activatorId)
            ?.get<com.wingedsheep.engine.state.components.player.PermanentAbilitiesActivatedThisTurnComponent>()
            ?.onceOnlyKinds.orEmpty().none { it == onceOnlyKind } &&
        hasActiveControllerPermission(state, activatorId) {
            it is com.wingedsheep.sdk.scripting.FreeFirstOnceOnlyAbilityEachTurn && it.kind == onceOnlyKind
        }

    /**
     * Reduce the generic portion of an activated ability's [cost] by any [ReduceActivatedAbilityCost]
     * static on the battlefield whose [filter] matches the ability's source ([sourceId]) — e.g.
     * Power Artifact reducing the enchanted artifact's activated abilities by {2} (floored so the
     * mana in the cost stays at least one mana). Shared by the enumerator (offered/displayed cost)
     * and [ActivateAbilityHandler] (paid cost) so the two always agree. Returns [cost] unchanged
     * when no reduction applies, the ability has no mana cost, or the source can't be resolved.
     *
     * Generic-only (colored pips untouched, CR 118.7); reductions stack additively and the most
     * restrictive (largest) [ReduceActivatedAbilityCost.manaFloor] is applied as the floor.
     *
     * [onceOnlyKind] is the activated ability's `ActivatedAbility.onceOnlyKind` — exhaust, power-up
     * or boast. A static with [ReduceActivatedAbilityCost.onceOnlyKind] applies only to abilities of
     * that kind — Boom Scholar's "Exhaust abilities of other permanents you control cost {2} less to
     * activate" leaves those permanents' ordinary activated abilities at full price, as do Hulk,
     * Gamma Goliath (power-up) and Dragonkin Berserker (boast). A power-up ability additionally
     * switches on power-up's *own* cost reduction — see
     * [applyPowerUpSelfReduction], which is pip-wise rather than generic-only and so runs as its own
     * step before the statics above. CR 601.2f lets multiple cost reductions apply in any order.
     *
     * [chosenTargetIds] are the activation's chosen targets, for a `targeting`-gated static
     * (Bladegraft Aspirant's reduction, Kopala's tax), which modifies only an activation targeting
     * a permanent its group matches. Targets are chosen before the total cost is determined
     * (CR 601.2c, 601.2f), so at payment the list is exact. `null` means "this ability targets,
     * but the targets aren't chosen yet" — enumeration — which offers a gated reduction
     * optimistically and leaves a gated tax off. The default (no targets) never meets the gate.
     *
     * [activatorId] is the player activating the ability. A
     * [ReduceActivatedAbilityCost.reach] of `ACTIVATED_BY_YOU` (Zirda, the Dawnwaker — "Abilities
     * you activate …") reduces only that player's activations, from any zone; the default reach
     * reduces only abilities of permanents on the battlefield.
     */
    fun applyActivatedAbilityCostReduction(
        cost: AbilityCost,
        state: GameState,
        sourceId: EntityId?,
        activatorId: EntityId,
        onceOnlyKind: OnceOnlyAbilityKind? = null,
        isManaAbility: Boolean = false,
        chosenTargetIds: List<EntityId>? = emptyList(),
        abilityKeyword: com.wingedsheep.sdk.core.Keyword? = null,
        isLoyaltyAbility: Boolean = false,
        payPrintedCost: Boolean = false,
    ): AbilityCost {
        if (sourceId == null) return cost
        val free = !payPrintedCost && mayPayZeroForFirst(state, activatorId, onceOnlyKind)
        val base = if (free) mapFirstManaComponent(cost) { ManaCost.ZERO } ?: cost else cost
        val taxed = ManaSymbolCosts.activation(state, base)
        val reduced =
            if (onceOnlyKind == OnceOnlyAbilityKind.POWER_UP) applyPowerUpSelfReduction(taxed, state, sourceId) else taxed
        val (net, manaFloor, sacrifices) =
            sumActivatedAbilityCostModifications(
                state, sourceId, activatorId, onceOnlyKind, isManaAbility, chosenTargetIds,
                abilityKeyword, isLoyaltyAbility
            )
        // CR 118.8: the sacrifice is an additional cost. A generic reduction never touches it (CR 118.7a).
        val total = if (sacrifices.isEmpty()) reduced else {
            val costs = ((reduced as? AbilityCost.Composite)?.costs ?: listOf(reduced)).toMutableList()
            for ((filter, count) in sacrifices.groupingBy { it }.eachCount()) {
                // Combine identical requirements into a single distinct-card selection.
                val tax = CostAtom.Sacrifice(filter)
                val index = costs.indexOfFirst {
                    val atom = (it as? AbilityCost.Atom)?.atom as? CostAtom.Sacrifice
                    atom?.copy(count = 1) == tax
                }
                if (index < 0) costs += AbilityCost.Atom(tax.copy(count = count))
                else {
                    val printed = (costs[index] as AbilityCost.Atom).atom as CostAtom.Sacrifice
                    costs[index] = AbilityCost.Atom(printed.copy(count = printed.count + count))
                }
            }
            AbilityCost.Composite(costs)
        }
        if (net == 0) return total
        // net > 0 reduces (floored), net < 0 taxes. A reduction can only shrink mana that is
        // already there; a tax applies to *every* activated ability, so a cost with no mana part
        // (`{T}:`, sacrifice, crew) gains one — "{T}:" taxed by {2} becomes "{2}, {T}:".
        val modify: (ManaCost) -> ManaCost =
            if (net > 0) { mana -> mana.reduceGenericWithManaFloor(net, manaFloor) }
            else { mana -> mana.increaseGeneric(-net) }
        mapFirstManaComponent(total, modify)?.let { return it }
        // No mana part to modify (Tap, TapAttachedCreature, Loyalty, Craft, …): a reduction is a
        // no-op, while a tax prepends the mana the player must now also pay. The prepend flattens
        // into an existing Composite rather than nesting one inside it — payment and enumeration
        // walk `Composite.costs` expecting atoms, not a sub-composite.
        if (net >= 0) return total
        val taxAtom = AbilityCost.Atom(CostAtom.Mana(modify(ManaCost.ZERO)))
        return when (total) {
            is AbilityCost.Composite -> AbilityCost.Composite(listOf(taxAtom) + total.costs)
            else -> AbilityCost.Composite(listOf(taxAtom, total))
        }
    }

    /**
     * [applyActivatedAbilityCostReduction] for a keyword ability whose cost is a bare [ManaCost]
     * rather than an [AbilityCost] — cycling and typecycling, activated abilities of the card in
     * hand (CR 702.29a). Only an `ACTIVATED_BY_YOU` reduction (Zirda) reaches them; the default
     * reach is battlefield-only. Called with the X already announced, since the total cost is
     * locked in after X is chosen (CR 601.2f, via CR 602.2b).
     */
    fun applyActivatedAbilityCostReduction(
        cost: ManaCost,
        state: GameState,
        sourceId: EntityId,
        activatorId: EntityId,
        abilityKeyword: com.wingedsheep.sdk.core.Keyword? = null
    ): ManaCost {
        val reduced = applyActivatedAbilityCostReduction(
            AbilityCost.Atom(CostAtom.Mana(cost)), state, sourceId, activatorId, abilityKeyword = abilityKeyword
        )
        // An added sacrifice turns the cost into a composite; these abilities pay only its mana part.
        return reduced.manaCostOrNull
            ?: (reduced as? AbilityCost.Composite)?.costs?.firstNotNullOfOrNull { it.manaCostOrNull }
            ?: cost
    }

    /**
     * Apply power-up's own cost reduction (CR 702.193a): *"If this permanent entered this turn, this
     * ability's cost is reduced by this permanent's mana cost."*
     *
     * Two things make this unlike every other reduction in the engine, and both are load-bearing:
     *  - **It is pip-wise, not generic-only.** CR 702.193b subtracts the whole printed mana cost,
     *    colored and colorless pips included, so it goes through [ManaCost.subtract] (CR 118.7)
     *    rather than [ManaCost.reduceGenericWithManaFloor]. Thanos's `{C}{W}{U}{B}{R}{G}` reduced by
     *    `{R}{W}{B}` is `{C}{U}{G}`; a generic-only reduction would leave it untouched.
     *  - **It is conditional on the turn the permanent entered**, which is exactly
     *    [EnteredThisTurnComponent] — the same marker `Conditions.SourceEnteredThisTurn` reads.
     *    Note this is "entered", not "you've controlled it since your last turn": a permanent that
     *    entered under an opponent's control and changed hands this turn still gets the discount.
     *
     * The mana cost read is the one on the permanent's [CardComponent], which a copy effect
     * replaces outright (keeping the original in `CopyOfComponent`), so a permanent that is a copy
     * of something else is reduced by the *copied* mana cost. Face-down permanents never reach here
     * at all: turning face down doesn't touch [CardComponent], but a face-down permanent has no
     * abilities (CR 708.2), so it has no power-up to activate.
     */
    private fun applyPowerUpSelfReduction(
        cost: AbilityCost,
        state: GameState,
        sourceId: EntityId
    ): AbilityCost {
        val container = state.getEntity(sourceId) ?: return cost
        if (!container.has<EnteredThisTurnComponent>()) return cost
        val printedCost = container.get<CardComponent>()?.manaCost ?: return cost
        if (printedCost.isEmpty()) return cost
        return mapFirstManaComponent(cost) { it.subtract(printedCost) } ?: cost
    }

    /**
     * Rewrite the first mana component of [cost] through [modify], or return null when the cost has
     * no mana part at all. Null rather than the unchanged cost so callers can tell "nothing to
     * reduce" from "reduced to {0}" — a cost increase has to *add* a mana component in the first
     * case, while a reduction is simply a no-op.
     */
    private fun mapFirstManaComponent(
        cost: AbilityCost,
        modify: (ManaCost) -> ManaCost
    ): AbilityCost? = when (cost) {
        is AbilityCost.Atom ->
            cost.manaCostOrNull?.let { AbilityCost.Atom(CostAtom.Mana(modify(it))) }
        is AbilityCost.Composite -> {
            var applied = false
            val modified = AbilityCost.Composite(cost.costs.map { sub ->
                val subMana = sub.manaCostOrNull
                if (!applied && subMana != null) {
                    applied = true
                    AbilityCost.Atom(CostAtom.Mana(modify(subMana)))
                } else sub
            })
            if (applied) modified else null
        }
        else -> null
    }

    private data class ActivationModifiers(
        val net: Int,
        val floor: Int,
        val sacrifices: List<GameObjectFilter>,
    )

    /**
     * Net the generic cost modification (and take the most restrictive mana floor) from every
     * [ReduceActivatedAbilityCost] / [com.wingedsheep.sdk.scripting.IncreaseActivatedAbilityCost]
     * static on the battlefield whose filter matches the ability source [sourceId]. The returned
     * delta is **positive for a net reduction** and negative for a net tax — reductions and
     * increases on the same ability cancel before either is applied to the cost.
     *
     * The group is read relative to the permanent carrying the cost modifier.
     *
     * A `onceOnlyKind` reduction contributes nothing unless the ability is of that [onceOnlyKind],
     * and a `keyword` one unless
     * [abilityKeyword] (the ability's `ActivatedAbility.keyword`) is that keyword. An `excludeManaAbilities` *increase*
     * contributes nothing when [isManaAbility] is set (Suppression Field), and a `loyaltyAbilitiesOnly`
     * one unless [isLoyaltyAbility] is (Eidolon of Obstruction). An
     * `targeting` reduction or increase contributes only when one of [chosenTargetIds] matches its
     * group (see [applyActivatedAbilityCostReduction] for the `null` enumeration case).
     */
    private fun sumActivatedAbilityCostModifications(
        state: GameState,
        sourceId: EntityId,
        activatorId: EntityId,
        onceOnlyKind: OnceOnlyAbilityKind?,
        isManaAbility: Boolean,
        chosenTargetIds: List<EntityId>?,
        abilityKeyword: com.wingedsheep.sdk.core.Keyword?,
        isLoyaltyAbility: Boolean,
    ): ActivationModifiers {
        var net = 0
        var floor = 0
        var sacrifices: MutableList<GameObjectFilter>? = null
        val evaluator = predicateEvaluator.amounts
        val sourceOnBattlefield = sourceId in state.getBattlefield()
        // Temporary cost modifiers can be held by the player. Keep the common path free
        // of allocations when no static ability was granted.
        val projected = state.projectedState
        val holders = state.abilitySources()
        val granted = projected.liveStaticGrants
        for (entityId in if (granted.isEmpty()) holders else holders + state.turnOrder) {
            val printedAbilities = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry)
                ?.liveStaticAbilities(state, entityId).orEmpty()
            val abilities = if (granted.isEmpty()) printedAbilities
                else printedAbilities + projected.liveStaticGrantsOn(entityId)
            val controllerId by lazy {
                if (entityId in state.turnOrder) entityId else projected.getController(entityId)
            }
            for (printed in abilities) {
                // A "during your turn" tax (Tithe Taker) is a ConditionalStaticAbility around the
                // cost static; its condition is read against the static's controller.
                val ability = if (printed is ConditionalStaticAbility) {
                    val owner = controllerId ?: continue
                    activeStaticAbility(state, printed, entityId, owner) ?: continue
                } else printed
                when (ability) {
                    is com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost -> {
                        if (ability.onceOnlyKind != null && ability.onceOnlyKind != onceOnlyKind) continue
                        if (ability.keyword != null && ability.keyword != abilityKeyword) continue
                        if (ability.excludeManaAbilities && isManaAbility) continue
                        val owner = controllerId ?: continue
                        // Optimistic at enumeration (null: targets not chosen yet).
                        val reductionGate = ability.targeting
                        if (reductionGate != null && chosenTargetIds != null &&
                            !anyTargetInGroup(state, predicateEvaluator, entityId, owner, reductionGate, chosenTargetIds)
                        ) continue
                        if (ability.firstEachTurn) {
                            val byTarget = ability.reach == ActivatedAbilityReach.ACTIVATED_BY_YOU
                            val historyFilter = if (byTarget) reductionGate ?: continue else ability.filter
                            if (activatorId != owner ||
                                activatedMatchingPermanentThisTurn(state, entityId, owner, historyFilter, byTarget)
                            ) continue
                        }
                        if (!activationReached(
                                state, ability.reach, ability.filter, entityId, owner, sourceId, activatorId,
                                sourceInScope = sourceOnBattlefield,
                            )
                        ) continue
                        net += evaluator.evaluate(
                            state,
                            ability.amount,
                            EffectContext(sourceId = entityId, controllerId = owner)
                        ).coerceAtLeast(0)
                        floor = maxOf(floor, ability.manaFloor)
                    }
                    is com.wingedsheep.sdk.scripting.IncreaseActivatedAbilityCost -> {
                        // Suppression Field taxes "activated abilities … unless they're mana
                        // abilities" (CR 605): a board-wide tax that skipped this would price every
                        // land's `{T}: Add …` at {2} more.
                        if (ability.excludeManaAbilities && isManaAbility) continue
                        // Eidolon of Obstruction taxes only loyalty abilities (CR 606).
                        if (ability.loyaltyAbilitiesOnly && !isLoyaltyAbility) continue
                        val owner = controllerId ?: continue
                        // Kopala's "that target a Merfolk you control": untaxed at enumeration
                        // (null: targets not chosen yet), exact at payment (CR 601.2c before 601.2f).
                        val taxGate = ability.targeting
                        if (taxGate != null &&
                            (chosenTargetIds == null ||
                                !anyTargetInGroup(state, predicateEvaluator, entityId, owner, taxGate, chosenTargetIds))
                        ) continue
                        // The default reach has always taxed a matching source wherever it is
                        // (Skyseer's Chariot names a card, and its hand copy's cycling pays too).
                        if (!activationReached(
                                state, ability.reach, ability.filter, entityId, owner, sourceId, activatorId,
                                sourceInScope = true,
                            )
                        ) continue
                        val sacrifice = ability.additionalSacrifice
                        if (sacrifice != null && sourceOnBattlefield) {
                            if (sacrifices == null) sacrifices = mutableListOf()
                            sacrifices.add(sacrifice)
                        }
                        net -= evaluator.evaluate(
                            state,
                            ability.amount,
                            EffectContext(sourceId = entityId, controllerId = owner)
                        ).coerceAtLeast(0)
                    }
                    else -> continue
                }
            }
        }
        return ActivationModifiers(net, floor, sacrifices.orEmpty())
    }

    /**
     * Whether a cost static on [staticSourceId] (controlled by [owner]) sees the activation of an
     * ability of [sourceId] by [activatorId], per its [reach]:
     * - `MATCHING_PERMANENTS` — the source matches [filter]'s scope (see
     *   [matchesStaticGroup]), and for a reduction only while the source is on the
     *   battlefield ([sourceInScope] carries that; a tax passes `true`, reaching any zone).
     * - `ACTIVATED_BY_YOU` / `ACTIVATED_BY_OPPONENTS` — the activator, not the source's zone or
     *   controller, decides ("abilities you / your opponents activate": a hand card's cycling counts),
     *   and the source matches [filter]'s base filter wherever it is.
     */
    private fun activationReached(
        state: GameState,
        reach: ActivatedAbilityReach,
        filter: com.wingedsheep.sdk.scripting.filters.unified.GroupFilter,
        staticSourceId: EntityId,
        owner: EntityId,
        sourceId: EntityId,
        activatorId: EntityId,
        sourceInScope: Boolean,
    ): Boolean {
        val activatorMatches = when (reach) {
            ActivatedAbilityReach.MATCHING_PERMANENTS ->
                return sourceInScope &&
                    predicateEvaluator.matchesStaticGroup(state, state.projectedState, staticSourceId, sourceId, filter, owner)
            ActivatedAbilityReach.ACTIVATED_BY_YOU -> activatorId == owner
            ActivatedAbilityReach.ACTIVATED_BY_OPPONENTS -> state.isOpponentOf(activatorId, owner)
        }
        return activatorMatches &&
            !(filter.excludeSelf && staticSourceId == sourceId) &&
            predicateEvaluator.matches(
                state, state.projectedState, sourceId, filter.baseFilter,
                PredicateContext(sourceId = staticSourceId, controllerId = owner)
            )
    }

    /**
     * Whether [playerId] has already activated an ability of a permanent matching [filter] this turn
     * — the "first … each turn" gate of a `firstEachTurn` [ReduceActivatedAbilityCost] (Tezzeret,
     * Betrayer of Flesh). Reads the player's
     * [com.wingedsheep.engine.state.components.player.PermanentAbilitiesActivatedThisTurnComponent],
     * matching each source as it was when activated, so a permanent that has since left or changed
     * types still answers as it was. Called while the cost is being determined, before the current
     * activation is recorded, so the ability being priced never sees itself.
     */
    private fun activatedMatchingPermanentThisTurn(
        state: GameState,
        staticSourceId: EntityId,
        playerId: EntityId,
        filter: com.wingedsheep.sdk.scripting.filters.unified.GroupFilter,
        byTarget: Boolean,
    ): Boolean {
        val tracker = state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.PermanentAbilitiesActivatedThisTurnComponent>()
            ?: return false
        val sources = if (byTarget) tracker.targetedPermanents else tracker.sources
        val context = PredicateContext(sourceId = staticSourceId, controllerId = playerId)
        return sources.any { snapshot ->
            !(filter.excludeSelf && snapshot.entityId == staticSourceId) &&
                predicateEvaluator.matchesSnapshot(state, snapshot, filter.baseFilter, context)
        }
    }

    fun isCyclingPrevented(state: GameState): Boolean {
        for (entityId in state.getBattlefield()) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            if (cardDef.liveStaticAbilities(state, entityId).any { it is PreventCycling }) {
                return true
            }
        }
        return false
    }

    /**
     * True when any [PreventActivatedAbilities] static ability — printed on a battlefield
     * permanent (Cursed Totem, Damping Matrix, ...) or granted via
     * [com.wingedsheep.engine.event.GrantedStaticAbility] (Braided Net's durational
     * "its activated abilities can't be activated") — matches [sourceId] under projected state.
     *
     * Granted instances behave exactly like printed ones, anchored to the entity they are
     * granted to: the filter is evaluated with the grant's holder as the source and its
     * controller as the perspective. A self-scoped grant
     * (`PreventActivatedAbilities(GameObjectFilter.Permanent.sourceItself())`) therefore locks
     * the holder's own abilities. Grants with a conditional "for as long as …" duration
     * ([Duration.WhileAffectedTapped]) are gated here per-frame; the one-way latch (CR 611.2b)
     * is enforced by `EndedDurationExpiryCheck`, which physically removes the grant the moment
     * its condition fails.
     *
     * An Aura's opt-out belongs to [activatingPlayerId]. Someone else may be allowed to
     * activate the same ability, even without controlling [sourceId].
     *
     * Callers should skip both mana and non-mana activated abilities of [sourceId] when this
     * returns true. Loyalty abilities of planeswalkers are not blocked (Cursed Totem's filter
     * is `Creature`); abilities of noncreature permanents that animate them into creatures
     * (e.g. Vehicle Crew) are also unaffected by a `Creature` filter because the source isn't
     * yet a creature in projected state when the ability is activated.
     *
     * A [sourceId] off the battlefield (a card cycling or channelling from hand, a graveyard or
     * command-zone ability) is only caught by a prohibition with
     * [anyZone][PreventActivatedAbilities.anyZone] set — the "sources with the chosen name" wording
     * of Pithing Needle and its kin. The others speak of permanents only.
     */
    fun isActivationPrevented(
        state: GameState,
        sourceId: EntityId,
        activatingPlayerId: EntityId,
        abilityIsManaAbility: Boolean = false,
        abilityIsLoyaltyAbility: Boolean = false,
        hasTapSymbol: Boolean = false
    ): Boolean {
        val projected = state.projectedState
        val sourceOnBattlefield = sourceId in state.getBattlefield()
        battlefield@ for (entityId in projected.staticAbilityHolders(state, cardRegistry)) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            var context: PredicateContext? = null
            for (ability in cardDef.liveStaticAbilities(state, entityId)) {
                val prevent = ability as? PreventActivatedAbilities ?: continue
                if (prevent.canIgnore && com.wingedsheep.engine.mechanics.optout.StaticEffectOptOuts.ignored(
                        state, activatingPlayerId, entityId
                    )) continue
                // "… can't be activated unless they're mana abilities" — exempt mana abilities.
                if ((prevent.tapSymbolOnly && !hasTapSymbol) ||
                !prevent.abilities.covers(abilityIsManaAbility, abilityIsLoyaltyAbility)) continue
                if (!sourceOnBattlefield && !prevent.anyZone) continue
                if (context == null) {
                    // Evaluate from the granting permanent's controller's perspective.
                    val granterController = projected.getController(entityId)
                        ?: state.getEntity(entityId)?.get<ControllerComponent>()?.playerId
                        ?: continue@battlefield
                    context = PredicateContext(controllerId = granterController, sourceId = entityId)
                }
                if (predicateEvaluator.matches(state, projected, sourceId, prevent.filter, context)) {
                    return true
                }
            }
        }
        // Granted statics (GameState.grantedStaticAbilities) — same semantics as printed,
        // anchored to the holder entity instead of a card definition.
        for (grant in projected.liveStaticGrants) {
            val prevent = grant.ability as? PreventActivatedAbilities ?: continue
            if ((prevent.tapSymbolOnly && !hasTapSymbol) ||
                !prevent.abilities.covers(abilityIsManaAbility, abilityIsLoyaltyAbility)) continue
            if (!sourceOnBattlefield && !prevent.anyZone) continue
            if (!state.getBattlefield().contains(grant.entityId)) continue
            val holderController = projected.getController(grant.entityId)
                ?: state.getEntity(grant.entityId)?.get<ControllerComponent>()?.playerId
                ?: continue
            val context = PredicateContext(controllerId = holderController, sourceId = grant.entityId)
            if (predicateEvaluator.matches(state, projected, sourceId, prevent.filter, context)) {
                return true
            }
        }
        return false
    }

    /**
     * True when the mana abilities of [sourceId], activated by [activatorId], cost more mana than
     * printed — an [com.wingedsheep.sdk.scripting.IncreaseActivatedAbilityCost] that reaches mana
     * abilities (Oppressive Rays: "Activated abilities of enchanted creature cost {3} more to
     * activate") and isn't cancelled by a reduction. The same net [applyActivatedAbilityCostReduction]
     * charges a manual activation, asked for a mana ability with no targets (CR 605.1a: a mana ability
     * never targets).
     */
    fun taxesManaAbilities(state: GameState, sourceId: EntityId, activatorId: EntityId): Boolean =
        sumActivatedAbilityCostModifications(
            state, sourceId, activatorId, onceOnlyKind = null, isManaAbility = true,
            chosenTargetIds = emptyList(), abilityKeyword = null, isLoyaltyAbility = false,
        ).let { it.net < 0 || it.sacrifices.isNotEmpty() }

    /**
     * True when either kind of activation prohibition forbids [activatingPlayerId] from activating
     * an ability of [sourceId]: a source-based [PreventActivatedAbilities] lock
     * ([isActivationPrevented] — Pithing Needle, Cursed Totem) or a who/when-scoped
     * [PlayersCantActivateAbilities] one ([isActivationPreventedForPlayer] — Grand Abolisher,
     * Yuriko). The single check for the activation paths that report one reason for both: cycling
     * and typecycling, crew and saddle, and abilities activated from hand, graveyard, exile or the
     * command zone.
     */
    fun isActivationForbidden(
        state: GameState,
        sourceId: EntityId,
        activatingPlayerId: EntityId,
        abilityIsManaAbility: Boolean = false,
        hasTapSymbol: Boolean = false
    ): Boolean =
        isActivationPrevented(state, sourceId, activatingPlayerId, abilityIsManaAbility, hasTapSymbol = hasTapSymbol) ||
            isActivationPreventedForPlayer(state, sourceId, activatingPlayerId, abilityIsManaAbility)

    /**
     * True when a [PlayersCantActivateAbilities] static forbids [activatingPlayerId] from
     * activating an ability of the permanent [sourceId] — i.e. some battlefield permanent's
     * ability whose [affected][PlayersCantActivateAbilities.affected] group (relative to the
     * granter's controller) includes the activating player, whose
     * [condition][PlayersCantActivateAbilities.condition] holds in the granter's controller's
     * context, and whose [permanentFilter][PlayersCantActivateAbilities.permanentFilter] matches
     * the source permanent in projected state.
     *
     * Grand Abolisher's activate clause flows through here: "During your turn, your opponents
     * can't activate abilities of artifacts, creatures, or enchantments." Mirrors
     * [isActivationPrevented] (Cursed Totem's source filter), but additionally scopes by
     * who is activating and when. Face-down permanents (no abilities) are skipped as granters.
     *
     * [abilityIsManaAbility] and [abilityIsLoyaltyAbility] say which kind of ability is being
     * activated; a prohibition only catches the kinds its
     * [abilities][PlayersCantActivateAbilities.abilities] scope covers. A
     * [sourceId] that isn't on the battlefield (a graveyard, hand, exile or command-zone ability —
     * cycling included) is only caught by a prohibition with
     * [anyZone][PlayersCantActivateAbilities.anyZone] set; the others speak of permanents only.
     * Yuriko, Blade of the Mighty: "During combat, players can't cast spells or activate
     * abilities that aren't mana abilities."
     *
     * A `LOYALTY` prohibition (The Immortal Sun) only catches a call with [abilityIsLoyaltyAbility]
     * set, and a `NON_MANA_NON_LOYALTY` one (Overwhelming Splendor) only a call with it clear, so a
     * caller enumerating a planeswalker's abilities asks once per kind, never once per permanent.
     */
    fun isActivationPreventedForPlayer(
        state: GameState,
        sourceId: EntityId,
        activatingPlayerId: EntityId,
        abilityIsManaAbility: Boolean = false,
        abilityIsLoyaltyAbility: Boolean = false
    ): Boolean {
        if (abilityIsManaAbility && !state.manaAbilitySourceAllowed(activatingPlayerId, sourceId, predicateEvaluator)) return true
        val projected = state.projectedState
        val sourceOnBattlefield = sourceId in state.getBattlefield()
        fun forbids(sa: PlayersCantActivateAbilities, granterId: EntityId, controller: EntityId): Boolean {
            if (!sa.abilities.covers(abilityIsManaAbility, abilityIsLoyaltyAbility)) return false
            if (!sourceOnBattlefield && !sa.anyZone) return false
            if (!affectedPlayerMatches(sa.affected, controller, activatingPlayerId, state, granterId)) return false
            val condition = sa.condition
            if (condition != null) {
                val ctx = EffectContext(
                    sourceId = granterId,
                    controllerId = if (sa.conditionFromActivator) activatingPlayerId else controller
                )
                if (!conditionEvaluator.evaluate(state, condition, ctx)) return false
            }
            return predicateEvaluator.matches(
                state, projected, sourceId, sa.permanentFilter,
                PredicateContext(controllerId = activatingPlayerId)
            )
        }
        for (permanentId in projected.staticAbilityHolders(state, cardRegistry)) {
            val container = state.getEntity(permanentId) ?: continue
            if (container.has<FaceDownComponent>()) continue
            val cardDef = container.get<CardComponent>()
                ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: continue
            for (sa in cardDef.liveStaticAbilities(state, permanentId)) {
                if (sa !is PlayersCantActivateAbilities) continue
                val controller = projected.getController(permanentId)
                    ?: container.get<ControllerComponent>()?.playerId
                    ?: continue
                if (forbids(sa, permanentId, controller)) return true
            }
        }
        // A prohibition granted onto a *player* for a duration — Sen Triplets' "this turn, that
        // player can't … activate abilities" is `PlayersCantActivateAbilities(affected = You)`
        // held by the target opponent, so the holder is its "you". Only player-anchored grants are
        // read here; no card grants this prohibition onto a permanent.
        for (grant in projected.liveStaticGrants) {
            val sa = grant.ability as? PlayersCantActivateAbilities ?: continue
            if (grant.entityId !in state.turnOrder) continue
            if (forbids(sa, grant.entityId, grant.entityId)) return true
        }
        return false
    }

    /**
     * True when [ability] is a power-up ability (CR 702.193) and this turn is one that a
     * [com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect] rider locked out — Kang the
     * Conqueror's "During that turn, power-up abilities can't be activated."
     *
     * The prohibition is global: it applies to every player, on every permanent, regardless of who
     * created it or who is taking the turn. It is therefore checked against
     * [GameState.powerUpRestrictedTurns] alone, with no battlefield scan — unlike
     * [isActivationPrevented] / [isActivationPreventedForPlayer], both of which read statics off
     * permanents and so would stop applying the moment the source left play.
     *
     * `ActivateAbilityHandler.validate` is the authority. Every enumerator that offers an activation
     * also consults this so an ability is never offered and then rejected: `ActivatedAbilityEnumerator`
     * (own-permanent and any-player-may paths), `ManaAbilityEnumerator`, `ZoneActivatedAbilityEnumerator`
     * (graveyard, hand and command zone) — the enumerators that construct an `ActivateAbility`.
     * Not literally every path: `ManaSolver`'s auto-tap payment search filters on `isManaAbility`
     * and its `ManaAbilityActivationGate` (activation locks and taxes) but not on this check, so a
     * power-up *mana* ability (none is printed today) could still be auto-tapped for a cost.
     */
    fun isPowerUpActivationRestricted(state: GameState, ability: ActivatedAbility): Boolean =
        ability.isPowerUp && state.turnNumber in state.powerUpRestrictedTurns

    /**
     * Does [playerId] have a land play left this turn, counting static grants such as
     * GrantAdditionalLandDrop (Hugs, Grisly Guardian; a symmetric Rites of Flourishing on any
     * player's side; Fastbond's "any number of lands")? See [LandDropUtils.hasLandPlayLeft].
     */
    fun hasLandPlayLeft(state: GameState, playerId: EntityId): Boolean =
        LandDropUtils.hasLandPlayLeft(state, playerId)

    /**
     * Shared by action validation and enumeration. "N times rather than once" permissions set a
     * maximum (the largest wins); additional-activation grants (The Chain Veil) add up on top.
     */
    fun getLoyaltyAllowance(state: GameState, playerId: EntityId, walkerId: EntityId): LoyaltyAllowance {
        val projected = state.projectedState
        if (projected.getController(walkerId) != playerId) return LoyaltyAllowance()
        var maximum = 1
        var additional = 0
        forEachStaticLoyaltyPermission(state, walkerId) { permission ->
            if (permission.times > maximum) maximum = permission.times
        }
        // Resolved player-wide permissions (Urza Assembles the Titans, The Chain Veil) — held by
        // the player, not a permanent, so they outlive the spell or ability that granted them.
        state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.LoyaltyActivationPermissionsComponent>()
            ?.grants?.forEach { grant ->
                if ((grant.times > maximum || grant.additionalActivations > 0) &&
                    predicateEvaluator.matches(state, projected, walkerId, grant.filter,
                        PredicateContext(controllerId = playerId, sourceId = walkerId))
                ) {
                    if (grant.times > maximum) maximum = grant.times
                    additional += grant.additionalActivations
                }
            }
        return LoyaltyAllowance(maximum, additional)
    }

    /**
     * The loyalty [activatorId]'s loyalty-ability costs are raised by: the sum of every
     * [com.wingedsheep.sdk.scripting.LoyaltyAbilitiesCostAdditional] on a permanent they control
     * (Carth the Lion — several are cumulative).
     */
    fun loyaltyCostSurcharge(state: GameState, activatorId: EntityId): Int {
        var surcharge = 0
        val projected = state.projectedState
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            if (projected.getController(entityId) != activatorId) continue
            val cardDef = container.faceUpCardDefinition(cardRegistry) ?: continue
            for (ability in cardDef.liveStaticAbilities(state, entityId)) {
                if (ability is com.wingedsheep.sdk.scripting.LoyaltyAbilitiesCostAdditional) {
                    surcharge += ability.amount.coerceAtLeast(0)
                }
            }
        }
        return surcharge
    }

    /**
     * Raise a loyalty-ability [cost] by [activatorId]'s [loyaltyCostSurcharge], netted into the one
     * loyalty payment (CR 601.2f via CR 602.2b): [+1] → [+2], [−3] → [−2]. A [−X] cost becomes
     * [−X+surcharge] once X is announced ([xValue]); before that it stays [AbilityCost.LoyaltyX] and
     * [maxLoyaltyX] bounds the choice.
     */
    fun applyLoyaltyCostSurcharge(state: GameState, cost: AbilityCost, activatorId: EntityId, xValue: Int?): AbilityCost {
        if (cost !is AbilityCost.Loyalty && cost != AbilityCost.LoyaltyX) return cost
        val surcharge = loyaltyCostSurcharge(state, activatorId)
        if (surcharge == 0) return cost
        return when (cost) {
            is AbilityCost.Loyalty -> AbilityCost.Loyalty(cost.change + surcharge)
            else -> if (xValue != null) AbilityCost.Loyalty(surcharge - xValue) else cost
        }
    }

    /**
     * The largest X a [−X] loyalty cost on [walkerId] can be announced with: its loyalty, plus the
     * activator's [loyaltyCostSurcharge] (with Carth, [−X] removes only X−1 counters).
     */
    fun maxLoyaltyX(state: GameState, walkerId: EntityId, activatorId: EntityId): Int {
        val loyalty = state.getEntity(walkerId)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0
        return loyalty + loyaltyCostSurcharge(state, activatorId)
    }

    /**
     * Calls [block] with every active [LoyaltyActivationPermission] static — printed, Room-face or
     * granted, its [com.wingedsheep.sdk.scripting.ConditionalStaticAbility] condition (if any)
     * holding — whose filter matches [walkerId] from its source controller's perspective.
     */
    private fun forEachStaticLoyaltyPermission(
        state: GameState,
        walkerId: EntityId,
        block: (LoyaltyActivationPermission) -> Unit,
    ) {
        val projected = state.projectedState
        fun consider(
            sourceId: EntityId,
            raw: com.wingedsheep.sdk.scripting.StaticAbility,
            controllerId: EntityId? = projected.getController(sourceId),
        ) {
            val controller = controllerId ?: return
            val ability = when (raw) {
                is com.wingedsheep.sdk.scripting.ConditionalStaticAbility -> {
                    if (raw.ability !is LoyaltyActivationPermission) return
                    if (!conditionEvaluator.evaluate(state, raw.condition,
                            EffectContext(sourceId = sourceId, controllerId = controller), projected)) return
                    raw.ability
                }
                else -> raw
            } as? LoyaltyActivationPermission ?: return
            if (predicateEvaluator.matches(state, projected, walkerId, ability.filter,
                    PredicateContext(controllerId = controller, sourceId = sourceId))) {
                block(ability)
            }
        }
        for (sourceId in state.getBattlefield()) {
            if (projected.hasNoPrintedAbilities(sourceId)) continue
            val container = state.getEntity(sourceId) ?: continue
            if (container.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) continue
            val card = container.get<CardComponent>() ?: continue
            val definition = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            for (ability in com.wingedsheep.engine.state.components.identity.RoomFaceStatics.activeStaticAbilities(state, sourceId, container, definition)) {
                consider(sourceId, ability)
            }
        }
        for (grant in projected.liveStaticGrants) {
            if (grant.entityId !in state.getBattlefield()) continue
            consider(grant.entityId, grant.ability)
        }
        // Emblem abilities apply from the command zone. Their controller is outside projection.
        for (emblemId in state.emblemStaticHolders) {
            val container = state.getEntity(emblemId) ?: continue
            val controller = container.get<ControllerComponent>()?.playerId ?: continue
            val statics = container.get<EmblemStaticAbilityComponent>() ?: continue
            for (ability in statics.abilities) consider(emblemId, ability, controller)
        }
    }

    fun hasGraveyardPlayPermissionForType(
        state: GameState,
        playerId: EntityId,
        typeName: String
    ): Boolean {
        if (GraveyardPlay.permissionSource(state, playerId, typeName, cardRegistry) != null) return true
        // Crucible of Worlds style: unlimited land plays from graveyard (land-drop is the limit).
        return typeName == com.wingedsheep.sdk.core.CardType.LAND.name &&
            LandDropUtils.hasGraveyardLandPlayPermission(state, playerId)
    }

    /**
     * Cheap once-per-zone guard for the zone enumerator: an ordinary graveyard must not
     * trigger a battlefield-wide grant lookup for every card it contains. Conditions are
     * evaluated by the shared resolver, not by this presence check.
     */
    fun hasStaticActivatedAbilityGrantsInZone(state: GameState, zone: Zone): Boolean {
        fun grantsInZone(raw: StaticAbility): Boolean {
            val ability = (raw as? ConditionalStaticAbility)?.ability ?: raw
            return ability is GrantActivatedAbility && ability.recipientZone == zone
        }
        if (state.projectedState.liveStaticGrants.any { grantsInZone(it.ability) }) return true
        return state.projectedState.staticAbilityHolders(state, cardRegistry).any { id ->
            val container = state.getEntity(id) ?: return@any false
            val card = container.get<CardComponent>() ?: return@any false
            val definition = cardRegistry.getCard(card.cardDefinitionId) ?: return@any false
            com.wingedsheep.engine.state.components.identity.RoomFaceStatics
                .activeStaticAbilities(state, id, container, definition).any(::grantsInZone)
        }
    }

    /** The statics [getStaticGrantedAbilitiesWithGranter] reads; the condition of any other is not worth evaluating. */
    private fun grantsActivatedAbilities(ability: StaticAbility): Boolean =
        ability is GrantActivatedAbility ||
            ability is com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards ||
            ability is com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard

    /**
     * Get activated abilities granted to an entity by static abilities on battlefield permanents,
     * paired with the EntityId of the permanent that granted each ability.
     *
     * The granter ID is required by AbilityCost.ExileGrantingPermanent to know which permanent
     * to exile when paying the cost (e.g., The Dominion Bracelet exiles itself when its granted
     * activated ability is paid for).
     */
    fun getStaticGrantedAbilitiesWithGranter(
        entityId: EntityId,
        state: GameState,
        projected: ProjectedState = state.projectedState,
    ): List<StaticGrantedAbility> {
        if (state.getEntity(entityId) == null) return emptyList()

        val result = mutableListOf<StaticGrantedAbility>()

        // A projected self grant also works on a token or face-down permanent with no printed
        // statics to scan. Use the same grants as auto-pay and land color reflection.
        for (mana in projected.selfGrantedManaAbilities(entityId)) {
            result.add(StaticGrantedAbility(mana, entityId))
        }

        state.forEachStackStatic<GrantActivatedAbility>(cardRegistry) { spellId, controller, grant ->
            if (state.logicalZone(entityId)?.zoneType == grant.recipientZone &&
                predicateEvaluator.matchesStaticGroup(state, projected, spellId, entityId, grant.filter, controller)
            ) {
                // Each spell copy is a distinct granter, even when it has the same printed ability.
                val id = com.wingedsheep.sdk.scripting.AbilityId("${grant.ability.id.value}:${spellId.value}")
                result.add(StaticGrantedAbility(grant.ability.copy(id = id), spellId))
            }
        }

        for (permanentId in projected.staticAbilityHolders(state, cardRegistry)) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) continue

            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            // Include unlocked Room face statics (CR 709.5) so a Room that grants activated
            // abilities (e.g. Greenhouse) only hands them out once its door is unlocked. A granter
            // that lost its abilities grants nothing.
            val printedStatics = if (projected.hasNoPrintedAbilities(permanentId)) emptyList()
                else com.wingedsheep.engine.state.components.identity.RoomFaceStatics.printedStaticAbilities(container, cardDef)
                    .let { if (card.copyStaticAbilities.isEmpty()) it else it + card.copyStaticAbilities }
            val text = TextChanges.of(state, permanentId)
            for (printed in printedStatics) {
                if (!grantsActivatedAbilities((printed as? ConditionalStaticAbility)?.ability ?: printed)) continue
                // The grant reads as its granter now does, and never as its recipient (CR 612.3).
                val rawAbility = text?.let(printed::applyTextReplacement) ?: printed
                // A grant can be gated by a ConditionalStaticAbility (Nature's Embrace: the land host
                // gains "{T}: Add two mana of any one color" only while it is a land). Unwrap the
                // condition against the granter here — otherwise the raw wrapper is not a
                // GrantActivatedAbility and the grant is silently dropped. Skip when the gate is false.
                val ability = when (rawAbility) {
                    is com.wingedsheep.sdk.scripting.ConditionalStaticAbility -> {
                        val granterController = projected.getController(permanentId)
                            ?: container.get<ControllerComponent>()?.playerId
                            ?: continue
                        val ctx = EffectContext(sourceId = permanentId, controllerId = granterController)
                        if (!conditionEvaluator.evaluate(state, rawAbility.condition, ctx, projected)) continue
                        rawAbility.ability
                    }
                    else -> rawAbility
                }
                // "[receivedBy] have all activated abilities of the [cardFilter] cards exiled with/to
                // craft this / in your graveyard": pull every activated ability off each card in the
                // granter's donor pool (per `ability.donors`) and grant it to each matching permanent.
                // Self filter = Territory Forge / Locus of Enlightenment / Thranduil (grants to itself);
                // a battlefield filter = Agatha's Soul Cauldron (grants to other creatures you control
                // with +1/+1 counters). The granter recorded is the *receiver* so the ability's
                // `{T}`/self-references bind to the permanent that gained it (CR-faithful). When
                // `oncePerTurnEach` is set (Locus), each ability is re-stamped with a donor-derived
                // AbilityId so duplicate donors don't collapse and each gets its own once-per-turn
                // budget (see donorCardsActivatedAbilities).
                if (ability is com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards) {
                    if (state.logicalZone(entityId)?.zoneType != Zone.BATTLEFIELD) continue
                    val receives = donorGrantReaches(state, permanentId, entityId, ability, predicateEvaluator, projected)
                    if (receives) {
                        for (granted in donorCardsActivatedAbilities(
                            state, permanentId, cardRegistry, predicateEvaluator,
                            ability.donors, ability.cardFilter, ability.oncePerTurnEach, projected
                        )) {
                            if (projected.abilityGrantFromLost(entityId, permanentId, granted.isManaAbility)) continue
                            result.add(StaticGrantedAbility(granted, entityId))
                        }
                    }
                    continue
                }
                // "This permanent has all activated and triggered abilities of the last chosen card
                // exiled with it" (Koh, the Face Stealer): self-scoped grant of the chosen card's
                // *activated* abilities to the source, which is recorded as granter.
                if (ability is com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard) {
                    if (ability.grantActivated && permanentId == entityId) {
                        for (granted in chosenLinkedExiledActivatedAbilities(state, permanentId, cardRegistry)) {
                            result.add(StaticGrantedAbility(granted, entityId))
                        }
                    }
                    continue
                }
                if (ability !is com.wingedsheep.sdk.scripting.GrantActivatedAbility) continue
                if (grantReaches(state, projected, permanentId, ability, entityId)) {
                    result.add(StaticGrantedAbility(ability.ability, permanentId))
                }
            }
            // A GrantActivatedAbility the permanent *holds in projection* — handed to it by a
            // layer-6 GrantStaticAbility rather than printed on it. Bludgeon Brawl's one ability
            // (a CompositeStaticAbility) makes each noncreature, non-Equipment artifact an Equipment
            // *and* gives it "equip {X}": the grant rides the same locked CR 613.6 set as the type
            // change, so the artifact keeps its equip ability even though, once it is an Equipment,
            // it no longer matches "non-Equipment". The holder is the granter, so `Scope.Self`
            // binds the ability to the artifact itself. Printed grants never reach projection
            // (StaticAbilityHandler reads them here, above), so nothing is counted twice. Projection
            // already applied any lose-all-abilities effect on the holder in timestamp order, so a grant
            // held here is live as it stands; one that reaches another permanent is still compared with
            // that permanent's own ability loss. Self-granted mana was collected directly above.
            val heldFrom = projected.getStaticAbilitySourceIds(permanentId)
            for ((index, held) in projected.getStaticAbilities(permanentId).withIndex()) {
                if (held !is GrantActivatedAbility || held.isSelfManaGrant) continue
                val gainedAt = heldFrom.getOrNull(index)?.let { LayerTimestamps.of(state, it) }
                if (grantReaches(state, projected, permanentId, held, entityId, gainedAt)) {
                    result.add(StaticGrantedAbility(held.ability, permanentId))
                }
            }
        }

        // Granted GrantActivatedAbility statics (CR 611): a permanent that was itself *granted* an
        // ability-granting static — e.g. Roar of the Fifth People chapter II. Shared with
        // ActivateAbilityHandler so the enumerator and the handler never drift.
        result.addAll(getGrantedStaticGrantActivatedAbilities(entityId, state, projected))

        // GainActivatedAbilitiesOfPermanents (Sharkey, Tyrant of the Shire): permanents matching
        // [grantedTo] gain copies of the activated abilities of permanents matching [sourceFilter].
        if (state.logicalZone(entityId)?.zoneType == Zone.BATTLEFIELD) {
            result.addAll(getGainedAbilitiesOfPermanents(entityId, state, projected))
        }

        // Multiple granters can hand the same ability to a permanent — e.g., two Brightcap
        // Badgers each grant Saproling tokens "{T}: Add {G}." The cards share a CardDefinition
        // and therefore reference the same ActivatedAbility instance (same `id`), so the
        // duplicate grants are functionally identical: the same one-shot ability surfaced as
        // two buttons confuses the UI and adds nothing in play (you can only tap once anyway).
        // Collapse them to a single entry, the one with the latest layer timestamp (renewed when an
        // Aura or Equipment becomes attached). Ties keep the first granter found.
        //
        // An ability that names its granter differs per granter: with two Rakdos Riteknives on one
        // creature, each ability puts its counter on its own Riteknife. Each stays, and the extra ones
        // get an id of their own so the player can name them.
        return result.groupBy { it.ability.id }.values.flatMap { grants ->
            val granters = grants.distinctBy { it.granterId }
                .sortedByDescending { state.getEntity(it.granterId)?.get<TimestampComponent>()?.timestamp ?: Long.MIN_VALUE }
            val latest = granters.first()
            if (granters.size == 1 || !latest.ability.namesGranter) return@flatMap listOf(latest)
            listOf(latest) + granters.drop(1).map { grant ->
                grant.copy(ability = grant.ability.copy(id = grant.ability.id.qualifiedBy("granted_${grant.granterId.value}")))
            }
        }
    }

    /**
     * Whether the [GrantActivatedAbility] [ability] held by the permanent [permanentId] reaches
     * [entityId] — the recipient-zone, scope and ability-loss checks shared by a printed grant, one
     * the permanent holds in projection and one it gained from a resolved effect (the last two
     * gained at [staticGainedAt]).
     */
    private fun grantReaches(
        state: GameState,
        projected: ProjectedState,
        permanentId: EntityId,
        ability: GrantActivatedAbility,
        entityId: EntityId,
        staticGainedAt: Long? = null,
    ): Boolean {
        if (state.logicalZone(entityId)?.zoneType != ability.recipientZone) return false
        // Yixlid Jailer takes the grant from a graveyard card it postdates (CR 613.7).
        if (projected.graveyardGrantFromLost(entityId, permanentId)) return false
        // Humility takes it from a permanent it postdates the grant on (CR 613.7).
        if (projected.abilityGrantFromLost(entityId, permanentId, ability.ability.isManaAbility, staticGainedAt)) return false
        return predicateEvaluator.matchesStaticGroup(state, projected, permanentId, entityId, ability.filter)
    }

    /**
     * Granted [GrantActivatedAbility] statics (CR 611): a permanent that was itself *granted* an
     * ability-granting static — not one printed on its card — confers the inner activated ability to
     * the matching group exactly like a printed [GrantActivatedAbility]. The outer static lands in
     * [GameState.grantedStaticAbilities] (via GrantStaticAbilityEffect) and the granter is the
     * permanent that gained it. Example: Roar of the Fifth People chapter II, "This Saga gains
     * 'Creatures you control have "{T}: Add {R}, {G}, or {W}."'".
     *
     * Shared by [getStaticGrantedAbilitiesWithGranter] (the enumerator) and `ActivateAbilityHandler`
     * (the activation handler) so both agree on which entity receives which granted ability.
     */
    fun getGrantedStaticGrantActivatedAbilities(
        entityId: EntityId,
        state: GameState,
        projected: ProjectedState = state.projectedState,
    ): List<StaticGrantedAbility> {
        val result = mutableListOf<StaticGrantedAbility>()
        for (grantedStatic in projected.liveStaticGrants) {
            val grantAbility = grantedStatic.ability as? GrantActivatedAbility ?: continue
            val granterId = grantedStatic.entityId
            if (!state.getBattlefield().contains(granterId)) continue
            if (grantReaches(state, projected, granterId, grantAbility, entityId, grantedStatic.layerTimestamp)) {
                result.add(StaticGrantedAbility(grantAbility.ability, granterId))
            }
        }
        return result
    }

    /**
     * Resolve [com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents] grants for
     * [entityId]: for every battlefield permanent bearing this static whose `grantedTo` filter
     * matches [entityId], copy the activated abilities, as they read now, of every permanent matching its
     * `sourceFilter` (only the kinds its `abilities` names — all, non-mana, non-loyalty, or only
     * loyalty abilities; with `spendAsThoughAnyColor`, each copy's colored mana
     * requirements are relaxed so any mana pays them — `{C}` stays strict). The granter is the
     * permanent bearing the static (e.g., Sharkey), so a copied ability's `SacrificeSelf` / `{T}`
     * refers to the gainer — CR 113.7 (the source of an ability is the object that generated it).
     */
    fun getGainedAbilitiesOfPermanents(
        entityId: EntityId,
        state: GameState,
        projected: ProjectedState = state.projectedState,
    ): List<StaticGrantedAbility> {
        val result = mutableListOf<StaticGrantedAbility>()

        for (granterId in projected.staticAbilityHolders(state, cardRegistry)) {
            val granter = state.getEntity(granterId) ?: continue
            if (granter.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) continue
            if (projected.hasNoPrintedAbilities(granterId)) continue
            val card = granter.get<CardComponent>() ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            val classLevel = granter.get<com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent>()?.currentLevel
            for (ability in cardDef.script.effectiveStaticAbilities(classLevel)) {
                if (ability !is com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents) continue
                val gain = (TextChanges.of(state, granterId)?.let(ability::applyTextReplacement) ?: ability)
                    as com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents
                val granterController = projected.getController(granterId) ?: continue

                // Does [entityId] match the grantedTo filter of this static?
                val gainsAbilities = predicateEvaluator.matchesStaticGroup(
                    state, projected, granterId, entityId, gain.grantedTo, granterController
                )
                if (!gainsAbilities) continue

                // Collect copies of the source permanents' printed activated abilities. An ability the
                // gainer already has itself is not copied again — two Nicol Bolas, Dragon-Gods share
                // ability ids, and each would otherwise list the other's (identical) abilities twice.
                val ownIds = state.getEntity(entityId)?.get<CardComponent>()
                    ?.let { cardRegistry.getCard(it.cardDefinitionId) }
                    ?.script?.activatedAbilities?.mapTo(HashSet()) { it.id }.orEmpty()
                for (sourceId in state.getBattlefield()) {
                    if (sourceId == entityId) continue // a permanent doesn't copy its own abilities here
                    val sourceEntity = state.getEntity(sourceId) ?: continue
                    if (sourceEntity.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) continue
                    if (projected.hasNoPrintedAbilities(sourceId)) continue
                    val matches = predicateEvaluator.matches(
                        state, projected, sourceId, gain.sourceFilter,
                        PredicateContext(controllerId = granterController, sourceId = granterId)
                    )
                    if (!matches) continue
                    val sourceCard = sourceEntity.get<CardComponent>() ?: continue
                    val sourceDef = cardRegistry.getCard(sourceCard.cardDefinitionId) ?: continue
                    val sourceClassLevel = sourceEntity.get<com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent>()?.currentLevel
                    for (copied in com.wingedsheep.engine.state.components.identity.ownActivatedAbilities(state, sourceId, sourceCard, sourceDef, sourceClassLevel)) {
                        if (copied.activateFromZone != com.wingedsheep.sdk.core.Zone.BATTLEFIELD) continue
                        if (!gain.abilities.includes(copied.isManaAbility, copied.isPlaneswalkerAbility)) continue
                        if (copied.id in ownIds) continue
                        if (projected.abilityGrantFromLost(entityId, granterId, copied.isManaAbility)) continue
                        // "You may spend mana as though it were mana of any color to activate those
                        // abilities" reaches only these copies, not other abilities of the gainer.
                        val granted = if (gain.spendAsThoughAnyColor) {
                            copied.copy(cost = mapAbilityMana(copied.cost) { it.relaxColoredRequirements() })
                        } else copied
                        result.add(StaticGrantedAbility(granted, granterId))
                    }
                }
            }
        }
        return result
    }

    /**
     * Every [com.wingedsheep.sdk.scripting.SpendAnyManaTypeForActivatedAbilities] static on the
     * battlefield that applies to [sourceId] — i.e. that relaxes the mana portion of [sourceId]'s
     * activated-ability costs (CR 118.14 / 609.4b). The list, rather than a boolean, because the
     * static has three strengths: `substituteColor == null` is Sharkey's "mana of any type can be
     * spent", the same with `asThoughAnyColor` is Agatha's Soul Cauldron's "as though it were mana
     * of any color" (`{C}` stays strict), and a color is Quicksilver Elemental's narrower "you may
     * spend blue mana as though it were mana of any color". [relaxAbilityCostColorsIfAny] picks the
     * strongest that applies.
     */
    fun spendRelaxationsForAbilities(
        state: GameState,
        sourceId: EntityId
    ): List<com.wingedsheep.sdk.scripting.SpendAnyManaTypeForActivatedAbilities> {
        val result = mutableListOf<com.wingedsheep.sdk.scripting.SpendAnyManaTypeForActivatedAbilities>()
        val projected = state.projectedState
        for (granterId in state.getBattlefield()) {
            for (ability in state.functioningPrintedStatics(granterId, cardRegistry)) {
                val any = ability as? com.wingedsheep.sdk.scripting.SpendAnyManaTypeForActivatedAbilities ?: continue
                val granterController = projected.getController(granterId) ?: continue
                val applies = predicateEvaluator.matchesStaticGroup(
                    state, projected, granterId, sourceId, any.filter, granterController
                )
                if (applies) result.add(any)
            }
        }
        return result
    }

    /**
     * If [sourceId] is under a [com.wingedsheep.sdk.scripting.SpendAnyManaTypeForActivatedAbilities]
     * static, return [cost] with the mana portion relaxed accordingly; otherwise return [cost]
     * unchanged. Non-mana cost components (tap, sacrifice, …) are left intact. Then, if [payerId]
     * controls a [com.wingedsheep.sdk.scripting.PayLifeForColoredMana] static, the symbols they may
     * pay with life are rewritten into their Phyrexian form.
     *
     * When several statics apply, the strongest wins: one "mana of any type" static relaxes
     * everything to generic ([com.wingedsheep.sdk.core.ManaCost.relaxColors]) and there is nothing a
     * single-color substitution could add on top. Otherwise each substitute color is applied in turn
     * ([com.wingedsheep.sdk.core.ManaCost.relaxColorsTo]), which composes correctly because each
     * pass only widens colored pips into hybrids.
     */
    /**
     * Lower the costs that name another object's mana cost to a concrete [CostAtom.Mana], so every
     * path that prices, displays or pays the cost sees a plain mana atom. Mirrors
     * `CostPaymentService.resolve`'s treatment of `PayCost.OwnManaCost`.
     *
     * - [AbilityCost.AttachedPermanentManaCost] reads the permanent the source is attached to
     *   (Merseine's "Pay enchanted creature's mana cost"). An unattached source — or one attached
     *   to a permanent with no mana cost, such as a land — lowers to an empty cost, {0}.
     * - [AbilityCost.OwnManaCost] reads the source itself (a scavenge ability whose "cost is equal
     *   to its mana cost", Young Deathclaws). A source with no mana cost — a land, or a card printed
     *   without one — is left un-lowered: such a cost can't be paid (CR 118.6), and the cost
     *   handler reports it unpayable. A printed {0} lowers to {0}.
     * - [AbilityCost.OwnManaValue] reads the source's mana value and lowers to that much generic
     *   mana (Bludgeon Brawl's granted "equip {X}, where X is that artifact's mana value"). An
     *   object with no mana cost has mana value 0 and lowers to {0}.
     */
    fun lowerReferencedManaCost(
        state: GameState,
        sourceId: EntityId,
        cost: AbilityCost,
        /**
         * The cards this activation's cost exiles (`costPayment.exiledCards`), which price an
         * [AbilityCost.ExiledCardManaCost]. Null or empty — the card isn't chosen yet — leaves it
         * un-lowered, for the choice pause to ask and the enumerator to price per candidate.
         */
        exiledCards: List<EntityId>? = null,
    ): AbilityCost {
        fun lower(c: AbilityCost): AbilityCost = when (c) {
            is AbilityCost.AttachedPermanentManaCost -> {
                val attachedTo = state.getEntity(sourceId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                    ?.targetId
                val manaCost = attachedTo
                    ?.let { state.getEntity(it)?.get<CardComponent>()?.manaCost }
                    ?: com.wingedsheep.sdk.core.ManaCost(emptyList())
                // A permanent's {X} is 0 (CR 107.3h).
                AbilityCost.Atom(CostAtom.Mana(manaCost.withXAs(0)))
            }
            is AbilityCost.OwnManaCost -> com.wingedsheep.engine.handlers.ownManaCostOrNull(state, sourceId)
                ?.let { AbilityCost.Atom(CostAtom.Mana(it)) } ?: c
            is AbilityCost.OwnManaValue -> AbilityCost.Atom(CostAtom.Mana(com.wingedsheep.engine.handlers.ownManaValueCost(state, sourceId)))
            is AbilityCost.ExiledCardManaCost -> exiledCards?.firstOrNull()
                ?.let { com.wingedsheep.engine.handlers.ownManaCostOrNull(state, it) }
                ?.let { AbilityCost.Atom(CostAtom.Mana(it)) } ?: c
            is AbilityCost.Composite -> AbilityCost.Composite(
                c.costs.map { lower(it) }.let { lowered ->
                    // The chosen card's price joins any mana the cost already names, so the
                    // activation keeps one mana atom (every pricing path reads the first).
                    if (AbilityCost.ExiledCardManaCost in c.costs) mergeManaAtoms(lowered) else lowered
                }
            )
            else -> c
        }
        return lower(cost)
    }

    private fun mergeManaAtoms(costs: List<AbilityCost>): List<AbilityCost> {
        val mana = costs.mapNotNull { ((it as? AbilityCost.Atom)?.atom as? CostAtom.Mana)?.cost }
        if (mana.size < 2) return costs
        val merged = AbilityCost.Atom(CostAtom.Mana(mana.reduce { a, b -> a + b }))
        val first = costs.indexOfFirst { (it as? AbilityCost.Atom)?.atom is CostAtom.Mana }
        return costs.filterIndexed { i, it -> i == first || (it as? AbilityCost.Atom)?.atom !is CostAtom.Mana }
            .map { if ((it as? AbilityCost.Atom)?.atom is CostAtom.Mana) merged else it }
    }

    fun relaxAbilityCostColorsIfAny(
        state: GameState,
        sourceId: EntityId,
        cost: AbilityCost,
        payerId: EntityId,
    ): AbilityCost {
        val relaxations = spendRelaxationsForAbilities(state, sourceId)
        // "For each {B} in a cost, you may pay 2 life rather than pay that mana" (K'rrik) — the
        // activator's, applied after the spend relaxations so a widened pip keeps its life option.
        val lifePayable = com.wingedsheep.engine.mechanics.mana.LifePayableMana.colors(state, cardRegistry, payerId)
        if (relaxations.isEmpty() && lifePayable.isEmpty()) return cost
        val anyType = relaxations.any { it.substituteColor == null && !it.asThoughAnyColor }
        val anyColor = relaxations.any { it.substituteColor == null && it.asThoughAnyColor }
        val substitutes = relaxations.mapNotNull { it.substituteColor }.distinct()
        fun relax(mana: com.wingedsheep.sdk.core.ManaCost): com.wingedsheep.sdk.core.ManaCost {
            // Strongest first: any type relaxes {C} too; any color leaves {C} — colorless is a
            // type, not one of the five colors of mana (CR 106.1a, 106.1b) — and already subsumes every
            // single-color substitution.
            val spendRelaxed = when {
                anyType -> mana.relaxColors()
                anyColor -> mana.relaxColoredRequirements()
                else -> substitutes.fold(mana) { acc, color -> acc.relaxColorsTo(color) }
            }
            return lifePayable.fold(spendRelaxed) { acc, color -> acc.withLifePayable(color) }
        }
        return mapAbilityMana(cost, ::relax)
    }

    /**
     * [cost] with [ActivatedAbility.payOnlyWithManaOf] applied — "spend only mana of the chosen
     * color to activate this ability" (Throne of Eldraine): every mana component is rewritten to
     * symbols only the resolved color(s) pay ([com.wingedsheep.sdk.core.ManaCost.payableOnlyWith]).
     * Null when no such mana can pay it — no color was chosen, or a pip only other mana pays — and
     * callers refuse the activation, so the restriction fails closed.
     * The last step of the shared effective-cost pipeline, after every reduction and after
     * [relaxAbilityCostColorsIfAny] — a spend-as-though-any-color permission widens what a colored
     * pip accepts, but "spend only mana of the chosen color" restricts the mana itself, so the
     * recolored pips must not be relaxed back. Shared by the enumerator and the activation handler's
     * totaller so the offered price and the charged price never disagree. Returns [cost] unchanged
     * for an ability with no such restriction.
     */
    fun applyPayOnlyWithManaOf(
        cost: AbilityCost,
        ability: com.wingedsheep.sdk.scripting.ActivatedAbility,
        state: GameState,
        sourceId: EntityId,
        controllerId: EntityId,
    ): AbilityCost? {
        val colorSet = ability.payOnlyWithManaOf ?: return cost
        val colors = com.wingedsheep.engine.mechanics.mana.ManaColorSetResolver.resolve(
            colorSet, state, state.projectedState, sourceId, controllerId, cardRegistry, predicateEvaluator,
        )
        var payable = true
        val restricted = mapAbilityMana(cost) { mana ->
            mana.payableOnlyWith(colors) ?: mana.also { payable = false }
        }
        return restricted.takeIf { payable }
    }

    /** [cost] with its mana portion (a lone mana atom or each one in a composite) rewritten by [f]. */
    private fun mapAbilityMana(
        cost: AbilityCost,
        f: (com.wingedsheep.sdk.core.ManaCost) -> com.wingedsheep.sdk.core.ManaCost,
    ): AbilityCost = when (cost) {
        is AbilityCost.Atom -> {
            val mana = cost.manaCostOrNull
            if (mana == null) cost else AbilityCost.Atom(CostAtom.Mana(f(mana)))
        }
        is AbilityCost.Composite -> AbilityCost.Composite(cost.costs.map { sub ->
            val mana = sub.manaCostOrNull
            if (mana != null) AbilityCost.Atom(CostAtom.Mana(f(mana))) else sub
        })
        else -> cost
    }

    /**
     * How far the mana cost of the card [cardId] that [playerId] is casting may be relaxed by a
     * [com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells] static they control or a waiting
     * one-spell rider: [SpellManaRelaxation.ANY_TYPE] for "you can spend mana of any type to cast
     * creature spells" (Vizier of the Menagerie, CR 118.14) or the North Star rider,
     * [SpellManaRelaxation.ANY_COLOR] for "you may spend mana as though it were mana of any color
     * to cast planeswalker spells" (Oath of Nissa — a `{C}` pip still needs colorless), null when
     * neither applies. The stronger relaxation wins when several apply.
     *
     * Zone-agnostic by design: the printed wording covers every matching spell you cast, so this is
     * consulted for hand casts, top-of-library casts and may-play casts alike. The card is matched
     * against the filter in projected state, so a permanent that is only a creature *because* of a
     * continuous effect still counts.
     *
     * The rider counts here because the enumerators ask whether the spell is affordable at all, and
     * the rider may pay for it. Payment itself spends the rider only when it's needed
     * (`CastCostPayer.relaxForCastPermission`), so the payment side reads [staticSpellManaRelaxation].
     */
    fun spellManaRelaxation(
        state: GameState, playerId: EntityId, cardId: EntityId, action: CastSpell? = null
    ): SpellManaRelaxation? =
        if (oneSpellAnyManaTypeRider(state, playerId, cardId) != null) SpellManaRelaxation.ANY_TYPE
        else staticSpellManaRelaxation(state, playerId, cardId, action)

    /**
     * The first pending "for one spell this turn, you may spend mana as though it were mana of any
     * type" rider (North Star) of [playerId]'s that may apply to the card [cardId] they are casting,
     * or null. Matched like the static, in projected state, with the rider's source in context.
     */
    fun oneSpellAnyManaTypeRider(state: GameState, playerId: EntityId, cardId: EntityId): PendingOneSpellAnyManaType? =
        state.pendingAnyManaTypeSpells.firstOrNull { rider ->
            rider.controllerId == playerId && predicateEvaluator.matches(
                state, state.projectedState, cardId, rider.spellFilter,
                PredicateContext(controllerId = playerId, sourceId = rider.sourceId)
            )
        }

    /**
     * The static half of [spellManaRelaxation]: the strongest relaxation granted by a
     * [com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells] static controlled by [playerId], on
     * the battlefield or functioning from the command zone, whose filter matches the spell. That is
     * the spell [action] proposes, with the face and X it chose, or [cardId] as it is without one.
     * While X is not chosen ([action] has none), the spell matches if it would for some X.
     */
    fun staticSpellManaRelaxation(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        action: CastSpell? = null,
    ): SpellManaRelaxation? {
        val projected = state.projectedState
        val proposed by lazy(LazyThreadSafetyMode.NONE) {
            val announced = if (action == null) state else CastCharacteristics.announce(state, action, cardRegistry)
            announced.getEntity(cardId)?.get<CardComponent>()?.let { card ->
                announced to if (action == null) card else announcedFace(state, action, card)
            }
        }
        fun matches(filter: GameObjectFilter, sourceId: EntityId): Boolean {
            val (announced, spell) = proposed ?: return false
            fun matchesAs(card: CardComponent) = predicateEvaluator.matches(
                if (announced.getEntity(cardId)?.get<CardComponent>() == card) announced
                else announced.updateEntity(cardId) { it.with(card) },
                projected, cardId, filter, PredicateContext(controllerId = playerId, sourceId = sourceId)
            )
            // CR 202.3e: X counts once per symbol on the stack.
            val xCount = if (spell.manaValueOverride == null) spell.manaCost.xCount else 0
            if (xCount == 0) return matchesAs(spell)
            fun matchesWith(x: Int) = matchesAs(spell.copy(manaValueOverride = spell.manaValue + x * xCount))
            action?.xValue?.let { return matchesWith(it) }
            return matchesWith(0) || matchesWith(UNBOUNDED_X) || (1..LARGEST_PROBED_X).any(::matchesWith)
        }
        var best: SpellManaRelaxation? = null
        fun consider(sourceId: EntityId, any: com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells) {
            val granted = if (any.asThoughAnyColor) SpellManaRelaxation.ANY_COLOR else SpellManaRelaxation.ANY_TYPE
            if (best?.let { it >= granted } != true && matches(any.filter, sourceId)) best = granted
        }
        state.forEachCommandZoneRule<com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells> { source, owner, any ->
            if (owner == playerId) consider(source, any)
        }
        for (granterId in state.getBattlefield()) {
            if (projected.getController(granterId) != playerId) continue
            for (ability in state.functioningPrintedStatics(granterId, cardRegistry)) {
                if (ability is com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells) consider(granterId, ability)
            }
        }
        return best
    }

    /**
     * [cost] relaxed by [spellManaRelaxation] for this cast, otherwise [cost] unchanged. Use for
     * affordability checks, the auto-tap solver and payment — **not** for the cost string shown to
     * the client, which must stay the printed cost.
     */
    fun relaxSpellCostColorsIfAny(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        cost: ManaCost,
        action: CastSpell? = null,
    ): ManaCost = spellManaRelaxation(state, playerId, cardId, action)?.relax(cost) ?: cost

    /**
     * Get activated abilities granted to an entity by static abilities on battlefield permanents.
     */
    fun getStaticGrantedActivatedAbilities(
        entityId: EntityId,
        state: GameState
    ): List<com.wingedsheep.sdk.scripting.ActivatedAbility> =
        getStaticGrantedAbilitiesWithGranter(entityId, state).map { it.ability }

    /**
     * Get activated abilities granted to [entityId] by permanent emblems and face-up conspiracies.
     *
     * Neither is on the battlefield, so the static-ability scan above never reaches them. This
     * method is the shared authority used by legal-action enumeration and activation lookup: an ability offered from one must be found with the
     * same controller-relative filter when the submitted action is validated and executed.
     */
    fun getEmblemGrantedActivatedAbilities(
        entityId: EntityId,
        state: GameState,
        projected: ProjectedState = state.projectedState,
    ): List<ActivatedAbility> =
        state.commandZoneActivatedGrants().flatMap { it.abilitiesOn(state, projected, entityId, predicateEvaluator) }
}

/**
 * An activated ability granted to an entity by a static ability, paired with the
 * permanent that granted it.
 */
data class StaticGrantedAbility(
    val ability: com.wingedsheep.sdk.scripting.ActivatedAbility,
    val granterId: EntityId
)

/**
 * Whether [receiverId] is among the permanents [granterId]'s [HasAllActivatedAbilitiesOfCards] grants
 * to (its `receivedBy`). Shared by the activation path and the mana solver, so a donor-granted mana
 * ability is offered, auto-tapped and counted toward affordability on the same permanents.
 */
fun donorGrantReaches(
    state: GameState,
    granterId: EntityId,
    receiverId: EntityId,
    ability: com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards,
    predicateEvaluator: com.wingedsheep.engine.handlers.PredicateEvaluator,
    projected: ProjectedState = state.projectedState,
): Boolean = predicateEvaluator.matchesStaticGroup(state, projected, granterId, receiverId, ability.receivedBy)

/**
 * The activated abilities of every card in [sourceId]'s donor pool — the engine half of
 * [com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards]. [donors] selects the pool:
 * [DonorCards.LINKED_EXILE] reads the source's `LinkedExileComponent` (Territory Forge, Agatha's
 * Soul Cauldron); [DonorCards.CRAFT_MATERIALS] reads its `CraftedFromExiledComponent` (Locus of
 * Enlightenment; CR 702.167c — "the exiled cards used to craft it"); [DonorCards.YOUR_GRAVEYARD]
 * reads the graveyard of the source's *controller* (Thranduil, the Elvenking); [DonorCards.ALL_GRAVEYARDS]
 * reads every player's graveyard (Mirran Safehouse); [DonorCards.ALL_EXILE] reads every card in exile
 * (Rex, Cyber-Hound, narrowed to brain-counter cards); [DonorCards.TOP_OF_YOUR_LIBRARY] reads only the top
 * card of the source controller's library (Conspicuous Snoop, narrowed to Goblin cards). Face-down donors are skipped. It looks up each donor card's definition and
 * returns its `activatedAbilities` — for a land donor with basic land types, its mana abilities are
 * the intrinsic ones those types give it (CR 305.6), so a Watery Grave donates "{T}: Add {U}" and
 * "{T}: Add {B}" though its definition declares no mana ability. The caller grants each with the *receiver*
 * as the granter so the ability activates against that permanent (its `{T}` taps it, self-references
 * bind to it — CR 113.7, faithful to the ruling that the donor card's "this card" references become
 * references to the permanent that has the ability).
 *
 * [cardFilter] narrows the pool by the donor card's own characteristics (Agatha's "all *creature*
 * cards exiled with", Thranduil's "all *Elf* cards in your graveyard"). Donor cards are never on the
 * battlefield, so `matches` falls through to base `CardComponent` data — but the projected state is
 * still passed, per the `PredicateEvaluator` contract, and the *controller* of the granting permanent
 * is always read from projection.
 *
 * When [oncePerTurnEach] is true (Locus of Enlightenment's "only once each turn"), each returned
 * ability is re-stamped with a **synthesized [AbilityId] derived from the donor card's entity id**
 * (`donor_<donorEntity>_<printedAbilityId>`) and gains an
 * [com.wingedsheep.sdk.scripting.ActivationRestriction.OncePerTurn]. The re-stamp is load-bearing:
 *  - It stops the caller's `distinctBy { it.ability.id }` dedup from collapsing two copies of
 *    the *same* printed card (which share one printed `AbilityId`) into a single granted ability.
 *  - It makes the standard once-per-turn tracker (`AbilityActivatedThisTurnComponent`, keyed by
 *    receiver-entity + `AbilityId`) give each donor card its *own* once-each-turn budget for free,
 *    with no bespoke tracker.
 *
 * When [oncePerTurnEach] is false (Territory Forge, Agatha, Thranduil), abilities are returned
 * unmodified — the dedup collapses duplicate copies, which is fine when there's no per-card budget to
 * keep apart.
 */
fun donorCardsActivatedAbilities(
    state: GameState,
    sourceId: EntityId,
    cardRegistry: CardRegistry,
    predicateEvaluator: com.wingedsheep.engine.handlers.PredicateEvaluator,
    donors: com.wingedsheep.sdk.scripting.DonorCards,
    cardFilter: com.wingedsheep.sdk.scripting.GameObjectFilter,
    oncePerTurnEach: Boolean = false,
    projected: ProjectedState = state.projectedState,
): List<com.wingedsheep.sdk.scripting.ActivatedAbility> {
    return donorCards(state, sourceId, predicateEvaluator, donors, cardFilter, projected).flatMap { (donorId, card) ->
        val cardDef = cardRegistry.getCard(card.cardDefinitionId)
        val printed = cardDef?.script?.activatedAbilities ?: emptyList()
        // Same precedence as ManaAbilityEnumerator: basic land types' intrinsic mana abilities
        // replace the definition's own mana abilities.
        val intrinsic = com.wingedsheep.engine.mechanics.mana.IntrinsicManaAbilities.forCard(card)
        val abilities = if (intrinsic.isEmpty()) printed else printed.filterNot { it.isManaAbility } + intrinsic
        if (!oncePerTurnEach) abilities
        else abilities.map { ability ->
            ability.copy(
                id = com.wingedsheep.sdk.scripting.AbilityId("donor_${donorId.value}_${ability.id.value}"),
                restrictions = ability.restrictions + com.wingedsheep.sdk.scripting.ActivationRestriction.OncePerTurn
            )
        }
    }
}

/**
 * The face-up cards in [sourceId]'s donor pool that match [cardFilter] — which cards
 * [donorCardsActivatedAbilities] reads, without needing their definitions.
 */
internal fun donorCards(
    state: GameState,
    sourceId: EntityId,
    predicateEvaluator: com.wingedsheep.engine.handlers.PredicateEvaluator,
    donors: com.wingedsheep.sdk.scripting.DonorCards,
    cardFilter: com.wingedsheep.sdk.scripting.GameObjectFilter,
    projected: ProjectedState,
): List<Pair<EntityId, CardComponent>> {
    // Projected controller (with the base component as fallback) — "your graveyard" follows the
    // granting permanent's *current* controller, so a stolen Thranduil reads its new controller's
    // graveyard, and it is also the context a non-trivial cardFilter is evaluated against.
    val controllerId = projected.getController(sourceId)
        ?: state.getEntity(sourceId)?.get<ControllerComponent>()?.playerId
    val donorIds = when (donors) {
        com.wingedsheep.sdk.scripting.DonorCards.LINKED_EXILE -> state.getEntity(sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>()?.exiledIds
        com.wingedsheep.sdk.scripting.DonorCards.CRAFT_MATERIALS -> state.getEntity(sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent>()?.exiledIds
        // Cards in graveyards that lost all abilities have none to donate (Yixlid Jailer).
        com.wingedsheep.sdk.scripting.DonorCards.YOUR_GRAVEYARD -> controllerId?.takeIf { projected.graveyardAbilitiesLostAt == null }
            ?.let { state.getGraveyard(it) }
        com.wingedsheep.sdk.scripting.DonorCards.ALL_GRAVEYARDS -> if (projected.graveyardAbilitiesLostAt != null) emptyList() else state.activePlayers.flatMap { state.getGraveyard(it) }
        com.wingedsheep.sdk.scripting.DonorCards.ALL_EXILE -> state.activePlayers.flatMap { state.getExile(it) }
        com.wingedsheep.sdk.scripting.DonorCards.TOP_OF_YOUR_LIBRARY -> controllerId?.let { state.getLibrary(it).take(1) }
    } ?: return emptyList()
    val unfiltered = cardFilter == com.wingedsheep.sdk.scripting.GameObjectFilter.Any
    // A filtered pool with no resolvable controller can't be evaluated — fail closed (grant nothing)
    // rather than handing out every donor card's abilities unfiltered.
    if (!unfiltered && controllerId == null) return emptyList()
    return donorIds.mapNotNull { donorId ->
        val container = state.getEntity(donorId) ?: return@mapNotNull null
        // A face-down card in exile has no characteristics (CR 406.3a), so it donates nothing —
        // matters for the pools that see exile cards this source didn't put there (ALL_EXILE).
        if (container.has<FaceDownComponent>()) return@mapNotNull null
        val card = container.get<CardComponent>() ?: return@mapNotNull null
        if (!unfiltered && !predicateEvaluator.matches(
                state, projected, donorId, cardFilter,
                PredicateContext(controllerId = controllerId!!, sourceId = sourceId)
            )
        ) return@mapNotNull null
        donorId to card
    }
}

/**
 * The [com.wingedsheep.sdk.model.CardDefinition] of the single card the source most recently chose
 * from its linked-exile pile — its "last chosen card" per [ChosenLinkedExileComponent] — or null if
 * it has never chosen, or the chosen card is no longer in exile (last-known safety guard). Backs
 * [com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard] (Koh, the Face Stealer).
 */
fun chosenLinkedExiledCardDef(
    state: GameState,
    sourceId: EntityId,
    cardRegistry: CardRegistry
): com.wingedsheep.sdk.model.CardDefinition? {
    val chosenId = state.getEntity(sourceId)
        ?.get<com.wingedsheep.engine.state.components.battlefield.ChosenLinkedExileComponent>()
        ?.chosenId ?: return null
    // The chosen card must still be in exile — nothing normally removes it from Koh's pile, but
    // guard so a card that somehow left doesn't keep lending abilities.
    val stillExiled = state.zones.any { (zone, cards) ->
        zone.zoneType == com.wingedsheep.sdk.core.Zone.EXILE && chosenId in cards
    }
    if (!stillExiled) return null
    val card = state.getEntity(chosenId)?.get<CardComponent>() ?: return null
    return cardRegistry.getCard(card.cardDefinitionId)
}

/** The activated abilities of the source's last chosen linked-exiled card (empty if none). */
fun chosenLinkedExiledActivatedAbilities(
    state: GameState,
    sourceId: EntityId,
    cardRegistry: CardRegistry
): List<com.wingedsheep.sdk.scripting.ActivatedAbility> =
    chosenLinkedExiledCardDef(state, sourceId, cardRegistry)?.script?.activatedAbilities ?: emptyList()

/** The triggered abilities of the source's last chosen linked-exiled card (empty if none). */
fun chosenLinkedExiledTriggeredAbilities(
    state: GameState,
    sourceId: EntityId,
    cardRegistry: CardRegistry
): List<com.wingedsheep.sdk.scripting.TriggeredAbility> =
    chosenLinkedExiledCardDef(state, sourceId, cardRegistry)?.script?.triggeredAbilities ?: emptyList()

/** One live [CastSpellTypesFromTopOfLibrary] permission: its granting permanent, filter and cost. */
data class TopOfLibraryCastGrant(
    val sourceId: EntityId,
    val filter: GameObjectFilter,
    val additionalCost: com.wingedsheep.sdk.scripting.AdditionalCost?,
)

private const val BANNED = "You can't cast spells right now"
private const val PROHIBITED = "An effect prevents you from casting that spell right now"
private const val CAPPED = "You can't cast another spell of that kind this turn"
private const val SHARES_COLOR = "You can't cast a spell that shares a color with the spell most recently cast this turn"
private const val NEEDS_LEGENDARY =
    "You can cast a legendary instant or sorcery only if you control a legendary creature or planeswalker"

/** Stands in for "some large X" when an enumerated X spell's offer is checked against a mana-value ban. */
private const val UNBOUNDED_X = 1_000

/** The largest X tried when asking whether some X makes a spell match a filter that isn't open-ended. */
private const val LARGEST_PROBED_X = 20

/**
 * How much of a spell's mana cost a "spend mana as though …" grant waives, weakest first so the
 * stronger of two grants is the larger value. [ANY_COLOR] — "as though it were mana of any color"
 * (CR 609.4b): colored, hybrid and Phyrexian pips turn generic, a `{C}` pip still needs colorless.
 * [ANY_TYPE] — "mana of any type can be spent" (CR 118.14): `{C}` relaxes too.
 */
enum class SpellManaRelaxation {
    ANY_COLOR,
    ANY_TYPE;

    fun relax(cost: ManaCost): ManaCost = when (this) {
        ANY_COLOR -> cost.relaxColoredRequirements()
        ANY_TYPE -> cost.relaxColors()
    }
}

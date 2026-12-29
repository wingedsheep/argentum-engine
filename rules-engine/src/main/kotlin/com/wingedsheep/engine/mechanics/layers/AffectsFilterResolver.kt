package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.handlers.predicates.isAttachedEquipment
import com.wingedsheep.engine.handlers.predicates.isUnprojectedAura
import com.wingedsheep.engine.handlers.predicates.matchesFilterTree
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureOf
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.handlers.predicates.becameTappedOnlyOnceThisTurn
import com.wingedsheep.engine.handlers.predicates.hasDealtDamage
import com.wingedsheep.engine.handlers.predicates.receivedCounterThisTurn
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.PreparedComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.WasDealtDamageThisTurnComponent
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
import com.wingedsheep.engine.state.components.identity.MorphDataComponent
import com.wingedsheep.engine.mechanics.ObjectNames
import com.wingedsheep.engine.state.components.identity.roomDoors
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.AllConditions
import com.wingedsheep.sdk.scripting.conditions.AnyCondition
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.conditions.NotCondition
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.predicates.evaluateWith
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

/**
 * Resolves which entities are affected by continuous effects based on AffectsFilter.
 */
internal class AffectsFilterResolver(
    /** [StateProjector]'s registry-free evaluator, for the relational predicates. */
    private val relationalEvaluator: com.wingedsheep.engine.handlers.PredicateEvaluator
) {

    /** Whether an attachment is an Aura now, preferring projected subtypes over the printed ones. */
    private fun isAuraInProjection(
        state: GameState,
        attachmentId: EntityId,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): Boolean = projectedValues[attachmentId]?.let { Subtype.AURA.value in it.subtypes }
        ?: isUnprojectedAura(state, attachmentId)

    /**
     * Check if an entity is a creature, preferring projected types over base types.
     * This ensures that Layer 4 type changes (e.g., Opalescence making enchantments into creatures)
     * are visible to creature-filtering effects in later layers.
     */
    private fun isCreatureInProjection(
        state: GameState,
        entityId: EntityId,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): Boolean {
        val projected = projectedValues[entityId]
        if (projected != null) {
            return "CREATURE" in projected.types || projected.isFaceDown
        }
        val container = state.getEntity(entityId) ?: return false
        val card = container.get<CardComponent>() ?: return false
        return card.typeLine.isCreature || container.has<FaceDownComponent>()
    }

    /**
     * Check if an entity currently has a given top-level [CardType], preferring projected
     * types over base types. Mirrors [isCreatureInProjection] for the generic
     * type-check used by `AttachedToCardType` and similar predicates.
     */
    private fun hasTypeInProjection(
        state: GameState,
        entityId: EntityId,
        cardTypeName: String,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): Boolean {
        val projected = projectedValues[entityId]
        if (projected != null) {
            return cardTypeName in projected.types
        }
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return false
        return card.typeLine.cardTypes.any { it.name == cardTypeName }
    }

    /**
     * @param youId pins "you" in the filter to this player instead of the source's current
     *   controller. A floating effect from a resolved spell or ability passes its own controller:
     *   "you" means whoever controlled it at resolution, and a source that has since left the
     *   battlefield has no controller to read (Jace, Arcane Strategist's −7 outlives Jace).
     */
    fun resolveAffectedEntities(
        state: GameState,
        sourceId: EntityId,
        filter: AffectsFilter?,
        projectedValues: Map<EntityId, MutableProjectedValues> = emptyMap(),
        youId: EntityId? = null
    ): Set<EntityId> {
        if (filter == null) return setOf(sourceId)

        return when (filter) {
            is AffectsFilter.Self -> setOf(sourceId)
            is AffectsFilter.AllCreaturesYouControl -> {
                val controller = youId ?: projectedController(state, sourceId, projectedValues)
                    ?: return emptySet()
                state.getBattlefield().filter { entityId ->
                    state.getEntity(entityId)?.get<CardComponent>() ?: return@filter false
                    val entityController = projectedController(state, entityId, projectedValues)
                    isCreatureInProjection(state, entityId, projectedValues) && entityController == controller
                }.toSet()
            }
            is AffectsFilter.AllCreatures -> {
                state.getBattlefield().filter { entityId ->
                    state.getEntity(entityId)?.get<CardComponent>() ?: return@filter false
                    isCreatureInProjection(state, entityId, projectedValues)
                }.toSet()
            }
            is AffectsFilter.AllCreaturesOpponentsControl -> {
                val controller = youId ?: projectedController(state, sourceId, projectedValues)
                    ?: return emptySet()
                state.getBattlefield().filter { entityId ->
                    state.getEntity(entityId)?.get<CardComponent>() ?: return@filter false
                    val entityController = projectedController(state, entityId, projectedValues)
                    isCreatureInProjection(state, entityId, projectedValues) &&
                        entityController != null && state.areOpponents(entityController, controller)
                }.toSet()
            }
            is AffectsFilter.SpecificEntities -> filter.entityIds
            is AffectsFilter.WithSubtype -> {
                state.getBattlefield().filter { entityId ->
                    val card = state.getEntity(entityId)?.get<CardComponent>() ?: return@filter false
                    val projected = projectedValues[entityId]
                    if (projected != null) {
                        projected.subtypes.any { it.equals(filter.subtype, ignoreCase = true) }
                    } else {
                        card.typeLine.hasSubtype(Subtype(filter.subtype))
                    }
                }.toSet()
            }
            is AffectsFilter.OtherCreaturesWithSubtype -> {
                state.getBattlefield().filter { entityId ->
                    if (entityId == sourceId) return@filter false
                    val container = state.getEntity(entityId) ?: return@filter false
                    val card = container.get<CardComponent>() ?: return@filter false
                    val projected = projectedValues[entityId]
                    val hasSubtype = if (projected != null) {
                        projected.subtypes.any { it.equals(filter.subtype, ignoreCase = true) }
                    } else {
                        card.typeLine.hasSubtype(Subtype(filter.subtype))
                    }
                    isCreatureInProjection(state, entityId, projectedValues) && hasSubtype
                }.toSet()
            }
            is AffectsFilter.OtherTappedCreaturesYouControl -> {
                val controller = youId ?: projectedController(state, sourceId, projectedValues)
                    ?: return emptySet()
                state.getBattlefield().filter { entityId ->
                    if (entityId == sourceId) return@filter false
                    val container = state.getEntity(entityId) ?: return@filter false
                    container.get<CardComponent>() ?: return@filter false
                    val entityController = projectedController(state, entityId, projectedValues)
                    val isTapped = container.has<TappedComponent>()
                    isCreatureInProjection(state, entityId, projectedValues) && entityController == controller && isTapped
                }.toSet()
            }
            is AffectsFilter.OtherCreaturesYouControl -> {
                val controller = youId ?: projectedController(state, sourceId, projectedValues)
                    ?: return emptySet()
                state.getBattlefield().filter { entityId ->
                    if (entityId == sourceId) return@filter false
                    val container = state.getEntity(entityId) ?: return@filter false
                    container.get<CardComponent>() ?: return@filter false
                    val entityController = projectedController(state, entityId, projectedValues)
                    isCreatureInProjection(state, entityId, projectedValues) && entityController == controller
                }.toSet()
            }
            is AffectsFilter.AllOtherCreatures -> {
                state.getBattlefield().filter { entityId ->
                    if (entityId == sourceId) return@filter false
                    state.getEntity(entityId)?.get<CardComponent>() ?: return@filter false
                    isCreatureInProjection(state, entityId, projectedValues)
                }.toSet()
            }
            is AffectsFilter.AttachedPermanent -> {
                val attachedTo = state.getEntity(sourceId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                    ?.targetId
                // An Aura can enchant a card off the battlefield ("Enchant creature card in a
                // graveyard", Animate Dead). Its "enchanted creature gets …" applies only to a
                // permanent (CR 109.2), so a host that is a card in another zone is no affected
                // object — projecting onto it would give the card a characteristics entry that
                // shadows its printed ones.
                when {
                    attachedTo == null -> emptySet()
                    attachedTo !in state.getBattlefield() && state.getEntity(attachedTo)?.has<CardComponent>() == true -> emptySet()
                    else -> setOf(attachedTo)
                }
            }
            // CR 702.95b: "both creatures" of a soulbond pair. Empty while unpaired, so a payoff
            // static's "as long as this creature is paired" clause needs no separate gate.
            is AffectsFilter.SoulbondPair ->
                com.wingedsheep.engine.mechanics.SoulbondPairing.pairOf(state, sourceId)
            // "The chosen creature gets …" — bound to the chosen object, whoever controls it now.
            is AffectsFilter.ChosenCreature -> state.chosenCreatureOf(sourceId)
                ?.takeIf { it in state.getBattlefield() }
                ?.let(::setOf) ?: emptySet()
            is AffectsFilter.FaceDownCreatures -> {
                state.getBattlefield().filter { entityId ->
                    state.getEntity(entityId)?.has<FaceDownComponent>() == true
                }.toSet()
            }
            is AffectsFilter.Generic -> {
                resolveGenericFilter(state, sourceId, filter.groupFilter, projectedValues, youId)
            }
        }
    }

    fun isSubtypeDependentFilter(filter: AffectsFilter): Boolean = readsSubtypes(filter)

    /**
     * True when the filter reads keywords ("creatures without flying" — Moat) or whether an object
     * has abilities at all ("creatures with no abilities" — Muraganda Petroglyphs). Such a filter
     * must be re-resolved where its effect applies, after the Layer-6 grants and removals it depends
     * on (CR 613.8a); see [keywordsReadBy] and [readsAbilityPresence].
     */
    fun isAbilityDependentFilter(filter: AffectsFilter): Boolean =
        keywordsReadBy(filter).isNotEmpty() || readsAbilityPresence(filter) || readsFinishedAbilities(filter)

    /**
     * "Each creature you control with a mana ability" (Raggadragga) and "each that can have counters put
     * on it", settled once Layer 6 is done.
     */
    private fun readsFinishedAbilities(filter: AffectsFilter): Boolean {
        fun reads(p: StatePredicate): Boolean = when (p) {
            StatePredicate.HasManaAbility -> true
            is StatePredicate.CanReceiveCounter -> true
            is StatePredicate.And -> p.predicates.any(::reads)
            is StatePredicate.Or -> p.predicates.any(::reads)
            is StatePredicate.Not -> reads(p.predicate)
            else -> false
        }
        return filter is AffectsFilter.Generic &&
            nestedFilters(filter.groupFilter.baseFilter).any { it.statePredicates.any(::reads) }
    }

    /**
     * True when the filter reads power or toughness ("creatures with power 3 or less" — Temur
     * Charm, Rumbling Ruin). A rules-effect restriction over such a group is re-resolved after
     * Layer 7, once counters and pumps have settled P/T (CR 613.11).
     */
    fun isPowerToughnessDependentFilter(filter: AffectsFilter): Boolean {
        if (filter !is AffectsFilter.Generic) return false
        fun reads(p: CardPredicate): Boolean = when (p) {
            is CardPredicate.PowerEquals, is CardPredicate.PowerAtMost, is CardPredicate.PowerAtLeast,
            is CardPredicate.ToughnessEquals, is CardPredicate.ToughnessAtMost, is CardPredicate.ToughnessAtLeast,
            is CardPredicate.PowerOrToughnessAtLeast, is CardPredicate.PowerOrToughnessAtMost,
            is CardPredicate.TotalPowerAndToughnessAtMost, CardPredicate.ToughnessGreaterThanPower,
            CardPredicate.PowerGreaterThanBase, is CardPredicate.BasePowerEquals,
            is CardPredicate.BaseToughnessEquals -> true
            is CardPredicate.CompareNumericProperty -> when (p.property) {
                CardNumericProperty.POWER, CardNumericProperty.TOUGHNESS,
                CardNumericProperty.TOTAL_POWER_AND_TOUGHNESS, CardNumericProperty.POWER_MINUS_TOUGHNESS -> true
                CardNumericProperty.STICKER_POWER, CardNumericProperty.STICKER_TOUGHNESS, CardNumericProperty.MANA_VALUE,
                CardNumericProperty.COUNTERS, CardNumericProperty.COLOR_COUNT -> false
            }
            is CardPredicate.And -> p.predicates.any(::reads)
            is CardPredicate.Or -> p.predicates.any(::reads)
            is CardPredicate.Not -> reads(p.predicate)
            else -> false
        }
        return nestedFilters(filter.groupFilter.baseFilter).any { it.cardPredicates.any(::reads) }
    }

    /** True when the filter reads colors ("blue creatures"), which Layer 5 settles, at any depth. */
    fun isColorDependentFilter(filter: AffectsFilter): Boolean {
        if (filter !is AffectsFilter.Generic) return false
        fun reads(p: CardPredicate): Boolean = when (p) {
            is CardPredicate.HasColor, is CardPredicate.NotColor, CardPredicate.HasChosenColor,
            CardPredicate.IsColorless, CardPredicate.IsColored, CardPredicate.IsMulticolored,
            CardPredicate.IsMonocolored, is CardPredicate.HasExactlyColors,
            is CardPredicate.SharesColorWith, is CardPredicate.SharesColorWithPermanentYouControl -> true
            is CardPredicate.CompareNumericProperty -> p.property == CardNumericProperty.COLOR_COUNT
            is CardPredicate.And -> p.predicates.any(::reads)
            is CardPredicate.Or -> p.predicates.any(::reads)
            is CardPredicate.Not -> reads(p.predicate)
            else -> false
        }
        return nestedFilters(filter.groupFilter.baseFilter).any { it.cardPredicates.any(::reads) }
    }

    fun isControllerDependentFilter(filter: AffectsFilter): Boolean {
        return filter is AffectsFilter.AllCreaturesYouControl ||
            filter is AffectsFilter.AllCreaturesOpponentsControl ||
            filter is AffectsFilter.OtherTappedCreaturesYouControl ||
            filter is AffectsFilter.OtherCreaturesYouControl ||
            filter is AffectsFilter.OtherCreaturesWithSubtype ||
            (filter is AffectsFilter.Generic && nestedFilters(filter.groupFilter.baseFilter).any {
                it.controllerPredicate != null
            })
    }

    /**
     * True when the filter's set must be re-resolved for a later layer because it reads types Layer 4
     * may have changed: "creatures", "noncreature artifacts", "Forests". A multi-layer effect that
     * changes the very type it reads (March of the Machines) keeps its objects through its CR 613.6
     * group lock, not through its filter.
     */
    fun isTypeDependentFilter(filter: AffectsFilter): Boolean = readsCardTypes(filter) || readsSubtypes(filter)

    private fun resolveGenericFilter(
        state: GameState,
        sourceId: EntityId,
        groupFilter: GroupFilter,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        youId: EntityId? = null
    ): Set<EntityId> {
        val baseFilter = groupFilter.baseFilter
        val controller = youId ?: projectedController(state, sourceId, projectedValues)

        // Read chosen subtype once from source's CastChoicesComponent if needed
        val chosenSubtype = if (groupFilter.chosenSubtypeKey != null) {
            state.getEntity(sourceId)?.chosenSubtype()
                ?: return emptySet()
        } else null

        // A missing choice rejects only the branch that needs it.
        val sourceChosenColor by lazy { state.getEntity(sourceId)?.chosenColor() }

        // Relational predicates need the source and the intermediate projection, not base cards.
        // Build the snapshot only when such a predicate is actually encountered, once per filter.
        val relationalProjection by lazy { buildIntermediateProjectedState(state, projectedValues) }
        val relationalContext by lazy {
            controller?.let { com.wingedsheep.engine.handlers.PredicateContext(controllerId = it, sourceId = sourceId) }
        }

        return state.getBattlefield().filter { entityId ->
            if (groupFilter.excludeSelf && entityId == sourceId) return@filter false
            if (entityId in groupFilter.excludedEntities) return@filter false

            val container = state.getEntity(entityId) ?: return@filter false
            val card = container.get<CardComponent>() ?: return@filter false
            val projected = projectedValues[entityId]

            fun matchesController(pred: ControllerPredicate): Boolean {
                val entityController = projectedController(state, entityId, projectedValues)
                return pred.evaluateWith { leaf ->
                    when (leaf) {
                        ControllerPredicate.ControlledByYou -> entityController == controller
                        ControllerPredicate.ControlledByOpponent ->
                            entityController != null && controller != null && state.areOpponents(entityController, controller)
                        ControllerPredicate.ControlledByAny -> true
                        // Turn-scoped floating restrictions over the active player's creatures. Unknown leaves fail OPEN in evaluateWith, so leaving this
                        // unhandled silently matched every creature.
                        is ControllerPredicate.ControlledByDesignationHolder -> entityController == state.designationHolder(leaf.designation)
                        ControllerPredicate.ControlledByActivePlayer -> entityController == state.activePlayerId
                        ControllerPredicate.ControlledByDefendingPlayer ->
                            com.wingedsheep.engine.mechanics.combat.CombatDefenders.isCombatDefender(state, entityController)
                        // Owner-axis leaves read the card's owner relative to the source's
                        // controller (Laughing Jasper Flint: "creatures you control but don't own").
                        ControllerPredicate.OwnedByYou -> card.ownerId != null && card.ownerId == controller
                        ControllerPredicate.OwnedByOpponent ->
                            card.ownerId != null && controller != null && state.areOpponents(card.ownerId, controller)
                        // "creatures that player controls" — a player pinned when a floating group
                        // restriction resolved (ResolutionFilterBaker), or a state-relative reference.
                        // Answered by the evaluator's shared player leaf; it must never fail open, or
                        // a one-player restriction would bind every controller's creatures.
                        is ControllerPredicate.ControlledByReferencedPlayer -> when (val ref = leaf.target) {
                            is EffectTarget.SpecificEntity -> if (leaf.opponentOf)
                                entityController != null && state.areOpponents(entityController, ref.entityId)
                            else entityController == ref.entityId
                            else -> if (entityController == null) false else relationalContext?.let { ctx ->
                                relationalEvaluator.playerMatchesControlLeaf(
                                    state, relationalProjection, entityController, leaf, ctx
                                )
                            } ?: false
                        }
                        else -> null // other predicates not applicable in static ability context
                    }
                }
            }

            // Check card predicates using projected values when available
            val types = projected?.types ?: card.typeLine.cardTypes.map { it.name }.toSet()
            val isFaceDown = projected?.isFaceDown ?: container.has<FaceDownComponent>()
            // A face-down permanent has only the subtypes it gained (CR 708.2a).
            val subtypes = projected?.subtypes ?: if (isFaceDown) emptySet() else run {
                val baseSubtypes = card.typeLine.subtypes.map { it.value }.toSet()
                if (Keyword.CHANGELING in card.baseKeywords) baseSubtypes + Subtype.ALL_CREATURE_TYPES
                else baseSubtypes
            }
            val colors = projected?.colors ?: card.colors.map { it.name }.toSet()
            val keywords = projected?.keywords ?: (card.baseKeywords.map { it.name } + card.baseFlags.map { it.name }).toSet()

            fun matchesPredicate(predicate: CardPredicate): Boolean = when (predicate) {
                is CardPredicate.NameEqualsChosenComponent -> {
                    val source = state.getEntity(sourceId)
                    val choice = source?.get<CastChoicesComponent>()?.chosen?.get(predicate.slot)
                    !isFaceDown && choice is ChoiceValue.TextChoice &&
                        (ObjectNames.share(ObjectNames.of(container, projected?.name), choice.text) ||
                            (projected?.hasNonlegendaryCreatureNames == true &&
                                choice.text in source?.get<com.wingedsheep.engine.core.ConspiracyComponent>()
                                    ?.nonlegendaryCreatureNames.orEmpty()))
                }
                CardPredicate.HasChosenColor -> sourceChosenColor?.name?.let { it in colors } == true
                is CardPredicate.And -> predicate.predicates.all(::matchesPredicate)
                is CardPredicate.Or -> predicate.predicates.any(::matchesPredicate)
                is CardPredicate.Not -> !matchesPredicate(predicate.predicate)
                // Relational to another permanent (Konda's Banner's "creatures that share a color /
                // a creature type with equipped creature"): evaluated against the intermediate
                // projection, so the reference's layer-4/5 types and colors are the ones seen here.
                // "With no abilities" reads the same snapshot, plus the grants kept outside the layers.
                CardPredicate.HasNoAbilities,
                is CardPredicate.InDraftRecord,
                is CardPredicate.CompareNumericProperty,
                is CardPredicate.SharesColorWith,
                is CardPredicate.SharesCreatureTypeWith -> relationalEvaluator.matchesCardPredicate(
                    state, relationalProjection, entityId, predicate, relationalContext
                )
                else -> matchesCardPredicateForProjection(
                    predicate, card, container, projected, types, subtypes, colors, keywords, isFaceDown
                )
            }

            if (chosenSubtype != null && subtypes.none { it.equals(chosenSubtype, ignoreCase = true) }) {
                return@filter false
            }

            baseFilter.matchesFilterTree { node ->
                val control = node.controllerPredicate
                (control == null || matchesController(control)) &&
                    node.cardPredicates.all { matchesPredicate(it) } &&
                    node.statePredicates.all { predicate ->
                        matchesStatePredicateForProjection(
                            state, entityId, predicate, container, isFaceDown, projectedValues, controller, sourceId
                        ) { relationalProjection }
                    }
            }
        }.toSet()
    }

    private fun matchesStatePredicateForProjection(
        state: GameState,
        entityId: EntityId,
        predicate: StatePredicate,
        container: ComponentContainer,
        isFaceDown: Boolean,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        /**
         * Controller of the permanent whose static ability is being projected — the "you" for
         * predicates that scope some *other* object's controller (currently
         * [StatePredicate.IsEnchantedByAura]'s Aura). Null when the source has no controller, in
         * which case those predicates fail closed rather than matching everything.
         */
        sourceController: EntityId?,
        /**
         * The permanent whose static ability is being projected. Needed by predicates that read the
         * source's own attachment rather than its controller — currently
         * [StatePredicate.IsAttackingEnchantedPlayer], which has to find the player the source Aura
         * enchants. Null when there is no source in scope, in which case those predicates fail closed.
         */
        sourceId: EntityId?,
        /**
         * The projection as it stands at this point of the pass (layers applied so far), built at
         * most once per filter. Predicates that nest a whole filter evaluated against *another*
         * permanent ([StatePredicate.AttachedTo], [StatePredicate.HasAttached]) hand that filter to
         * the shared [PredicateEvaluator] over it, so the other permanent's control, types and
         * keywords are the ones the layers have produced so far.
         */
        relationalProjection: () -> ProjectedState
    ): Boolean = when (predicate) {
        // Everything this resolver is handed is already a battlefield permanent, so the predicate
        // is trivially satisfied here; it only does work in PredicateEvaluator, where an object
        // that has left the battlefield can still be asked about.
        StatePredicate.HasManaAbility -> container.get<CardComponent>()?.let { card ->
            com.wingedsheep.engine.mechanics.AbilityPresence.hasManaAbilityMidProjection(
                state, relationalProjection(), entityId, card,
                hasGrantedByStatic = projectedValues[entityId]?.hasUnprojectedManaAbility == true
            )
        } == true
        // Script introspection needs a card registry, which this projection stage does not carry.
        is StatePredicate.HasActivatedAbilities -> false
        StatePredicate.IsOnBattlefield -> true
        is StatePredicate.InZone -> predicate.zone == com.wingedsheep.sdk.core.Zone.BATTLEFIELD
        StatePredicate.IsTapped -> container.has<TappedComponent>()
        StatePredicate.IsUntapped -> !container.has<TappedComponent>()
        StatePredicate.IsPrepared -> container.has<PreparedComponent>()
        StatePredicate.IsAttacking -> container.has<AttackingComponent>()
        StatePredicate.AttackingOrBlockingAlone -> com.wingedsheep.engine.state.components.stack.attackingOrBlockingAlone(state, entityId)
        StatePredicate.IsAttackingAlone -> container.has<AttackingComponent>() &&
            state.getBattlefield().none {
                it != entityId && state.getEntity(it)?.has<AttackingComponent>() == true
            }
        // "Attacking one of your opponents" — the defender must be an opponent *player* of the
        // static ability's controller, so an attacker aimed at a planeswalker or battle drops out.
        // Fails closed without a controller to scope "your" against.
        StatePredicate.IsAttackingAnOpponentOrTheirPlaneswalkers -> {
            val defender = container.get<AttackingComponent>()?.defenderId
            val opponents = sourceController?.let { state.getOpponents(it) }.orEmpty()
            defender != null && (defender in opponents ||
                (hasTypeInProjection(state, defender, "PLANESWALKER", projectedValues) &&
                    projectedController(state, defender, projectedValues) in opponents))
        }
        StatePredicate.IsAttackingAnOpponent -> {
            val defenderId = container.get<AttackingComponent>()?.defenderId
            sourceController != null && defenderId != null &&
                defenderId in state.getOpponents(sourceController)
        }
        // "Attacking a battle": read the defender's *base* card types, since this resolver runs
        // while the projection is being built (same reasoning as the branch below).
        StatePredicate.IsAttackingABattle -> {
            val defenderId = container.get<AttackingComponent>()?.defenderId
            defenderId != null && state.getEntity(defenderId)
                ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                ?.typeLine?.cardTypes
                ?.contains(com.wingedsheep.sdk.core.CardType.BATTLE) == true
        }
        // The defender-side mirror: attacking the static's controller themself, or a planeswalker
        // that player controls. Reads the *base* controller of the defender rather than a
        // projection — this resolver runs while the projection is being built, and a planeswalker's
        // controller is the fact being asked about, not a layered characteristic.
        is StatePredicate.IsAttackingDefenderOf -> {
            val referenceId = when (val reference = predicate.reference) {
                com.wingedsheep.sdk.scripting.targets.EffectTarget.Self -> sourceId
                com.wingedsheep.sdk.scripting.targets.EffectTarget.AffectedEntity -> entityId
                com.wingedsheep.sdk.scripting.targets.EffectTarget.EnchantedCreature,
                com.wingedsheep.sdk.scripting.targets.EffectTarget.EnchantedPermanent -> sourceId?.let {
                    state.getEntity(it)?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId
                }
                is com.wingedsheep.sdk.scripting.targets.EffectTarget.SpecificEntity -> reference.entityId
                else -> null
            }
            val player = referenceId?.let { if (it in state.turnOrder) it else projectedController(state, it, projectedValues) }
            val attack = container.get<AttackingComponent>()
            val defendingPlayer = attack?.defendingPlayerId ?: attack?.defenderId?.let {
                if (it in state.turnOrder) it
                else com.wingedsheep.engine.mechanics.battle.Battles.protectorOf(state, it) ?: projectedController(state, it, projectedValues)
            }
            player != null && defendingPlayer != null &&
                (player == defendingPlayer || predicate.includeTeammates && player in state.sharedTurnTeam(defendingPlayer))
        }
        // "Creatures attacking you" or "the last chosen player" (Triarch Stalker). Any other referenced
        // player needs a trigger or effect context that projection doesn't carry, so it fails closed.
        is StatePredicate.IsAttackingPlayer -> isAttackingPlayer(state, predicate, container, projectedValues, sourceController, sourceId)
        StatePredicate.IsAttackingYouOrYourPlaneswalkers -> {
            val defenderId = container.get<AttackingComponent>()?.defenderId
            sourceController != null && defenderId != null && (
                defenderId == sourceController ||
                    (
                        projectedController(state, defenderId, projectedValues) == sourceController &&
                            state.getEntity(defenderId)
                                ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                                ?.typeLine?.cardTypes
                                ?.contains(com.wingedsheep.sdk.core.CardType.PLANESWALKER) == true
                        )
                )
        }
        // "Attacking enchanted player" — the defender must be the player the *source* Aura is
        // attached to (Curse of Hospitality). Scoped by attachment rather than by controller, so
        // unlike its two siblings above it reads `sourceId`, not `sourceController`. The
        // `in state.turnOrder` check is what keeps a planeswalker or battle the enchanted player
        // controls out: only a player id survives it.
        StatePredicate.IsAttackingEnchantedPlayer -> {
            val enchanted = sourceId
                ?.let { state.getEntity(it) }
                ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                ?.targetId
                ?.takeIf { it in state.turnOrder }
            val defenderId = container.get<AttackingComponent>()?.defenderId
            enchanted != null && defenderId == enchanted
        }
        StatePredicate.IsBlocking -> container.has<BlockingComponent>()
        StatePredicate.IsBlocked -> CombatStatusQueries.isBlockedAttacker(state, entityId, container)
        StatePredicate.IsUnblocked -> CombatStatusQueries.isUnblockedAttacker(state, entityId, container) {
            projectedController(state, it, projectedValues)
        }
        // Source-relative band membership has no meaning when projecting a group static ability
        // (there's no per-recipient "source" here); it's only evaluated in damage-prevention
        // recipient filters via PredicateEvaluator. Never match in this context.
        StatePredicate.InSameBandAsSource -> false
        // Source-relative combat pairing (CR 509), read live against the static ability's own source
        // permanent: "Creatures blocking or blocked by this creature have lifelink" (Alms Beast).
        // Combat components aren't projected, so reading base state is correct here.
        StatePredicate.IsBlockingSource ->
            sourceId != null && CombatStatusQueries.isBlockingSource(container, sourceId)
        StatePredicate.IsBlockedBySource ->
            sourceId != null && CombatStatusQueries.isBlockedBySource(state, entityId, sourceId)
        StatePredicate.IsCombatPairedWithSource ->
            sourceId != null && CombatStatusQueries.isCombatPairedWithSource(state, entityId, container, sourceId)
        // Loop-relative; only meaningful inside a ForEach at resolution, never in projection.
        StatePredicate.IsBlockingIterationEntity -> false
        // Role-relative ("blocking it"); needs an effect context, never present in projection.
        is StatePredicate.IsBlockingEntity -> false
        // Nested partner filter needs the full evaluator — fails closed in projection like the
        // other relational predicates here.
        is StatePredicate.IsPairedWith -> false
        // Reference-relative identity: a reference pinned at resolution (ResolutionFilterBaker)
        // names its object outright; any other needs an effect context projection doesn't have.
        is StatePredicate.InStoredCollection -> false
        is StatePredicate.IsEntity ->
            (predicate.reference as? EffectTarget.SpecificEntity)
                ?.entityId == entityId
        // Source-relative: "created with the source" needs the ability's source permanent, absent
        // in group-static projection. Only meaningful in target/gather-filter contexts via
        // PredicateEvaluator. Never match here.
        StatePredicate.CreatedBySource -> false
        // Source-relative + stack-aware: "isn't the target of an ability from another same-named
        // source" only matters when validating/choosing a target via PredicateEvaluator. Group-static
        // projection has no source permanent and no candidate target on the stack — never match here.
        StatePredicate.NotTargetedByAbilityFromSameNamedSource -> false
        // Source-relative: "dealt combat damage to the source's controller this turn" needs the
        // ability's source permanent, absent in group-static projection. Only meaningful in
        // target/edict-filter contexts via PredicateEvaluator. Never match here.
        StatePredicate.DealtCombatDamageToSourceControllerThisTurn -> false
        // Its any-damage sibling is source-relative the same way.
        StatePredicate.DealtDamageToSourceControllerThisTurn -> false
        // Mirror of the above, equally source-relative: "whose controller was dealt combat damage
        // by the source this turn" needs the ability's source permanent, absent in group-static
        // projection. Only meaningful in gather-filter contexts via PredicateEvaluator.
        StatePredicate.ControllerDealtCombatDamageBySourceThisTurn -> false
        // Source-relative too: "dealt damage by the source this turn" reads the source's per-turn
        // damaged-creature record. Only meaningful via PredicateEvaluator / the zone-change gate.
        StatePredicate.WasDealtDamageBySourceThisTurn -> false
        // Its mirror ("dealt damage to the source this turn") is just as source-relative.
        StatePredicate.DealtDamageToSourceThisTurn -> false
        // "By a source you controlled" needs the ability's controller, absent here too.
        is StatePredicate.WasDealtDamageThisTurnBy -> false
        // Likewise source-relative: "crewed/saddled the source this turn" needs the ability's
        // source permanent, absent in group-static projection. Only meaningful in target/count
        // contexts via PredicateEvaluator / DynamicAmountEvaluator. Never match here.
        StatePredicate.CrewedOrSaddledSourceThisTurn -> false
        // Mirror source-relative predicate: needs the ability's source crewer, absent in
        // group-static projection. Only meaningful in trigger-filter contexts via PredicateEvaluator.
        StatePredicate.CrewedOrSaddledBySourceThisTurn -> false
        // Source-relative attachment, read off the projecting source: "enchanted artifact" narrowed
        // by a filter the bare Scope.AttachedTo can't carry (Animate Artifact's "as long as enchanted
        // artifact isn't a creature"), and its mirror "an Aura/Equipment attached to this". Resolved
        // with the rest of the filter. Fails closed with no source in scope.
        StatePredicate.PhasedOutBySource -> state.wasPhasedOutBy(entityId, sourceId)
        StatePredicate.IsAttachedToBySource -> sourceId != null && state.getEntity(sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
            ?.targetId == entityId
        StatePredicate.IsAttachedToSource -> sourceId != null && container
            .get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
            ?.targetId == sourceId
        // Scope.Self covers a lone source. A union ("this and those creatures") may
        // include that same source as just one branch, once even if both branches match.
        StatePredicate.IsSource -> sourceId == entityId
        // No granter context during projection — granter-relative exclusion is resolution-time only.
        StatePredicate.IsGrantingPermanent -> false
        // No trigger context during projection — triggering-entity exclusion is targeting-time only.
        StatePredicate.IsTriggeringEntity -> false
        // Source-relative exile linkage (LinkedExileComponent on the effect source). Only
        // meaningful in target/gather-filter contexts via PredicateEvaluator; never match in
        // group-static projection.
        StatePredicate.ExiledWithSource -> false
        // Exile-zone only; group statics project battlefield permanents.
        StatePredicate.ExiledByYou -> false
        // The under-your-control form reads the static controller's entry log — plain per-player
        // history, no layered characteristic.
        is StatePredicate.EnteredThisTurn ->
            if (predicate.castByYou) {
                com.wingedsheep.engine.handlers.effects.PermanentEntryTracker
                    .castThisTurnBy(state, entityId, sourceController)
            } else if (predicate.underYourControl) {
                com.wingedsheep.engine.handlers.effects.PermanentEntryTracker
                    .enteredThisTurnUnderControlOf(state, entityId, sourceController)
            } else {
                container.has<EnteredThisTurnComponent>()
            }
        StatePredicate.EnteredSinceYourLastTurnEnded ->
            com.wingedsheep.engine.handlers.effects.PermanentEntryTracker.enteredSinceLastTurnEndedOf(
                state,
                com.wingedsheep.engine.handlers.effects.PermanentEntryTracker.enteredOnTurn(state, container),
                sourceController
            )
        StatePredicate.ActivatedThisTurn -> container.get<AbilityActivatedThisTurnComponent>()?.anyActivated == true
        // Counter history — the per-permanent marker, so a group static gated on "each creature you
        // control that you've put one or more +1/+1 counters on this turn" (Kid Loki) resolves
        // during projection. Plain per-entity state with no source-relative half, so the answer here
        // is identical to PredicateEvaluator's.
        is StatePredicate.ReceivedCounterThisTurn ->
            receivedCounterThisTurn(container, predicate)
        // Tap history — likewise plain per-entity state, so a group static gated on "each creature
        // that has become tapped for the first time this turn" resolves during projection.
        StatePredicate.BecameTappedOnlyOnceThisTurn ->
            becameTappedOnlyOnceThisTurn(container, state.turnNumber)
        StatePredicate.SharesNameWithSpellCastThisTurn ->
            com.wingedsheep.engine.handlers.predicates.sharesNameWithSpellCastThisTurn(
                state, ObjectNames.of(container, projectedValues[entityId]?.name)
            )
        is StatePredicate.WasDealtDamageThisTurn ->
            container.get<WasDealtDamageThisTurnComponent>()?.matches(predicate.damageType) == true
        // Damage history — plain per-entity state with no source-relative half, so a group static
        // gated on "each creature that dealt damage this turn" resolves during projection and gives
        // the identical answer to PredicateEvaluator's.
        is StatePredicate.HasDealtDamage ->
            hasDealtDamage(container, state.turnNumber, predicate)
        StatePredicate.StartedTurnUntapped ->
            com.wingedsheep.engine.core.ControlHistory.startedTurnUntapped(state, entityId)
        is StatePredicate.ControlledContinuouslySince ->
            com.wingedsheep.engine.core.ControlHistory.controlledSince(
                state, entityId, projectedController(state, entityId, projectedValues), predicate.since,
            )
        StatePredicate.AttackedYouThisTurn ->
            container.get<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()
                ?.attackedPlayersFor(state.turnNumber, state.objectRef(entityId))?.contains(sourceController) == true
        StatePredicate.AttackedThisTurn -> state.turnOrder.any { playerId ->
            state.getEntity(playerId)?.get<PlayerAttackersThisTurnComponent>()
                ?.includes(state, entityId) == true
        }
        StatePredicate.AttackedABattleThisTurn -> state.turnOrder.any { playerId ->
            state.getEntity(playerId)?.get<PlayerAttackersThisTurnComponent>()
                ?.attackedABattle(state, entityId) == true
        }
        // "Couldn't attack" — controlled by someone whose turn it isn't so they never declared
        // attackers (CR 508.1a), or controlled by someone who did have the turn but never reached a
        // Declare Attackers Step (False Peace, Fatespinner), or defender (CR 702.3b) / a projected
        // "can't attack" — the CR 508.1c restrictions — or summoning sick (entered this turn without
        // haste). Keywords come from the in-progress projection when this entity already has one,
        // falling back to base keywords + flags, the same read line 340 uses for card predicates;
        // that keeps this branch in step with PredicateEvaluator's without re-entering the projector.
        StatePredicate.CouldNotHaveAttackedThisTurn -> {
            val card = container.get<CardComponent>()
            val inProjection = projectedValues[entityId]
            val keywords = inProjection?.keywords
                ?: card?.let { (it.baseKeywords.map { k -> k.name } + it.baseFlags.map { f -> f.name }).toSet() }
                ?: emptySet()
            val controllerId = projectedController(state, entityId, projectedValues)
            controllerId == null ||
                !state.isActiveTurnFor(controllerId) ||
                state.getEntity(controllerId)?.has<AttackersDeclaredThisTurnComponent>() != true ||
                Keyword.DEFENDER.name in keywords ||
                inProjection?.cantAttack == true ||
                (container.has<EnteredThisTurnComponent>() && Keyword.HASTE.name !in keywords)
        }
        // The same read one turn back — see PlayerAttackersLastTurnComponent. Kept in step with
        // PredicateEvaluator's branch so projection and resolution agree.
        StatePredicate.FoughtThisTurn -> container.has<com.wingedsheep.engine.state.components.combat.FoughtThisTurnComponent>()
        StatePredicate.AttackedLastTurn -> {
            val controllerId = projectedController(state, entityId, projectedValues)
            controllerId?.let { state.getEntity(it) }
                ?.get<PlayerAttackersLastTurnComponent>()
                ?.includes(state, entityId) == true
        }
        StatePredicate.AttackedThisCombat ->
            container.has<AttackedThisCombatComponent>()
        is StatePredicate.CombatSinceYourLastUpkeep ->
            com.wingedsheep.engine.core.ControlHistory.didSinceLastUpkeep(state, sourceController, entityId, predicate.deeds)
        StatePredicate.BlockedThisTurn ->
            container.has<BlockedThisTurnComponent>()
        StatePredicate.BlockedThisCombat ->
            container.has<BlockedThisCombatComponent>()
        // Graveyard-zone-only predicates (Abyssal Harvester; Samwise/Lobelia). Battlefield
        // projection never sees a card whose stamp would match — every battlefield permanent
        // has had its from-graveyard marker stripped on battlefield entry — so the
        // projection answer is unconditionally false here.
        StatePredicate.PutIntoGraveyardThisTurn -> false
        StatePredicate.PutIntoGraveyardFromLibraryThisTurn -> false
        StatePredicate.MilledThisTurn -> false
        StatePredicate.SurveilledThisTurn -> false
        StatePredicate.TurnedFaceUpThisTurn -> container.has<com.wingedsheep.engine.state.components.identity.TurnedFaceUpThisTurnComponent>()
        StatePredicate.DiscardedThisTurn -> false
        StatePredicate.PutIntoGraveyardThisCombat -> false
        // Hand-only predicate; never true of a battlefield permanent.
        StatePredicate.DrawnThisTurn -> false
        StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn -> false
        // A partner filter read against frozen snapshots needs the predicate evaluator's
        // snapshot matcher; no static uses it, so projection matches nothing rather than guessing.
        is StatePredicate.BlockPairedWithMatchingThisTurn -> false
        // Relative to a referenced entity a static's affected-set has no way to name; no static
        // uses it, so projection matches nothing rather than guessing.
        is StatePredicate.BlockPairedWithEntity -> false
        StatePredicate.IsFaceDown -> isFaceDown
        StatePredicate.IsFaceUp -> !isFaceDown
        StatePredicate.IsCommander ->
            container.has<com.wingedsheep.engine.state.components.identity.CommanderComponent>()
        // Transformed permanent (CR 701.27g). Every candidate here comes off the battlefield, so
        // "back face up" is the whole test — PredicateEvaluator adds the zone check it needs.
        StatePredicate.IsTransformed ->
            container.get<com.wingedsheep.engine.state.components.identity.DoubleFacedComponent>()?.isBack == true
        // "Creature with a morph ability" (Backslide) means *morph* specifically — a manifested,
        // cloaked or disguised permanent also carries turn-up data, so match on the procedure's
        // mechanic rather than on the component's presence.
        StatePredicate.HasDoctorsCompanion -> container.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.hasDoctorsCompanion == true
        StatePredicate.HasMorphAbility ->
            container.has<HasMorphAbilityComponent>() ||
                container.get<MorphDataComponent>()?.hasMorphProcedure == true
        // Disguise (CR 702.168) is the printed keyword, read off the card in any zone — see
        // StatePredicate.HasDisguiseAbility for why there is no turn-up-data fallback here.
        StatePredicate.HasDisguiseAbility ->
            container.has<com.wingedsheep.engine.state.components.identity.HasDisguiseAbilityComponent>()
        StatePredicate.IsRingBearer -> {
            val bearer = container.get<com.wingedsheep.engine.state.components.identity.RingBearerComponent>()
            bearer != null && projectedController(state, entityId, projectedValues) == bearer.ownerId
        }
        // Soulbond pairing (CR 702.95b) — a plain "is this creature paired at all" question, with
        // no source-relative half, so it goes through the same shared read as PredicateEvaluator.
        // "Paired *with the source*" is Scope.SoulbondPair / AffectsFilter.SoulbondPair instead.
        StatePredicate.IsPaired ->
            com.wingedsheep.engine.mechanics.SoulbondPairing.isPaired(state, entityId)
        StatePredicate.IsEquipped -> {
            val attachments = container.get<AttachmentsComponent>()
            attachments != null && attachments.attachedIds.any { attachId ->
                isAttachedEquipment(state, attachId)
            }
        }
        // "Enchanted creatures you control get +2/+2" (A Tale for the Ages) is a layer-7c group
        // static, so this has to resolve during projection: read the base attachment index, and the
        // attached permanent's Aura-ness as the layers so far leave it — a Licid becomes an Aura.
        StatePredicate.IsEnchanted -> {
            val attachments = container.get<AttachmentsComponent>()
            attachments != null && attachments.attachedIds.any { attachId ->
                isAuraInProjection(state, attachId, projectedValues)
            }
        }
        // "…enchanted by Auras you control…" (Archon of the Wild Rose) — same attachment scan as
        // IsEnchanted, but the Aura's own projected controller has to match the static's controller.
        // Control is a Layer 2 effect, so read it through the projection rather than off the base
        // ControllerComponent: an Aura stolen this turn is no longer one you control.
        is StatePredicate.IsEnchantedByAura -> {
            val attachments = container.get<AttachmentsComponent>()
            attachments != null && sourceController != null && attachments.attachedIds.any { attachId ->
                if (!isAuraInProjection(state, attachId, projectedValues)) return@any false
                val auraController = projectedController(state, attachId, projectedValues) ?: return@any false
                predicate.auraController.evaluateWith { leaf ->
                    when (leaf) {
                        ControllerPredicate.ControlledByYou -> auraController == sourceController
                        ControllerPredicate.ControlledByOpponent -> state.areOpponents(auraController, sourceController)
                        ControllerPredicate.ControlledByAny -> true
                        is ControllerPredicate.ControlledByDesignationHolder -> auraController == state.designationHolder(leaf.designation)
                        ControllerPredicate.ControlledByActivePlayer -> auraController == state.activePlayerId
                        ControllerPredicate.ControlledByDefendingPlayer ->
                            com.wingedsheep.engine.mechanics.combat.CombatDefenders.isCombatDefender(state, auraController)
                        else -> null
                    }
                }
            }
        }
        // "battles an opponent protects" — the protector (CR 310.9) is plain per-entity state, not a
        // layered characteristic, so read it straight off the battle and resolve the leaf against the
        // static's controller, as IsEnchantedByAura does for the Aura's controller.
        is StatePredicate.IsProtectedBy -> {
            val protector = com.wingedsheep.engine.mechanics.battle.Battles.protectorOf(state, entityId)
            protector != null && sourceController != null && predicate.protector.evaluateWith { leaf ->
                when (leaf) {
                    ControllerPredicate.ControlledByYou -> protector == sourceController
                    ControllerPredicate.ControlledByOpponent -> state.areOpponents(protector, sourceController)
                    ControllerPredicate.ControlledByAny -> true
                    is ControllerPredicate.ControlledByDesignationHolder -> protector == state.designationHolder(leaf.designation)
                    ControllerPredicate.ControlledByActivePlayer -> protector == state.activePlayerId
                        ControllerPredicate.ControlledByDefendingPlayer ->
                            com.wingedsheep.engine.mechanics.combat.CombatDefenders.isCombatDefender(state, protector)
                    ControllerPredicate.OwnedByYou, ControllerPredicate.OwnedByOpponent,
                    ControllerPredicate.OwnedByTargetPlayer, ControllerPredicate.OwnedByTriggeringPlayer -> false
                    else -> null
                }
            }
        }
        StatePredicate.IsModified -> com.wingedsheep.engine.handlers.predicates.isModified(
            state, entityId, isAura = { isAuraInProjection(state, it, projectedValues) }
        ) {
            projectedController(state, it, projectedValues)
        }
        // "Auras attached to permanents you control" (Umbra Mystic): the nested filter is evaluated
        // against the host through the shared PredicateEvaluator, over the projection built so far,
        // with its "you" bound to the static's controller. Fails closed without a controller, as
        // IsEnchantedByAura does — a "you" nobody holds must not match every host.
        is StatePredicate.AttachedTo -> {
            val hostId = container.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId
            hostId != null && sourceController != null && relationalEvaluator.matches(
                state, relationalProjection(), hostId, predicate.filter,
                com.wingedsheep.engine.handlers.PredicateContext(controllerId = sourceController, sourceId = sourceId)
            )
        }
        // Its inverse ("with <filter> attached"): the same evaluation over each attachment.
        is StatePredicate.HasAttached -> {
            val attachedIds = container.get<AttachmentsComponent>()?.attachedIds.orEmpty()
            sourceController != null && attachedIds.any {
                relationalEvaluator.matches(
                    state, relationalProjection(), it, predicate.filter,
                    com.wingedsheep.engine.handlers.PredicateContext(controllerId = sourceController, sourceId = sourceId)
                )
            }
        }
        // Rebind "you" for each candidate using control and types at this layer.
        is StatePredicate.ControllerMeets -> relationalEvaluator.matchesStatePredicate(
            state, entityId, predicate,
            sourceController?.let {
                com.wingedsheep.engine.handlers.PredicateContext(controllerId = it, sourceId = sourceId)
            },
            projected = relationalProjection()
        )
        is StatePredicate.AttachedToCardType -> {
            val attached = container.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
            attached != null &&
                hasTypeInProjection(state, attached.targetId, predicate.cardType.name, projectedValues)
        }
        StatePredicate.IsSaddled ->
            container.has<com.wingedsheep.engine.state.components.battlefield.SaddledComponent>()
        // Solved (CR 719.3b) is a component-backed designation, not a layer modification, so it
        // reads off base state and is stable for the whole projection pass — a "Solved —" static
        // ability can gate on it without the self-referential caveat that IsSuspected carries.
        StatePredicate.IsSolved ->
            container.has<com.wingedsheep.engine.state.components.battlefield.SolvedComponent>()
        // Renowned (CR 702.112b) is component-backed for the same reason as solved: a designation,
        // not a layer modification, so it reads off base state and is stable for the whole
        // projection pass. That is what lets "as long as this creature is renowned, it has menace"
        // (Goblin Glory Chaser) be a plain conditional static.
        is StatePredicate.InSector -> state.sectorOf(entityId) == predicate.sector
        StatePredicate.IsRenowned ->
            container.has<com.wingedsheep.engine.state.components.battlefield.RenownedComponent>()
        // Monstrous (CR 701.37b) — component-backed like renowned, which is what lets "as long as
        // this creature is monstrous, it has trample" (Domesticated Hydra) be a conditional static.
        StatePredicate.IsMonstrous ->
            container.has<com.wingedsheep.engine.state.components.battlefield.MonstrousComponent>()
        // Embalmed (CR 702.128b) — token provenance stamped at creation, evaluable here.
        StatePredicate.IsEmbalmed -> container.has<com.wingedsheep.engine.state.components.identity.EmbalmedComponent>()
        // Suspected (CR 701.60a) is itself a Layer-ability modification, so it is read off the
        // values accumulated so far in this projection pass — the same source `ProjectedState`
        // exposes as `isSuspected`, and the same self-referential caveat as IsModified above.
        StatePredicate.IsSuspected -> projectedValues[entityId]?.isSuspected == true
        // Combat statics that goad depend on the finished projection. Block legality checks
        // those again after projection. Resolved designations are already known here.
        StatePredicate.IsGoaded -> container.has<com.wingedsheep.engine.state.components.combat.GoadedComponent>()
        StatePredicate.IsWarpExiled ->
            container.has<com.wingedsheep.engine.state.components.identity.WarpExiledComponent>()
        StatePredicate.IsForetold ->
            container.has<com.wingedsheep.engine.state.components.identity.ForetoldComponent>()
        // Exile-only: a battlefield permanent in group-static projection is never suspended.
        StatePredicate.IsSuspended -> false
        StatePredicate.WasCastForWarp ->
            container.has<com.wingedsheep.engine.state.components.battlefield.WarpedComponent>()
        // Stack-only: cast-origin zone reads SpellOnStackComponent, which battlefield permanents
        // in group-static projection never carry. Only meaningful in target/counter contexts via
        // PredicateEvaluator. Never match here.
        is StatePredicate.WasCast -> false
        // Stack-only, like WasCast: a permanent has no chosen targets.
        StatePredicate.HasSingleTarget, StatePredicate.HasTargets -> false
        StatePredicate.HasGreatestPower -> hasGreatestPowerInProjection(state, entityId, container, projectedValues)
        StatePredicate.HasLeastPowerAmongAllCreatures -> hasLeastPowerAmongAllCreaturesInProjection(state, entityId, container, projectedValues)
        // Relational minimum-mana-value matching is intended for point-of-use filters (targeting
        // and gathering), where PredicateEvaluator has the full ability context. It is not a
        // continuous-effect applicability predicate.
        is StatePredicate.HasLeastManaValueAmong -> false
        StatePredicate.HasGreatestManaValueAmongAllCreatures ->
            hasGreatestManaValueAmongAllCreaturesInProjection(state, entityId, container, projectedValues)
        StatePredicate.HasLeastPower -> hasLeastPowerInProjection(state, entityId, container, projectedValues)
        is StatePredicate.CanReceiveCounter -> {
            val keywords = projectedValues[entityId]?.keywords.orEmpty()
            com.wingedsheep.sdk.core.AbilityFlag.CANT_RECEIVE_COUNTERS.name !in keywords &&
                ProjectedState.cantReceiveCountersKeyword(predicate.counterType) !in keywords
        }
        StatePredicate.HasAnyCounter -> {
            val counters = container.get<CountersComponent>()
            counters != null && counters.counters.values.any { it > 0 }
        }
        is StatePredicate.HasSticker ->
            container.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.has(predicate.kind) == true
        is StatePredicate.HasCounter -> {
            val counters = container.get<CountersComponent>()
            counters != null && counters.getCount(predicate.counterType) >= predicate.minCount
        }
        StatePredicate.HasLockedDoor ->
            container.roomDoors?.lockedFaces?.isNotEmpty() == true
        is StatePredicate.Or -> predicate.predicates.any {
            matchesStatePredicateForProjection(state, entityId, it, container, isFaceDown, projectedValues, sourceController, sourceId, relationalProjection)
        }
        is StatePredicate.And -> predicate.predicates.all {
            matchesStatePredicateForProjection(state, entityId, it, container, isFaceDown, projectedValues, sourceController, sourceId, relationalProjection)
        }
        is StatePredicate.Not -> !matchesStatePredicateForProjection(
            state, entityId, predicate.predicate, container, isFaceDown, projectedValues, sourceController, sourceId, relationalProjection
        )
    }

    private fun hasGreatestPowerInProjection(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): Boolean {
        val entityController = projectedController(state, entityId, projectedValues) ?: return false
        val entityPower = projectedValues[entityId]?.power
            ?: container.get<CardComponent>()?.baseStats?.basePower
            ?: return false
        val maxPower = state.getBattlefield()
            .filter { id ->
                projectedController(state, id, projectedValues) == entityController &&
                    isCreatureInProjection(state, id, projectedValues)
            }
            .maxOfOrNull {
                projectedValues[it]?.power
                    ?: state.getEntity(it)?.get<CardComponent>()?.baseStats?.basePower
                    ?: Int.MIN_VALUE
            }
            ?: return false
        return entityPower >= maxPower
    }

    /**
     * Global greatest mana value across every creature on the battlefield — the projection-pass
     * reading of [StatePredicate.HasGreatestManaValueAmongAllCreatures] (Favor of the Mighty).
     *
     * Creature-ness is read from the projection (so a permanent that only *became* a creature this
     * pass counts), while mana value is a printed characteristic no layer modifies and is read off
     * [CardComponent]. A face-down creature has no mana cost, so it counts as 0. Ties match every
     * maximum-mana-value creature, which is what the card's 2007-10-01 ruling asks for.
     */
    private fun hasGreatestManaValueAmongAllCreaturesInProjection(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): Boolean {
        if (!isCreatureInProjection(state, entityId, projectedValues)) return false
        val entityManaValue = if (projectedValues[entityId]?.isFaceDown == true) 0
        else container.get<CardComponent>()?.manaValue ?: return false
        val maxManaValue = state.getBattlefield()
            .asSequence()
            .filter { isCreatureInProjection(state, it, projectedValues) }
            .mapNotNull { candidateId ->
                if (projectedValues[candidateId]?.isFaceDown == true) 0
                else state.getEntity(candidateId)?.get<CardComponent>()?.manaValue
            }
            .maxOrNull()
            ?: return false
        return entityManaValue >= maxManaValue
    }

    private fun hasLeastPowerAmongAllCreaturesInProjection(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): Boolean {
        if (!isCreatureInProjection(state, entityId, projectedValues)) return false
        val entityPower = projectedValues[entityId]?.power
            ?: container.get<CardComponent>()?.baseStats?.basePower
            ?: return false
        val minPower = state.getBattlefield()
            .filter { isCreatureInProjection(state, it, projectedValues) }
            .minOfOrNull {
                projectedValues[it]?.power
                    ?: state.getEntity(it)?.get<CardComponent>()?.baseStats?.basePower
                    ?: Int.MAX_VALUE
            }
            ?: return false
        return entityPower <= minPower
    }

    private fun hasLeastPowerInProjection(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): Boolean {
        val entityController = projectedController(state, entityId, projectedValues) ?: return false
        val entityPower = projectedValues[entityId]?.power
            ?: container.get<CardComponent>()?.baseStats?.basePower
            ?: return false
        val minPower = state.getBattlefield()
            .filter { id ->
                projectedController(state, id, projectedValues) == entityController &&
                    isCreatureInProjection(state, id, projectedValues)
            }
            .minOfOrNull {
                projectedValues[it]?.power
                    ?: state.getEntity(it)?.get<CardComponent>()?.baseStats?.basePower
                    ?: Int.MAX_VALUE
            }
            ?: return false
        return entityPower <= minPower
    }

    /**
     * The permanent's mana value as a static ability's affects-filter reads it: 0 while face down
     * (CR 708.2), otherwise the card's own (`{X}` is 0 off the stack, CR 202.3e).
     */
    private fun faceDownAwareManaValue(card: CardComponent, isFaceDown: Boolean): Int =
        if (isFaceDown) 0 else card.manaValue

    private fun matchesCardPredicateForProjection(
        predicate: CardPredicate,
        card: CardComponent,
        container: ComponentContainer,
        projected: MutableProjectedValues?,
        types: Set<String>,
        subtypes: Set<String>,
        colors: Set<String>,
        keywords: Set<String>,
        isFaceDown: Boolean
    ): Boolean = when (predicate) {
        CardPredicate.IsCreature -> "CREATURE" in types || isFaceDown
        CardPredicate.IsLand -> "LAND" in types
        CardPredicate.IsArtifact -> "ARTIFACT" in types
        CardPredicate.IsEnchantment -> "ENCHANTMENT" in types
        CardPredicate.IsPlaneswalker -> "PLANESWALKER" in types
        CardPredicate.IsBattle -> "BATTLE" in types
        CardPredicate.IsKindred -> "KINDRED" in types
        CardPredicate.IsInstant -> "INSTANT" in types
        CardPredicate.IsSorcery -> "SORCERY" in types
        // Adventure-ness is a static whole-card characteristic, not a projected type.
        CardPredicate.HasAdventure -> card.hasAdventure
        // Double-faced-ness is likewise a static whole-card characteristic, not a projected type.
        CardPredicate.IsDoubleFaced -> card.isDoubleFaced
        // Answered by the relational evaluator before this leaf is reached.
        CardPredicate.HasNoAbilities -> false
        CardPredicate.IsPermanent -> types.any { it in com.wingedsheep.sdk.core.CardType.PERMANENT_TYPE_NAMES }
        CardPredicate.IsNonland -> "LAND" !in types
        CardPredicate.IsNoncreature -> "CREATURE" !in types
        CardPredicate.IsNonenchantment -> "ENCHANTMENT" !in types
        CardPredicate.IsNonartifact -> "ARTIFACT" !in types
        CardPredicate.IsBasicLand -> "LAND" in types && "BASIC" in types
        CardPredicate.IsToken -> container.has<com.wingedsheep.engine.state.components.identity.TokenComponent>()
        CardPredicate.IsNontoken -> !container.has<com.wingedsheep.engine.state.components.identity.TokenComponent>()
        CardPredicate.IsLegendary -> "LEGENDARY" in types
        CardPredicate.IsSnow -> "SNOW" in types
        CardPredicate.IsNonlegendary -> "LEGENDARY" !in types
        CardPredicate.HasNonManaActivatedAbility -> card.hasNonManaActivatedAbility
        CardPredicate.HasActivatedAbility -> card.hasActivatedAbility
        CardPredicate.HasCycling -> card.hasCycling
        CardPredicate.HasKicker -> card.hasKicker
        is CardPredicate.HasSubtype -> subtypes.any { it.equals(predicate.subtype.value, ignoreCase = true) }
        is CardPredicate.NotSubtype -> subtypes.none { it.equals(predicate.subtype.value, ignoreCase = true) }
        is CardPredicate.HasAnyOfSubtypes -> predicate.subtypes.any { sub -> subtypes.any { it.equals(sub.value, ignoreCase = true) } }
        is CardPredicate.HasColor -> predicate.color.name in colors
        is CardPredicate.NotColor -> predicate.color.name !in colors
        // Handled by the source-aware matcher in resolveGenericFilter.
        is CardPredicate.InDraftRecord, CardPredicate.HasChosenColor -> false
        CardPredicate.IsColorless -> colors.isEmpty()
        CardPredicate.IsColored -> colors.isNotEmpty()
        CardPredicate.IsMulticolored -> colors.size > 1
        CardPredicate.IsMonocolored -> colors.size == 1
        is CardPredicate.HasExactlyColors -> colors.size == predicate.count
        is CardPredicate.HasKeyword -> keywords.matchesKeywordPredicate(predicate.keyword)
        is CardPredicate.NotKeyword -> !keywords.matchesKeywordPredicate(predicate.keyword)
        is CardPredicate.PowerAtMost -> (projected?.power ?: card.baseStats?.basePower ?: 0) <= predicate.max
        is CardPredicate.PowerAtLeast -> (projected?.power ?: card.baseStats?.basePower ?: 0) >= predicate.min
        is CardPredicate.PowerEquals -> (projected?.power ?: card.baseStats?.basePower) == predicate.value
        // Null until layer 7 has snapshotted it; an affects-filter resolved before then (layers 2–6)
        // falls back to the printed value, which is what a base P/T is before 7a/7b apply.
        is CardPredicate.BasePowerEquals -> predicate.matches(projected?.basePower ?: card.baseStats?.basePower)
        is CardPredicate.BaseToughnessEquals -> predicate.matches(projected?.baseToughness ?: card.baseStats?.baseToughness)
        is CardPredicate.ToughnessAtMost -> (projected?.toughness ?: card.baseStats?.baseToughness ?: 0) <= predicate.max
        is CardPredicate.ToughnessAtLeast -> (projected?.toughness ?: card.baseStats?.baseToughness ?: 0) >= predicate.min
        is CardPredicate.ToughnessEquals -> (projected?.toughness ?: card.baseStats?.baseToughness) == predicate.value
        is CardPredicate.PowerOrToughnessAtLeast -> {
            val power = projected?.power ?: card.baseStats?.basePower ?: 0
            val toughness = projected?.toughness ?: card.baseStats?.baseToughness ?: 0
            power >= predicate.min || toughness >= predicate.min
        }
        is CardPredicate.PowerOrToughnessAtMost -> {
            val power = projected?.power ?: card.baseStats?.basePower ?: 0
            val toughness = projected?.toughness ?: card.baseStats?.baseToughness ?: 0
            power <= predicate.max || toughness <= predicate.max
        }
        is CardPredicate.TotalPowerAndToughnessAtMost -> {
            val power = projected?.power ?: card.baseStats?.basePower ?: 0
            val toughness = projected?.toughness ?: card.baseStats?.baseToughness ?: 0
            (power + toughness) <= predicate.max
        }
        // A face-down permanent has no mana cost, so its mana value is 0 (CR 708.2) — the same
        // reading PredicateEvaluator and TriggerMatcher give it (Void Winnower's "can't block with
        // creatures with even mana values" stops a morph from blocking).
        is CardPredicate.ManaValueEquals -> faceDownAwareManaValue(card, isFaceDown) == predicate.value
        is CardPredicate.ManaValueAtMost -> faceDownAwareManaValue(card, isFaceDown) <= predicate.max
        is CardPredicate.ManaValueAtLeast -> faceDownAwareManaValue(card, isFaceDown) >= predicate.min
        // Entity-relative — layer-projection has no trigger/source context for filter purposes here.
        is CardPredicate.ManaValueAtMostEntity -> false
        is CardPredicate.ManaValueAtMostEntityManaSpent -> false
        is CardPredicate.ManaValueAtMostColorsSpent -> false
        CardPredicate.ManaCostPayableWithManaSpent -> false
        is CardPredicate.ManaValueAtMostDynamic -> false
        is CardPredicate.ManaValueEqualsDynamic -> false
        is CardPredicate.PowerEqualsDynamic -> false
        is CardPredicate.PowerAtMostDynamic -> false
        is CardPredicate.ToughnessEqualsDynamic -> false
        is CardPredicate.PowerGreaterThanEntity -> false
        is CardPredicate.PowerAtMostEntity -> false
        is CardPredicate.HasEnchantAbility, is CardPredicate.CouldAttachTo -> false
        CardPredicate.CouldProduceColorlessMana -> false
        is CardPredicate.PowerLessThanEntity -> false
        is CardPredicate.CompareNumericProperty -> false
        CardPredicate.PowerGreaterThanBase -> {
            // Self-relative: projected power vs the object's own effective base power — the
            // layer-7b snapshot once layer 7 has run, the printed base before it.
            val basePower = projected?.basePower ?: card.baseStats?.basePower
            val currentPower = projected?.power ?: basePower
            basePower != null && currentPower != null && currentPower > basePower
        }
        CardPredicate.ManaValueIsEven -> faceDownAwareManaValue(card, isFaceDown) % 2 == 0
        CardPredicate.ManaValueIsOdd -> faceDownAwareManaValue(card, isFaceDown) % 2 != 0
        is CardPredicate.HasManaSymbolInCost -> if (isFaceDown) false else card.manaCost.has(predicate.kind)
        CardPredicate.HasRepeatedManaSymbol -> if (isFaceDown) false else card.manaCost.hasRepeatedSymbol
        is CardPredicate.ManaCostIs -> if (isFaceDown) false else card.manaCost == predicate.manaCost
        is CardPredicate.ColoredManaSymbolsAtLeast ->
            // Printed cost's colored pips (CR 107.4e/f); face-down has no mana cost (CR 708.2).
            if (isFaceDown) false
            else card.manaCost.coloredSymbolCount(predicate.colors.toSet()) >= predicate.min
        // Face-down objects have no name (CR 708.2).
        is CardPredicate.NameEquals -> !isFaceDown &&
            (ObjectNames.share(ObjectNames.of(container, projected?.name), predicate.name) ||
                (predicate.nonlegendaryCreatureName && projected?.hasNonlegendaryCreatureNames == true))
        // Room-name distinctness is a resolution-time search filter, not a continuous/static
        // affects-filter concern.
        CardPredicate.NameNotSharedWithControlledRoom -> false
        is CardPredicate.OriginallyPrintedInSet ->
            card.originalSetCode?.equals(predicate.setCode, ignoreCase = true) == true
        is CardPredicate.HasBasicLandType -> subtypes.any { it.equals(predicate.landType, ignoreCase = true) }
        is CardPredicate.And -> predicate.predicates.all { matchesCardPredicateForProjection(it, card, container, projected, types, subtypes, colors, keywords, isFaceDown) }
        is CardPredicate.Or -> predicate.predicates.any { matchesCardPredicateForProjection(it, card, container, projected, types, subtypes, colors, keywords, isFaceDown) }
        is CardPredicate.Not ->
            !com.wingedsheep.engine.handlers.predicates.LiveBattlefieldPredicates.answerableOnlyLive(predicate.predicate) &&
                !matchesCardPredicateForProjection(predicate.predicate, card, container, projected, types, subtypes, colors, keywords, isFaceDown)
        CardPredicate.ToughnessGreaterThanPower -> {
            val power = projected?.power ?: card.baseStats?.basePower ?: 0
            val toughness = projected?.toughness ?: card.baseStats?.baseToughness ?: 0
            toughness > power
        }
        // Source-, trigger-, and pipeline-context-relative predicates have no meaning during
        // layer projection (no source/trigger/pipeline context in scope). Fail closed so a new
        // predicate variant forces an exhaustive-when compile failure here instead of silently
        // matching every entity.
        CardPredicate.NotOfSourceChosenType,
        CardPredicate.SharesCreatureTypeWithSource,
        CardPredicate.SharesCreatureTypeWithTriggeringEntity,
        CardPredicate.ConvokedSource,
        CardPredicate.ChosenBySource,
        CardPredicate.HasChosenSubtype,
        CardPredicate.SharesChosenColorWithSource,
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
        is CardPredicate.DoesNotShareLandTypeWithPermanentYouControl,
        is CardPredicate.HasSubtypeFromVariable,
        is CardPredicate.HasSubtypeInStoredList,
        is CardPredicate.NameEqualsChosen,
        is CardPredicate.CardTypeEqualsChosen,
        // Resolved separately in resolveGenericFilter against the source's CastChoicesComponent
        // (no source in scope here) — fail closed if it ever reaches this generic path.
        is CardPredicate.NameEqualsChosenComponent,
        is CardPredicate.CardTypeEqualsChosenComponent,
        is CardPredicate.HasSubtypeInEachStoredGroup -> false
        // Stack-only predicates — never match a battlefield entity being projected.
        CardPredicate.IsActivatedOrTriggeredAbility,
        CardPredicate.IsTriggeredAbility,
        CardPredicate.IsActivatedAbility,
        CardPredicate.IsLoyaltyAbility -> false
        is CardPredicate.TargetsMatching -> false
        is CardPredicate.TargetsPlayer -> false
        is CardPredicate.WouldDestroy -> false
        is CardPredicate.AbilitySourceMatches -> false
    }

    private fun isAttackingPlayer(
        state: GameState,
        predicate: StatePredicate.IsAttackingPlayer,
        container: ComponentContainer,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        sourceController: EntityId?,
        sourceId: EntityId?,
    ): Boolean {
        val reference = predicate.player
        val player = when {
            reference == com.wingedsheep.sdk.scripting.targets.EffectTarget.Controller -> sourceController
            reference is com.wingedsheep.sdk.scripting.targets.EffectTarget.PlayerRef &&
                reference.player == com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent ->
                sourceId?.let(state::getEntity)?.chosenOpponent()
            else -> null
        }
        val defenderId = container.get<AttackingComponent>()?.defenderId
        return player != null && defenderId != null && (defenderId == player ||
            predicate.orTheirPermanents && projectedController(state, defenderId, projectedValues) == player)
    }

    /**
     * Get the controller of an entity, preferring projected state over base state.
     * This ensures control-changing effects are respected during state projection.
     */
    private fun projectedController(
        state: GameState,
        entityId: EntityId,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): EntityId? {
        return projectedValues[entityId]?.controllerId
            ?: state.getEntity(entityId)?.get<ControllerComponent>()?.playerId
    }
}

/**
 * True when [filter] picks its objects by subtype ("other Goblins", "non-Human creatures",
 * "creatures of the chosen type"), looking through `And`/`Or`/`Not`.
 */
internal fun readsSubtypes(filter: AffectsFilter): Boolean =
    filter is AffectsFilter.OtherCreaturesWithSubtype ||
        filter is AffectsFilter.WithSubtype ||
        (filter is AffectsFilter.Generic && (
            nestedFilters(filter.groupFilter.baseFilter).any { f ->
                f.cardPredicates.any(::readsSubtypes) || f.statePredicates.any(::readsSubtypes)
            } ||
                filter.groupFilter.chosenSubtypeKey != null
            ))

private fun readsSubtypes(predicate: CardPredicate): Boolean = when (predicate) {
    is CardPredicate.InDraftRecord -> predicate.field == com.wingedsheep.sdk.model.DraftField.SUBTYPE
    is CardPredicate.HasSubtype, is CardPredicate.NotSubtype, is CardPredicate.HasAnyOfSubtypes,
    is CardPredicate.HasBasicLandType, CardPredicate.HasChosenSubtype, is CardPredicate.HasSubtypeFromVariable,
    is CardPredicate.HasSubtypeInStoredList, is CardPredicate.HasSubtypeInEachStoredGroup,
    is CardPredicate.SharesCreatureTypeWith -> true
    is CardPredicate.Not -> readsSubtypes(predicate.predicate)
    is CardPredicate.And -> predicate.predicates.any(::readsSubtypes)
    is CardPredicate.Or -> predicate.predicates.any(::readsSubtypes)
    else -> false
}

/** "Enchanted" and "modified" read whether an attachment has the subtype Aura, which a Licid gains. */
private fun readsSubtypes(predicate: StatePredicate): Boolean = when (predicate) {
    StatePredicate.IsEnchanted, is StatePredicate.IsEnchantedByAura, StatePredicate.IsModified -> true
    is StatePredicate.Not -> readsSubtypes(predicate.predicate)
    is StatePredicate.And -> predicate.predicates.any(::readsSubtypes)
    is StatePredicate.Or -> predicate.predicates.any(::readsSubtypes)
    else -> false
}

/** True when [filter] picks its objects by card type or supertype ("creatures", "nonbasic lands"), at any depth. */
internal fun readsCardTypes(filter: AffectsFilter): Boolean = when (filter) {
    AffectsFilter.AllCreatures, AffectsFilter.AllCreaturesYouControl, AffectsFilter.AllCreaturesOpponentsControl,
    AffectsFilter.OtherCreaturesYouControl, AffectsFilter.AllOtherCreatures,
    AffectsFilter.OtherTappedCreaturesYouControl, is AffectsFilter.OtherCreaturesWithSubtype -> true
    is AffectsFilter.Generic -> nestedFilters(filter.groupFilter.baseFilter).any { f ->
        f.cardPredicates.any(::readsCardTypes) || f.statePredicates.any(::readsCardTypes)
    }
    else -> false
}

private fun readsCardTypes(predicate: CardPredicate): Boolean = when (predicate) {
    CardPredicate.IsCreature, CardPredicate.IsNoncreature, CardPredicate.IsLand, CardPredicate.IsNonland,
    CardPredicate.IsBasicLand, CardPredicate.IsArtifact, CardPredicate.IsNonartifact,
    CardPredicate.IsEnchantment, CardPredicate.IsNonenchantment, CardPredicate.IsPlaneswalker,
    CardPredicate.IsBattle, CardPredicate.IsKindred, CardPredicate.IsLegendary, CardPredicate.IsNonlegendary,
    CardPredicate.IsSnow -> true
    is CardPredicate.Not -> readsCardTypes(predicate.predicate)
    is CardPredicate.And -> predicate.predicates.any(::readsCardTypes)
    is CardPredicate.Or -> predicate.predicates.any(::readsCardTypes)
    else -> false
}

private fun readsCardTypes(predicate: StatePredicate): Boolean = when (predicate) {
    is StatePredicate.AttachedToCardType, StatePredicate.HasGreatestPower, StatePredicate.HasLeastPower,
    StatePredicate.HasLeastPowerAmongAllCreatures, StatePredicate.HasGreatestManaValueAmongAllCreatures -> true
    is StatePredicate.Not -> readsCardTypes(predicate.predicate)
    is StatePredicate.And -> predicate.predicates.any(::readsCardTypes)
    is StatePredicate.Or -> predicate.predicates.any(::readsCardTypes)
    else -> false
}

/**
 * The keywords a [AffectsFilter.Generic] filter's card predicates read, looking through
 * `And`/`Or`/`Not`; empty for every other filter shape.
 */
internal fun keywordsReadBy(filter: AffectsFilter): Set<Keyword> {
    if (filter !is AffectsFilter.Generic) return emptySet()
    return nestedFilters(filter.groupFilter.baseFilter).flatMapTo(mutableSetOf(), ::keywordsReadBy)
}

/** Whether [filter] reads if an object has any abilities ([CardPredicate.HasNoAbilities]), at any depth. */
internal fun readsAbilityPresence(filter: AffectsFilter): Boolean =
    filter is AffectsFilter.Generic && readsAbilityPresence(filter.groupFilter.baseFilter)

/** [readsAbilityPresence] for a condition gating an effect ("as long as it has no abilities"). */
internal fun readsAbilityPresence(condition: Condition): Boolean = when (condition) {
    is EntityMatches -> readsAbilityPresence(condition.filter)
    is AllConditions -> condition.conditions.any(::readsAbilityPresence)
    is AnyCondition -> condition.conditions.any(::readsAbilityPresence)
    is NotCondition -> readsAbilityPresence(condition.condition)
    else -> false
}

private fun readsAbilityPresence(filter: GameObjectFilter): Boolean {
    fun reads(p: CardPredicate): Boolean = when (p) {
        CardPredicate.HasNoAbilities -> true
        is CardPredicate.And -> p.predicates.any(::reads)
        is CardPredicate.Or -> p.predicates.any(::reads)
        is CardPredicate.Not -> reads(p.predicate)
        else -> false
    }
    return nestedFilters(filter).any { it.cardPredicates.any(::reads) }
}

/**
 * [filter], its union branches and every filter nested in its [StatePredicate.AttachedTo] / [StatePredicate.HasAttached]
 * predicates, at any depth. Those nested filters are read against another permanent (the host, or
 * an attachment) during projection, so whatever they read — its controller, creature status,
 * subtypes, keywords — is a layer dependency of the group exactly as if the group read it itself:
 * "Auras attached to permanents you control" has to be re-resolved once control is settled.
 */
internal fun nestedFilters(filter: GameObjectFilter): List<GameObjectFilter> {
    val out = mutableListOf<GameObjectFilter>()
    fun visitFilter(f: GameObjectFilter) {
        out += f
        f.anyOf.forEach(::visitFilter)
        fun visit(p: StatePredicate) {
            when (p) {
                is StatePredicate.AttachedTo -> visitFilter(p.filter)
                is StatePredicate.HasAttached -> visitFilter(p.filter)
                is StatePredicate.And -> p.predicates.forEach(::visit)
                is StatePredicate.Or -> p.predicates.forEach(::visit)
                is StatePredicate.Not -> visit(p.predicate)
                else -> {}
            }
        }
        f.statePredicates.forEach(::visit)
    }
    visitFilter(filter)
    return out
}

/**
 * The keywords a condition reads through an [EntityMatches] filter ("as long as it has
 * defender", Manor Gargoyle), looking through [AllConditions] / [AnyCondition] / [NotCondition];
 * empty for every other condition shape.
 */
internal fun keywordsReadBy(condition: Condition): Set<Keyword> = when (condition) {
    is EntityMatches -> nestedFilters(condition.filter).flatMapTo(mutableSetOf(), ::keywordsReadBy)
    is AllConditions -> condition.conditions.flatMapTo(mutableSetOf(), ::keywordsReadBy)
    is AnyCondition -> condition.conditions.flatMapTo(mutableSetOf(), ::keywordsReadBy)
    is NotCondition -> keywordsReadBy(condition.condition)
    else -> emptySet()
}

private fun keywordsReadBy(filter: GameObjectFilter): Set<Keyword> {
    val out = mutableSetOf<Keyword>()
    fun visit(p: CardPredicate) {
        when (p) {
            is CardPredicate.HasKeyword -> out += p.keyword
            is CardPredicate.NotKeyword -> out += p.keyword
            is CardPredicate.And -> p.predicates.forEach(::visit)
            is CardPredicate.Or -> p.predicates.forEach(::visit)
            is CardPredicate.Not -> visit(p.predicate)
            else -> {}
        }
    }
    filter.cardPredicates.forEach(::visit)
    return out
}

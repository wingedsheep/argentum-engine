package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.mechanics.mana.LandManaColorInspector
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.view.Visibility
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect
import kotlin.reflect.KClass

/**
 * Executor for FilterCollectionEffect.
 *
 * Splits a named collection into matching and non-matching subsets: the cards matching the
 * effect's [GameObjectFilter], narrowed by its collection-relative [CollectionFilter] when it has
 * one. A purely automatic filter with no player choice.
 */
class FilterCollectionExecutor(
    private val predicateEvaluator: PredicateEvaluator,
    private val cardRegistry: CardRegistry? = null
) : EffectExecutor<FilterCollectionEffect> {
    private val amountEvaluator = predicateEvaluator.amounts
    private val visibility = cardRegistry?.let { Visibility(it, conditionEvaluator = predicateEvaluator.conditions) }

    override val effectType: KClass<FilterCollectionEffect> = FilterCollectionEffect::class

    override fun execute(
        state: GameState,
        effect: FilterCollectionEffect,
        context: EffectContext
    ): EffectResult {
        val cards = context.pipeline.storedCollections[effect.from]
            ?: return EffectResult.error(state, "No collection named '${effect.from}' in storedCollections")

        val projected = state.projectedState
        val predicateContext = PredicateContext.fromEffectContext(context)
        val unknown = context.pipeline.storedCollections[EffectDiscardDestinations.UNDEFINED + ":" + effect.from].orEmpty().toSet()
        val readsCharacteristics = when (effect.collectionFilter) {
            is CollectionFilter.SharesManaTypeWith,
            is CollectionFilter.SharesSubtypeWithSacrificed, is CollectionFilter.GreatestPower,
            is CollectionFilter.LeastToughness, is CollectionFilter.GreatestManaValue, is CollectionFilter.LeastManaValue -> true
            else -> false
        }
        val eligible = if (readsCharacteristics) cards.filterNot { it in unknown } else cards
        val undefinedFilter = EffectDiscardDestinations.filterForUndefinedCharacteristics(effect.filter)
        val passing = eligible.filter { id ->
            val filter = if (id in unknown) undefinedFilter else effect.filter
            filter != null && predicateEvaluator.matches(state, projected, id, filter, predicateContext)
        }
        val kept = (effect.collectionFilter?.let { keep(state, it, passing, context) } ?: passing).toSet()
        val (matching, nonMatching) = cards.partition { it in kept }

        val updatedCollections = mutableMapOf(effect.storeMatching to matching)
        val storeNonMatching = effect.storeNonMatching
        if (storeNonMatching != null) {
            updatedCollections[storeNonMatching] = nonMatching
        }

        // How many cards each half holds is hidden when hidden cards decided the input, or when this
        // step read a card some player can't see (#5535). Zone, owner and position are public, a
        // face-down permanent is read by its public face-down characteristics (CR 708.2), and a card
        // with undefined characteristics is never read. See [HiddenPools].
        val stored = context.pipeline.storedCollections
        val readsCards = readsCharacteristics || undefinedFilter != effect.filter
        val excludedPool = (effect.collectionFilter as? CollectionFilter.ExcludeOtherCollection)?.otherCollectionName
        val deciders = buildSet {
            addAll(HiddenPools.deciders(stored, effect.from))
            if (excludedPool != null) addAll(HiddenPools.deciders(stored, excludedPool))
            if (readsCards) {
                val read = cards.filter { it !in unknown && state.logicalZone(it)?.zoneType != Zone.BATTLEFIELD }
                addAll(HiddenPools.hiddenOwners(state, read, visibility, stored))
            }
        }.toList()
        updatedCollections += HiddenPools.marks(listOfNotNull(effect.storeMatching, storeNonMatching), deciders, stored)

        return EffectResult.success(state).copy(updatedCollections = updatedCollections)
    }

    /** The members of [cards] a collection-relative [filter] keeps, in their original order. */
    private fun keep(
        state: GameState,
        filter: CollectionFilter,
        cards: List<EntityId>,
        context: EffectContext
    ): List<EntityId> {
        val projected = state.projectedState
        return when (filter) {
            is CollectionFilter.SharesSubtypeWithSacrificed -> {
                val sacrificed = context.sacrificedPermanents.firstOrNull() ?: return emptyList()
                val sacrificedSubtypes = sacrificed.subtypes.takeIf { it.isNotEmpty() }
                    ?: state.getEntity(sacrificed.entityId)?.get<CardComponent>()
                        ?.typeLine?.subtypes?.map { it.value }?.toSet()
                    ?: emptySet()
                cards.filter { projected.getSubtypes(it).intersect(sacrificedSubtypes).isNotEmpty() }
            }

            is CollectionFilter.GreatestPower -> {
                val maxPower = cards.maxOfOrNull { projected.getPower(it) ?: Int.MIN_VALUE }
                if (maxPower == null || maxPower == Int.MIN_VALUE) emptyList()
                else cards.filter { (projected.getPower(it) ?: Int.MIN_VALUE) == maxPower }
            }

            is CollectionFilter.LeastToughness -> {
                val minToughness = cards.minOfOrNull { projected.getToughness(it) ?: Int.MAX_VALUE }
                if (minToughness == null || minToughness == Int.MAX_VALUE) emptyList()
                else cards.filter { (projected.getToughness(it) ?: Int.MAX_VALUE) == minToughness }
            }

            is CollectionFilter.GreatestManaValue, is CollectionFilter.LeastManaValue -> {
                // A face-down permanent has no mana cost (CR 708.2a), so its mana value is 0
                // (CR 202.3a): a gathered battlefield collection (Break Under Pressure) never
                // ranks a morph by its hidden cost.
                fun manaValueOf(cardId: EntityId): Int? =
                    if (projected.getProjectedValues(cardId)?.isFaceDown == true) 0
                    else state.getEntity(cardId)?.get<CardComponent>()?.manaValue
                val values = cards.mapNotNull(::manaValueOf)
                val extreme = if (filter is CollectionFilter.LeastManaValue) values.minOrNull() else values.maxOrNull()
                if (extreme == null) emptyList() else cards.filter { manaValueOf(it) == extreme }
            }

            is CollectionFilter.ExcludeEntity -> {
                val excludedId = TargetResolutionUtils.resolveEntity(filter.entity, context, state)
                cards.filter { it != excludedId }
            }

            is CollectionFilter.ExcludeOtherCollection -> {
                val excluded = context.pipeline.storedCollections[filter.otherCollectionName]
                    ?.toSet() ?: emptySet()
                cards.filter { it !in excluded }
            }

            is CollectionFilter.LastAdded -> cards.takeLast(1)
            is CollectionFilter.FirstAdded -> cards.take(1)
            is CollectionFilter.SharesManaTypeWith -> {
                val registry = checkNotNull(cardRegistry)
                val land = TargetResolutionUtils.resolveEntity(filter.land, context, state) ?: return emptyList()
                fun types(id: EntityId) = LandManaColorInspector.typesLandCouldProduce(
                    state, projected, id, registry, predicateEvaluator
                )
                // Compare every ability, not just the mana actually made. A land that has left is
                // read as it last existed (CR 608.2h): Gemstone Mine spending its last counter.
                val produced = if (land in state.getBattlefield()) types(land) else {
                    val snapshot = context.triggerContext?.triggeringLastKnownSnapshot?.takeIf { it.entityId == land }
                        ?: state.getEntity(land)?.get<LastKnownPermanentComponent>()?.snapshot
                    snapshot?.landManaTypes ?: return emptyList()
                }
                cards.filter { types(it).sharesAnyWith(produced) }
            }
        }
    }
}

package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.mechanics.targeting.TypeQualityProtection
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CantBeBlockedWhilePropertyAtMostComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.BlitzedComponent
import com.wingedsheep.engine.state.components.battlefield.DashedComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureType
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownModeComponent
import com.wingedsheep.engine.state.components.identity.RingBearerComponent
import com.wingedsheep.engine.state.components.identity.ToxicComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.ZoneScopedStaticAbility
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Projects the game state by applying continuous effects in layer order (Rule 613).
 *
 * The StateProjector transforms "base state" (stored components) into
 * "projected state" (what the game sees after all effects are applied).
 *
 * Layer Order:
 * 1. Copy effects
 * 2. Control-changing effects
 * 3. Text-changing effects
 * 4. Type-changing effects
 * 5. Color-changing effects
 * 6. Ability-adding/removing effects
 * 7. Power/toughness modifications
 *    a. Characteristic-defining abilities
 *    b. Setting P/T to specific values
 *    c. Modifications from +N/+N effects
 *    d. Counters (+1/+1, -1/-1)
 *    e. Effects that switch P/T
 */
/**
 * Mapping from keyword counter types to the keyword name they grant (Rule 122.1b).
 */
private val KEYWORD_COUNTER_MAP = mapOf(
    CounterType.FLYING to Keyword.FLYING.name,
    CounterType.FIRST_STRIKE to Keyword.FIRST_STRIKE.name,
    CounterType.DOUBLE_STRIKE to Keyword.DOUBLE_STRIKE.name,
    CounterType.VIGILANCE to Keyword.VIGILANCE.name,
    CounterType.LIFELINK to Keyword.LIFELINK.name,
    CounterType.INDESTRUCTIBLE to Keyword.INDESTRUCTIBLE.name,
    CounterType.DEATHTOUCH to Keyword.DEATHTOUCH.name,
    CounterType.TRAMPLE to Keyword.TRAMPLE.name,
    CounterType.HEXPROOF to Keyword.HEXPROOF.name,
    CounterType.REACH to Keyword.REACH.name,
    CounterType.HASTE to Keyword.HASTE.name,
    CounterType.MENACE to Keyword.MENACE.name,
    CounterType.EXALTED to Keyword.EXALTED.name,
    CounterType.SHADOW to Keyword.SHADOW.name
)

class StateProjector {
    /**
     * Projection's own evaluators, built as one unit (see [PredicateEvaluator.conditions]).
     *
     * Registry-free, because [GameState.projectedState] builds a projector from the state alone,
     * with no engine to ask. Non-reentrant: their default projection is empty, since reaching for
     * [GameState.projectedState] here would re-enter our own lazy initializer. Mid-layer callers
     * thread their intermediate snapshot through the `projectedState` parameter explicitly; the
     * empty supplier is the safety net for paths that don't carry one (predicate matching falls
     * back to base CardComponent for missing entries).
     */
    private val conditionEvaluator = ConditionEvaluator(
        PredicateEvaluator(cardRegistry = null),
        defaultProjection = { ProjectedState(it, emptyMap()) }
    )
    private val dynamicAmountEvaluator = conditionEvaluator.amounts
    private val filterResolver = AffectsFilterResolver(conditionEvaluator.predicates)
    private val predicateEvaluator = conditionEvaluator.predicates
    private val effectApplicator = EffectApplicator(conditionEvaluator)
    private val effectSorter = EffectSorter()
    private val typeLayerPass = TypeLayerPass(filterResolver, effectApplicator)

    /**
     * Project the full game state with all continuous effects applied.
     */
    fun project(state: GameState): ProjectedState {
        val projectedValues = mutableMapOf<EntityId, MutableProjectedValues>()
        val dynamicStatEntities = mutableListOf<Pair<EntityId, CardComponent>>()

        initializeBaseValues(state, projectedValues, dynamicStatEntities)

        // Apply Layer 3 text-changing effects (TextReplacementComponent)
        applyTextReplacements(state, projectedValues)

        val permanents = projectedValues.size

        // Collect all active continuous effects
        val effects = collectContinuousEffects(state, projectedValues) +
            com.wingedsheep.engine.mechanics.BestowCasts.effects(state)

        // Sort effects by layer and dependency
        val sortedEffects = effectSorter.sortByLayerAndDependency(effects, state)

        // CR 613.6 group locking. A single multi-layer static ability lowers to several effects
        // that share a groupId (within one source permanent). Such an effect must affect the *same
        // set of objects* in every layer it applies in, with that set locked in when it first
        // starts to apply. [lockAffected] records the affected set the first time a group is
        // resolved (bands run in ascending layer order, so that's the group's earliest layer) and
        // returns that frozen set for every later layer, ignoring per-layer re-resolution. Keyed by
        // (sourceId, groupId) so the same groupId on two permanents never merges. A no-op (returns
        // the freshly-resolved set) for ungrouped single-layer effects.
        val lockedGroups = HashMap<Pair<EntityId, String>, Set<EntityId>>()
        fun lockAffected(effect: ContinuousEffect, resolved: Set<EntityId>): Set<EntityId> {
            val groupId = effect.groupId ?: return resolved
            return lockedGroups.getOrPut(effect.sourceId to groupId) { resolved }
        }

        // Earliest layer each group starts to apply. Per CR 613.6, a group that started applying
        // before Layer 6 keeps applying its later-layer parts "even if the ability generating the
        // effect is removed during this process" — used below to exempt such groups from the
        // Layer-7 lose-all-abilities suppression.
        val groupFirstLayer = HashMap<Pair<EntityId, String>, Layer>()
        for (effect in sortedEffects) {
            val groupId = effect.groupId ?: continue
            val key = effect.sourceId to groupId
            val existing = groupFirstLayer[key]
            if (existing == null || effect.layer.ordinal < existing.ordinal) {
                groupFirstLayer[key] = effect.layer
            }
        }

        // === Layer 2 (Control) ===
        // The controller gates are applied *inside* the loop rather than to the whole list first,
        // so each control effect is judged against the control state as it stands at its own
        // timestamp (CR 613.1b) — an earlier steal of the source is visible to a later effect's
        // "for as long as you control this permanent" gate. Seasinger's
        // [Duration.WhileYouControlSourceAndSourceTapped] is the case that needs it: losing
        // Seasinger has to hand the borrowed creature back, and its own effect lives in this layer.
        val controlEffects = sortedEffects.filter { it.layer == Layer.CONTROL }
        for (rawEffect in controlEffects) {
            val effect = applyControllerGate(rawEffect, projectedValues)
            effectApplicator.applyEffect(effect.copy(affectedEntities = lockAffected(effect, effect.affectedEntities)), state, projectedValues)
        }

        // Re-resolve controller-dependent filters for layers 3-6 now that control is established.
        // No CR 613.6 lock here: a group is locked where its first part actually applies, below —
        // locking now would freeze a Layer-4 part's set before the creature-dependent re-resolve
        // (Kudo, King Among Bears would miss a Vehicle crewed this turn).
        val nonControlNonPTEffects = sortedEffects.filter { it.layer != Layer.CONTROL && it.layer != Layer.POWER_TOUGHNESS }
            .map { effect -> applyControllerGate(effect, projectedValues) }
            .map { effect ->
                if (effect.affectsFilter != null && filterResolver.isControllerDependentFilter(effect.affectsFilter)) {
                    effect.copy(affectedEntities = filterResolver.resolveAffectedEntities(state, effect.sourceId, effect.affectsFilter, projectedValues, effect.controllerId))
                } else {
                    effect
                }
            }

        // === Layers 3-4 (Text + Type) ===
        // Applied before layers 5-6 are resolved, so their filters see permanents that became
        // creatures, lands or Forests here (e.g., Opalescence making enchantments creatures).
        // Layer 3 can't depend on Layer 4, so its effects simply apply first; TypeLayerPass orders
        // Layer 4 by the dependencies *inside* it (CR 613.8).
        for (effect in nonControlNonPTEffects) {
            if (effect.layer != Layer.TEXT) continue
            effectApplicator.applyEffect(
                effect.copy(affectedEntities = lockAffected(effect, effect.affectedEntities)), state, projectedValues)
        }
        typeLayerPass.apply(nonControlNonPTEffects.filter { it.layer == Layer.TYPE }, state, projectedValues, lockedGroups) {
            applyControllerGate(it, projectedValues)
        }

        // CR 205.1a: "If an object's card type is removed, the subtypes correlated with that card
        // type will remain if they are also the subtypes of a card type the object currently has;
        // otherwise, they are also removed for the entire time the object's card type is removed."
        // Run once Layer 4 is complete, so a creature type granted later in the layer by timestamp
        // is stripped too ("for the entire time"), while a later effect that makes the object a
        // creature again keeps them. Creature types are shared with kindred (CR 205.3m). A Theros
        // god below its devotion threshold is a legendary enchantment without the creature type God.
        for (values in projectedValues.values) {
            if ("CREATURE" !in values.removedCardTypes) continue
            if ("CREATURE" in values.types || "KINDRED" in values.types) continue
            values.subtypes.removeAll(creatureTypeSet)
            values.types.removeAll(creatureTypeSet)
        }

        // CR 701.54c: a player's Ring-bearer is legendary (the Ring emblem's first ability).
        // Applied here as a type-changing (Layer 4) effect, after Layer 2 control is established, so
        // it reads the *projected* controller: "is your Ring-bearer" requires the creature to still
        // be under its designator's control (CR 701.54e), so a Ring-bearer stolen by a control-
        // changing effect stops being legendary. isLegendary() reads the projected type set, so
        // adding "LEGENDARY" suffices, and it follows whichever creature currently holds the
        // designation.
        for (entityId in state.getBattlefield()) {
            val bearer = state.getEntity(entityId)?.get<RingBearerComponent>() ?: continue
            if (projectedValues[entityId]?.controllerId == bearer.ownerId) {
                projectedValues[entityId]?.types?.add("LEGENDARY")
            }
        }

        // Re-resolve type-reading filters for layers 5-6 now that type changes are applied.
        // A grouped effect keeps its locked set (CR 613.6) — [lockAffected] ignores this re-resolve
        // for any group already frozen at an earlier layer. A group is only frozen here when nothing
        // still to come can move it: one that reads colors or abilities is frozen where its effect
        // applies, below, and a rules effect (CR 613.11) freezes nothing.
        val typeResolvedEffects = nonControlNonPTEffects.filter { it.layer != Layer.TEXT && it.layer != Layer.TYPE }
            .map { effect ->
                val resolved = if (effect.affectsFilter != null && filterResolver.isTypeDependentFilter(effect.affectsFilter)) {
                    val matching = filterResolver.resolveAffectedEntities(state, effect.sourceId, effect.affectsFilter, projectedValues, effect.controllerId)
                    applyControllerGate(effect.copy(affectedEntities = matching), projectedValues).affectedEntities
                } else {
                    effect.affectedEntities
                }
                val settlesLater = effect.modification.isRulesEffect() ||
                    effect.affectsFilter?.let(::readsColorsOrAbilities) == true
                val affected = if (settlesLater) {
                    effect.groupId?.let { lockedGroups[effect.sourceId to it] } ?: resolved
                } else {
                    lockAffected(effect, resolved)
                }
                effect.copy(affectedEntities = affected)
            }

        // A static granting a group an ability that generates an effect of its own ("All Sliver
        // creatures have 'This creature gets +1/+1 as long as you control a Swamp'") gives it to
        // the objects in the group once control (Layer 2) and types (Layer 4) are settled: a
        // creature Hivestone Sliver made a Sliver has it, a Sliver that stopped being one doesn't.
        // Those holder effects were generated at collection, from the group as it stood before
        // either layer, so the Layer 5-7 ones of a grant whose holders moved are re-derived here.
        // Its Layer 1-4 parts stay as collected: those layers have already applied.
        // Only boards where a grant's holders actually moved pay for the re-sort below.
        val regrant = regrantMovedHolders(state, projectedValues, typeResolvedEffects, sortedEffects)
        val postTypeEffects: List<ContinuousEffect>
        val layer7Effects: List<ContinuousEffect>
        if (regrant == null) {
            postTypeEffects = typeResolvedEffects
            layer7Effects = sortedEffects
        } else {
            // Re-sort the collected forms, so unrelated effects keep the order they were first
            // given, then swap each back for its control- and type-resolved form.
            fun isPostType(it: ContinuousEffect) = it.layer != Layer.CONTROL && it.layer != Layer.POWER_TOUGHNESS &&
                it.layer != Layer.TEXT && it.layer != Layer.TYPE
            val resolvedForm = java.util.IdentityHashMap<ContinuousEffect, ContinuousEffect>()
            sortedEffects.filter(::isPostType).zip(typeResolvedEffects).forEach { (raw, resolved) -> resolvedForm[raw] = resolved }
            for (added in regrant.added) {
                val groupId = added.groupId ?: continue
                groupFirstLayer.merge(added.sourceId to groupId, added.layer) { a, b -> if (a.ordinal <= b.ordinal) a else b }
            }
            val resorted = effectSorter.sortByLayerAndDependency(sortedEffects.filterNot(regrant::drops) + regrant.added, state)
            postTypeEffects = resorted.filter(::isPostType).map { effect ->
                resolvedForm[effect] ?: effect.copy(affectedEntities = lockAffected(effect, effect.affectedEntities))
            }
            layer7Effects = resorted
        }

        // Collect sources that generate RemoveAllAbilities effects. These sources (e.g., Humility)
        // should not have their own effects suppressed even when they themselves lose abilities,
        // because their continuous effects are self-sustaining (removing the ability that removes
        // abilities would create a paradox).
        val removeAllAbilitiesSources = sortedEffects
            .filter { it.modification is Modification.RemoveAllAbilities }
            .mapTo(HashSet()) { it.sourceId }
        // The Layer-6 checks below exempt only *static* removers (Humility): a creature that
        // stripped its own abilities with a resolved ability is no paradox and loses them all.
        val staticRemoveAllAbilitiesSources = sortedEffects
            .filter { it.modification is Modification.RemoveAllAbilities && it.fromStaticAbility }
            .mapTo(HashSet()) { it.sourceId }
        // The latest lose-all-abilities effect on each object: an ability the object gained after
        // it survives (CR 613.7a), see [ContinuousEffect.abilityGainedAt].
        val latestAbilityRemoval = HashMap<EntityId, Long>()
        for (effect in postTypeEffects) {
            if (effect.modification !is Modification.RemoveAllAbilities) continue
            for (id in effect.affectedEntities) {
                latestAbilityRemoval.merge(id, effect.timestamp, ::maxOf)
            }
        }
        fun gainedAfterRemoval(effect: ContinuousEffect): Boolean =
            effect.abilityGainedAt != null &&
                effect.abilityGainedAt > (latestAbilityRemoval[effect.sourceId] ?: Long.MIN_VALUE)

        // "Cards in graveyards lose all abilities" (Yixlid Jailer) marks its source while that source
        // still has the ability, so a Humility ends it whatever the timestamps (CR 613.8a: the effect
        // depends on the removal that would take it away). Settled before Layer 6 applies because the
        // effects below that come from, or read, a graveyard card's abilities all depend on it.
        val graveyardRemovals = postTypeEffects.filter { it.modification is Modification.RemoveGraveyardAbilities }
        for (effect in graveyardRemovals) {
            val source = projectedValues[effect.sourceId] ?: continue
            if (!effectApplicator.conditionsHold(effect, state, projectedValues)) continue
            val sourceLostIt = postTypeEffects.any { removal ->
                removal.modification is Modification.RemoveAllAbilities &&
                    effect.sourceId in removal.affectedEntities &&
                    (effect.abilityGainedAt ?: Long.MIN_VALUE) <= removal.timestamp &&
                    effectApplicator.conditionsHold(removal, state, projectedValues)
            }
            if (!sourceLostIt) {
                source.removesGraveyardAbilitiesAt =
                    maxOf(source.removesGraveyardAbilitiesAt ?: effect.timestamp, effect.timestamp)
            }
        }
        val graveyardAbilitiesLost = graveyardRemovals.any {
            projectedValues[it.sourceId]?.removesGraveyardAbilitiesAt != null
        }
        // A static of a graveyard card (Anger) that no longer exists from Layer 6 on (CR 604.2).
        fun fromStrippedGraveyardCard(effect: ContinuousEffect): Boolean =
            graveyardAbilitiesLost && effect.fromStaticAbility &&
                state.logicalZone(effect.sourceId)?.zoneType == Zone.GRAVEYARD

        // === Layers 5-6 (Color + Ability) ===
        // A set that reads keywords ("creatures with flying have vigilance") or colors ("white
        // creatures have vigilance") is re-resolved where it applies: EffectSorter orders a Layer-6
        // one after the keyword grants and removals it depends on (CR 613.8a), and Layer 5 is over
        // by then. The deferred restrictions below re-resolve their own sets after all layers.
        // A locked CR 613.6 group keeps its frozen set.
        fun withCurrentSetResolved(effect: ContinuousEffect): ContinuousEffect {
            val filter = effect.affectsFilter
            if (filter == null || effect.modification.isRulesEffect() || !readsColorsOrAbilities(filter)) return effect
            val matching = filterResolver.resolveAffectedEntities(state, effect.sourceId, filter, projectedValues, effect.controllerId)
            val gated = applyControllerGate(effect.copy(affectedEntities = matching), projectedValues)
            return gated.copy(affectedEntities = lockAffected(effect, gated.affectedEntities))
        }
        val deferredRulesEffects = mutableListOf<Pair<ContinuousEffect, Boolean>>()
        for (sortedEffect in postTypeEffects) {
            val effect = withCurrentSetResolved(sortedEffect)
            if (effect.modification is Modification.CanAttackAsThoughHasty) continue
            if ((effect.modification is Modification.GrantStaticAbility ||
                    effect.modification is Modification.GrantUnprojectedAbility) && effect.fromStaticAbility &&
                projectedValues[effect.sourceId]?.isFaceDown == true) continue
            // CR 613.6: a prohibition belonging to an effect begun in an earlier layer
            // keeps applying even when the source loses the ability during Layer 6.
            val startedBeforeAbility = effect.groupId?.let { groupId ->
                (groupFirstLayer[effect.sourceId to groupId]?.ordinal ?: Int.MAX_VALUE) < Layer.ABILITY.ordinal
            } ?: false
            if (effect.layer == Layer.ABILITY && !startedBeforeAbility && fromStrippedGraveyardCard(effect)) continue
            // A Humility that lost its abilities to another effect first takes nobody's, and none of
            // its own other effects is exempt any more.
            if ((effect.modification as? Modification.RemoveAllAbilities)?.rulesTextOnly == false &&
                effect.fromStaticAbility && !startedBeforeAbility && !gainedAfterRemoval(effect) &&
                projectedValues[effect.sourceId]?.lostAllAbilities == true) {
                removeAllAbilitiesSources -= effect.sourceId
                staticRemoveAllAbilitiesSources -= effect.sourceId
                continue
            }
            // A static keyword grant whose source has already lost all abilities this pass no
            // longer exists (CR 604.2) — e.g. a creature's own "can't be blocked" under a Humility
            // that predates it. EffectSorter orders such a grant after the removal that strips its
            // source (CR 613.8a), so the source's lostAllAbilities is settled by the time we get here.
            // The same holds for a "can't have or gain [keyword]" prohibition.
            if ((effect.modification.isAbilityGrant() ||
                    effect.modification.isKeywordProhibition()) && effect.fromStaticAbility &&
                !startedBeforeAbility && effect.sourceId !in staticRemoveAllAbilitiesSources &&
                !gainedAfterRemoval(effect) &&
                projectedValues[effect.sourceId]?.lostAllAbilities == true) continue
            // "Can't block" is a rules effect, not a characteristic: it applies once Layer 6 has
            // settled who still has which ability (CR 613.11), so a lose-all-abilities effect
            // strips a static's restriction whatever the two timestamps are. Zilortha's "lethal
            // damage … is determined by their power" is the same kind of rules effect.
            // "Can't be blocked" set by a resolved spell (Distortion Strike) is one too: it lands
            // after Layer 6, so a "loses all abilities" effect of any timestamp leaves it in place.
            // Its CANT_BE_BLOCKED flag is therefore only visible after the P/T layers too — a
            // keyword-reading filter or condition inside Layers 6–7 doesn't see it.
            // "Can't attack" is one as well, so a Moat reads the flying a newer Jump granted.
            // The rest of the family (must attack, can block more, …) is in [isRulesEffect].
            if (effect.modification.isRulesEffect()) {
                deferredRulesEffects += effect to startedBeforeAbility
                continue
            }
            effectApplicator.applyEffect(effect, state, projectedValues,
                restrictionSurvivesSourceAbilityRemoval = startedBeforeAbility)
        }
        // Rule 122.1b: re-apply keyword counters after Layer 6.
        // Counters that grant a keyword are themselves abilities of the object. When a "loses
        // all abilities" effect (Layer 6) was applied above, those counter-granted keywords
        // were wiped. Counter placement is generally later than (or part of the same effect as)
        // the lose-all-abilities effect (e.g., Abigale, Eloquent First-Year), so the counter
        // grant must win. Re-applying here is a pragmatic stand-in for proper Layer 6
        // timestamp ordering of counter-granted keywords.
        for ((entityId, values) in projectedValues) {
            val countersComponent = state.getEntity(entityId)?.get<CountersComponent>() ?: continue
            KEYWORD_COUNTER_MAP.forEach { (counterType, keywordName) ->
                if (countersComponent.getCount(counterType) > 0 && keywordName !in values.prohibitedKeywords) {
                    values.keywords.add(keywordName)
                }
            }
            for ((kind, count) in countersComponent.counters) {
                if (count > 0 && kind.name.startsWith("HEXPROOF_FROM_") &&
                    kind.name !in values.prohibitedKeywords && Keyword.HEXPROOF.name !in values.prohibitedKeywords
                ) {
                    values.keywords.add(kind.name)
                }
            }
            // Re-apply the decayed counter's Decayed grant after Layer 6 for the same reason
            // (a "loses all abilities" effect must not wipe a counter-granted ability).
            if (countersComponent.getCount(CounterType.DECAYED) > 0) {
                values.keywords.add(Keyword.DECAYED.name)
            }
        }

        // CR 702.147a: Decayed's "can't block" half, realized off the final keyword set — so a
        // printed Decayed, a token created "with decayed", a decayed counter and a granted Decayed
        // all behave alike, and a creature that lost all abilities in Layer 6 can block again.
        // The attack-triggered "sacrifice it at end of combat" half is TriggerDetector's.
        for (values in projectedValues.values) {
            if (Keyword.DECAYED.name in values.keywords) values.cantBlock = true
        }

        // Resolve CDAs (Layer 7a) - evaluate dynamic power/toughness
        resolveCDAs(state, projectedValues, dynamicStatEntities)

        // Re-resolve affected entities for Layer 7 effects that depend on subtypes, controller, or creature type.
        // Also suppress effects from sources that lost all abilities in Layer 6 (Rule 613: Humility
        // removing a lord's abilities means its continuous effects no longer apply in Layer 7).
        // Exception: sources that themselves generate RemoveAllAbilities are exempt — their effects
        // are self-sustaining (e.g., Humility's own P/T-setting effect persists).
        val resolvedLayer7Effects = layer7Effects.mapNotNull { rawEffect ->
            val effect = applyControllerGate(rawEffect, projectedValues)
            if (effect.layer != Layer.POWER_TOUGHNESS) return@mapNotNull effect

            // CR 613.6: a grouped effect that started applying before Layer 6 keeps applying its
            // Layer-7 part "even if the ability generating the effect is removed during this
            // process" (e.g. Bello's 4/4 set survives Bello losing all abilities). Only such
            // groups are exempt — a standalone P/T static (a lord anthem removed by Humility) has
            // no earlier-layer part and is still suppressed below.
            val startedBeforeAbility = effect.groupId?.let { groupId ->
                (groupFirstLayer[effect.sourceId to groupId]?.ordinal ?: Int.MAX_VALUE) < Layer.ABILITY.ordinal
            } ?: false

            // Suppress effects from sources that lost all abilities (e.g., a lord under Humility),
            // but NOT from sources that are themselves the source of a RemoveAllAbilities effect,
            // nor from a multi-layer group that already started applying before Layer 6.
            //
            // Only *static* abilities are suppressed (CR 611.3b — a static ability generates its
            // effect only for as long as the object has that ability). A continuous effect created
            // by a resolved spell or ability lasts as long as it says it does (CR 611.2a) and is
            // independent of the source's abilities: a Timid Shieldbearer that pumped your team
            // and then lost all its abilities to Curious Colossus keeps the +1/+1 it already gave,
            // exactly as Humility never undoes a Giant Growth that already resolved.
            if (!startedBeforeAbility && fromStrippedGraveyardCard(effect)) return@mapNotNull null
            val sourceProjected = projectedValues[effect.sourceId]
            if (effect.fromStaticAbility && sourceProjected != null && sourceProjected.lostAllAbilities &&
                effect.sourceId !in removeAllAbilitiesSources && !startedBeforeAbility && !gainedAfterRemoval(effect)) {
                return@mapNotNull null
            }

            val resolved = if (effect.affectsFilter != null &&
                (filterResolver.isSubtypeDependentFilter(effect.affectsFilter) ||
                    filterResolver.isControllerDependentFilter(effect.affectsFilter) ||
                    readsColorsOrAbilities(effect.affectsFilter) ||
                    filterResolver.isTypeDependentFilter(effect.affectsFilter))) {
                filterResolver.resolveAffectedEntities(state, effect.sourceId, effect.affectsFilter, projectedValues, effect.controllerId)
            } else {
                effect.affectedEntities
            }
            effect.copy(affectedEntities = lockAffected(effect, resolved))
        }

        // Apply layer 7 continuous effects. Just before the first 7c modification, snapshot each
        // object's *base* power/toughness: its value after copy effects (layer 1), CDAs (7a) and
        // effects that set P/T (7b), but before any modification, counter or switch — the Bloomburrow
        // rulings' definition of "base power" (Zinnia, Valley's Voice; Sword of the Squeak).
        var baseStatsCaptured = false
        val afterCounters = mutableListOf<ContinuousEffect>()
        for (effect in resolvedLayer7Effects) {
            if (effect.layer == Layer.POWER_TOUGHNESS) {
                if (!baseStatsCaptured && effect.sublayer.isAfterBaseStats()) {
                    captureBaseStats(projectedValues)
                    baseStatsCaptured = true
                }
                if (effect.sublayer == Sublayer.SWITCH || SelfSizedStats.reads(effect.modification)) afterCounters += effect
                else effectApplicator.applyEffect(effect, state, projectedValues)
            }
        }
        if (!baseStatsCaptured) captureBaseStats(projectedValues)

        // Counters modify in the same sublayer as the effects above (CR 613.4c), so their order only
        // matters to a modification sized by the affected creature's own power or toughness (Snowblind's
        // "toughness minus 1"): it depends on all the others and waits for them (CR 613.8). Switches
        // are last (CR 613.4d).
        effectApplicator.applyCounters(state, projectedValues)
        for (effect in afterCounters.sortedBy { it.sublayer == Sublayer.SWITCH }) {
            effectApplicator.applyEffect(effect, state, projectedValues)
        }

        // The deferred "can't block" / "can't attack" restrictions affect game rules, so they apply
        // after all other continuous effects (CR 613.11) — once every characteristic is settled, P/T
        // included — and a group that reads keywords or P/T is re-resolved here: Temur Charm's
        // "creatures with power 3 or less can't block this turn" and Rumbling Ruin's frozen count
        // keep tracking power as counters and pumps change it. So does one that reads subtypes: a
        // creature granted changeling gains the types with that keyword, after the group was first
        // resolved, and is an Eye for Evil Eye of Urborg's "non-Eye creatures you control can't
        // attack", and one that reads colors, which Layer 5 changed since ("monocolored creatures can't
        // block this turn"). A locked CR 613.6 group keeps its frozen set.
        //
        // A static ability's effect exists only while its source has the ability (CR 604.2): a
        // Craven Giant that lost all abilities can block, and so can a creature whose "can't
        // block" came from an enchantment that lost its abilities (likewise a Zilortha that lost
        // its abilities no longer judges lethal damage by power). A restriction created by a
        // resolved spell or ability is independent of anyone's abilities (CR 611.2a), as is one
        // belonging to an effect that started applying before Layer 6 (CR 613.6).
        fun withFinalSetResolved(effect: ContinuousEffect): ContinuousEffect {
            val filter = effect.affectsFilter ?: return effect
            if (!readsColorsOrAbilities(filter) &&
                !filterResolver.isSubtypeDependentFilter(filter) &&
                !filterResolver.isPowerToughnessDependentFilter(filter)) return effect
            val matching = filterResolver.resolveAffectedEntities(state, effect.sourceId, filter, projectedValues, effect.controllerId)
            val gated = applyControllerGate(effect.copy(affectedEntities = matching), projectedValues)
            return gated.copy(affectedEntities = lockAffected(effect, gated.affectedEntities))
        }
        for ((effect, startedBeforeAbility) in deferredRulesEffects) {
            if (effect.fromStaticAbility && !startedBeforeAbility &&
                effect.sourceId !in staticRemoveAllAbilitiesSources && !gainedAfterRemoval(effect) &&
                projectedValues[effect.sourceId]?.lostAllAbilities == true) continue
            effectApplicator.applyEffect(withFinalSetResolved(effect), state, projectedValues)
        }

        // Post-layer pass: grant CANT_BE_BLOCKED to creatures qualifying via
        // CantBeBlockedWhilePropertyAtMost (Tetsuko Umezawa, Fugitive; Stature, Size Shifter).
        // Must happen after all P/T layers so projected power/toughness is final.
        applyCantBeBlockedWhilePropertyAtMost(state, projectedValues)

        // Post-layer pass: enforce the affected-power half of
        // [Duration.WhileSourceTappedAndAffectedPowerAtMostSource] (Old Man of the Sea).
        // We could only apply the source-tapped half during Layer 2 collection because Layer 7
        // hadn't projected power yet. Now that final projected power is known, walk the floating
        // effects with this Duration and revert the controller change for any affected entity
        // whose projected power exceeds the source's projected power. This catches every pump
        // source — base printed power, +1/+1 / -1/-1 counters, Layer-7 floating pumps (Giant
        // Growth, Aggressive Urge), and lord-style anthems alike.
        applyAffectedPowerAtMostSourceGate(state, projectedValues)

        // Attack-as-though permissions modify the rules after characteristics are established.
        // Removing the recipient's abilities cannot remove an external permission; removing the
        // source's ability does. Re-resolve filters against final characteristics (including P/T).
        for (rawEffect in layer7Effects) {
            if (rawEffect.modification !is Modification.CanAttackAsThoughHasty) continue
            if (rawEffect.fromStaticAbility && projectedValues[rawEffect.sourceId]?.let {
                    it.lostAllAbilities || it.isFaceDown
                } == true) continue
            if (fromStrippedGraveyardCard(rawEffect)) continue
            val effect = applyControllerGate(rawEffect, projectedValues)
            val affected = effect.affectsFilter?.let {
                filterResolver.resolveAffectedEntities(state, effect.sourceId, it, projectedValues, effect.controllerId)
            } ?: effect.affectedEntities
            effectApplicator.applyEffect(effect.copy(affectedEntities = affected), state, projectedValues)
        }

        // Runtime-granted statics use the holder as their source and retain existing duration gates.
        fun applyGrantedAttackPermission(ability: com.wingedsheep.sdk.scripting.StaticAbility, holder: EntityId) {
            when (ability) {
                is com.wingedsheep.sdk.scripting.CanAttackAsThoughHasty -> {
                    val filter = when (val scope = ability.filter.scope) {
                        is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self -> AffectsFilter.Self
                        is com.wingedsheep.sdk.scripting.filters.unified.Scope.AttachedTo -> AffectsFilter.AttachedPermanent
                        is com.wingedsheep.sdk.scripting.filters.unified.Scope.SoulbondPair -> AffectsFilter.SoulbondPair
                        is com.wingedsheep.sdk.scripting.filters.unified.Scope.ChosenCreature -> AffectsFilter.ChosenCreature
                        is com.wingedsheep.sdk.scripting.filters.unified.Scope.Specific -> AffectsFilter.SpecificEntities(setOf(scope.entityId))
                        is com.wingedsheep.sdk.scripting.filters.unified.Scope.Battlefield -> AffectsFilter.Generic(ability.filter)
                    }
                    for (id in filterResolver.resolveAffectedEntities(state, holder, filter, projectedValues)) {
                        if (ability.defendingPlayers == com.wingedsheep.sdk.scripting.references.Player.EachOpponent) {
                            val controller = projectedValues[holder]?.controllerId ?: continue
                            projectedValues[id]?.let { it.hastyAttackDefenders = it.hastyAttackDefenders + state.getOpponents(controller) }
                        } else projectedValues[id]?.canAttackAsThoughHasty = true
                    }
                }
                is com.wingedsheep.sdk.scripting.ConditionalStaticAbility -> {
                    val context = com.wingedsheep.engine.handlers.ConditionEvaluationContext.Projection(
                        holder, projectedValues[holder], projectedValues)
                    if (conditionEvaluator.evaluate(state, ability.condition, context)) {
                        applyGrantedAttackPermission(ability.ability, holder)
                    }
                }
                is com.wingedsheep.sdk.scripting.CompositeStaticAbility ->
                    ability.abilities.forEach { applyGrantedAttackPermission(it, holder) }
                else -> Unit
            }
        }
        for (grant in state.grantedStaticAbilities) {
            val holder = projectedValues[grant.entityId] ?: continue
            val strippedAt = if (holder.lostAllAbilities) holder.lostAllAbilitiesTimestamp ?: Long.MAX_VALUE else null
            if (grant.isAbility && (grant.layerTimestamp == null && holder.isFaceDown ||
                    !com.wingedsheep.engine.mechanics.durations.GrantDurationGate.survivesAbilityLoss(grant.layerTimestamp, strippedAt))) continue
            if (!com.wingedsheep.engine.mechanics.durations.GrantDurationGate.holds(
                    state, grant.entityId, grant.sourceId, grant.duration)) continue
            applyGrantedAttackPermission(grant.ability, grant.entityId)
        }

        val finalValues = projectedValues.mapValues { (_, v) -> v.snapshot() }

        // Collect cross-zone creature-type grants: "is the chosen type" (Conspiracy / Leyline of
        // Transformation, Modification.AddChosenSubtype) and "is every creature type" (Maskwood
        // Nexus, Modification.AddAllCreatureTypes). Their Layer 4 application above only touched
        // battlefield permanents; here we additionally record an overlay entry so the
        // non-battlefield subtype read-sites (spells on the stack, cards in hand/library/graveyard/
        // exile) can honor it. Reads the source's *projected* controller (so it follows control
        // changes) and, for the chosen-type form, the creature type it was made with.
        val crossZoneGrants = collectCrossZoneSubtypes(state, sortedEffects, projectedValues, finalValues)

        return ProjectedState(
            state,
            finalValues,
            crossZoneGrants,
            collectCrossZoneCardTypes(state, sortedEffects, projectedValues, finalValues),
            collectOffBattlefieldColors(state, sortedEffects, projectedValues, finalValues),
            collectOffBattlefieldKeywords(state, sortedEffects, projectedValues, finalValues),
            // Reuse the layer 7 ability-loss checks even when no battlefield creature qualifies.
            outsideStats = collectCrossZoneStats(state, sortedEffects, resolvedLayer7Effects, projectedValues, finalValues),
            outsideAmounts = dynamicAmountEvaluator,
            // An effect on something that isn't a permanent added an entry for it.
            readsOnlyPermanents = projectedValues.size == permanents && dynamicStatEntities.isEmpty() &&
                regrant == null && ProjectionReuse.readsOnlyPermanents(state, sortedEffects)
        )
    }

    // Stages of [project], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
    // compilation (see MethodSizeTest).

    /** Seeds [projectedValues] with every permanent's printed (or face-down) characteristics. */
    private fun initializeBaseValues(
        state: GameState,
        projectedValues: MutableMap<EntityId, MutableProjectedValues>,
        dynamicStatEntities: MutableList<Pair<EntityId, CardComponent>>,
    ) {
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            if (container.has<FaceDownComponent>()) {
                // CR 708.2 / 708.2a: a face-down permanent has no characteristics beyond those the
                // rules that made it face down list — 2/2 creature, no name, subtypes or mana cost.
                // Disguise (CR 702.168a) and cloak (CR 701.58a) list one more: ward {2}. It is part
                // of this characteristic-defining effect, not an ability of the card underneath,
                // so it lives on the mode and ends the moment the permanent is turned face up.
                // The effect that put it onto the battlefield face down may specify others instead
                // (CR 708.2a) — Tezzeret, Cruel Machinist's "They're 5/5 artifact creatures".
                // copiableCardComponent() is the one mapping of those face-down values; the copy
                // effects, the client view and this base all read it.
                val faceDownCard = container.copiableCardComponent()
                val faceDownWard = container.get<FaceDownModeComponent>()?.mode?.faceDownWard
                projectedValues[entityId] = MutableProjectedValues(
                    power = faceDownCard?.baseStats?.basePower,
                    toughness = faceDownCard?.baseStats?.baseToughness,
                    keywords = CopyOnWriteSet(if (faceDownWard != null) setOf(Keyword.WARD.name) else emptySet()),
                    colors = CopyOnWriteSet(faceDownCard?.printedNames?.colors ?: emptySet()),
                    types = CopyOnWriteSet(faceDownCard?.printedNames?.types ?: setOf("CREATURE")),
                    subtypes = CopyOnWriteSet(faceDownCard?.printedNames?.subtypes ?: emptySet()),
                    controllerId = container.get<ControllerComponent>()?.playerId,
                    isFaceDown = true
                )
            } else {
                val baseStats = cardComponent.baseStats
                val printed = cardComponent.printedNames
                projectedValues[entityId] = MutableProjectedValues(
                    power = baseStats?.basePower,
                    toughness = baseStats?.baseToughness,
                    keywords = CopyOnWriteSet(printed.keywords).apply {
                        PrintedKeywordQualities.protections(container, this)
                        PrintedKeywordQualities.hexproofFroms(container, this)
                        container.get<ToxicComponent>()?.let { add("TOXIC_${it.amount}") }
                        // Dash supplies haste from the live marker on every projection.
                        if (container.has<DashedComponent>()) add(Keyword.HASTE.name)
                        // Blitz (CR 702.152a) likewise: haste for as long as its blitz cost was paid.
                        if (container.has<BlitzedComponent>()) add(Keyword.HASTE.name)
                    },
                    colors = CopyOnWriteSet(printed.colors),
                    types = CopyOnWriteSet(printed.types),
                    subtypes = CopyOnWriteSet(printed.subtypesWithChangeling),
                    controllerId = container.get<ControllerComponent>()?.playerId,
                    isFaceDown = false
                )

                // Rule 122.1b: Keyword counters grant their keyword
                val countersComponent = container.get<CountersComponent>()
                if (countersComponent != null) {
                    KEYWORD_COUNTER_MAP.forEach { (counterType, keywordName) ->
                        if (countersComponent.getCount(counterType) > 0) {
                            projectedValues[entityId]?.keywords?.add(keywordName)
                        }
                    }
                    for ((kind, count) in countersComponent.counters) {
                        if (count > 0 && kind.name.startsWith("HEXPROOF_FROM_")) {
                            projectedValues[entityId]?.keywords?.add(kind.name)
                        }
                    }
                    // CR 702.147a: a decayed counter grants the Decayed keyword ability, which is
                    // realized off the projected keyword after Layer 6 like any other source of it.
                    if (countersComponent.getCount(CounterType.DECAYED) > 0) {
                        projectedValues[entityId]?.keywords?.add(Keyword.DECAYED.name)
                    }
                }

                if (baseStats?.isDynamic == true) {
                    dynamicStatEntities.add(entityId to cardComponent)
                }
            }
        }
    }

    private fun collectCrossZoneSubtypes(
        state: GameState,
        sortedEffects: List<ContinuousEffect>,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        finalValues: Map<EntityId, ProjectedValues>,
    ): List<CrossZoneSubtypeGrant> {
        val eligibilityProjection by lazy { ProjectedState(state, finalValues) }
        return sortedEffects.mapNotNull { effect ->
            val (spells, ownedCards, subtypes) = when (val mod = effect.modification) {
                is Modification.AddSubtype -> {
                    val reach = mod.crossZone ?: return@mapNotNull null
                    val owner = projectedValues[effect.sourceId]?.controllerId ?: return@mapNotNull null
                    return@mapNotNull CrossZoneSubtypeGrant(
                        controllerId = owner, subtypes = setOf(mod.subtype),
                        includeControlledSpells = reach.includeControlledSpells,
                        includeOwnedCardsOutsideBattlefield = reach.includeOwnedCardsOutsideBattlefield,
                        eligible = eligibilityOf(reach, owner, effect.sourceId) { eligibilityProjection }
                    )
                }
                is Modification.AddChosenSubtype -> {
                    if (!mod.includeControlledSpells && !mod.includeOwnedCardsOutsideBattlefield) return@mapNotNull null
                    val chosenType = state.getEntity(effect.sourceId)?.chosenCreatureType() ?: return@mapNotNull null
                    Triple(mod.includeControlledSpells, mod.includeOwnedCardsOutsideBattlefield, setOf(chosenType))
                }
                is Modification.AddAllCreatureTypes -> {
                    if (!mod.includeControlledSpells && !mod.includeOwnedCardsOutsideBattlefield) return@mapNotNull null
                    Triple(mod.includeControlledSpells, mod.includeOwnedCardsOutsideBattlefield, creatureTypeSet)
                }
                else -> return@mapNotNull null
            }
            val controllerId = projectedValues[effect.sourceId]?.controllerId ?: return@mapNotNull null
            CrossZoneSubtypeGrant(
                replacesCreatureTypes = (effect.modification as? Modification.AddChosenSubtype)?.replacesCreatureTypes == true,
                controllerId = controllerId,
                subtypes = subtypes,
                includeControlledSpells = spells,
                includeOwnedCardsOutsideBattlefield = ownedCards
            )
        }
    }

    /**
     * The off-battlefield half of color-setting statics (Mycosynth Lattice: "All cards that aren't
     * on the battlefield, spells, and permanents are colorless"). Layer 5 above only touched
     * permanents; here each [Modification.ChangeColor] carrying an [Modification.OffBattlefieldReach]
     * becomes a rule [ProjectedState.offBattlefieldColors] applies per object on demand, in layer
     * order, so a later one overrides an earlier one as CR 613.7's timestamps would. Rules are read
     * lazily rather than resolved into a map because a spell is briefly off the stack list while it
     * resolves and must still be reached. Allocates nothing without such an effect.
     */
    private fun collectOffBattlefieldColors(
        state: GameState,
        sortedEffects: List<ContinuousEffect>,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        finalValues: Map<EntityId, ProjectedValues>
    ): List<OffBattlefieldColorRule> {
        val grants = sortedEffects.filter { it.offBattlefieldColorReach() != null }
        if (grants.isEmpty()) return emptyList()
        val eligibilityProjection by lazy { ProjectedState(state, finalValues) }
        return grants.mapNotNull { effect ->
            val reach = effect.offBattlefieldColorReach() ?: return@mapNotNull null
            val additive = effect.modification is Modification.AddChosenColor
            val colors = when (val mod = effect.modification) {
                is Modification.ChangeColor -> mod.colors
                // The chosen color is the source's; without one (no choice made) nothing is added.
                else -> setOf(state.getEntity(effect.sourceId)?.chosenColor()?.name ?: return@mapNotNull null)
            }
            val controllerId = projectedValues[effect.sourceId]?.controllerId ?: return@mapNotNull null
            val players = when (reach.players) {
                com.wingedsheep.sdk.scripting.references.Player.Each -> state.turnOrder.toSet()
                com.wingedsheep.sdk.scripting.references.Player.EachOpponent -> state.turnOrder.filterTo(mutableSetOf()) { state.areOpponents(it, controllerId) }
                com.wingedsheep.sdk.scripting.references.Player.You -> setOf(controllerId)
                // SetColors' init admits only the three above; anything else reaches nobody.
                else -> emptySet()
            }
            val context = com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = effect.sourceId)
            val unrestricted = reach.eligibility.cardPredicates.isEmpty()
            OffBattlefieldColorRule(players, colors, effect.sourceId, reach.eligibility, eligible = { id ->
                unrestricted || predicateEvaluator.matches(state, eligibilityProjection, id, reach.eligibility, context)
            }, additive = additive)
        }
    }

    /**
     * The working [Modification.GrantKeywordOffBattlefield]s, read back from the permanents Layer 6
     * marked with them: a source that lost its abilities carries no mark. Eligibility sees the
     * off-battlefield types, subtypes and colors (earlier layers), but no granted keywords.
     */
    private fun collectOffBattlefieldKeywords(
        state: GameState,
        sortedEffects: List<ContinuousEffect>,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        finalValues: Map<EntityId, ProjectedValues>
    ): List<OffBattlefieldKeywordRule> {
        if (sortedEffects.none { it.modification is Modification.GrantKeywordOffBattlefield }) return emptyList()
        val eligibilityProjection by lazy { throughColors(state, sortedEffects, projectedValues, finalValues) }
        return finalValues.flatMap { (sourceId, values) ->
            val ownerId = values.controllerId
            if (ownerId == null) emptyList() else values.offBattlefieldKeywordGrants.map { grant ->
                val context = com.wingedsheep.engine.handlers.PredicateContext(controllerId = ownerId, sourceId = sourceId)
                OffBattlefieldKeywordRule(ownerId, grant.keyword, grant.eligibility, sourceId, eligible = { described, id ->
                    predicateEvaluator.matches(described, eligibilityProjection, id, grant.eligibility, context)
                })
            }
        }
    }

    /** What objects off the battlefield are after Layers 4 and 5, for judging which ones a later layer reaches. */
    private fun throughColors(
        state: GameState,
        sortedEffects: List<ContinuousEffect>,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        finalValues: Map<EntityId, ProjectedValues>
    ) = ProjectedState(
        state,
        finalValues,
        collectCrossZoneSubtypes(state, sortedEffects, projectedValues, finalValues),
        collectCrossZoneCardTypes(state, sortedEffects, projectedValues, finalValues),
        collectOffBattlefieldColors(state, sortedEffects, projectedValues, finalValues),
    )

    /** Whether an object matches [reach]'s card predicates, read for [playerId]'s permanent [sourceId]. */
    private fun eligibilityOf(
        reach: Modification.CrossZoneReach,
        playerId: EntityId,
        sourceId: EntityId,
        projection: () -> ProjectedState,
    ): (GameState, EntityId) -> Boolean {
        val context = com.wingedsheep.engine.handlers.PredicateContext(controllerId = playerId, sourceId = sourceId)
        return { described, id -> predicateEvaluator.matches(described, projection(), id, reach.eligibility, context) }
    }

    /**
     * The off-battlefield half of stat bonuses (The Muckslinger Gang: "Creature spells you control and
     * creature cards you own in any zone other than the battlefield or the stack get +3/+3"). Takes
     * [layer7Effects], whose sources still have their abilities, so it needs no permanent in reach.
     */
    private fun collectCrossZoneStats(
        state: GameState,
        sortedEffects: List<ContinuousEffect>,
        layer7Effects: List<ContinuousEffect>,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        finalValues: Map<EntityId, ProjectedValues>
    ): List<CrossZoneStatBonus> {
        if (layer7Effects.none { (it.modification as? Modification.ModifyPowerToughness)?.crossZone != null }) return emptyList()
        val eligibilityProjection by lazy { throughColors(state, sortedEffects, projectedValues, finalValues) }
        return layer7Effects.mapNotNull { effect ->
            val modifier = effect.modification as? Modification.ModifyPowerToughness ?: return@mapNotNull null
            val reach = modifier.crossZone ?: return@mapNotNull null
            val player = projectedValues[effect.sourceId]?.controllerId ?: return@mapNotNull null
            CrossZoneStatBonus(
                player, modifier.powerMod, modifier.toughnessMod,
                reach.includeControlledSpells, reach.includeOwnedCardsOutsideBattlefield,
                eligibilityOf(reach, player, effect.sourceId) { eligibilityProjection }
            )
        }
    }

    private fun ContinuousEffect.offBattlefieldColorReach(): Modification.OffBattlefieldReach? =
        when (val mod = modification) {
            is Modification.ChangeColor -> mod.offBattlefield
            is Modification.AddChosenColor -> mod.offBattlefield
            else -> null
        }

    /**
     * The off-battlefield half of cross-zone card-type grants (Encroaching Mycosynth: "The same is
     * true for permanent spells you control and nonland permanent cards you own that aren't on the
     * battlefield"). Layer 4 above only touched battlefield permanents; here each
     * [Modification.AddType] carrying a [Modification.CrossZoneReach] adds its type to the spells its
     * source's controller controls and the cards that player owns outside the battlefield, when they
     * match the reach's card predicates (printed characteristics — a non-battlefield object has no
     * projection entry). Computed eagerly because such grants are rare: the loop never runs without
     * one, so the common state pays one `filter` over the effect list.
     */
    private fun collectCrossZoneCardTypes(
        state: GameState,
        sortedEffects: List<ContinuousEffect>,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        finalValues: Map<EntityId, ProjectedValues>
    ): Map<EntityId, Set<String>> {
        val grants = sortedEffects.filter { (it.modification as? Modification.AddType)?.crossZone != null }
        if (grants.isEmpty()) return emptyMap()
        val eligibilityProjection = ProjectedState(state, finalValues)
        val result = HashMap<EntityId, MutableSet<String>>()
        for (effect in grants) {
            val mod = effect.modification as Modification.AddType
            val reach = mod.crossZone ?: continue
            val controllerId = projectedValues[effect.sourceId]?.controllerId ?: continue
            val context = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = controllerId,
                sourceId = effect.sourceId
            )
            val candidates = buildList {
                if (reach.includeControlledSpells) {
                    state.stack.filterTo(this) { id ->
                        val container = state.getEntity(id)
                        container?.has<SpellOnStackComponent>() == true &&
                            (container.get<ControllerComponent>()?.playerId
                                ?: container.get<SpellOnStackComponent>()?.casterId) == controllerId
                    }
                }
                if (reach.includeOwnedCardsOutsideBattlefield) {
                    for (zone in reach.ownedZones ?: OWNED_ZONES_OUTSIDE_BATTLEFIELD) {
                        state.getZone(controllerId, zone).filterTo(this) { id ->
                            state.getEntity(id)?.get<CardComponent>()?.ownerId == controllerId
                        }
                    }
                }
            }
            for (id in candidates) {
                if (predicateEvaluator.matches(state, eligibilityProjection, id, reach.eligibility, context)) {
                    result.getOrPut(id) { mutableSetOf() }.add(mod.type)
                }
            }
        }
        return result
    }

    private fun Sublayer?.isAfterBaseStats(): Boolean =
        this != null && this != Sublayer.CHARACTERISTIC_DEFINING && this != Sublayer.SET_VALUES

    private fun captureBaseStats(projectedValues: Map<EntityId, MutableProjectedValues>) {
        for (values in projectedValues.values) {
            values.basePower = values.power
            values.baseToughness = values.toughness
        }
    }

    fun getProjectedPower(state: GameState, entityId: EntityId): Int {
        val projected = project(state)
        return projected.getPower(entityId) ?: 0
    }

    fun getProjectedToughness(state: GameState, entityId: EntityId): Int {
        val projected = project(state)
        return projected.getToughness(entityId) ?: 0
    }

    fun getProjectedKeywords(state: GameState, entityId: EntityId): Set<Keyword> {
        val projected = project(state)
        return projected.getKeywords(entityId).mapNotNull { keywordName ->
            try {
                Keyword.valueOf(keywordName)
            } catch (e: IllegalArgumentException) {
                null
            }
        }.toSet()
    }

    fun hasProjectedKeyword(state: GameState, entityId: EntityId, keyword: Keyword): Boolean {
        val projected = project(state)
        return projected.hasKeyword(entityId, keyword)
    }

    private fun applyTextReplacements(
        state: GameState,
        projectedValues: MutableMap<EntityId, MutableProjectedValues>
    ) {
        val globalText = state.globalTextChanges
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val textReplacement = TextChanges.merge(globalText, container.get<TextReplacementComponent>()) ?: continue
            val values = projectedValues[entityId] ?: continue

            val transformedSubtypes = values.subtypes.map { textReplacement.applyToCreatureType(it) }.toMutableSet()
            values.subtypes.clear()
            values.subtypes.addAll(transformedSubtypes)

            val oldSubtypesInTypes = values.types.filter { type ->
                container.get<CardComponent>()?.typeLine?.subtypes?.any { it.value == type } == true
            }.toSet()
            values.types.removeAll(oldSubtypesInTypes)
            values.types.addAll(transformedSubtypes)

            // Rewrite the original set together: Forestwalk -> Islandwalk must not consume
            // a separate printed Islandwalk before its own replacement is applied.
            val landwalkKeywords = values.keywords.filter { keyword ->
                com.wingedsheep.sdk.core.Subtype.ALL_BASIC_LAND_TYPES.any { "${it.uppercase()}WALK" == keyword }
            }
            values.keywords.removeAll(landwalkKeywords.toSet())
            landwalkKeywords.forEach { keyword ->
                val landType = com.wingedsheep.sdk.core.Subtype.ALL_BASIC_LAND_TYPES.first { "${it.uppercase()}WALK" == keyword }
                values.keywords.add("${textReplacement.replaceCreatureType(landType).uppercase()}WALK")
            }

            val protectionSubtypePrefix = TypeQualityProtection.SUBTYPE_PREFIX
            val protectionKeywords = values.keywords.filter { it.startsWith(protectionSubtypePrefix) }
            values.keywords.removeAll(protectionKeywords.toSet())
            for (keyword in protectionKeywords) {
                val (originalSubtype, cardType, negated) = TypeQualityProtection.split(keyword.removePrefix(protectionSubtypePrefix))
                val transformed = textReplacement.applyToCreatureType(originalSubtype)
                values.keywords.add(TypeQualityProtection.subtypeKeyword(transformed, cardType, negated))
            }

            // Rewrite protection-from-color keywords for color-word changes (Crystal Spray:
            // "protection from red" -> "protection from blue"). Color protection keywords are
            // "PROTECTION_FROM_<COLOR.name>"; skip the SUBTYPE_/SUPERTYPE_ variants by only
            // matching suffixes that name an actual Color.
            val colorPrefix = "PROTECTION_FROM_"
            val colorProtectionKeywords = values.keywords.filter { kw ->
                kw.startsWith(colorPrefix) &&
                    com.wingedsheep.sdk.core.Color.entries.any { it.name == kw.removePrefix(colorPrefix) }
            }
            values.keywords.removeAll(colorProtectionKeywords.toSet())
            for (keyword in colorProtectionKeywords) {
                val originalColor = com.wingedsheep.sdk.core.Color.valueOf(keyword.removePrefix(colorPrefix))
                val transformed = textReplacement.replaceColor(originalColor)
                values.keywords.add("$colorPrefix${transformed.name}")
            }
        }
    }

    /** Whether [filter] reads what Layers 5-6 change, so a set resolved before them can be stale. */
    private fun readsColorsOrAbilities(filter: AffectsFilter): Boolean =
        filterResolver.isColorDependentFilter(filter) || filterResolver.isAbilityDependentFilter(filter)

    /**
     * Enforce [ContinuousEffect.controllerGate] ("for as long as you control it") and
     * [ContinuousEffect.sourceControllerGate] ("for as long as you control this [source]").
     * Called after Layer 2 control is resolved, so it reflects every control-changing effect
     * (steals, Threaten, static control Auras). A no-op for effects without either gate.
     *
     * The two gates differ in *what* they watch: [controllerGate] drops the affected entities
     * whose own controller drifted; [sourceControllerGate] drops the entire effect if the
     * source's controller drifted.
     */
    private fun applyControllerGate(
        effect: ContinuousEffect,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): ContinuousEffect {
        // Source-controller gate first — failure wipes the whole effect, so the per-affected gate
        // below has nothing left to do.
        val sourceGate = effect.sourceControllerGate
        if (sourceGate != null) {
            val sourceController = projectedValues[effect.sourceId]?.controllerId
            if (sourceController != sourceGate) {
                return if (effect.affectedEntities.isEmpty()) effect
                else effect.copy(affectedEntities = emptySet())
            }
        }
        val gate = effect.controllerGate ?: return effect
        val stillControlled = effect.affectedEntities.filterTo(mutableSetOf()) { entityId ->
            projectedValues[entityId]?.controllerId == gate
        }
        return if (stillControlled.size == effect.affectedEntities.size) {
            effect
        } else {
            effect.copy(affectedEntities = stillControlled)
        }
    }

    private fun collectContinuousEffects(
        state: GameState,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): List<ContinuousEffect> {
        val effects = mutableListOf<ContinuousEffect>()
        val globalText = state.globalTextChanges

        // 1. Collect effects from static abilities on permanents
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val continuousEffectComponent = container.get<ContinuousEffectSourceComponent>()
            if (continuousEffectComponent != null) {
                val textReplacement = TextChanges.merge(globalText, container.get<TextReplacementComponent>())
                val sourceTimestamp = container.get<com.wingedsheep.engine.state.components.battlefield.TimestampComponent>()?.timestamp
                    ?: state.timestamp
                val faceDown = container.has<FaceDownComponent>()
                for (effect in continuousEffectComponent.effects) {
                    // A permanent turned face down has none of its card's abilities (CR 708.2).
                    if (faceDown && !effect.gained) continue
                    val effectiveFilter = if (textReplacement != null && effect.affectsFilter != null) {
                        effect.affectsFilter.applyTextReplacement(textReplacement)
                    } else {
                        effect.affectsFilter
                    }
                    val collected = ContinuousEffect(
                        sourceId = entityId,
                        timestamp = effect.modification.collectionTimestamp(sourceTimestamp),
                        modification = effect.modification,
                        affectedEntities = filterResolver.resolveAffectedEntities(state, entityId, effectiveFilter, projectedValues),
                        sourceCondition = effect.sourceCondition,
                        affectsFilter = effectiveFilter,
                        groupId = effect.groupId
                    )
                    effects.add(collected)
                    val mod = effect.modification
                    if (mod is Modification.GrantStaticAbility && mod.holderEffects.isNotEmpty()) {
                        addGrantedHolderEffects(state, projectedValues, collected, mod.holderEffects, effects)
                    }
                }
            }
        }

        // 1a. Static abilities that function from a graveyard or the command zone (CR 113.6b —
        // Anger's "As long as Anger is in your graveyard and you control a Mountain, creatures you
        // control have haste"). Lowered once per card at entity creation
        // ([ZoneStaticEffectsComponent]), so the per-projection cost is one component read per card
        // in those zones.
        //
        // "You" is the card's owner (CR 108.4a / 109.5: an object with no controller is read
        // through its owner) — passed as `youId` for the affected set and as the effect's
        // [ContinuousEffect.controllerId] fallback, which the later re-resolves and the
        // [EffectApplicator]'s condition check both read, since a card outside the battlefield has
        // no projected controller of its own.
        //
        // Timestamp: CR 613.7a gives the effect its object's timestamp, and CR 613.7d stamps an
        // object as it enters a zone. The engine doesn't record graveyard or command-zone entry, so
        // the current state timestamp stands in — every printed graveyard or command-zone layer
        // static is a keyword or stat grant, whose order among same-layer effects doesn't change
        // the result.
        for (zone in ZoneScopedStaticAbility.PLAYER_ZONES) for (playerId in state.turnOrder) {
            for (entityId in state.getZone(playerId, zone)) {
                val container = state.getEntity(entityId) ?: continue
                val zoneEffects = container.get<ZoneStaticEffectsComponent>()
                    ?.effectsByZone?.get(zone) ?: continue
                val ownerId = container.get<CardComponent>()?.ownerId ?: playerId
                for (effect in zoneEffects) {
                    effects.add(
                        ContinuousEffect(
                            sourceId = entityId,
                            timestamp = state.timestamp,
                            modification = effect.modification,
                            affectedEntities = filterResolver.resolveAffectedEntities(
                                state, entityId, effect.affectsFilter, projectedValues, youId = ownerId
                            ),
                            sourceCondition = effect.sourceCondition,
                            affectsFilter = effect.affectsFilter,
                            controllerId = ownerId,
                            groupId = effect.groupId
                        )
                    )
                }
            }
        }

        // 1b. Hone counters (CR 122.1j): "A hone counter on an Equipment gives +1/+0 to any
        // creature that Equipment is attached to." Synthesized here rather than lowered from a
        // static ability because the bonus belongs to the *counter*, not to the permanent holding
        // it — Dwalin, Weaponmaster puts a hone counter on *each* Equipment you control, and those
        // Equipment pump their equipped creature without ever mentioning hone.
        //
        // Layer 7c (CR 613.4c — "effects and counters that modify power and/or toughness"), so it
        // stacks additively with lords and lands after any Layer 7b base-setting effect.
        //
        // The Equipment check reads the in-progress projection, which at collection time holds base
        // types plus Layer 3 text changes; a Layer 4 effect that turned something into an Equipment
        // this same projection pass would not be seen. That matches how every other filter resolved
        // here behaves and no printed card reaches the case.
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val honeCount = container.get<CountersComponent>()?.getCount(CounterType.HONE) ?: 0
            if (honeCount <= 0) continue
            if (projectedValues[entityId]?.subtypes?.contains(Subtype.EQUIPMENT.value) != true) continue
            // AttachedPermanent resolves to the empty set while the Equipment is unattached, so an
            // unequipped honed Equipment contributes nothing without a separate guard.
            val affected = filterResolver.resolveAffectedEntities(
                state,
                entityId,
                AffectsFilter.AttachedPermanent,
                projectedValues
            )
            if (affected.isEmpty()) continue
            effects.add(
                ContinuousEffect(
                    sourceId = entityId,
                    timestamp = container.get<com.wingedsheep.engine.state.components.battlefield.TimestampComponent>()?.timestamp
                        ?: state.timestamp,
                    modification = Modification.ModifyPowerToughness(honeCount, 0),
                    affectedEntities = affected,
                    affectsFilter = AffectsFilter.AttachedPermanent
                )
            )
        }

        // 2. Collect floating effects (from resolved spells like Giant Growth)
        for (floating in state.floatingEffects) {
            // "During that player's next turn" (Gideon Jura): dormant until that turn begins.
            if (floating.duration is Duration.DuringAffectedPlayersNextTurn && !floating.inAffectedPlayersTurn(state)) {
                continue
            }
            if ((floating.duration is Duration.WhileSourceTapped ||
                    floating.duration is Duration.WhileSourceTappedAndAffectedPowerAtMostSource) &&
                !GrantDurationGate.sourceTapped(state, floating)
            ) {
                continue
            }
            if (floating.duration is Duration.WhileSourceOnBattlefield) {
                val sourceId = floating.sourceId
                if (sourceId == null || !state.getBattlefield().contains(sourceId)) {
                    continue
                }
            }
            if (floating.duration is Duration.WhileYouControlSource) {
                // Battlefield half of the gate; the source-controller half is deferred to a
                // post-Layer-2 sweep ([sourceControllerGate]) because Layer 2 hasn't run yet
                // at collection time.
                val sourceId = floating.sourceId
                if (sourceId == null || !state.getBattlefield().contains(sourceId)) {
                    continue
                }
            }
            // Seasinger — both halves at once. The battlefield and tapped halves are checkable
            // here; the source-controller half joins WhileYouControlSource's post-Layer-2 sweep.
            if (floating.duration is Duration.WhileYouControlSourceAndSourceTapped &&
                !GrantDurationGate.sourceTapped(state, floating)
            ) {
                continue
            }
            // "for as long as [the source Aura/Equipment] remains attached to it" — gate the whole
            // effect on the source still being on the battlefield (CR 611.2b). The per-affected
            // "still attached to *this* entity" half is applied below.
            if (floating.duration is Duration.WhileSourceAttachedToAffected) {
                val sourceId = floating.sourceId
                if (sourceId == null || !state.getBattlefield().contains(sourceId)) {
                    continue
                }
            }

            var validAffectedEntities = if (floating.effect.dynamicGroupFilter != null) {
                // Rule 611.2c: re-evaluate filter dynamically to include entities that entered later.
                // "You" is the effect's controller, fixed at resolution — the source may have left
                // the battlefield (and with it its controller) or changed hands since.
                filterResolver.resolveAffectedEntities(
                    state,
                    floating.sourceId ?: EntityId("floating-${floating.id}"),
                    AffectsFilter.Generic(floating.effect.dynamicGroupFilter),
                    projectedValues,
                    youId = floating.controllerId
                )
            } else {
                // Floating effects normally target battlefield permanents, but a color-change
                // effect can target a spell on the stack (Blind Seer). Stack entities are valid
                // affected targets so the recolor projects onto the spell during resolution; an
                // entity that has since left both zones is dropped (its effect is now inert).
                floating.effect.affectedEntities.filter { entityId ->
                    state.getBattlefield().contains(entityId) || state.stack.contains(entityId)
                }.toSet()
            }

            // Per-affected "still attached to this entity" half of
            // [Duration.WhileSourceAttachedToAffected]: drop any affected entity the source is no
            // longer attached to (source moved to a different host, or detached). The latch-off is
            // handled by EndedDurationExpiryCheck so a re-attach can't resurrect it.
            if (floating.duration is Duration.WhileSourceAttachedToAffected) {
                val attachedTo = floating.sourceId?.let {
                    state.getEntity(it)
                        ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                        ?.targetId
                }
                validAffectedEntities = validAffectedEntities.filterTo(LinkedHashSet()) { it == attachedTo }
            }

            // "for as long as it has a [X] counter on it" (Ultima, Origin of Oblivion): keep only
            // affected entities that currently carry the counter. Per-frame gate; the latch-off is
            // in EndedDurationExpiryCheck so removing then re-adding the counter can't resurrect it.
            (floating.duration as? Duration.WhileAffectedHasCounter)?.let { dur ->
                validAffectedEntities = validAffectedEntities.filterTo(LinkedHashSet()) { id ->
                        (state.getEntity(id)?.get<CountersComponent>()?.getCount(dur.counterType) ?: 0) > 0
                    }
            }

            // [Duration.WhileAffectedAttachedToSource] (reconfigure's "isn't a creature while
            // attached", CR 702.151b): keep only affected attachments still attached to the source
            // host, which must still be on the battlefield. Latched off by EndedDurationExpiryCheck.
            if (floating.duration == Duration.WhileAffectedAttachedToSource) {
                validAffectedEntities = validAffectedEntities.filterTo(LinkedHashSet()) { id ->
                    GrantDurationGate.sourceGateHolds(state, floating.duration, floating.sourceId, id)
                }
            }

            // "for as long as it remains tapped" (Braided Net): keep only affected entities that
            // are currently tapped. Per-frame gate; the latch-off is in EndedDurationExpiryCheck
            // so untapping then re-tapping can't resurrect it (CR 611.2b).
            if (floating.duration is Duration.WhileAffectedTapped) {
                validAffectedEntities = validAffectedEntities.filterTo(LinkedHashSet()) { id ->
                    state.getEntity(id)?.has<TappedComponent>() == true
                }
            }

            // "for as long as that creature is enchanted" (Rootwater Matriarch): keep only affected
            // entities that currently have an Aura attached. Latched off by EndedDurationExpiryCheck.
            if (floating.duration == Duration.WhileAffectedEnchanted) {
                validAffectedEntities = validAffectedEntities.filterTo(LinkedHashSet()) { id ->
                    GrantDurationGate.isEnchanted(state, id)
                }
            }

            // The per-affected-entity power gate for
            // [Duration.WhileSourceTappedAndAffectedPowerAtMostSource] is deferred to a
            // post-Layer-7 fix-up in [project] — we can't compare projected power here
            // because Layer 7 hasn't run yet (and reading `state.projectedState` would
            // recurse). Include the effect now; the fix-up reverts control for any affected
            // entity whose final projected power exceeds the source's final projected power.

            // A dynamic group stays in even while it matches nothing: it carries its filter as
            // [ContinuousEffect.affectsFilter], so the post-Layer-2 and post-Layer-4 re-resolves pick
            // up a creature that becomes yours or becomes a creature this frame (a Threaten after
            // the effect resolved) — the pre-layer set above reads base control and types only.
            val dynamicGroup = floating.effect.dynamicGroupFilter
            if (validAffectedEntities.isNotEmpty() || dynamicGroup != null) {
                val modification = floating.effect.modification.toModification()
                effects.add(
                    ContinuousEffect(
                        sourceId = floating.sourceId ?: EntityId("floating-${floating.id}"),
                        timestamp = modification.collectionTimestamp(floating.timestamp),
                        modification = modification,
                        affectedEntities = validAffectedEntities,
                        affectsFilter = dynamicGroup?.let { AffectsFilter.Generic(it) },
                        // A conditional clause inside a durational grant ("becomes a creature with
                        // 'During your turn, this creature has first strike'"). Re-asked on every
                        // projection by EffectApplicator against the *source's* projected controller,
                        // so it goes dark on an opponent's turn or if the source is stolen — and
                        // comes back if that reverses. Distinct from the latching Duration.While…
                        // gates above.
                        sourceCondition = floating.effect.sourceCondition,
                        // "for as long as you control it" (e.g. suspend haste — CR 702.62a):
                        // the gate is applied after Layer 2, against the projected controller,
                        // so the effect drops the instant another player gains control.
                        controllerGate = if (floating.duration is Duration.WhileControlledByController) {
                            floating.controllerId
                        } else {
                            null
                        },
                        // "for as long as you control this [source]" (Aladdin, Scroll of Isildur I).
                        // Source-side mirror of [controllerGate]: drops the entire effect after Layer 2
                        // if the source's projected controller drifts (Threaten-style steal of the
                        // source, static control Aura, etc.). One-way: EndedDurationExpiryCheck removes
                        // the floating effect itself so regaining control does not re-apply.
                        sourceControllerGate = when (floating.duration) {
                            is Duration.WhileYouControlSource,
                            is Duration.WhileYouControlSourceAndSourceTapped -> floating.controllerId
                            else -> null
                        },
                        // Captured controller — lets a dynamic P/T (or other controller-dependent)
                        // effect still resolve a controller after its source has left the
                        // battlefield (Titania's Song's until-EOT linger).
                        controllerId = floating.controllerId,
                        // CR 611.2a: this effect was created by a resolved spell or ability, so it
                        // is independent of its source's abilities — stripping those abilities in
                        // Layer 6 must not retract it.
                        fromStaticAbility = false
                    )
                )
            }
        }

        // 3. Static abilities a permanent gained from a resolved effect ("target creature gains
        // 'This creature can't block' until end of turn"). Once gained, the ability is the
        // holder's own, so it lowers exactly as a printed one does — sourced from the holder,
        // filters resolved relative to it, and suppressed by the same lose-all-abilities rules
        // (fromStaticAbility). CR 613.7a: its timestamp is the later of the holder's and the grant's.
        for ((index, grant) in state.grantedStaticAbilities.withIndex()) {
            val grantTimestamp = grant.layerTimestamp ?: continue
            val holderId = grant.entityId
            if (!state.getBattlefield().contains(holderId)) continue
            if (!com.wingedsheep.engine.mechanics.durations.GrantDurationGate.holds(
                    state, holderId, grant.sourceId, grant.duration)) continue
            val holderTimestamp = state.getEntity(holderId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.TimestampComponent>()?.timestamp
                ?: grantTimestamp
            for (data in StaticAbilityHandler.lower(listOf(grant.ability))) {
                // Attack-as-though-hasty grants keep their dedicated post-layer pass in [project]:
                // that pass is the one that knows a face-down holder keeps an externally granted
                // permission, which the printed-static path deliberately drops.
                if (data.modification is Modification.CanAttackAsThoughHasty) continue
                effects.add(
                    ContinuousEffect(
                        sourceId = holderId,
                        timestamp = maxOf(holderTimestamp, grantTimestamp),
                        modification = data.modification,
                        affectedEntities = filterResolver.resolveAffectedEntities(state, holderId, data.affectsFilter, projectedValues),
                        sourceCondition = data.sourceCondition,
                        affectsFilter = data.affectsFilter,
                        // Namespaced so a multi-layer grant can't share a CR 613.6 lock with one of
                        // the holder's printed groups (both are keyed by the holder's id).
                        groupId = data.groupId?.let { "grant$index-$it" },
                        // This node represents gaining the ability itself, not an effect generated
                        // by the holder's ability. A later grant survives an earlier ability loss.
                        // A quality the effect only states isn't an ability either (CR 113.12): the
                        // holder losing its abilities, whenever it does, leaves it in place.
                        fromStaticAbility = grant.isAbility && data.modification !is Modification.GrantStaticAbility,
                        abilityGainedAt = grantTimestamp
                    )
                )
            }
        }

        return effects
    }

    /**
     * A static grant of an ability that generates a continuous effect of its own — a Rune's
     * Equipment has "Equipped creature gets +1/+1 and has trample". Each holder generates that
     * effect as if the ability were printed on it: sourced from the holder (so the holder losing
     * its abilities stops it), filters resolved relative to the holder, and timestamped at the later
     * of the holder's and the granter's (CR 613.7a). [ContinuousEffect.grantedBy] stops it when the
     * granter loses its abilities or the grant's own condition fails.
     */
    private fun addGrantedHolderEffects(
        state: GameState,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        grant: ContinuousEffect,
        holderEffects: List<ContinuousEffectData>,
        out: MutableList<ContinuousEffect>,
        holders: Set<EntityId> = grant.affectedEntities,
        fromLayer: Layer = Layer.COPY
    ) {
        val battlefield = state.getBattlefield()
        for (holderId in holders) {
            if (!battlefield.contains(holderId)) continue
            val holderTimestamp = state.getEntity(holderId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.TimestampComponent>()?.timestamp
                ?: grant.timestamp
            for (data in holderEffects) {
                if (data.modification.layer.ordinal < fromLayer.ordinal) continue
                out.add(
                    ContinuousEffect(
                        sourceId = holderId,
                        timestamp = maxOf(holderTimestamp, grant.timestamp),
                        modification = data.modification,
                        affectedEntities = filterResolver.resolveAffectedEntities(state, holderId, data.affectsFilter, projectedValues),
                        sourceCondition = data.sourceCondition,
                        affectsFilter = data.affectsFilter,
                        // Namespaced by granter so it can't share a CR 613.6 lock with the holder's own groups.
                        groupId = data.groupId?.let { "granted-${grant.sourceId.value}-$it" },
                        abilityGainedAt = grant.timestamp,
                        grantedBy = grant.sourceId,
                        grantedThrough = grant.modification as? Modification.GrantStaticAbility,
                        grantCondition = grant.sourceCondition
                    )
                )
            }
        }
    }

    /** The holder effects [regrantMovedHolders] retires, and the ones it adds. */
    private class HolderRegrant(
        private val retired: List<Triple<EntityId, Modification.GrantStaticAbility, Set<EntityId>>>,
        val added: List<ContinuousEffect>
    ) {
        /**
         * A Layer 5-7 holder effect of a grant whose holder has left its group. A granted multi-layer
         * effect that began in Layer 4 or earlier loses its later parts too: no printed group grant
         * lowers to a type-or-earlier holder effect plus a later one.
         */
        fun drops(effect: ContinuousEffect): Boolean {
            val through = effect.grantedThrough ?: return false
            if (effect.layer.ordinal < Layer.COLOR.ordinal) return false
            return retired.any { (granter, grant, holders) ->
                through === grant && effect.grantedBy == granter && effect.sourceId in holders
            }
        }
    }

    /**
     * For each group grant with holder effects whose group reads control or types, compares the
     * holders it was collected with against its group after Layers 2 and 4 ([grants] carries the
     * re-resolved, CR 613.6-locked sets). Null when no grant's holders moved — the usual case, which
     * costs one scan of [grants].
     */
    private fun regrantMovedHolders(
        state: GameState,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        grants: List<ContinuousEffect>,
        collected: List<ContinuousEffect>
    ): HolderRegrant? {
        var retired: MutableList<Triple<EntityId, Modification.GrantStaticAbility, Set<EntityId>>>? = null
        val added = mutableListOf<ContinuousEffect>()
        var holderEffectsByGranter: Map<EntityId, List<ContinuousEffect>>? = null
        for (grant in grants) {
            val mod = grant.modification as? Modification.GrantStaticAbility ?: continue
            // Holder effects are generated only for a battlefield permanent's printed grant, and
            // only those from Layer 5 on are re-derived.
            if (!grant.fromStaticAbility || grant.sourceId !in projectedValues ||
                mod.holderEffects.none { it.modification.layer.ordinal >= Layer.COLOR.ordinal }) continue
            val filter = grant.affectsFilter ?: continue
            if (!filterResolver.isTypeDependentFilter(filter) && !filterResolver.isControllerDependentFilter(filter)) continue
            val byGranter = holderEffectsByGranter
                ?: collected.filter { it.grantedThrough != null }.groupBy { it.grantedBy!! }.also { holderEffectsByGranter = it }
            val before = byGranter[grant.sourceId].orEmpty().mapNotNullTo(HashSet()) {
                if (it.grantedThrough === mod) it.sourceId else null
            }
            val after = grant.affectedEntities.filterTo(HashSet()) { it in projectedValues }
            if (before == after) continue
            val left = before - after
            val joined = after - before
            if (left.isNotEmpty()) {
                (retired ?: mutableListOf<Triple<EntityId, Modification.GrantStaticAbility, Set<EntityId>>>()
                    .also { retired = it }) += Triple(grant.sourceId, mod, left)
            }
            if (joined.isNotEmpty()) {
                addGrantedHolderEffects(state, projectedValues, grant, mod.holderEffects, added,
                    holders = joined, fromLayer = Layer.COLOR)
            }
        }
        if (retired == null && added.isEmpty()) return null
        return HolderRegrant(retired.orEmpty(), added)
    }

    /**
     * Post-Layer-7 gate for [Duration.WhileSourceTappedAndAffectedPowerAtMostSource]:
     * walk the floating effects with this duration, compare each affected entity's
     * final projected power to the source's final projected power, and revert the
     * controller to the entity's base [ControllerComponent] if the affected entity is
     * now stronger. Reverting to the base controller (rather than the previously-projected
     * controller) is correct for the single-control-changer case Old Man of the Sea covers;
     * if another control effect targets the same entity simultaneously, this gate hides it,
     * which is acceptable for the current SDK surface.
     *
     * This gate is the *instantaneous* view only — it hides the effect while the condition is
     * false but would re-apply it if power dropped back. The one-way half of CR 611.2b is
     * supplied by [com.wingedsheep.engine.mechanics.sba.permanent.EndedDurationExpiryCheck],
     * which physically removes the floating effect the moment the gate fails so it can never
     * restart.
     */
    private fun applyAffectedPowerAtMostSourceGate(
        state: GameState,
        projectedValues: MutableMap<EntityId, MutableProjectedValues>
    ) {
        for (floating in state.floatingEffects) {
            if (floating.duration !is Duration.WhileSourceTappedAndAffectedPowerAtMostSource) continue
            val sourceId = floating.sourceId ?: continue
            if (!state.getBattlefield().contains(sourceId)) continue
            if (state.getEntity(sourceId)?.has<TappedComponent>() != true) continue

            val sourcePower = projectedValues[sourceId]?.power ?: continue

            for (affectedId in floating.effect.affectedEntities) {
                if (!state.getBattlefield().contains(affectedId)) continue
                val affectedPower = projectedValues[affectedId]?.power ?: continue
                if (affectedPower > sourcePower) {
                    val baseController = state.getEntity(affectedId)
                        ?.get<ControllerComponent>()
                        ?.playerId
                    projectedValues[affectedId]?.controllerId = baseController
                }
            }
        }
    }

    private fun resolveCDAs(
        state: GameState,
        projectedValues: MutableMap<EntityId, MutableProjectedValues>,
        dynamicStatEntities: List<Pair<EntityId, CardComponent>>
    ) {
        if (dynamicStatEntities.isEmpty()) return

        val intermediateProjected = buildIntermediateProjectedState(state, projectedValues)
        val globalText = state.globalTextChanges
        for ((entityId, cardComponent) in dynamicStatEntities) {
            val values = projectedValues[entityId] ?: continue
            val controllerId = values.controllerId ?: continue
            val context = EffectContext(
                sourceId = entityId,
                controllerId = controllerId,
            )
            val baseStats = cardComponent.baseStats ?: continue
            val textReplacement = TextChanges.merge(globalText, state.getEntity(entityId)?.get<TextReplacementComponent>())

            fun resolveDynamicAmount(source: DynamicAmount): Int {
                val effective = if (textReplacement != null) {
                    source.applyTextReplacement(textReplacement)
                } else {
                    source
                }
                return dynamicAmountEvaluator.evaluate(state, effective, context, intermediateProjected)
            }

            when (val power = baseStats.power) {
                is CharacteristicValue.Dynamic ->
                    values.power = resolveDynamicAmount(power.source)
                is CharacteristicValue.DynamicWithOffset ->
                    values.power = resolveDynamicAmount(power.source) + power.offset
                is CharacteristicValue.Fixed -> {}
            }
            when (val toughness = baseStats.toughness) {
                is CharacteristicValue.Dynamic ->
                    values.toughness = resolveDynamicAmount(toughness.source)
                is CharacteristicValue.DynamicWithOffset ->
                    values.toughness = resolveDynamicAmount(toughness.source) + toughness.offset
                is CharacteristicValue.Fixed -> {}
            }
        }
    }

    /**
     * Grant CANT_BE_BLOCKED to every creature a [CantBeBlockedWhilePropertyAtMostComponent] affects
     * whose projected power (or toughness, per the component's flags) is at most its threshold —
     * Tetsuko Umezawa, Fugitive across its controller's creatures, Stature, Size Shifter on itself.
     *
     * Runs after every P/T layer, which is the whole point: this is a Layer 6-shaped ability whose
     * gate reads Layer 7 stats, so evaluating it during layer application would read the printed
     * P/T and the evasion would never switch off when the creature grows. Re-asked on every
     * projection, so it also comes back if the creature shrinks again.
     *
     * The affected set goes through [filterResolver] against the in-progress projection, so "you
     * control" follows the *projected* controller — a creature stolen this turn evades under its new
     * controller's Tetsuko, not its old one's.
     */
    private fun applyCantBeBlockedWhilePropertyAtMost(
        state: GameState,
        projectedValues: MutableMap<EntityId, MutableProjectedValues>
    ) {
        for (sourceId in state.getBattlefield()) {
            val grant = state.getEntity(sourceId)
                ?.get<CantBeBlockedWhilePropertyAtMostComponent>() ?: continue
            if (projectedValues[sourceId]?.let { it.lostAllAbilities || it.isFaceDown } == true) continue
            val affected = filterResolver.resolveAffectedEntities(
                state, sourceId, grant.affects, projectedValues
            )
            for (entityId in affected) {
                val values = projectedValues[entityId] ?: continue
                if (!values.types.contains("CREATURE")) continue
                val power = values.power
                val toughness = values.toughness
                val qualifies = (grant.checkPower && power != null && power <= grant.maxValue) ||
                    (grant.checkToughness && toughness != null && toughness <= grant.maxValue)
                if (qualifies) values.keywords.add(AbilityFlag.CANT_BE_BLOCKED.name)
            }
        }
    }
}

/** The zones "cards you own that aren't on the battlefield" reach (the stack is the spells half). */
private val OWNED_ZONES_OUTSIDE_BATTLEFIELD = listOf(Zone.HAND, Zone.LIBRARY, Zone.GRAVEYARD, Zone.EXILE, Zone.COMMAND)

private val creatureTypeSet: Set<String> = com.wingedsheep.sdk.core.Subtype.ALL_CREATURE_TYPES.toSet()

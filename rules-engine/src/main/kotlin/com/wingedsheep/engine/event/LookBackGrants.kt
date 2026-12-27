package com.wingedsheep.engine.event

import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.captureDeparture
import com.wingedsheep.engine.mechanics.matchesStaticGroup
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.mechanics.layers.LayerTimestamps
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.NumericKeywordValuesComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import kotlinx.serialization.Serializable

/**
 * The granted triggered abilities a permanent had immediately before it left the battlefield that
 * can't be read back off the game state afterwards — the look-back a dies / leaves-the-battlefield
 * ability needs (CR 603.10a).
 *
 * - [conditionalSelfGrantIds] — its own "has '…' as long as <condition>" grants whose condition
 *   held ([ConditionalSelfGrants]). By trigger time the permanent has no controller to evaluate the
 *   condition against.
 * - [attachmentGrantedTriggers] — the triggered abilities its Auras and Equipment granted it
 *   ("enchanted creature has 'When this creature dies, …'", [AttachmentGrantedTriggers]). By trigger
 *   time the attachment may be gone: put into the graveyard by the state-based action after its
 *   host's (CR 704.5m), destroyed in the same event, or — bestow — turned back into a creature.
 * - [ownGrantedReplacements] — the replacement effects other permanents granted it ("All Slivers
 *   have 'If this permanent would be put into a graveyard, …'", `GrantReplacementEffect`). Not a
 *   trigger, but the same look-back: replacements apply as the event would happen, so a Sliver
 *   destroyed in the same wipe as its granter still has the ability (the zone-change redirect
 *   reads it from here).
 * - [groupGrantedTriggers] — the triggered abilities other permanents' battlefield-wide statics
 *   gave it ("All Sliver creatures have 'Whenever a creature dealt damage by this creature this turn
 *   dies, …'", [GroupGrantedTriggers]). By trigger time the granter may have left in the same event
 *   — a Vampiric Sliver dying alongside the Sliver it granted the ability to.
 * - [providedTriggerGrants] — the other way round: the battlefield-wide trigger grants this
 *   permanent itself was handing out, with its layer timestamp ([providedAt]). A permanent that
 *   stays on the battlefield still had the ability when an event this one left during (or after)
 *   happened, so `TriggerDetector` lends the departed granter's grants back to the battlefield for
 *   that event (Vampiric Sliver's 2006-09-25 ruling; Fungus Sliver dying to the combat damage that
 *   also hit another Sliver).
 * - [event] — which simultaneous event the move belongs to: `GameState.nextObjectGeneration` as
 *   the look-back state stood. Every member of one event shares it, and a later event starts after
 *   an earlier one moved something, so its counter is higher. Optional replacements group the cards
 *   an owner may order on top of their library by it (`OptionalReplacements`), and
 *   `TriggerDetector` tells a granter that left in the same event from one that left before.
 * - [observerSelfGrantIds] — not the departing permanent's own: the conditional self-granted
 *   leaves-the-battlefield abilities of every permanent on the battlefield at the time
 *   ([ConditionalSelfGrants.observers]). A source that stays put is judged by the state before the
 *   event as well — Relic Vial's "as long as you control a Cleric" still holds for the dying Cleric.
 * - [permanent] — the permanent itself as it was then, for one of several leaving at once: its power
 *   with the bonus of a lord that leaves with it, its controller while the Aura that gave them
 *   control was still there. Null for a lone move. It becomes the exit snapshot, which doesn't
 *   carry it a second time.
 *
 * [ZoneTransitionService][com.wingedsheep.engine.handlers.effects.ZoneTransitionService] freezes
 * this onto the exit snapshot. A caller that moves several objects as one simultaneous event (a
 * board wipe, a state-based-action pass) one at a time takes it for all of them before the first
 * move ([frozen]) and hands each its own through `ZoneEntryOptions.lookBackGrants` — otherwise an
 * Aura moved before its host would already be missing from the host's look-back.
 */
@Serializable
data class LookBackGrants(
    val conditionalSelfGrantIds: List<AbilityId> = emptyList(),
    val attachmentGrantedTriggers: List<TriggeredAbility> = emptyList(),
    val observerSelfGrantIds: Map<EntityId, List<AbilityId>> = emptyMap(),
    val ownGrantedReplacements: List<ReplacementEffect> = emptyList(),
    val groupGrantedTriggers: List<TriggeredAbility> = emptyList(),
    val providedTriggerGrants: List<GrantTriggeredAbility> = emptyList(),
    val providedAt: Long? = null,
    val event: Long? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val permanent: EntitySnapshot? = null,
    /** Numeric keywords whose values depended on the battlefield at departure (soulshift X). */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val dynamicKeywordValues: Map<Keyword, Int> = emptyMap(),
) {
    companion object {
        /** The look-back grants of [entityId] as it stands in [state]. */
        fun of(
            state: GameState,
            entityId: EntityId,
            cardRegistry: CardRegistry,
            conditionEvaluator: ConditionEvaluator,
            observers: Map<EntityId, List<AbilityId>> = ConditionalSelfGrants.observers(state, cardRegistry, conditionEvaluator),
            statics: BattlefieldStaticsIndex = BattlefieldStaticsIndex.build(state, cardRegistry, conditionEvaluator.predicates),
        ): LookBackGrants {
            val provided = BattlefieldStaticsIndex.providedTriggerGrants(state, entityId, cardRegistry, conditionEvaluator)
            val dynamic = state.getEntity(entityId)?.get<NumericKeywordValuesComponent>()?.dynamic
            return LookBackGrants(
                // CR 603.10a. Freeze X before any other member of the simultaneous event leaves.
                dynamicKeywordValues = dynamic?.keys?.associateWith { keyword ->
                    val controller = state.projectedState.getController(entityId) ?: return@associateWith 0
                    conditionEvaluator.amounts.evaluate(
                        state, DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.KeywordValue(keyword)),
                        EffectContext(sourceId = entityId, controllerId = controller), state.projectedState
                    )
                }.orEmpty(),
                conditionalSelfGrantIds = ConditionalSelfGrants.activeIds(state, entityId, cardRegistry, conditionEvaluator),
                attachmentGrantedTriggers = AttachmentGrantedTriggers.of(
                    state,
                    entityId,
                    state.getEntity(entityId)?.get<AttachmentsComponent>()?.attachedIds.orEmpty(),
                    cardRegistry,
                    conditionEvaluator,
                ),
                observerSelfGrantIds = observers,
                ownGrantedReplacements = if (state.hasReplacementEffectGrants)
                    state.projectedState.getGrantedReplacementEffects(entityId) else emptyList(),
                groupGrantedTriggers = GroupGrantedTriggers.of(
                    state, entityId, statics.triggerGrantProviders, conditionEvaluator.predicates,
                    state.projectedState.abilitiesStrippedAt(entityId),
                ),
                providedTriggerGrants = provided,
                providedAt = if (provided.isEmpty()) null else LayerTimestamps.of(state, entityId),
                event = state.nextObjectGeneration,
            )
        }

        /**
         * [of] for each of [entityIds], taken from one [state] before any of them moves — the
         * look-back for a batch that leaves as one simultaneous event. Every member gets an entry,
         * grants or not, so each carries the event's [event].
         *
         * [withPermanents] freezes each [permanent] as well. Turn it off when something else happens
         * to the members between now and their moves, which their last-known information has to show.
         */
        fun frozen(
            state: GameState,
            entityIds: Collection<EntityId>,
            cardRegistry: CardRegistry,
            conditionEvaluator: ConditionEvaluator,
            withPermanents: Boolean = true,
        ): Map<EntityId, LookBackGrants> = buildMap {
            val observers = ConditionalSelfGrants.observers(state, cardRegistry, conditionEvaluator)
            val statics = BattlefieldStaticsIndex.build(state, cardRegistry, conditionEvaluator.predicates)
            val battlefield = if (withPermanents && entityIds.size > 1) state.getBattlefield().toSet() else emptySet()
            for (id in entityIds) {
                val grants = of(state, id, cardRegistry, conditionEvaluator, observers, statics)
                // A lone permanent is read off the state it leaves, which nothing has changed yet.
                put(id, if (id !in battlefield) grants
                    else grants.copy(permanent = captureDeparture(state, id, cardRegistry, conditionEvaluator.predicates)))
            }
        }
    }
}

/**
 * The triggered abilities granted to a permanent by the Auras / Equipment attached to it — a
 * [Scope.AttachedTo] [GrantTriggeredAbility], or one wrapped in a [ConditionalStaticAbility] whose
 * condition holds with the attachment as its source ("as long as enchanted permanent is X, it has
 * '…'", Essence Leak). A face-down attachment grants nothing (CR 708.2). One entry per granting
 * attachment, so two copies of the same Aura give the ability twice. It reads as the attachment
 * reads now, whatever changed the host's text (CR 612.3). A host that lost all abilities
 * keeps only the grants of attachments that became attached since (CR 613.7).
 */
internal object AttachmentGrantedTriggers {

    fun of(
        state: GameState,
        hostId: EntityId,
        attachmentIds: List<EntityId>,
        cardRegistry: CardRegistry,
        conditionEvaluator: ConditionEvaluator,
    ): List<TriggeredAbility> {
        if (attachmentIds.isEmpty()) return emptyList()
        val strippedAt = state.projectedState.abilitiesStrippedAt(hostId)
        val result = mutableListOf<TriggeredAbility>()
        for (attachmentId in attachmentIds) {
            val container = state.getEntity(attachmentId) ?: continue
            if (container.has<FaceDownComponent>()) continue
            if (!GrantDurationGate.survivesAbilityLoss(LayerTimestamps.of(state, attachmentId), strippedAt)) continue
            val card = container.get<CardComponent>() ?: continue
            val sourceDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            for (ability in sourceDef.script.effectiveStaticAbilities(classLevel).withTextChangesOf(state, attachmentId)) {
                when (ability) {
                    is GrantTriggeredAbility ->
                        if (ability.filter.scope is Scope.AttachedTo) result.add(ability.ability)

                    is ConditionalStaticAbility -> {
                        val grant = ability.ability as? GrantTriggeredAbility ?: continue
                        if (grant.filter.scope !is Scope.AttachedTo) continue
                        val controllerId = state.projectedState.getController(attachmentId) ?: continue
                        val context = EffectContext(sourceId = attachmentId, controllerId = controllerId)
                        if (conditionEvaluator.evaluate(state, ability.condition, context)) {
                            result.add(grant.ability)
                        }
                    }

                    else -> {}
                }
            }
        }
        return result
    }
}

/**
 * The triggered abilities other permanents' battlefield-wide [GrantTriggeredAbility] statics give a
 * permanent ("All Slivers have '…'", Hunter Sliver's provoke), from a provider list built in one
 * walk ([BattlefieldStaticsIndex.triggerGrantProviders]).
 *
 * The grant's filter is evaluated in full by [PredicateEvaluator.matchesStaticGroup] against the
 * projected state, with the granting permanent as "you" and the source — so a colour, card-type or
 * any other predicate constrains the grant exactly as the layer system's projection of the same
 * filter does. [strippedAt] is when the permanent last lost all abilities: a provider older than
 * that grants it nothing (CR 613.7).
 */
internal object GroupGrantedTriggers {

    fun of(
        state: GameState,
        entityId: EntityId,
        providers: List<TriggerIndex.GrantProviderEntry>,
        predicateEvaluator: PredicateEvaluator,
        strippedAt: Long?,
    ): List<TriggeredAbility> {
        if (providers.isEmpty()) return emptyList()
        if (state.getEntity(entityId)?.has<CardComponent>() != true) return emptyList()
        val projected = state.projectedState
        return buildList {
            for (entry in providers) {
                val gainedAt = entry.departed?.layerTimestamp ?: LayerTimestamps.of(state, entry.sourceEntityId)
                if (!GrantDurationGate.survivesAbilityLoss(gainedAt, strippedAt)) continue
                if (predicateEvaluator.matchesStaticGroup(
                        state, projected, entry.sourceEntityId, entityId, entry.grant.filter, entry.sourceControllerId
                    )) {
                    add(perGranter(state, entry))
                }
            }
        }
    }

    /**
     * Give a firing-capped granted ability ("This ability triggers only twice each turn") an id of
     * its own per granting permanent. The cap trackers are keyed by `(source, AbilityId)`, and every
     * copy of the granting card prints the same id — so without this, two Nadus' grants on one
     * creature would share one allowance. Per the Nadu, Winged Wisdom rulings each grant is a
     * separate ability with its own count.
     *
     * The id also names the granter's object *generation*: an [EntityId] survives zone changes, but
     * a permanent that leaves and returns is a new object (CR 400.7), and the ability the new object
     * grants is a different ability from the old one's. So a Tyvar the Bellicose or Nadu that leaves
     * and comes back the same turn grants a fresh "only once/twice each turn" allowance, even to a
     * creature whose ability from the old object already triggered (the Tyvar rulings). Uncapped
     * grants keep the printed id: nothing counts them.
     */
    private fun perGranter(state: GameState, entry: TriggerIndex.GrantProviderEntry): TriggeredAbility {
        val ability = entry.grant.ability
        if (ability.perTurnTriggerCap == null && !ability.triggersOnce) return ability
        val granterId = entry.sourceEntityId
        val generation = entry.departed?.generation ?: state.objectRef(granterId)?.generation ?: 0
        return ability.copy(id = ability.id.qualifiedBy("granted_${granterId.value}_g$generation"))
    }
}

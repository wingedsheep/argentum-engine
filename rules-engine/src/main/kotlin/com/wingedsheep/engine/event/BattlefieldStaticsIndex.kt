package com.wingedsheep.engine.event

import com.wingedsheep.engine.core.ConspiracyComponent
import com.wingedsheep.engine.core.activeConspiracies
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.battlefield.SuppressesWardForGroupComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope

/**
 * The battlefield-wide facts [TriggerAbilityResolver] needs for *every* entity whose triggered
 * abilities it resolves, gathered in one walk instead of one walk per entity.
 *
 * Resolving one entity's abilities used to open four separate `for (id in state.getBattlefield())`
 * loops — one for battlefield-scope [GrantWard] grants, one for ward suppressors (Nowhere to Run),
 * and two for Aura/Equipment grants attached to the entity. Ability resolution itself runs once per
 * battlefield permanent per trigger-detection pass, so those loops made detection O(battlefield²).
 *
 * Every one of them is looking for something the typical board does not contain, so [build] pays
 * one walk and the per-entity cost collapses to a lookup that usually finds nothing.
 *
 * [triggerGrantProviders] is the exception: it is not new work, it is `TriggerDetector`'s existing
 * grant-provider pass folded into the same walk, because it was scanning for a sibling of the same
 * `GrantX` shape over the same filtered entity set.
 */
class BattlefieldStaticsIndex private constructor(
    /**
     * Battlefield-scope [GrantTriggeredAbility] statics — the lord/sliver grants
     * [TriggerIndex.grantProviders] already existed to serve. Collected here because the loop that
     * finds them is character-for-character the one that finds the ward grants, and
     * `TriggerDetector` was walking the battlefield twice to run both.
     */
    val triggerGrantProviders: List<TriggerIndex.GrantProviderEntry>,
    /**
     * Battlefield-scope [GrantWard] statics — printed on a permanent or owned by an emblem
     * ([EmblemStaticAbilityComponent]) — with the granter's projected controller (needed to
     * evaluate "you control" / "an opponent controls" predicates) and its id (needed for
     * `excludeSelf`).
     */
    val wardGrantProviders: List<WardGrantProvider>,
    /**
     * Permanents carrying [SuppressesWardForGroupComponent] (Nowhere to Run), with the projected
     * controller their group filter reads as "you".
     */
    val wardSuppressors: List<WardSuppressor>,
    /**
     * Every permanent with an [AttachedToComponent], keyed by what it is attached to. Deliberately
     * unfiltered — consumers apply their own face-down / card-definition checks, exactly as they
     * did while scanning the battlefield themselves.
     */
    val attachmentsByTarget: Map<EntityId, List<EntityId>>
) {
    /** [gainedAt]: when the source gained the static from a resolved effect, null for one it has itself. */
    data class WardGrantProvider(
        val sourceId: EntityId,
        val grant: GrantWard,
        val sourceControllerId: EntityId,
        val gainedAt: Long? = null,
    )

    data class WardSuppressor(
        val sourceId: EntityId,
        val filters: List<GroupFilter>,
        val sourceControllerId: EntityId,
    )

    fun attachmentsOn(entityId: EntityId): List<EntityId> =
        attachmentsByTarget[entityId] ?: emptyList()

    /**
     * This index with [extra] trigger grants beside the battlefield's own — those of granters that
     * have since left but were on the battlefield when the event being checked happened (CR 603.10,
     * or 603.10a for a departure alongside them; see `TriggerDetector.detectTriggers`).
     */
    fun withTriggerGrantProviders(extra: List<TriggerIndex.GrantProviderEntry>): BattlefieldStaticsIndex =
        if (extra.isEmpty()) this
        else BattlefieldStaticsIndex(triggerGrantProviders + extra, wardGrantProviders, wardSuppressors, attachmentsByTarget)

    companion object {
        val EMPTY = BattlefieldStaticsIndex(emptyList(), emptyList(), emptyList(), emptyMap())

        fun build(state: GameState, cardRegistry: CardRegistry, predicateEvaluator: PredicateEvaluator): BattlefieldStaticsIndex {
            // Reused across the whole walk; ConditionEvaluator is stateless.
            val conditionEvaluator = predicateEvaluator.conditions
            var triggerGrants: MutableList<TriggerIndex.GrantProviderEntry>? = null
            var wardGrants: MutableList<WardGrantProvider>? = null
            var suppressors: MutableList<WardSuppressor>? = null
            var attachments: MutableMap<EntityId, MutableList<EntityId>>? = null

            val projected = state.projectedState

            val attachmentsOrSuppressors = state.anyEntityHas<AttachedToComponent>() ||
                state.anyEntityHas<SuppressesWardForGroupComponent>()
            if (attachmentsOrSuppressors) for (permanentId in state.getBattlefield()) {
                val container = state.getEntity(permanentId) ?: continue

                val attachedTo = container.get<AttachedToComponent>()?.targetId
                if (attachedTo != null) {
                    val map = attachments
                        ?: mutableMapOf<EntityId, MutableList<EntityId>>().also { attachments = it }
                    map.getOrPut(attachedTo) { mutableListOf() }.add(permanentId)
                }

                val suppressComponent = container.get<SuppressesWardForGroupComponent>()
                if (suppressComponent != null && !projected.hasNoPrintedAbilities(permanentId)) {
                    val controller = projected.getController(permanentId)
                    if (controller != null) {
                        (suppressors ?: mutableListOf<WardSuppressor>().also { suppressors = it })
                            .add(WardSuppressor(permanentId, suppressComponent.filters.withTextChangesOf(state, permanentId), controller))
                    }
                }
            }

            for (permanentId in projected.staticAbilityHolders(state, cardRegistry)) {
                forEachActiveGroupGrant(state, permanentId, cardRegistry, conditionEvaluator) { grant, sourceControllerId ->
                    when (grant) {
                        is GrantTriggeredAbility ->
                            (triggerGrants ?: mutableListOf<TriggerIndex.GrantProviderEntry>().also { triggerGrants = it })
                                .add(TriggerIndex.GrantProviderEntry(grant, sourceControllerId, permanentId))
                        is GrantWard ->
                            (wardGrants ?: mutableListOf<WardGrantProvider>().also { wardGrants = it })
                                .add(WardGrantProvider(permanentId, grant, sourceControllerId))
                        else -> Unit
                    }
                }
            }

            if (state.anyEntityHas<ConspiracyComponent>()) {
                for (player in state.turnOrder) for (source in state.activeConspiracies(player)) {
                    val grant = state.getEntity(source)?.get<ConspiracyComponent>()?.triggeredGrant ?: continue
                    (triggerGrants ?: mutableListOf<TriggerIndex.GrantProviderEntry>().also { triggerGrants = it })
                        .add(TriggerIndex.GrantProviderEntry(grant, player, source))
                }
            }

            // "Knights you control have ward {1}" on an emblem (Teferi Akosa of Zhalfir). The
            // emblem entity lives in no zone, so the battlefield walk above never reaches it; its
            // grant reads exactly like one printed on a permanent its controller controls.
            for (emblemId in state.emblems) {
                val container = state.getEntity(emblemId) ?: continue
                val statics = container.get<EmblemStaticAbilityComponent>() ?: continue
                val emblemControllerId = container.get<ControllerComponent>()?.playerId ?: continue
                for (ability in statics.abilities) {
                    if (ability is GrantWard && ability.filter.scope.usesProviderIndex()) {
                        (wardGrants ?: mutableListOf<WardGrantProvider>().also { wardGrants = it })
                            .add(WardGrantProvider(emblemId, ability, emblemControllerId))
                    }
                }
            }

            // A battlefield-scope GrantWard a permanent gained from a resolved effect reads like a
            // printed one on that permanent — the projection lowers the same record into the WARD
            // keyword, so the trigger has to come from it too (see TriggerAbilityResolver's
            // Scope.Self branch for the "this permanent gains ward" half).
            for (grant in projected.liveStaticGrants) {
                val ward = grant.ability as? GrantWard ?: continue
                if (!ward.filter.scope.usesProviderIndex() || grant.layerTimestamp == null) continue
                if (!state.getBattlefield().contains(grant.entityId)) continue
                val holderControllerId = projected.getController(grant.entityId) ?: continue
                (wardGrants ?: mutableListOf<WardGrantProvider>().also { wardGrants = it })
                    .add(WardGrantProvider(grant.entityId, ward, holderControllerId, grant.layerTimestamp))
            }

            if (triggerGrants == null && wardGrants == null && suppressors == null && attachments == null) {
                return EMPTY
            }

            return BattlefieldStaticsIndex(
                triggerGrantProviders = triggerGrants ?: emptyList(),
                wardGrantProviders = wardGrants ?: emptyList(),
                wardSuppressors = suppressors ?: emptyList(),
                attachmentsByTarget = attachments ?: emptyMap(),
            )
        }

        /**
         * The battlefield-scope [GrantTriggeredAbility] statics [permanentId] itself provides right
         * now ("All Slivers have '…'") — what it stops granting as it leaves. Frozen onto its exit
         * snapshot ([LookBackGrants.providedTriggerGrants]) so a trigger checked for an event before
         * it left (CR 603.10), or one that looks back to a departure alongside it (CR 603.10a), still
         * sees the grant.
         */
        fun providedTriggerGrants(
            state: GameState,
            permanentId: EntityId,
            cardRegistry: CardRegistry,
            conditionEvaluator: ConditionEvaluator,
        ): List<GrantTriggeredAbility> {
            var result: MutableList<GrantTriggeredAbility>? = null
            forEachActiveGroupGrant(state, permanentId, cardRegistry, conditionEvaluator) { grant, _ ->
                if (grant is GrantTriggeredAbility) {
                    (result ?: mutableListOf<GrantTriggeredAbility>().also { result = it }).add(grant)
                }
            }
            return result ?: emptyList()
        }

        /**
         * Each battlefield-scope [GrantTriggeredAbility] / [GrantWard] static [permanentId] has in
         * effect — not face down (CR 708.2), not stripped of its abilities, its condition holding —
         * with its projected controller, and reading as the permanent's text now does. Self and attachment grants have dedicated readers in
         * [TriggerAbilityResolver].
         */
        private inline fun forEachActiveGroupGrant(
            state: GameState,
            permanentId: EntityId,
            cardRegistry: CardRegistry,
            conditionEvaluator: ConditionEvaluator,
            action: (grant: StaticAbility, sourceControllerId: EntityId) -> Unit,
        ) {
            val container = state.getEntity(permanentId) ?: return
            val projected = state.projectedState
            if (container.has<FaceDownComponent>() || projected.hasLostAllAbilities(permanentId)) return
            val card = container.get<CardComponent>() ?: return
            val sourceControllerId = projected.getController(permanentId) ?: return
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: return
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            for (printed in cardDef.script.effectiveStaticAbilities(classLevel)) {
                val scope = when (val grant = if (printed is ConditionalStaticAbility) printed.ability else printed) {
                    is GrantTriggeredAbility -> grant.filter.scope
                    is GrantWard -> grant.filter.scope
                    else -> continue
                }
                if (!scope.usesProviderIndex()) continue
                val static = TextChanges.of(state, permanentId)?.let(printed::applyTextReplacement) ?: printed
                val grant = if (static is ConditionalStaticAbility) static.ability else static
                if (static is ConditionalStaticAbility && !conditionEvaluator.evaluate(
                        state, static.condition, EffectContext(sourceId = permanentId, controllerId = sourceControllerId)
                    )) continue
                action(grant, sourceControllerId)
            }
        }
    }
}

private fun Scope.usesProviderIndex(): Boolean = this != Scope.Self && this != Scope.AttachedTo

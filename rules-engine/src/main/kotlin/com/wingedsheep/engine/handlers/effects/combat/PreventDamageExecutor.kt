package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.handlers.CapturedObjectBinding
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DeflectDamageSourceChoiceContinuation
import com.wingedsheep.engine.core.DistributeDamageContinuation
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.PreventDamageFromChosenSourceContinuation
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ResolutionFilterBaker
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.mechanics.layers.addFloatingEffects
import com.wingedsheep.engine.mechanics.layers.createFloatingEffect
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.effects.PreventDamageEffect
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlin.reflect.KClass

/**
 * Unified executor for PreventDamageEffect.
 *
 * Dispatches to the appropriate floating effect creation based on the effect's parameters:
 * - amount-based vs prevent-all
 * - combat-only vs all-damage
 * - direction (to target, from target, both) or a recipient group
 * - source filter: any source, sources matching a filter, or one source chosen on resolution
 * - a reaction to the prevented damage (Deflecting Palm)
 */
class PreventDamageExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<PreventDamageEffect> {
    private val predicateEvaluator = amountEvaluator.predicates

    override val effectType: KClass<PreventDamageEffect> = PreventDamageEffect::class

    override fun execute(
        state: GameState,
        effect: PreventDamageEffect,
        context: EffectContext
    ): EffectResult = if (effect.dividedAmongTargets) divideAmongTargets(state, effect, context) else when (val sources = effect.sourceFilter) {
        // A chosen source needs a player decision before the shield exists.
        is PreventionSourceFilter.Chosen -> handleChosenSource(state, effect, sources.eligible, context)
        is PreventionSourceFilter.Matching -> {
            // The shield outlives this resolution, so a player the filter names through the
            // resolving context — "creatures target opponent controls" (Encircling Fissure) — is
            // pinned now; which creatures that player controls stays live at damage time.
            val baked = ResolutionFilterBaker.bake(sources.filter, context, state)
            val filter = bindChosenValues(state, baked, context)
            if (filter == null) {
                EffectResult.error(state, "No chosen creature type or color for a prevention shield from ${context.sourceId}")
            } else {
                createFloatingEffect(state, effect, filter, context)
            }
        }
        PreventionSourceFilter.AnySource -> createFloatingEffect(state, effect, sourceFilter = null, context)
        is PreventionSourceFilter.Specific -> handleSpecificSource(state, effect, sources.source, context)
        PreventionSourceFilter.TargetingRecipient -> handleTargetingRecipient(state, effect, context)
    }

    /**
     * "Prevent the next 5 damage that would be dealt this turn to any number of targets, divided as
     * you choose" (Angel of Salvation): one ordinary amount shield per target, each for its share.
     *
     * The shares are the ones announced with the targets (CR 601.2d), honored verbatim: a target
     * that became illegal is gone from the context's targets and its share is lost (CR 608.2b). With
     * none announced, a lone target takes the whole pool and several are divided among now — the
     * path a controller that submitted no split takes.
     */
    private fun divideAmongTargets(
        state: GameState,
        effect: PreventDamageEffect,
        context: EffectContext
    ): EffectResult {
        val pool = effect.amount
        if (pool == null || effect.direction != PreventionDirection.ToTarget ||
            effect.sourceFilter != PreventionSourceFilter.AnySource || effect.recipientGroup != null ||
            effect.recipientGroupIncludesController || effect.onPrevented != null || !effect.preventDamage ||
            effect.nextInstanceOnly || effect.halvePreventedDamage || effect.gainLifeFromColors.isNotEmpty() ||
            effect.toPlayersOnly
        ) {
            return EffectResult.error(
                state,
                "PreventDamageEffect.dividedAmongTargets supports only an amount shield to its targets from any source"
            )
        }
        val targets = context.targets.map { it.toEntityId() }.distinct()
        if (targets.isEmpty()) return EffectResult.success(state)

        val shares = context.damageDistribution
            ?: run {
                val total = amountEvaluator.evaluate(state, pool, context)
                if (total <= 0) return EffectResult.success(state)
                if (targets.size > 1) return askForDivision(state, effect, context, targets, total)
                mapOf(targets.single() to total)
            }
        return targets.fold(EffectResult.success(state)) { result, targetId ->
            createFloatingEffect(
                result.state,
                effect.copy(
                    target = EffectTarget.SpecificEntity(targetId),
                    amount = DynamicAmount.Fixed(shares[targetId] ?: 0),
                    dividedAmongTargets = false
                ),
                sourceFilter = null,
                context
            )
        }
    }

    private fun askForDivision(
        state: GameState,
        effect: PreventDamageEffect,
        context: EffectContext,
        targets: List<EntityId>,
        total: Int
    ): EffectResult {
        val decision = { decisionId: String -> DistributeDecision(
            id = decisionId,
            playerId = context.controllerId,
            prompt = AnnouncedDivision.prompt(effect, total, targets.size),
            context = DecisionContext(
                sourceId = context.sourceId,
                sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                phase = DecisionPhase.RESOLUTION
            ),
            totalAmount = total,
            targets = targets,
            minPerTarget = AnnouncedDivision.minPerTarget(effect),
            preventsDamage = true
        ) }
        val continuation = DistributeDamageContinuation(
            sourceId = context.sourceId,
            objectReferences = context.objectReferences,
            controllerId = context.controllerId,
            targets = targets,
            effect = effect,
            context = context
        )
        return EffectResult.from(state.suspendForDecision(decision, continuation, eventType = "DISTRIBUTE"))
    }

    /**
     * "If a spell or ability that targets that creature would cause a source to deal damage to
     * that creature this turn, prevent that damage" (Silhouette): an all-damage shield on one
     * recipient that only fires while the damage's cause — the innermost resolving spell or
     * ability — targets that recipient. Only the single-recipient, prevent-all shape lowers.
     */
    private fun handleTargetingRecipient(
        state: GameState,
        effect: PreventDamageEffect,
        context: EffectContext
    ): EffectResult {
        if (effect.direction != PreventionDirection.ToTarget || effect.amount != null ||
            effect.recipientGroup != null || effect.recipientGroupIncludesController ||
            effect.onPrevented != null || effect.gainLifeFromPrevented || effect.gainLifeFromColors.isNotEmpty() ||
            effect.toPlayersOnly || !effect.preventDamage || effect.halvePreventedDamage ||
            effect.nextInstanceOnly || effect.scope != PreventionScope.AllDamage
        ) {
            return EffectResult.error(
                state,
                "PreventDamageEffect with TargetingRecipient supports only a prevent-all shield on one recipient"
            )
        }
        val targetId = context.resolveTarget(effect.target, state) ?: return EffectResult.success(state)
        state.getEntity(targetId) ?: return EffectResult.success(state)
        val newState = state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.PreventAllDamageTo(onlyCausedByObjectTargetingIt = true),
            affectedEntities = setOf(targetId),
            duration = effect.duration,
            context = context,
            timestamp = state.timestamp
        )
        return EffectResult.success(newState)
    }

    /**
     * A shield on one recipient covering only the one object [source] names, bound to its id now:
     * - all damage from it for the shield's duration — "prevent all damage that would be dealt to
     *   this creature by target creature this turn" (Stonewise Fortifier);
     * - with `nextInstanceOnly`, the next instance only, capped at [PreventDamageEffect.amount] when
     *   given and spent either way — "~ deals 2 damage to that player. Prevent X of that damage"
     *   (Power Leak, `source = Self`).
     * Anything else fails rather than guess a scope. No object (a target that vanished) — no shield.
     */
    private fun handleSpecificSource(
        state: GameState,
        effect: PreventDamageEffect,
        source: EffectTarget,
        context: EffectContext
    ): EffectResult {
        val allFromSource = !effect.nextInstanceOnly && effect.amount == null
        if ((!effect.nextInstanceOnly && !allFromSource) || effect.direction != PreventionDirection.ToTarget ||
            effect.recipientGroup != null || effect.recipientGroupIncludesController ||
            effect.onPrevented != null || effect.gainLifeFromPrevented || effect.gainLifeFromColors.isNotEmpty() ||
            effect.toPlayersOnly || !effect.preventDamage || effect.halvePreventedDamage ||
            effect.scope != PreventionScope.AllDamage
        ) {
            return EffectResult.error(
                state,
                "PreventDamageEffect with a Specific source supports only an all-damage or next-instance shield on one recipient"
            )
        }
        // The source is read as a value, not acted on: a source that has already left (Power
        // Leak's Aura destroyed in response) still deals its damage through last-known
        // information, so the shield must still name it.
        val sourceId = (source as? EffectTarget.SingleEntity)?.let { TargetResolutionUtils.resolveEntity(it, context, state) }
            ?: context.resolveTarget(source, state)
            ?: return EffectResult.success(state)
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.success(state)
        val modification = if (allFromSource) {
            SerializableModification.PreventAllDamageFromSource(damageSourceId = sourceId)
        } else {
            val amount = effect.amount?.let { amountEvaluator.evaluate(state, it, context) }
            if (amount != null && amount <= 0) return EffectResult.success(state)
            SerializableModification.PreventNextDamageInstanceFromSource(damageSourceId = sourceId, maxAmount = amount)
        }
        // Pin the shield to the object (CR 400.7). The ability's own source is the incarnation
        // the ability came from — the identity its damage carries (DealDamageExecutor), even
        // after it has left — and anything else is the object as it is now.
        val sourceRef = context.chosenDamageReference(source, sourceId)
            ?: (if (source == EffectTarget.Self) context.objectReferences.origin else null)
            ?: state.objectRef(sourceId)
        val (effectId, withId) = state.newEntity()
        val floating = withId.createFloatingEffect(
            id = effectId,
            layer = Layer.ABILITY,
            modification = modification,
            affectedEntities = setOf(targetId),
            duration = effect.duration,
            context = context,
            timestamp = state.timestamp
        )
        val pinned = floating.copy(
            referencedObjects = floating.referencedObjects.filter { it.entityId != sourceId } + listOfNotNull(sourceRef)
        )
        return EffectResult.success(withId.addFloatingEffects(listOf(pinned)))
    }

    /**
     * A [PreventionSourceFilter.Matching] filter outlives the resolution that installs it, so a
     * predicate reading a choice is bound to that choice now and the shield keeps working after
     * the resolving context (and the ability's source) is gone:
     * - "a creature of the chosen type" (Circle of Solace) reads the type chosen off the source;
     * - "sources of the color of your choice" (Avacyn, Guardian Angel) reads the color chosen while
     *   this effect resolves (an enclosing `ChooseColorThen`). Only the color is pinned: whether
     *   a source has it is read when the damage would be dealt, so a source that turns that
     *   color later is covered. With no enclosing choice, the color chosen as the source
     *   entered is read instead (see [chosenColorFor]).
     * Null when the filter asks for a choice that was never made.
     */
    private fun bindChosenValues(
        state: GameState,
        filter: GameObjectFilter,
        context: EffectContext
    ): GameObjectFilter? {
        val predicates = filter.cardPredicates
        val needsType = CardPredicate.HasChosenSubtype in predicates
        val needsColor = CardPredicate.HasChosenColor in predicates
        if (!needsType && !needsColor) return filter
        val chosenType = if (needsType) context.sourceId?.let { state.getEntity(it) }?.chosenSubtype() ?: return null else null
        val chosenColor = if (needsColor) chosenColorFor(state, context) ?: return null else null
        return filter.copy(
            cardPredicates = predicates.map {
                when {
                    it == CardPredicate.HasChosenSubtype && chosenType != null -> CardPredicate.HasSubtype(Subtype(chosenType))
                    it == CardPredicate.HasChosenColor && chosenColor != null -> CardPredicate.HasColor(chosenColor)
                    else -> it
                }
            }
        )
    }

    /**
     * "The chosen color" for a shield being created: the color chosen while this effect resolves
     * (an enclosing `ChooseColorThen`) wins; otherwise the color chosen as the ability's source
     * entered the battlefield ("As this enchantment enters, choose a color" — Story Circle), read
     * from its last-known information when it has left play with the ability on the stack.
     */
    private fun chosenColorFor(state: GameState, context: EffectContext) =
        context.chosenColor ?: context.sourceId?.let {
            com.wingedsheep.engine.state.components.stack.sourceChosenColors(
                state, it, context.lastKnownSourceSnapshot
            ).firstOrNull()
        }

    private fun handleChosenSource(
        state: GameState,
        effect: PreventDamageEffect,
        eligible: GameObjectFilter,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId
        // Every source CR 609.7a allows is offered, if it matches the eligibility filter — "an artifact source of your
        // choice" (Circle of Protection: Artifacts), "a source that shares a color with the mana
        // spent" (Protective Sphere: colored sources). Permanents are judged on projected state and
        // stack spells, which have no projection, on their base characteristics. The filter is
        // evaluated *relative to the ability's source*, so it can name something hanging off it —
        // "the card exiled with this artifact" (Mourner's Shield).
        val bound = bindChosenValues(state, eligible, context) ?: return EffectResult.success(state)
        // Not this ability's own spent source (a sacrificed Dark Sphere): naming it would do nothing.
        val own = context.objectReferences.source
        val choices = damageSourceChoices(state).filter {
            (it.reference != own || state.isCurrentObject(it.reference)) && it.matches(state, bound, context, predicateEvaluator)
        }
        if (choices.isEmpty()) return EffectResult.success(state)
        // Whether it shares a color with another card is settled now: that card may be gone by then.
        val recheck = bound.takeUnless { it == GameObjectFilter.Any || it.cardPredicates.any { p -> p is CardPredicate.SharesColorWith } }

        if (effect.amount != null && (effect.onPrevented != null || effect.recipientGroup != null ||
                effect.recipientGroupIncludesController || effect.gainLifeFromPrevented)
        ) {
            // A capped pool keyed to the chosen source: "prevent the next 3 damage that a source of
            // your choice would deal to you and/or permanents you control this turn. If damage is
            // prevented this way, ~ deals that much damage to any target" (Refraction Trap). The
            // shared-pool shape is Divine Deflection's, narrowed to one source; the reaction keeps
            // the targets chosen as the spell was cast.
            if (!effect.preventDamage || effect.nextInstanceOnly || effect.halvePreventedDamage ||
                effect.gainLifeFromColors.isNotEmpty() || effect.direction != PreventionDirection.ToTarget ||
                effect.toPlayersOnly || effect.duration != com.wingedsheep.sdk.scripting.Duration.EndOfTurn
            ) {
                return EffectResult.error(
                    state,
                    "A chosen-source amount shield prevents the next N damage to its recipients this turn; " +
                        "preventDamage = false, nextInstanceOnly, halve, gainLifeFromColors, toPlayersOnly, " +
                        "another duration and FromTarget aren't supported"
                )
            }
            val isGroup = effect.recipientGroup != null || effect.recipientGroupIncludesController
            val targetId = if (isGroup) controllerId else context.resolveTarget(effect.target, state)
                ?: return EffectResult.error(state, "Could not resolve target for PreventDamageEffect with ChosenSource")
            val amount = amountEvaluator.evaluate(state, effect.amount!!, context)
            if (amount <= 0) return EffectResult.success(state)
            val continuation = PreventDamageFromChosenSourceContinuation(
                controllerId = controllerId,
                targetId = targetId,
                amount = amount,
                sourceId = context.sourceId,
                objectReferences = context.objectReferences,
                sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                combatOnly = effect.scope == PreventionScope.CombatOnly,
                recipientGroup = effect.recipientGroup,
                groupIncludesController = effect.recipientGroupIncludesController,
                controllerGainsLife = effect.gainLifeFromPrevented,
                onPrevented = effect.onPrevented,
                onPreventedTargets = if (effect.onPrevented != null) context.targets else emptyList(),
                onPreventedNamedTargets = if (effect.onPrevented != null) context.pipeline.namedTargets else emptyMap(),
                onPreventedBound = if (effect.onPrevented == null) emptyList() else frozenBindings(state, context),
                choices = choices,
                eligibleSource = recheck,
            )
            return chooseDamageSource(state, context, choices, continuation)
        } else if (effect.onPrevented != null && !effect.nextInstanceOnly) {
            // Reaction path (Deflecting Palm, New Way Forward): on prevention, run an arbitrary
            // follow-up effect keyed to the prevented amount (reflect, draw, …).
            val continuation = DeflectDamageSourceChoiceContinuation(
                controllerId = controllerId,
                sourceId = context.sourceId,
            objectReferences = context.objectReferences,
                sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                onPrevented = effect.onPrevented,
                preventDamage = effect.preventDamage,
                choices = choices,
                eligibleSource = recheck,
            )
            return chooseDamageSource(state, context, choices, continuation)
        } else {
            // A recipient shield, optionally with a reaction applied during prevention itself.
            //
            // `direction = FromTarget` with no amount means the prevention has no recipient clause at
            // all — "prevent all damage that would be dealt this turn by a source of your choice"
            // (Mourner's Shield) rather than "…dealt to you by a source of your choice" (Samite
            // Ministration). The shield then keys on the chosen source, so there is no recipient to
            // resolve and `effect.target` is irrelevant.
            val silenceChosenSource =
                effect.direction == PreventionDirection.FromTarget && effect.amount == null
            // Only the source-side silence shield can tell combat from noncombat damage; the
            // recipient shields would prevent both, so a combat-only one fails instead.
            if (effect.scope == PreventionScope.CombatOnly && !silenceChosenSource) {
                return EffectResult.error(
                    state,
                    "PreventDamageEffect with a Chosen source supports CombatOnly only as a FromTarget, prevent-all shield"
                )
            }
            // The recipientless next-instance shield (Penance) prevents the whole event and gains nothing.
            if (silenceChosenSource && effect.nextInstanceOnly &&
                (effect.halvePreventedDamage || effect.gainLifeFromColors.isNotEmpty())
            ) {
                return EffectResult.error(
                    state,
                    "PreventDamageEffect with a Chosen source supports halving and life gain only with a recipient"
                )
            }
            // Only the whole-next-instance shield covers a recipient group (Shadowbane).
            if ((effect.recipientGroup != null || effect.recipientGroupIncludesController) &&
                (!effect.nextInstanceOnly || effect.amount != null || effect.halvePreventedDamage || effect.onPrevented != null)
            ) {
                return EffectResult.error(
                    state,
                    "PreventDamageEffect with a Chosen source supports a recipient group only as a plain next-instance shield"
                )
            }
            val targetId = if (silenceChosenSource) {
                controllerId
            } else {
                context.resolveTarget(effect.target, state)
                    ?: return EffectResult.error(state, "Could not resolve target for PreventDamageEffect with ChosenSource")
            }
            val amount = effect.amount?.let { amountEvaluator.evaluate(state, it, context) }
            if (amount != null && amount <= 0) return EffectResult.success(state)

            val continuation = PreventDamageFromChosenSourceContinuation(
                controllerId = controllerId,
                targetId = targetId,
                silenceChosenSource = silenceChosenSource,
                amount = amount,
                gainLifeFromColors = effect.gainLifeFromColors.map { it.name }.toSet(),
                recipientGroup = effect.recipientGroup,
                groupIncludesController = effect.recipientGroupIncludesController,
                sourceId = context.sourceId,
                objectReferences = context.objectReferences,
                sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                nextInstanceOnly = effect.nextInstanceOnly,
                onPrevented = effect.onPrevented,
                halvePreventedDamage = effect.halvePreventedDamage,
                combatOnly = effect.scope == PreventionScope.CombatOnly,
                choices = choices,
                eligibleSource = recheck,
            )
            return chooseDamageSource(state, context, choices, continuation)
        }
    }

    /**
     * @param sourceFilter the bound [PreventionSourceFilter.Matching] filter, or null for a shield
     *   covering every source.
     */
    private fun createFloatingEffect(
        state: GameState,
        effect: PreventDamageEffect,
        sourceFilter: GameObjectFilter?,
        context: EffectContext
    ): EffectResult {
        // A targeted source shield: "the next time target creature would deal damage this turn,
        // prevent that damage", with a linked reaction (Awe Strike) or without one (Dazzling
        // Reflection). Spent by the source's next damage event, whichever recipients it hits.
        val plainNextInstanceFromTarget = effect.onPrevented == null && effect.nextInstanceOnly &&
            sourceFilter == null && effect.amount == null && effect.preventDamage &&
            !effect.halvePreventedDamage && !effect.gainLifeFromPrevented && effect.gainLifeFromColors.isEmpty() &&
            effect.recipientGroup == null && !effect.recipientGroupIncludesController
        if (effect.direction == PreventionDirection.FromTarget && (effect.onPrevented != null || plainNextInstanceFromTarget)) {
            val targetId = context.resolveTarget(effect.target, state)
                ?: return EffectResult.success(state)
            // A departed token can still deal damage through an ability on the stack.
            val chosenSourceRef = context.chosenDamageReference(effect.target, targetId)
            if (chosenSourceRef == null && state.getEntity(targetId) == null) return EffectResult.success(state)
            val newState = state.installPreventAndReactShield(
                damageSourceId = targetId,
                chosenSourceRef = chosenSourceRef,
                protectedEntityId = null,
                controllerId = context.controllerId,
                effectSourceId = context.sourceId,
                effectSourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                onPrevented = effect.onPrevented,
                preventDamage = effect.preventDamage,
                objectReferences = context.objectReferences,
                combatOnly = effect.scope == PreventionScope.CombatOnly,
                playersOnly = effect.toPlayersOnly,
                duration = effect.duration
            )
            return EffectResult.success(newState)
        }

        // Only the prevent-and-react source shield above can tell a player recipient from a
        // permanent one; any other lowering would prevent damage to the wrong recipients.
        if (effect.toPlayersOnly) {
            return EffectResult.error(
                state,
                "PreventDamageEffect.toPlayersOnly needs direction = FromTarget with nextInstanceOnly or an onPrevented reaction"
            )
        }

        // Determine affected entities
        val affectedEntities: Set<EntityId>
        val modification: SerializableModification

        when {
            // A capped pool shared by a recipient group: "prevent the next X damage that would be
            // dealt to you and/or permanents you control this turn. If damage is prevented this way,
            // ~ deals that much damage to any target" (Divine Deflection). The protected player
            // splits the pool across simultaneous damage as it would be dealt — one player decides
            // for the whole pool, so the group is meant to be the controller's own permanents.
            (effect.recipientGroup != null || effect.recipientGroupIncludesController) && effect.amount != null -> {
                if (sourceFilter != null || !effect.preventDamage || effect.nextInstanceOnly ||
                    effect.halvePreventedDamage || effect.gainLifeFromColors.isNotEmpty() ||
                    effect.direction != PreventionDirection.ToTarget
                ) {
                    return EffectResult.error(
                        state,
                        "A recipient-group amount shield prevents the next N damage from any source; " +
                            "a source filter, preventDamage = false, nextInstanceOnly, halve, gainLifeFromColors and FromTarget aren't supported"
                    )
                }
                val amount = amountEvaluator.evaluate(state, effect.amount!!, context)
                if (amount <= 0) return EffectResult.success(state)
                affectedEntities = emptySet()
                modification = SerializableModification.PreventNextDamage(
                    amount,
                    recipientGroup = effect.recipientGroup,
                    groupIncludesController = effect.recipientGroupIncludesController,
                    controllerGainsLife = effect.gainLifeFromPrevented,
                    combatOnly = effect.scope == PreventionScope.CombatOnly,
                    onPrevented = effect.onPrevented,
                    onPreventedTargets = if (effect.onPrevented != null) context.targets else emptyList(),
                    onPreventedNamedTargets = if (effect.onPrevented != null) context.pipeline.namedTargets else emptyMap(),
                    onPreventedBound = if (effect.onPrevented == null) emptyList() else frozenBindings(state, context),
                )
            }

            // Recipient-side prevention: "prevent all damage that would be dealt to creatures you
            // control this turn", and the two shapes that include the player — "to you and creatures
            // you control" (group + flag) and "to you" alone (flag, no group; Scarecrow). No specific
            // affected entity is stored; the recipient filter is evaluated against projected state at
            // damage time with the shield controller as "you".
            effect.recipientGroup != null || effect.recipientGroupIncludesController -> {
                // The group shield prevents all covered damage and nothing else; a reaction riding
                // it must not hide a shape it would silently ignore (Eye for an Eye's "still
                // deals that damage", a next-instance or halving shield). A capped amount is the
                // shared pool above.
                if (effect.onPrevented != null && (!effect.preventDamage ||
                        effect.nextInstanceOnly || effect.halvePreventedDamage || effect.gainLifeFromPrevented)
                ) {
                    return EffectResult.error(
                        state,
                        "A recipient-side shield with onPrevented prevents all covered damage; " +
                            "preventDamage = false, nextInstanceOnly, halvePreventedDamage and gainLifeFromPrevented aren't supported"
                    )
                }
                affectedEntities = emptySet()
                modification = SerializableModification.PreventAllDamageToGroup(
                    filter = effect.recipientGroup,
                    combatOnly = effect.scope == PreventionScope.CombatOnly,
                    includesController = effect.recipientGroupIncludesController,
                    // "… by creatures" — a Matching source filter narrows the shield to matching
                    // damage sources.
                    sourceFilter = sourceFilter,
                    // "For each 1 damage prevented this way, …" (Inkshield).
                    onPrevented = effect.onPrevented,
                    // "… you may have Channel Harm deal that much damage to target creature": the
                    // rest names targets chosen as the spell was cast, so they ride the shield.
                    onPreventedTargets = if (effect.onPrevented != null) context.targets else emptyList(),
                    onPreventedNamedTargets = if (effect.onPrevented != null) context.pipeline.namedTargets else emptyMap(),
                    onPreventedBound = if (effect.onPrevented == null) emptyList() else frozenBindings(state, context),
                )
            }

            // "The next time a creature of the chosen type would deal damage to you this turn,
            // prevent that damage" (Circle of Solace): a single-instance shield on the target,
            // spent by the first damage from any matching source.
            sourceFilter != null && effect.nextInstanceOnly &&
            effect.direction == PreventionDirection.ToTarget -> {
                val targetId = context.resolveTarget(effect.target, state)
                    ?: return EffectResult.success(state)
                affectedEntities = setOf(targetId)
                modification = SerializableModification.PreventNextDamageFromMatching(sourceFilter)
            }

            // "Prevent all damage that would be dealt to that creature this turn by colorless
            // sources" (Lithomancer's Focus): a prevent-all shield on one recipient that only
            // covers damage from matching sources. The recipient is pinned now; which sources match
            // is read at damage time.
            sourceFilter != null && effect.direction == PreventionDirection.ToTarget &&
            effect.amount == null && !effect.nextInstanceOnly && effect.preventDamage &&
            !effect.halvePreventedDamage && !effect.gainLifeFromPrevented &&
            effect.gainLifeFromColors.isEmpty() &&
            // The Controller default is Fog's untargeted shape; "to you by <sources>" is
            // `alsoToYou`, so it stays an error here rather than a second spelling.
            effect.target != EffectTarget.Controller -> {
                val targetId = context.resolveTarget(effect.target, state)
                    ?: return EffectResult.success(state)
                state.getEntity(targetId) ?: return EffectResult.success(state)
                affectedEntities = setOf(targetId)
                modification = preventAllTo(state, effect, context, sourceFilter)
            }

            // Prevent all damage — not just combat damage — that a group of sources would deal,
            // with no recipient clause ("prevent all damage that would be dealt by creatures this
            // turn", Ethereal Haze), optionally gaining the controller life for what it prevents
            // (Chant of Vitu-Ghazi). A life-gaining combat-only shield rides the same modification,
            // since only it knows how to credit the prevented amount.
            sourceFilter != null && effect.direction == PreventionDirection.FromTarget &&
            (effect.scope == PreventionScope.AllDamage || effect.gainLifeFromPrevented) -> {
                affectedEntities = emptySet()
                modification = SerializableModification.PreventAllDamageFromGroup(
                    filter = sourceFilter,
                    combatOnly = effect.scope == PreventionScope.CombatOnly,
                    controllerGainsLife = effect.gainLifeFromPrevented
                )
            }

            // Prevent combat damage from a group (e.g., non-Soldier creatures)
            sourceFilter != null && effect.direction == PreventionDirection.FromTarget -> {
                affectedEntities = emptySet()
                modification = SerializableModification.PreventCombatDamageFromGroup(sourceFilter)
            }

            // Any other Matching shape over one recipient (a capped amount, a halving or
            // life-gaining shield) has no lowering. Fail rather than guess a scope.
            sourceFilter != null -> {
                return EffectResult.error(
                    state,
                    "PreventDamageEffect with a Matching source filter needs a recipient group, " +
                        "the controller as recipient, FromTarget, nextInstanceOnly, or a prevent-all shield on one target"
                )
            }

            // Global combat damage prevention ("prevent all combat damage this turn", Fog).
            // The Effects.PreventAllCombatDamage() facade leaves `target` at its
            // EffectTarget.Controller default; an explicit target means the targeted
            // combat-only shield below.
            effect.scope == PreventionScope.CombatOnly &&
            effect.direction == PreventionDirection.ToTarget &&
            effect.amount == null &&
            effect.target == EffectTarget.Controller -> {
                affectedEntities = emptySet()
                modification = SerializableModification.PreventAllCombatDamage
            }

            // Targeted combat-only prevention ("prevent all combat damage that would be
            // dealt to it this turn", Fleeting Flight).
            effect.scope == PreventionScope.CombatOnly &&
            effect.direction == PreventionDirection.ToTarget &&
            effect.amount == null -> {
                rejectReactionBesidesPreventAll(state, effect)?.let { return it }
                val targetId = context.resolveTarget(effect.target, state)
                    ?: return EffectResult.success(state)
                state.getEntity(targetId) ?: return EffectResult.success(state)
                affectedEntities = setOf(targetId)
                modification = preventAllTo(state, effect, context)
            }

            // Bidirectional combat damage prevention (to and by target)
            effect.direction == PreventionDirection.Both -> {
                val targetId = context.resolveTarget(effect.target, state)
                    ?: return EffectResult.success(state)
                state.getEntity(targetId) ?: return EffectResult.success(state)
                affectedEntities = setOf(targetId)
                modification = SerializableModification.PreventCombatDamageToAndBy
            }

            // Prevent all damage FROM target (silencing)
            effect.direction == PreventionDirection.FromTarget &&
            effect.amount == null -> {
                val targetId = context.resolveTarget(effect.target, state)
                    ?: return EffectResult.success(state)
                state.getEntity(targetId) ?: return EffectResult.success(state)
                affectedEntities = setOf(targetId)
                modification = SerializableModification.PreventAllDamageDealtBy(
                    combatOnly = effect.scope == PreventionScope.CombatOnly,
                    controllerGainsLife = effect.gainLifeFromPrevented
                )
            }

            // Amount-based prevention (prevent next N damage to target), optionally gaining the
            // controller life for what it prevents (Candles' Glow), optionally combat-only
            // (Decorated Griffin).
            effect.amount != null -> {
                // A source's ability on the stack can still deal damage after the source
                // leaves. Pin its original object reference when the shield is created.
                val fromSource = effect.direction == PreventionDirection.FromTarget
                val targetId = if (fromSource && effect.target == EffectTarget.Self) {
                    context.sourceId ?: return EffectResult.success(state)
                } else context.resolveTarget(effect.target, state) ?: return EffectResult.success(state)
                val effectAmount = effect.amount!!
                val amount = amountEvaluator.evaluate(state, effectAmount, context)
                if (amount <= 0) return EffectResult.success(state)
                // A reaction on the amount shield must not hide a shape it would ignore.
                if (effect.onPrevented != null && (!effect.preventDamage || effect.nextInstanceOnly ||
                        effect.halvePreventedDamage || effect.direction != PreventionDirection.ToTarget)
                ) {
                    return EffectResult.error(
                        state,
                        "An amount shield with onPrevented prevents the next N damage to its target; " +
                            "preventDamage = false, nextInstanceOnly, halvePreventedDamage and FromTarget aren't supported"
                    )
                }
                // "Prevent the next N damage this source would deal" follows the source
                // across recipients. A recipient shield would instead protect the source.
                affectedEntities = if (fromSource) emptySet() else setOf(targetId)
                modification = SerializableModification.PreventNextDamage(
                    amount,
                    onlyFromSource = targetId.takeIf { fromSource },
                    controllerGainsLife = effect.gainLifeFromPrevented,
                    combatOnly = effect.scope == PreventionScope.CombatOnly,
                    // "If damage is prevented this way, Acolyte's Reward deals that much damage to
                    // any target": the reaction names targets chosen as the spell was cast.
                    onPrevented = effect.onPrevented,
                    onPreventedTargets = if (effect.onPrevented != null) context.targets else emptyList(),
                    onPreventedNamedTargets = if (effect.onPrevented != null) context.pipeline.namedTargets else emptyMap(),
                    onPreventedBound = if (effect.onPrevented == null) emptyList() else frozenBindings(state, context),
                )
            }

            // Prevent all damage TO target, optionally with a reaction ("for each 1 damage prevented
            // this way, put a +1/+1 counter on that creature", Brace for Impact).
            effect.direction == PreventionDirection.ToTarget &&
            effect.scope == PreventionScope.AllDamage -> {
                rejectReactionBesidesPreventAll(state, effect)?.let { return it }
                val targetId = context.resolveTarget(effect.target, state)
                    ?: return EffectResult.success(state)
                state.getEntity(targetId) ?: return EffectResult.success(state)
                affectedEntities = setOf(targetId)
                modification = preventAllTo(state, effect, context)
            }

            else -> {
                return EffectResult.error(state, "Unsupported PreventDamageEffect configuration")
            }
        }

        // A reaction only runs where the lowering keeps it; any other shape would drop it silently
        // and the card would read as a plain prevention.
        val keepsReaction = (modification as? SerializableModification.PreventAllDamageToGroup)?.onPrevented != null ||
            (modification as? SerializableModification.PreventAllDamageTo)?.onPrevented != null ||
            (modification as? SerializableModification.PreventNextDamage)?.onPrevented != null
        if (effect.onPrevented != null && !keepsReaction) {
            return EffectResult.error(
                state,
                "PreventDamageEffect.onPrevented needs a Chosen source, FromTarget, a recipient-side shield (to you / to a group), " +
                    "or an amount or prevent-all shield on one target"
            )
        }

        val newState = state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = modification,
            affectedEntities = affectedEntities,
            duration = effect.duration,
            context = context,
            timestamp = state.timestamp
        )

        return EffectResult.success(newState)
    }

    /** The prevent-all shield on one recipient, with its reaction and the targets that names. */
    private fun preventAllTo(
        state: GameState,
        effect: PreventDamageEffect,
        context: EffectContext,
        sourceFilter: GameObjectFilter? = null,
    ): SerializableModification.PreventAllDamageTo {
        val shield = SerializableModification.PreventAllDamageTo(
            combatOnly = effect.scope == PreventionScope.CombatOnly,
            sourceFilter = sourceFilter,
        )
        return if (effect.onPrevented == null) shield else shield.copy(
            onPrevented = effect.onPrevented,
            onPreventedTargets = context.targets,
            onPreventedNamedTargets = context.pipeline.namedTargets,
            onPreventedBound = frozenBindings(state, context),
        )
    }

    /** A reaction riding a prevent-all shield on one recipient must not hide a shape it would ignore. */
    private fun rejectReactionBesidesPreventAll(state: GameState, effect: PreventDamageEffect): EffectResult? =
        if (effect.onPrevented != null && (!effect.preventDamage || effect.nextInstanceOnly ||
                effect.halvePreventedDamage || effect.gainLifeFromPrevented || effect.gainLifeFromColors.isNotEmpty())
        ) {
            EffectResult.error(
                state,
                "A prevent-all shield on one target with onPrevented supports no preventDamage = false, nextInstanceOnly, " +
                    "halvePreventedDamage or life gain"
            )
        } else null

    /** Pins each battlefield target the reaction may name to the object it is now (CR 400.7). */
    private fun frozenBindings(state: GameState, context: EffectContext): List<CapturedObjectBinding> =
        (context.targets + context.pipeline.namedTargets.values).mapNotNull { t ->
            (t as? ChosenTarget.Permanent)?.entityId?.takeIf { it in state.getBattlefield() }
        }.distinct().map { CapturedObjectBinding(it, state.objectRef(it)) }
}

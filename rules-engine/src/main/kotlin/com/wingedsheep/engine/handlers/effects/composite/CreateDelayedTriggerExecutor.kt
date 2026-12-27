package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.event.TRIGGER_SCOPED_COLLECTIONS
import com.wingedsheep.engine.handlers.CapturedObjectBinding
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicManaEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAllCountersOfTypeEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.CantBeRegeneratedEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.DealDamagePerEntityInZoneEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.DrawUpToEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.DestroyAllEquipmentOnTargetEffect
import com.wingedsheep.sdk.scripting.effects.FlipCoinEffect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.GainControlEffect
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.effects.PhaseOutEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.effects.WarpExileEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.MoveTrackedBattlefieldObjectEffect
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.scripting.effects.GatherUntilMatchEffect
import kotlin.reflect.KClass

/**
 * Executor for CreateDelayedTriggerEffect.
 *
 * Creates a delayed triggered ability that fires at a specific step.
 * Before storing the trigger, resolves any context-dependent target references
 * (e.g., ContextTarget(0)) to concrete SpecificEntity references so the
 * delayed trigger can fire correctly after the original execution context is gone.
 *
 * Used for Astral Slide-style exile-until-end-step patterns.
 */
class CreateDelayedTriggerExecutor(
    private val dynamicAmountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<CreateDelayedTriggerEffect> {

    override val effectType: KClass<CreateDelayedTriggerEffect> = CreateDelayedTriggerEffect::class

    override fun execute(
        state: GameState,
        effect: CreateDelayedTriggerEffect,
        context: EffectContext
    ): EffectResult = schedule(state, effect, context) { s, trigger -> s.addDelayedTrigger(trigger) }

    /**
     * Build the delayed trigger [effect] describes — every context reference baked — and hand it to
     * [install] instead of always adding it to [GameState.delayedTriggers]. The default [execute]
     * installs it there; an effect that must hold the trigger back until a particular moment (an
     * added combat phase's "at the beginning of that combat" rider) stores it elsewhere.
     */
    fun schedule(
        state: GameState,
        effect: CreateDelayedTriggerEffect,
        context: EffectContext,
        install: (GameState, DelayedTriggeredAbility) -> GameState
    ): EffectResult {
        val sourceId = context.sourceId
            ?: return EffectResult.error(state, "CreateDelayedTrigger requires a source ID")

        val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Unknown"

        // Bake in any context-dependent target references so the delayed trigger
        // has concrete entity IDs when it fires later. The battlefield objects those ids name are
        // bound with their identity: "destroy that creature" must not hit it once it has left and
        // returned as a new object (CR 603.7c / 400.7).
        val bound = mutableListOf<CapturedObjectBinding>()
        // Copiable values of departed objects a token-copy payoff names ("a copy of it"), frozen now
        // because a token that died has ceased to exist by the time the trigger fires (CR 704.5d).
        val snapshots = mutableListOf<EntitySnapshot>()
        // A filter-scoped event trigger ("until end of turn, whenever a creature an opponent
        // controls is dealt damage, destroy *it*" — Green Dragon) names its own event's object as
        // the triggering entity, so that reference stays late-bound rather than being baked to the
        // creating trigger's triggering entity (the Dragon itself, for an enters trigger).
        val filterScoped = effect.trigger != null && effect.watchedTarget == null && effect.watchedRecipient == null
        // Likewise its trigger-scoped collections ("that many", "those creatures") are its own
        // firing's capture, not the creating trigger's, so they stay late-bound too.
        val bakingContext = if (filterScoped) context.copy(
            triggeringEntityId = null,
            pipeline = context.pipeline.copy(
                storedCollections = context.pipeline.storedCollections - TRIGGER_SCOPED_COLLECTIONS
            )
        ) else context
        val resolvedEffect = resolveContextTargets(effect.effect, bakingContext, state, bound, snapshots,
            lateBoundTriggering = effect.trigger != null || effect.watchedTarget != null || effect.fireOnPlayer != null,
            ownTargets = effect.targetRequirement != null || effect.additionalTargetRequirements.isNotEmpty())

        // Bake any chosen-value references in the trigger's filter into concrete predicates.
        // Long List of the Ents (LTR) needs "when you cast a creature spell of the type just
        // noted, that creature enters with +1/+1" — the noted type lives in `chosenValues` of
        // the pipeline running this chapter, and that EffectContext is gone by the time the
        // trigger fires. Substitute the chosen value at creation time so the trigger spec is
        // self-contained.
        val resolvedTrigger = effect.trigger?.let { bakeChosenValuesIntoTrigger(it, context, state) }

        // For event-based delayed triggers, bake the watched target into a concrete
        // entity id so matching later is cheap and doesn't need the original context.
        // A player reference ("that player" — the defending player a cast watcher scopes) needs
        // the state-aware player resolver; object targets resolve from the context alone.
        val watchedEntityId = effect.watchedTarget?.let { target ->
            if (target is EffectTarget.PlayerRef) {
                // An unresolved player must not widen a player-scoped watcher to every player.
                context.resolvePlayerTarget(target, state)
                    ?: return EffectResult.error(state, "CreateDelayedTrigger watched player did not resolve: $target")
            } else context.resolveTarget(target)
                // "When that creature dies" with no creature (nothing was put onto the battlefield)
                // watches nothing: an unbaked watcher would fall back to the trigger's own binding
                // and watch the source instead.
                ?: return EffectResult.success(state)
        }
        val watchedObject = if (effect.trigger != null && effect.watchedTarget !is EffectTarget.PlayerRef) {
            watchedEntityId?.let { state.objectRef(it) }
        } else null

        // Recipient-scoped delayed triggers ("…deals combat damage to *that player* this turn"):
        // resolve the chosen recipient (e.g. ContextTarget(0) for the targeted opponent) into a
        // concrete entity id now, while the originating context still knows who it is.
        val watchedRecipientId = effect.watchedRecipient?.let {
            context.resolvePlayerTarget(it, state) ?: context.resolveTarget(it)
        }
        // A permanent recipient is watched as the object it is now (CR 400.7); a player has no
        // object identity to follow.
        val watchedRecipientObject = watchedRecipientId?.takeIf { it !in state.turnOrder }?.let(state::objectRef)

        // Who controls the delayed trigger: the creating ability's controller, not a per-player
        // `ForEach`'s rebound one (CR 603.7d, 603.7e, 603.7g). "When each opponent casts their first
        // spell of the game, counter that spell" (Chancellor of the Annex) is one trigger per
        // opponent, each still yours; `Player.You` at creation time keeps naming the iterated player.
        val delayedControllerId = context.effectControllerId ?: context.controllerId

        // For step-based delayed triggers that restrict to a specific player's turn (e.g.
        // Nafs Asp's "at the beginning of their next draw step"): resolve the player target
        // now, while the trigger context still knows who it is, and bake the entity id in.
        // The state-aware resolvePlayerTarget covers PlayerRef shapes, relational ones like
        // OwnerOf included (The Eternal Wanderer); the generic resolveTarget fallback
        // covers pre-baked SpecificEntity/TriggeringEntity ids. Either way, the resolved id
        // must point at a player — anything else (e.g. SpecificEntity(creatureId)) would
        // never match state.activePlayerId and the trigger would silently never fire, so we
        // fail loudly at scheduling time instead.
        val fireOnPlayerId = effect.fireOnPlayer?.let { target ->
            val resolved = context.resolvePlayerTarget(target, state) ?: context.resolveTarget(target)
                ?: return EffectResult.error(state, "CreateDelayedTrigger fireOnPlayer did not resolve: $target")
            if (resolved !in state.turnOrder) {
                return EffectResult.error(
                    state,
                    "CreateDelayedTrigger fireOnPlayer resolved to non-player entity $resolved (from $target)"
                )
            }
            resolved
        }

        // The earliest turn this delayed trigger may fire, derived from effect.timing. Because
        // GameState.turnNumber counts player turns, `+ 1` means "not this turn" — the very next
        // turn any player takes qualifies. Narrowing that to a particular player's turn is
        // fireOnPlayer's job, not this floor's.
        //  - NEXT_END_STEP ("at the beginning of your next end step"): fires at the next
        //    upcoming end step on the controller's turn. If we're still before the end step
        //    on the controller's current turn, that end step qualifies — don't skip to the
        //    following turn. Only bump notBeforeTurn when the current turn's end step has
        //    already begun (or passed), i.e. we're in END or CLEANUP on the controller's turn.
        //  - NEXT_TURN ("on your next turn") is stricter: the current turn never qualifies,
        //    regardless of step. Combine with fireOnPlayer = PlayerRef(You) to land on the
        //    controller's upcoming turn.
        //  - CURRENT_TURN_OR_LATER: no turn floor.
        val notBeforeTurn = when (effect.timing) {
            DelayedTriggerTiming.NEXT_TURN -> state.turnNumber + 1
            DelayedTriggerTiming.NEXT_END_STEP -> {
                val onControllersTurn = state.isActiveTurnFor(delayedControllerId)
                val endStepAlreadyStarted = state.step == Step.END || state.step == Step.CLEANUP
                if (onControllersTurn && endStepAlreadyStarted) state.turnNumber + 1 else null
            }
            DelayedTriggerTiming.CURRENT_TURN_OR_LATER -> null
            DelayedTriggerTiming.THIS_TURN_ONLY -> null
        }

        // A step-based one-shot normally carries no expiry: "at the beginning of your next end
        // step" has to survive the turn boundary when it's scheduled during the end step itself.
        // THIS_TURN_ONLY is the opposite promise — "the next [step] *this turn*" — so it takes the
        // end-of-turn sweep, and a turn with no further matching step drops it unfired.
        val expiry = when {
            effect.trigger != null || effect.repeatAtEachMatchingStep -> effect.expiry
            effect.timing == DelayedTriggerTiming.THIS_TURN_ONLY -> DelayedTriggerExpiry.EndOfTurn
            else -> null
        }

        // "Until the end of [player]'s next turn": bake the named player now, while the creating
        // context still knows who "defending player" is, and floor the window past this turn.
        val expiryPlayerId = (expiry as? DelayedTriggerExpiry.EndOfPlayersNextTurn)?.let { named ->
            val resolved = context.resolvePlayerTarget(named.player, state)
                ?: return EffectResult.error(state, "CreateDelayedTrigger expiry player did not resolve: ${named.player}")
            if (resolved !in state.turnOrder) {
                return EffectResult.error(state, "CreateDelayedTrigger expiry player $resolved is not a player")
            }
            resolved
        }

        // CR 116.2c: who may pay to stop this trigger — "that player or that planeswalker's
        // controller". Baked now, while the creating context still knows the target; a permanent
        // is pinned as the object it is now, and its controller is read when the action is taken.
        val stopPayerId = effect.stopCost?.let { stop ->
            context.resolvePlayerTarget(stop.payer, state) ?: context.resolveTarget(stop.payer)
        }
        val stopPayerObject = stopPayerId?.takeIf { it !in state.turnOrder }?.let(state::objectRef)

        val (delayedTriggerId, stateWithRoutingId) = state.newRoutingId()
        val delayedTrigger = DelayedTriggeredAbility(
            id = delayedTriggerId,
            effect = resolvedEffect,
            fireAtStep = effect.step,
            stepScope = effect.stepScope,
            sourceId = sourceId,
            // Carries the enclosing loop's iteration binding, if any: a delayed trigger created in a
            // ForEach body still refers to *that* object — "exile each creature; return it at the
            // next end step" — and, having captured its identity, stops affecting it once it is in
            // a zone the trigger didn't expect (CR 603.7c).
            objectReferences = (if (effect.trigger == null && fireOnPlayerId == null && watchedEntityId != null) {
                context.objectReferences.copy(triggering = state.objectRef(watchedEntityId))
            } else context.objectReferences).let { refs ->
                // A delayed trigger created by another keeps the binding it inherited: "that
                // creature" still means the object the outer trigger named.
                if (bound.isEmpty()) refs else refs.copy(bound = (refs.bound + bound).distinctBy { it.entityId })
            },
            sourceName = sourceName,
            controllerId = delayedControllerId,
            trigger = resolvedTrigger,
            watchedEntityId = watchedEntityId,
            watchedObject = watchedObject,
            watchedRecipientId = watchedRecipientId,
            watchedRecipientObject = watchedRecipientObject,
            expiry = expiry,
            sourceUntapCount = if (expiry == DelayedTriggerExpiry.WhileSourceTapped)
                context.sourceUntapCount ?: com.wingedsheep.engine.core.untapCount(state.getEntity(sourceId))
            else null,
            expiryPlayerId = expiryPlayerId,
            expiresAfterTurn = expiryPlayerId?.let { state.turnNumber + 1 },
            fireOnce = effect.trigger != null && effect.fireOnce,
            repeatAtEachMatchingStep = effect.trigger == null && effect.repeatAtEachMatchingStep,
            notBeforeTurn = notBeforeTurn,
            targetRequirement = effect.targetRequirement,
            additionalTargetRequirements = effect.additionalTargetRequirements,
            fireOnPlayerId = fireOnPlayerId,
            capturedEntitySnapshots = snapshots.toList(),
            stopCost = stopPayerId?.let { effect.stopCost?.cost },
            stopPayerId = stopPayerId,
            stopPayerObject = stopPayerObject,
            interveningIf = effect.interveningIf,
            carriedCollections = effect.carryCollections.associateWith { name ->
                (context.pipeline.storedCollections[name] ?: emptyList()).map { id ->
                    CapturedObjectBinding(id, state.objectRef(id))
                }
            }
        )

        return EffectResult.success(install(stateWithRoutingId, delayedTrigger))
    }

    /**
     * Substitute any chosen-value references in the trigger spec's filter with the concrete
     * values chosen so far. After the delayed trigger is created, the originating EffectContext is
     * gone — and a value recorded on the source may be gone with the source — so the trigger spec
     * needs to be self-contained for the matcher to evaluate it on its own. Like any information an
     * effect reads, the value is determined once, as the effect is applied (CR 608.2h).
     *
     * Handles the spell filter of [EventPattern.SpellCastEvent] / [EventPattern.NthSpellCastEvent]
     * and the source filter of [EventPattern.DealsDamageEvent]; see [bakeChosenValuesIntoFilter]
     * for the predicates rewritten.
     */
    private fun bakeChosenValuesIntoTrigger(trigger: TriggerSpec, context: EffectContext, state: GameState): TriggerSpec {
        val bake = { filter: GameObjectFilter -> bakeChosenValuesIntoFilter(filter, context, state) }
        return when (val event = trigger.event) {
            // Each atom of an any-of trigger is baked as it would be on its own.
            is EventPattern.AnyOf -> {
                val baked = event.events.map { bakeChosenValuesIntoTrigger(trigger.copy(event = it), context, state).event }
                if (baked == event.events) trigger else trigger.copy(event = EventPattern.AnyOf(baked))
            }
            is EventPattern.BecomesBlockedEvent ->
                event.filter?.let(bake)?.let { trigger.copy(event = event.copy(filter = it)) } ?: trigger
            is EventPattern.SpellCastEvent ->
                bake(event.spellFilter)?.let { trigger.copy(event = event.copy(spellFilter = it)) } ?: trigger
            // Medomai's Prophecy III: "when you cast a spell with the chosen name for the first
            // time this turn" — the name chapter II recorded on the Saga is frozen in now.
            is EventPattern.NthSpellCastEvent ->
                event.spellFilter?.let(bake)?.let { trigger.copy(event = event.copy(spellFilter = it)) } ?: trigger
            // The Clone Saga ch. III: "whenever a creature with the chosen name deals combat damage
            // to a player this turn, draw a card." The chosen name is baked into the damage source
            // filter now, so the delayed-trigger matcher can evaluate it without the (gone) pipeline.
            is EventPattern.DealsDamageEvent ->
                event.sourceFilter?.let(bake)?.let { trigger.copy(event = event.copy(sourceFilter = it)) } ?: trigger
            else -> trigger
        }
    }

    /**
     * Rewrite chosen-value-dependent card predicates in [filter] into concrete ones. Returns null
     * when nothing changed so the caller keeps the original TriggerSpec instance.
     *
     *  - `HasSubtypeFromVariable(v)`      → `HasSubtype(Subtype(chosen[v]))` (Long List of the Ents)
     *  - `NameEqualsChosen(v)`            → `NameEquals(chosen[v])`          (The Clone Saga ch. III)
     *  - `NameEqualsChosenComponent(slot)` → `NameEquals(<the source's recorded name>)` — read off the
     *    source as it last existed if it has left (CR 113.7a), else off its cast-choices bag
     *    (Medomai's Prophecy III). With no name recorded the predicate is left as it is: it never
     *    matches a cast-spell record, so an ordinal (`castsNth`) trigger can't trigger (the card's
     *    ruling); a plain cast trigger would read the source's bag live.
     *
     * `chosen` is `EffectContext.pipeline.chosenValues`.
     */
    private fun bakeChosenValuesIntoFilter(
        filter: GameObjectFilter,
        context: EffectContext,
        state: GameState
    ): GameObjectFilter? {
        val chosen = context.pipeline.chosenValues
        val newPredicates = filter.cardPredicates.map { predicate ->
            when (predicate) {
                CardPredicate.HasChosenColor -> context.chosenColor?.let { CardPredicate.HasColor(it) } ?: predicate
                is CardPredicate.HasSubtypeFromVariable -> {
                    val value = chosen[predicate.variableName] ?: return@map predicate
                    CardPredicate.HasSubtype(Subtype(value))
                }
                is CardPredicate.NameEqualsChosen -> {
                    val value = chosen[predicate.variableName] ?: return@map predicate
                    CardPredicate.NameEquals(value)
                }
                is CardPredicate.NameEqualsChosenComponent -> {
                    val value = sourceTextChoice(predicate.slot, context, state) ?: return@map predicate
                    CardPredicate.NameEquals(value)
                }
                else -> predicate
            }
        }
        if (newPredicates == filter.cardPredicates) return null
        return filter.copy(cardPredicates = newPredicates)
    }

    /** The text the source recorded under [slot] — as it last existed once it has left (CR 113.7a). */
    private fun sourceTextChoice(slot: ChoiceSlot, context: EffectContext, state: GameState): String? {
        context.lastKnownSourceSnapshot?.let { return it.textChoices[slot] }
        return (context.sourceId?.let { state.getEntity(it) }?.get<CastChoicesComponent>()
            ?.chosen?.get(slot) as? ChoiceValue.TextChoice)?.text
    }

    /**
     * Capture a [DynamicAmount] that reads from the *current* context (a target spell/permanent,
     * the mana spent to cast it, etc.) into a [DynamicAmount.Fixed] literal, so the delayed
     * trigger's effect carries the value forward to a later step when the originating context —
     * and any referenced object — no longer exists. Already-fixed amounts are returned unchanged.
     */
    private fun snapshotAmount(
        amount: DynamicAmount,
        context: EffectContext,
        state: GameState
    ): DynamicAmount {
        if (amount is DynamicAmount.Fixed) return amount
        val value = dynamicAmountEvaluator.evaluate(state, amount, context)
        return DynamicAmount.Fixed(value)
    }

    /**
     * Freeze [amount] into a [DynamicAmount.Fixed] **only if** some part of it reads the pipeline
     * that is running this effect — a stored collection or a stored number. Those live in the
     * `EffectContext` of the resolution that scheduled the delayed trigger and are gone by the time
     * it fires, so a lazy read would silently answer 0.
     *
     * Anything else is returned untouched. That distinction is the whole point: a *board-state*
     * amount ("for each creature you control") on a delayed trigger is supposed to be counted when
     * the trigger fires, and blanket-snapshotting would silently freeze every such card to its
     * scheduling-time value.
     *
     * When the tree does read the pipeline, the *whole* expression is evaluated now rather than
     * only its pipeline leaves. That is the correct reading for the wording this exists to serve —
     * "for each creature returned to your hand **this way**" is settled at the moment the returns
     * happen — and it keeps the substitution a single evaluate rather than a partial rebuild.
     */
    private fun snapshotPipelineAmount(
        amount: DynamicAmount,
        context: EffectContext,
        state: GameState
    ): DynamicAmount {
        if (!readsPipeline(amount, context.pipeline.storedCollections.keys)) return amount
        return DynamicAmount.Fixed(dynamicAmountEvaluator.evaluate(state, amount, context))
    }

    /**
     * Whether [amount] anywhere reads a pipeline-scoped collection or stored number. A collection
     * read counts only when the scheduling pipeline holds that collection ([stored]): one it
     * doesn't hold is the firing trigger's own — "whenever one or more nontoken creatures attack
     * this turn, create **that many** …" (Basri Ket's −2) counts the attackers its own firing
     * captured — so freezing it now would bake the answer to 0.
     */
    private fun readsPipeline(amount: DynamicAmount, stored: Set<String>): Boolean = when (amount) {
        is DynamicAmount.DistinctEntitiesInCollections -> amount.collections.any { it in stored }
        is DynamicAmount.DistinctCardTypesInCollections -> amount.collections.any { it in stored }
        is DynamicAmount.DistinctNamesInCollections -> amount.collections.any { it in stored }
        is DynamicAmount.SumOfCollection -> amount.collectionName in stored
        is DynamicAmount.TallyInCollection -> amount.collectionName in stored
        // "<collection>_count" is a collection read like the ones above; a plain name is a stored number.
        is DynamicAmount.VariableReference ->
            !amount.variableName.endsWith("_count") || amount.variableName.removeSuffix("_count") in stored
        is DynamicAmount.StoredCardManaValue,
        // Read off the spell on the stack, which is gone by the time a delayed trigger fires.
        is DynamicAmount.CapturedAtCast -> true

        is DynamicAmount.Add -> readsPipeline(amount.left, stored) || readsPipeline(amount.right, stored)
        is DynamicAmount.Subtract -> readsPipeline(amount.left, stored) || readsPipeline(amount.right, stored)
        is DynamicAmount.Max -> readsPipeline(amount.left, stored) || readsPipeline(amount.right, stored)
        is DynamicAmount.Min -> readsPipeline(amount.left, stored) || readsPipeline(amount.right, stored)
        is DynamicAmount.Multiply -> readsPipeline(amount.amount, stored)
        is DynamicAmount.Power -> readsPipeline(amount.exponent, stored)
        is DynamicAmount.Divide -> readsPipeline(amount.numerator, stored) || readsPipeline(amount.denominator, stored)
        is DynamicAmount.Conditional -> readsPipeline(amount.ifTrue, stored) || readsPipeline(amount.ifFalse, stored)
        is DynamicAmount.GreatestAmongPlayers -> readsPipeline(amount.inner, stored)
        is DynamicAmount.LeastAmongPlayers -> readsPipeline(amount.inner, stored)

        // Leaves that read game state or the resolution context, never a pipeline slot. A new
        // leaf that reads a stored collection or number belongs in the `true` group above.
        is DynamicAmount.Aggregate,
        is DynamicAmount.CastChoice,
        DynamicAmount.CastX,
        is DynamicAmount.ContextProperty,
        is DynamicAmount.GraveyardRelativeCount,
        is DynamicAmount.CountPlayersWith,
        DynamicAmount.CraftedMaterialsColorCount,
        DynamicAmount.CraftedMaterialsTotalManaValue,
        DynamicAmount.CraftedMaterialsTotalPower,
        DynamicAmount.CreaturesThatCrewedOrSaddledThisTurn,
        is DynamicAmount.CommanderMaxManaValue,
        is DynamicAmount.CommanderCastCount,
        is DynamicAmount.CommanderColorIdentityCount,
        is DynamicAmount.DevotionTo,
        is DynamicAmount.DistinctColorsManaSpent,
        is DynamicAmount.EntityProperty,
        is DynamicAmount.Fixed,
        is DynamicAmount.LargestSharedCreatureTypeCount,
        is DynamicAmount.PartySize,
        is DynamicAmount.LastKnownDamageDealtToSource,
        is DynamicAmount.LastKnownSourceCounters,
        is DynamicAmount.LifeTotal,
        is DynamicAmount.ManaOfColorSpent,
        is DynamicAmount.ManaSpentFromSubtype,
        DynamicAmount.SnowManaSpent,
        is DynamicAmount.ManaSpentOnX,
        DynamicAmount.PermanentsSacrificedThisWay,
        DynamicAmount.CountersRemovedAsCost,
        is DynamicAmount.PlayerCount,
        is DynamicAmount.PlayerCounterCount,
        is DynamicAmount.CardsCycledThisGame,
        is DynamicAmount.SpellsCastThisGame,
        is DynamicAmount.ExtraTurnsBegunThisGame,
        is DynamicAmount.Speed,
        is DynamicAmount.DungeonsCompleted,
        is DynamicAmount.SpellsCastLastTurn,
        is DynamicAmount.DamageSourcesThisTurn,
        is DynamicAmount.PermanentsSacrificedThisTurn,
        is DynamicAmount.SpellsCastThisTurn,
        is DynamicAmount.DraftCount, is DynamicAmount.StartingDeckSize, is DynamicAmount.StartingLifeTotal,
        DynamicAmount.StationCharge,
        is DynamicAmount.SubtypeEnteredUnderControlThisTurn,
        is DynamicAmount.PermanentsEnteredUnderControlThisTurn,
        is DynamicAmount.CardTypeEnteredUnderControlLastTurn,
        is DynamicAmount.CreaturesDiedThisTurnMatching,
        DynamicAmount.TotalManaSpent,
        DynamicAmount.TotalPowerSacrificedThisWay,
        is DynamicAmount.TurnTracking,
        is DynamicAmount.UnlockedDoors,
        is DynamicAmount.UnspentMana,
        DynamicAmount.XValue -> false
    }

    /**
     * The entity [target] names now, to bake into the delayed trigger — or null for the references
     * that stay symbolic: the source and a loop's current object travel with the trigger's object
     * references, identity included, so the trigger stops affecting either once it has become a new
     * object (CR 603.7c). A baked id keeps that guarantee only where [bind] records its identity.
     */
    private fun bakedId(target: EffectTarget, context: EffectContext): EntityId? =
        if (target == EffectTarget.Self || target == EffectTarget.IterationEntity) null
        else context.resolveTarget(target)

    /**
     * [bakedId], bound to the battlefield object it names now. When the fired trigger rebinds
     * [EffectTarget.TriggeringEntity] — to its own event's object ("whenever this creature blocks …,
     * that creature gains first strike" — Goblin Flotilla), or to its watched entity / fireOnPlayer
     * for a step-based one — that reference stays late-bound ([lateBoundTriggering]).
     */
    private fun boundObjectId(
        target: EffectTarget,
        context: EffectContext,
        state: GameState,
        bound: MutableList<CapturedObjectBinding>,
        lateBoundTriggering: Boolean,
    ): EntityId? {
        if (lateBoundTriggering && target == EffectTarget.TriggeringEntity) return null
        return bakedId(target, context)?.also { bind(it, state, bound) }
    }

    /**
     * The copiable snapshot of [id] as it last existed on the battlefield, when it has already left:
     * the triggering departure's snapshot ("when this dies") or the one riding on the departed card.
     * Null while [id] is still on the battlefield (the payoff reads it live) or nothing was frozen.
     */
    private fun departureSnapshot(id: EntityId, context: EffectContext, state: GameState): EntitySnapshot? {
        if (id in state.getBattlefield()) return null
        return (context.triggerContext?.triggeringLastKnownSnapshot?.takeIf { it.entityId == id }
            ?: state.getEntity(id)?.get<LastKnownPermanentComponent>()?.snapshot)
            ?.takeIf { it.copiableCard != null }
    }

    /** Bind [id] to the battlefield object it names now; an id off the battlefield stays unbound. */
    private fun bind(
        id: EntityId,
        state: GameState,
        bound: MutableList<CapturedObjectBinding>,
    ) {
        if (id in state.getBattlefield() && bound.none { it.entityId == id }) {
            bound += CapturedObjectBinding(id, state.objectRef(id))
        }
    }

    /**
     * A player reference that names a player only through *this* resolution's context — a chosen
     * target, "its controller" ([EffectTarget.TargetController]) of a targeted spell or permanent,
     * a pipeline slot — fixed to that player now, as a [EffectTarget.SpecificEntity]. Arcane Denial:
     * "Its controller may draw up to two cards at the beginning of the next turn's upkeep" — by
     * then the countered spell, and the context that targeted it, are gone.
     *
     * References that read the same at fire time stay symbolic: [EffectTarget.Controller] (the
     * delayed trigger's controller is the creating spell's, CR 603.7d), and `PlayerRef`s such as
     * `You`, `Each`, `EachOpponent` and `TriggeringPlayer` — the last is rebound to `fireOnPlayer`
     * when the trigger fires, so freezing it here would be wrong.
     */
    private fun bakedPlayer(target: EffectTarget, context: EffectContext, state: GameState): EffectTarget {
        val contextBound = when (target) {
            is EffectTarget.TargetController,
            is EffectTarget.ContextTarget,
            is EffectTarget.BoundVariable,
            is EffectTarget.PipelineTarget,
            is EffectTarget.ControllerOfPipelineTarget,
            is EffectTarget.ControllerOfTriggeringEntity -> true
            is EffectTarget.PlayerRef -> when (val player = target.player) {
                Player.TargetPlayer, Player.TargetOpponent, Player.Any,
                is Player.ContextPlayer, is Player.BoundVariable -> true
                is Player.ControllerOf -> player.entity is EffectTarget.ContextTarget
                is Player.OwnerOf -> player.entity is EffectTarget.ContextTarget
                else -> false
            }
            else -> false
        }
        if (!contextBound) return target
        val playerId = context.resolvePlayerTarget(target, state)?.takeIf { it in state.turnOrder }
            ?: return target
        return EffectTarget.SpecificEntity(playerId)
    }

    /**
     * Recursively substitute context-dependent target references with concrete SpecificEntity
     * references using the current execution context.
     *
     * This covers ContextTarget(n), TriggeringEntity, and any other non-persistent target types
     * that won't be resolvable when the delayed trigger fires later; see [bakedId] for the two
     * that stay symbolic.
     */
    private fun resolveContextTargets(
        effect: Effect,
        context: EffectContext,
        state: GameState,
        bound: MutableList<CapturedObjectBinding>,
        snapshots: MutableList<EntitySnapshot>,
        lateBoundTriggering: Boolean,
        ownTargets: Boolean,
    ): Effect {
        return when (effect) {
            is MoveToZoneEffect -> {
                val resolvedId = bakedId(effect.target, context)
                val resolvedController = effect.controllerOverride?.let { co ->
                    context.resolveTarget(co)?.let { EffectTarget.SpecificEntity(it) }
                }
                // Bind a delayed return from exile to that exiled object. The same card can leave
                // and be exiled anew before the next end step.
                if (resolvedId != null && effect.destination == Zone.BATTLEFIELD && effect.fromZone == Zone.EXILE) {
                    bound += CapturedObjectBinding(resolvedId, state.objectRef(resolvedId))
                } else if (resolvedId != null && effect.destination != Zone.BATTLEFIELD) bind(resolvedId, state, bound)
                effect.copy(
                    target = if (resolvedId != null) EffectTarget.SpecificEntity(resolvedId) else effect.target,
                    controllerOverride = resolvedController ?: effect.controllerOverride
                )
            }
            is SacrificeTargetEffect -> {
                val resolvedId = bakedId(effect.target, context)
                if (resolvedId != null) bind(resolvedId, state, bound)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            // War Barge: "destroy that creature. A creature destroyed this way can't be regenerated."
            is CantBeRegeneratedEffect -> {
                val resolvedId = bakedId(effect.target, context)
                if (resolvedId != null) bind(resolvedId, state, bound)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            is DestroyAllEquipmentOnTargetEffect -> {
                val resolvedId = bakedId(effect.target, context)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            is WarpExileEffect -> {
                val resolvedId = bakedId(effect.target, context)
                if (resolvedId != null) {
                    // Snapshot the tracked object's entry stamp NOW (CR 603.7c), mirroring the
                    // StackResolver warp path — a permanent that leaves and re-enters before
                    // the trigger fires is a new object the exile must not hit.
                    val entryTimestamp = state.getEntity(resolvedId)
                        ?.get<BattlefieldEntryTimestampComponent>()?.timestamp
                    effect.copy(
                        target = EffectTarget.SpecificEntity(resolvedId),
                        enteredBattlefieldTimestamp = entryTimestamp
                    )
                } else effect
            }
            is MoveTrackedBattlefieldObjectEffect -> {
                val resolvedId = bakedId(effect.target, context)
                if (resolvedId != null) {
                    val entryTimestamp = state.getEntity(resolvedId)
                        ?.get<BattlefieldEntryTimestampComponent>()?.timestamp
                    effect.copy(
                        target = EffectTarget.SpecificEntity(resolvedId),
                        enteredBattlefieldTimestamp = entryTimestamp
                    )
                } else effect
            }
            // "At the beginning of the next combat this turn, gain control of that creature until
            // end of turn. Untap it. It gains haste until end of turn." (The Wrath of Khan) — "that
            // creature" is the creating ability's chosen target, and that context is gone when the
            // trigger fires. Each is bound to the object it names now, so a creature that left and
            // came back is a new object these don't touch (CR 400.7).
            is GainControlEffect -> {
                val resolvedId = boundObjectId(effect.target, context, state, bound, lateBoundTriggering)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            // Teferi's Veil refers to the attacking creature even after the attack trigger resolves.
            is PhaseOutEffect -> {
                val resolvedId = boundObjectId(effect.target, context, state, bound, lateBoundTriggering)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            is TapUntapEffect -> {
                val resolvedId = boundObjectId(effect.target, context, state, bound, lateBoundTriggering)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            is GrantKeywordEffect -> {
                val resolvedId = boundObjectId(effect.target, context, state, bound, lateBoundTriggering)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            // "Put two +1/+1 counters on it at the beginning of the next end step" (Foe-Razer
            // Regent): bound like the effects above, so a creature that left the battlefield (died,
            // flickered) by the time the trigger fires gets nothing (CR 400.7).
            is AddCountersEffect -> {
                val resolvedId = boundObjectId(effect.target, context, state, bound, lateBoundTriggering)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            is RemoveAllCountersOfTypeEffect -> {
                val resolvedId = boundObjectId(effect.target, context, state, bound, lateBoundTriggering)
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            // Same as AddCountersEffect, plus: the count is context-derived, and the context that
            // can answer it is gone by the time the trigger fires. Nine-Lives Familiar schedules
            // "return it with one fewer revival counter" from its *dies* trigger — the last-known
            // counter snapshot lives on that trigger's context only — so snapshot the amount NOW.
            is AddDynamicCountersEffect -> {
                val resolvedId = boundObjectId(effect.target, context, state, bound, lateBoundTriggering)
                effect.copy(
                    target = if (resolvedId != null) EffectTarget.SpecificEntity(resolvedId) else effect.target,
                    amount = snapshotAmount(effect.amount, context, state)
                )
            }
            // "At the beginning of the next end step, create a token that's a copy of that
            // <permanent>" — the copied permanent (e.g. a just-sacrificed artifact, bound here as
            // TriggeringEntity) is gone by the time the delayed trigger fires, so capture its id NOW
            // into a SpecificEntity (Esoteric Duplicator).
            //
            // A copied object that has already left the battlefield ("when this dies, … create a
            // token that's a copy of it at the beginning of the next end step" — Ochre Jelly) is
            // copied as it last existed there (CR 608.2h), so its departure snapshot is captured
            // into the trigger: a dead token leaves nothing else behind (CR 704.5d). The counts the
            // copy enters with ("half that many") read this context's last-known information, so
            // they are frozen too.
            is CreateTokenCopyOfTargetEffect -> {
                val resolvedId = bakedId(effect.target, context)
                val copiedId = resolvedId ?: (effect.target as? EffectTarget.SingleEntity)
                    ?.let { com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.resolveEntity(it, context, state) }
                copiedId?.let { departureSnapshot(it, context, state) }
                    ?.takeIf { snap -> snapshots.none { it.entityId == snap.entityId } }
                    ?.let { snapshots += it }
                effect.copy(
                    target = if (resolvedId != null) EffectTarget.SpecificEntity(resolvedId) else effect.target,
                    initialCounters = effect.initialCounters.mapValues { (_, amount) -> snapshotAmount(amount, context, state) },
                )
            }
            // A delayed trigger that adds mana "equal to" a value read from a context entity
            // (e.g. Mana Sculpt: "{C} equal to the amount of mana spent to cast that spell, at the
            // beginning of your next main phase") must capture that value NOW — the referenced
            // spell/permanent is gone by the time the trigger fires, so a lazy read would yield 0.
            // Snapshot the amount against the current context into a Fixed literal.
            is AddManaEffect -> {
                val snapshot = snapshotAmount(effect.amount, context, state)
                if (snapshot !== effect.amount) effect.copy(amount = snapshot) else effect
            }
            is AddColorlessManaEffect -> {
                val snapshot = snapshotAmount(effect.amount, context, state)
                if (snapshot !== effect.amount) effect.copy(amount = snapshot) else effect
            }
            // "Add X mana in any combination of colors, where X is that spell's mana value"
            // (Plasm Capture): the same read-it-now rule as the two above.
            is AddDynamicManaEffect -> {
                val snapshot = snapshotAmount(effect.amountSource, context, state)
                if (snapshot !== effect.amountSource) effect.copy(amountSource = snapshot) else effect
            }
            is ModifyStatsEffect -> {
                // The attacker's identity comes from the later event, but an amount based on
                // cards milled this way belongs to the instruction creating the trigger.
                val power = snapshotPipelineAmount(effect.powerModifier, context, state)
                val toughness = snapshotPipelineAmount(effect.toughnessModifier, context, state)
                if (power === effect.powerModifier && toughness === effect.toughnessModifier) effect
                else effect.copy(powerModifier = power, toughnessModifier = toughness)
            }
            // "At the beginning of the next upkeep, create a 4/4 … token **for each creature
            // returned to your hand this way**" (The Eagles Are Coming!). The count reads the
            // pipeline collection that ran this effect, and that pipeline is gone by the time the
            // trigger fires — a lazy read would find no collection and make zero tokens. Only
            // pipeline-scoped reads are frozen (see [snapshotPipelineAmount]); a board-state count
            // stays lazy so "at the beginning of your end step, create a token for each …" keeps
            // counting when the card says to count.
            is CreateTokenEffect -> {
                val count = snapshotPipelineAmount(effect.count, context, state)
                if (count !== effect.count) effect.copy(count = count) else effect
            }
            // "Reveal … until you reveal that many creature cards" (Synthetic Destiny): the exiled
            // tokens and commanders have left the pile by then, and still count.
            is GatherUntilMatchEffect -> {
                val count = snapshotPipelineAmount(effect.count, context, state)
                if (count !== effect.count) effect.copy(count = count) else effect
            }
            is DealDamagePerEntityInZoneEffect -> {
                // Resolve collection name to concrete entity IDs from the pipeline
                val resolvedIds = effect.collectionName?.let { name ->
                    context.pipeline.storedCollections[name]
                } ?: effect.entityIds
                val resolvedSource = effect.damageSource?.let { ds ->
                    context.resolveTarget(ds)?.let { EffectTarget.SpecificEntity(it) }
                }
                effect.copy(
                    entityIds = resolvedIds,
                    collectionName = null,
                    damageSource = resolvedSource ?: effect.damageSource
                )
            }
            // "Its controller may draw up to two cards at the beginning of the next turn's upkeep"
            // (Arcane Denial): the drawing player is named through this resolution's targets.
            // "It deals an additional 3 damage to that player or planeswalker at the beginning of
            // your next upkeep" (Quenchable Fire): the chosen target is gone with the spell's
            // context by then. A permanent is bound to the object it is now (CR 400.7). A delayed
            // trigger that chooses its own targets as it fires names those instead ([ownTargets]).
            is DealDamageEffect -> {
                val chosen = !ownTargets && (effect.target is EffectTarget.ContextTarget ||
                    effect.target is EffectTarget.BoundVariable || effect.target is EffectTarget.PipelineTarget)
                // A step trigger can also name the creature from the creating event (Sawtooth
                // Ogre). An event-based delayed trigger still resolves its own triggering entity.
                val resolvedId = if (chosen || effect.target == EffectTarget.TriggeringEntity) {
                    boundObjectId(effect.target, context, state, bound, lateBoundTriggering)
                } else null
                if (resolvedId != null) effect.copy(target = EffectTarget.SpecificEntity(resolvedId)) else effect
            }
            is DrawCardsEffect -> {
                val target = bakedPlayer(effect.target, context, state)
                if (target !== effect.target) effect.copy(target = target) else effect
            }
            is DrawUpToEffect -> {
                val target = bakedPlayer(effect.target, context, state)
                if (target !== effect.target) effect.copy(target = target) else effect
            }
            // "Copy it X times" (Storm King's Thunder): X belongs to the spell that set this up.
            is com.wingedsheep.sdk.scripting.effects.CopyTargetSpellOrAbilityEffect ->
                effect.copy(copies = snapshotAmount(effect.copies, context, state))
            is CompositeEffect -> effect.copy(
                effects = effect.effects.map { resolveContextTargets(it, context, state, bound, snapshots, lateBoundTriggering, ownTargets) }
            )
            // "Flip a coin at the beginning of the next end step. If you lose the flip, sacrifice
            // that creature" (Goblin Kites) — the flip happens when the delayed trigger fires, but
            // "that creature" was chosen now, so each branch needs the same baking the top-level
            // effect gets. Without this the branch keeps an unresolvable ContextTarget and does
            // nothing when the trigger resolves.
            is FlipCoinEffect -> effect.copy(
                wonEffect = effect.wonEffect?.let { resolveContextTargets(it, context, state, bound, snapshots, lateBoundTriggering, ownTargets) },
                lostEffect = effect.lostEffect?.let { resolveContextTargets(it, context, state, bound, snapshots, lateBoundTriggering, ownTargets) },
            )
            // Every gate kind — "you may", "if [condition]", "you may pay … if you do", "[action].
            // If you do", … — is resolved when the delayed trigger fires, but the objects its
            // branches name were chosen now. Bake both branches and any effect the gate itself
            // carries (a MayPay cost, a DoAction action), whatever the gate kind.
            is GatedEffect -> {
                val gate = resolveGateContextTargets(effect.gate, context, state, bound, snapshots, lateBoundTriggering, ownTargets)
                val then = resolveContextTargets(effect.then, context, state, bound, snapshots, lateBoundTriggering, ownTargets)
                val otherwise = effect.otherwise?.let { resolveContextTargets(it, context, state, bound, snapshots, lateBoundTriggering, ownTargets) }
                if (gate !== effect.gate || then !== effect.then || otherwise !== effect.otherwise) {
                    effect.copy(gate = gate, then = then, otherwise = otherwise)
                } else effect
            }
            else -> effect
        }
    }

    /**
     * Bake the effects a [Gate] carries. Exhaustive on purpose: a new gate kind that carries an
     * effect must be baked here, and the compiler points at this `when` when one is added.
     */
    private fun resolveGateContextTargets(
        gate: Gate,
        context: EffectContext,
        state: GameState,
        bound: MutableList<CapturedObjectBinding>,
        snapshots: MutableList<EntitySnapshot>,
        lateBoundTriggering: Boolean,
        ownTargets: Boolean,
    ): Gate =
        when (gate) {
            is Gate.MayPay -> {
                val cost = resolveContextTargets(gate.cost, context, state, bound, snapshots, lateBoundTriggering, ownTargets)
                if (cost !== gate.cost) gate.copy(cost = cost) else gate
            }
            is Gate.DoAction -> {
                val action = resolveContextTargets(gate.action, context, state, bound, snapshots, lateBoundTriggering, ownTargets)
                if (action !== gate.action) gate.copy(action = action) else gate
            }
            is Gate.MayDecide,
            is Gate.WhenCondition,
            is Gate.MayPayX,
            Gate.MayPayAnyAmountOfLife,
            is Gate.OnceEachTurn -> gate
        }
}

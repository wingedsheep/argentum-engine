package com.wingedsheep.engine.handlers.effects.permanent.types

import com.wingedsheep.engine.state.components.identity.ownCardUnderTextExchange
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.recordCopyLayer
import com.wingedsheep.engine.handlers.effects.copy.withCopyIdentity
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.event.GrantedActivatedAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.LkiPolicy
import com.wingedsheep.engine.handlers.effects.lkiPolicyFor
import com.wingedsheep.engine.handlers.effects.lkiSnapshotFor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.copy.CopyExceptionApplier
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.state.components.identity.CopyWhileAttachedComponent
import com.wingedsheep.engine.state.components.identity.RevertCopyAtEndOfTurnComponent
import com.wingedsheep.engine.state.components.identity.RevertCopyAtNextEndStepComponent
import com.wingedsheep.engine.state.components.identity.RevertCopyAtYourNextTurnComponent
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.effects.EachPermanentBecomesCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [EachPermanentBecomesCopyOfTargetEffect].
 *
 * Replaces each matching permanent's [CardComponent] with a copy of the target's,
 * mirroring the mechanism used by `EntersAsCopy` (Clone) — copy effects bake into
 * base state rather than living as a Layer 1 continuous effect. See
 * `docs/architecture-principles.md` §2.11.
 *
 * Rule 707: copiable values only. Counters, tapped state, attached auras/equipment,
 * and non-copy floating effects on the target are not copied — those live on other
 * components / floating effects, not on `CardComponent`, so replacing the card
 * component wholesale produces the correct behavior automatically.
 *
 * Used by Mirrorform: "Each nonland permanent you control becomes a copy of target
 * non-Aura permanent."
 *
 * Copy *exceptions* (CR 707.9 — "except it has …") ride two riders on the effect.
 * [EachPermanentBecomesCopyOfTargetEffect.exceptions] carries every characteristic modification
 * (name, added/removed types, keywords, base P/T, colors) and is applied by the shared
 * [CopyExceptionApplier], the same helper the token-copy path uses.
 * [EachPermanentBecomesCopyOfTargetEffect.retainActivatingAbility]
 * re-grants the activated ability that created the copy: replacing the card component drops every
 * printed ability of the original card, so the ability has to come back through the durable
 * granted-activated-ability record, which is keyed by entity and so rides along through further
 * copies. Likeness Looter's "{X}: … becomes a copy of target creature card in your graveyard with
 * mana value X, except it has flying and this ability" is both riders at once.
 */
class EachPermanentBecomesCopyOfTargetExecutor(
    private val predicateEvaluator: PredicateEvaluator,
    private val cardRegistry: CardRegistry,
) : EffectExecutor<EachPermanentBecomesCopyOfTargetEffect> {

    override val effectType: KClass<EachPermanentBecomesCopyOfTargetEffect> =
        EachPermanentBecomesCopyOfTargetEffect::class

    override fun execute(
        state: GameState,
        effect: EachPermanentBecomesCopyOfTargetEffect,
        context: EffectContext
    ): EffectResult {
        // The copy source is *read*, not acted on (CR 707.2): resolve it as a value read so a
        // source that has left the battlefield — Permeating Mass dying to the same combat damage
        // its trigger saw — still names the object whose last-known copiable values it copies.
        val sourceReference = effect.target as? EffectTarget.SingleEntity
        val targetId = (sourceReference?.let { TargetResolutionUtils.resolveEntity(it, context, state) }
            ?: context.resolveTarget(effect.target, state))
            ?: return EffectResult.success(state)
        val targetCard = when (effect.sourceRead) {
            CopySourceRead.CARD -> cardCopiableValues(state, targetId)
            CopySourceRead.PERMANENT, CopySourceRead.ANY_ZONE ->
                objectCopiableValues(state, effect, context, targetId)
        } ?: return EffectResult.success(state)

        val affectedTarget = effect.affected
        var affected = if (affectedTarget != null) {
            // "target permanent A becomes a copy of target permanent B" — the affected set is the
            // single resolved [affected] target (Fleeting Reflection). Resolving to nothing is a
            // no-op. Must still be on the battlefield to become a copy.
            val affectedId = context.resolveTarget(affectedTarget, state)
            if (affectedId == null || affectedId !in state.getBattlefield()) {
                emptyList()
            } else {
                listOf(affectedId)
            }
        } else {
            BattlefieldFilterUtils.resolveGroup(state, effect.filter, context, predicateEvaluator)
                // "each OTHER … becomes a copy of that …" — the copy source keeps its own identity
                // (and any counter just placed on it), so exclude the target from the affected set.
                .filterNot { effect.excludeTarget && it == targetId }
        }

        // "For as long as this Equipment remains attached to it" (Blade of Shared Souls): the copy
        // is keyed to the source's attachment. A permanent the source is no longer attached to by
        // resolution gets nothing — the duration has already ended (CR 611.2b).
        val attachedSourceId = if (effect.duration.isAttachmentKeyed()) {
            context.sourceId?.takeIf { it in state.getBattlefield() }
                ?: return EffectResult.success(state)
        } else null
        if (attachedSourceId != null) {
            val hostId = state.getEntity(attachedSourceId)?.get<AttachedToComponent>()?.targetId
            affected = affected.filter { it == hostId }
        }

        // Here the duration refers to the source of the copied characteristics.
        val copyAnchor = if (effect.duration is Duration.WhileSourceTapped) {
            if (targetId !in state.getBattlefield() ||
                state.getEntity(targetId)?.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>() != true
            ) return EffectResult.success(state)
            targetId
        } else attachedSourceId

        if (affected.isEmpty()) {
            return EffectResult.success(state)
        }

        // Supported durations: `Permanent` (Mirrorform/Clone, baked forever), `EndOfTurn`
        // (reverted at cleanup), `UntilNextEndStep` (reverted on entry to the next end step,
        // coincident with a paired "return it at the beginning of the next end step" trigger —
        // Niko, Light of Hope), and `UntilYourNextTurn` (reverted after the controller's next
        // untap step — Absorbing Man, Taskmaster), and `WhileSourceAttachedToAffected` (reverted by
        // `AttachedCopyExpiryCheck` once the source stops being attached — Blade of Shared Souls), and
        // `WhileSourceAttached` (the same, except the check moves the copy to the source's new host —
        // Metamorphic Alteration).
        // Anything else degrades to permanent.
        var newState = state
        val events = mutableListOf<com.wingedsheep.engine.core.GameEvent>()
        // For "except it has this ability" on a reflexive trigger, the copiable text
        // includes the enclosing trigger and its payment, not just the "when you do" part.
        val retainedTrigger = if (effect.exceptions.retainResolvingTriggeredAbility) {
            val source = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>() }
            val abilities = source?.let {
                cardRegistry.getCard(it.cardDefinitionId)?.triggeredAbilities.orEmpty() + it.copyTriggeredAbilities
            }.orEmpty()
            abilities.firstOrNull {
                (it.effect as? com.wingedsheep.sdk.scripting.effects.ReflexiveTriggerEffect)?.reflexiveEffect == effect
            } ?: context.resolvingTriggeredAbility?.let { resolving ->
                // In the source's own words when it still has it, as for the activated ability below.
                abilities.firstOrNull { it.id == resolving.id } ?: resolving
            }
        } else null
        // The activation snapshot survives changes to the source and to its granting effect. A text
        // change isn't copiable (CR 707.2) and reads the ability again on the copy, so keep the
        // words the source has it in, not the changed ones it was activated with.
        val retainedAbility = context.activatedAbility?.let { activated ->
            val source = context.sourceId
            val container = source?.let(state::getEntity)
            val own = container?.get<CardComponent>()?.let {
                com.wingedsheep.engine.state.components.identity.ownActivatedAbilitiesAsPrinted(
                    it, cardRegistry.getCard(it.cardDefinitionId),
                    container.get<com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent>()?.currentLevel,
                )
            }.orEmpty()
            own.firstOrNull { it.id == activated.id }
                ?: state.grantedActivatedAbilities.firstOrNull { it.entityId == source && it.ability.id == activated.id }?.ability
                ?: activated
        }
        for (entityId in affected) {
            newState = becomeCopyInPlace(
                newState, entityId, targetCard, effect.exceptions, effect.duration, context.controllerId,
                cardRegistry, retainedTrigger, copyAnchor,
            ) ?: continue

            events.add(com.wingedsheep.engine.core.CopiableCharacteristicsChangedEvent(entityId))

            if (retainedTrigger != null) {
                events.add(com.wingedsheep.engine.core.CopiableTriggeredAbilityAddedEvent(entityId))
            }

            if (effect.retainActivatingAbility && retainedAbility != null &&
                newState.grantedActivatedAbilities.none {
                    it.entityId == entityId && it.ability.id == retainedAbility.id
                }
            ) {
                newState = newState.copy(
                    grantedActivatedAbilities = newState.grantedActivatedAbilities +
                        GrantedActivatedAbility(entityId, retainedAbility, Duration.Permanent)
                )
            }
        }

        return EffectResult.success(newState, events)
    }

    /**
     * [CopySourceRead.PERMANENT] / [CopySourceRead.ANY_ZONE]: the object the reference names, read
     * as it last existed on the battlefield once it has left it.
     */
    private fun objectCopiableValues(
        state: GameState,
        effect: EachPermanentBecomesCopyOfTargetEffect,
        context: EffectContext,
        targetId: com.wingedsheep.sdk.model.EntityId,
    ): CardComponent? {
        val sourceLost = TargetResolutionUtils.isLostObject(effect.target, context, state)

        // "Becomes a copy of the exiled creature" (Curie, Emergent Intelligence) names a permanent
        // a cost already moved off the battlefield, and "become copies of that creature" (Absorb
        // Identity) a target an earlier instruction of this resolution bounced: either is copied as
        // it last existed there (CR 608.2h, CR 707.2) — what it was copying, not the card now in
        // exile or hand — from the snapshot the departure captured, which also outlives a token
        // that ceased to exist.
        val departedCopiable = (effect.target as? EffectTarget.SingleEntity)
            ?.takeIf { (sourceLost || targetId !in state.getBattlefield()) && lkiPolicyFor(it) != LkiPolicy.LIVE_ONLY }
            ?.let { context.lkiSnapshotFor(it, targetId)?.copiableCard }
        if (departedCopiable != null) return departedCopiable

        // A source that became a new object with no last-known record to read has nothing to copy,
        // and only ANY_ZONE lets a source that never was a permanent be copied where it is.
        if (sourceLost) return null
        if (effect.sourceRead != CopySourceRead.ANY_ZONE && targetId !in state.getBattlefield()) return null
        return state.getEntity(targetId)?.copiableCardComponent()
    }

    /**
     * [CopySourceRead.CARD]: "a copy of that card" — the card in the zone it moved to, never the
     * permanent it was there before, so a copy effect that applied on the battlefield isn't copied
     * (a dead Clone is a 0/0 Clone). A card that has since left that zone is copied as it last
     * existed there: outside the battlefield a card's copiable values are its own, so they are read
     * off the card wherever it now is — and, should it be back on the battlefield copying
     * something, off the identity it had before that copy. Card entities never cease to exist, so
     * only a token (never "a card") reads as nothing.
     */
    private fun cardCopiableValues(
        state: GameState,
        targetId: com.wingedsheep.sdk.model.EntityId,
    ): CardComponent? {
        val container = state.getEntity(targetId) ?: return null
        if (targetId in state.getBattlefield()) {
            container.get<CopyOfComponent>()?.originalCardComponent?.let { return it }
        }
        // Manifested or exiled face down since: in the graveyard it was face up.
        if (container.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) {
            return container.get<CardComponent>()
        }
        return container.copiableCardComponent()
    }
}

/**
 * Make the battlefield permanent [entityId] a copy of [targetCard]'s copiable values (CR 707.2),
 * baked into its [CardComponent] the way every in-place copy is — the shared body of
 * [EachPermanentBecomesCopyOfTargetExecutor] and the as-transforms copy
 * ([com.wingedsheep.sdk.scripting.BecomesCopyAsTransforms]). Returns null when [entityId] has no
 * card. Emits nothing: callers add the [com.wingedsheep.engine.core.CopiableCharacteristicsChangedEvent].
 *
 * The "except …" clause (CR 707.9) is applied by the shared [CopyExceptionApplier], so it rides on
 * the copy's own CardComponent and lasts exactly as long as the copy does. `isDoubleFaced` stays the
 * copying permanent's own: layout is not a copiable value (CR 707.2), and CR 712.9's Clone/Kruin
 * Outlaw examples turn on the copy's *own* card being double-faced, not the copied one's.
 */
internal fun becomeCopyInPlace(
    state: GameState,
    entityId: com.wingedsheep.sdk.model.EntityId,
    targetCard: CardComponent,
    exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions,
    duration: Duration,
    controllerId: com.wingedsheep.sdk.model.EntityId,
    cardRegistry: CardRegistry,
    resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    attachedSourceId: com.wingedsheep.sdk.model.EntityId? = null,
): GameState? {
    val container = state.getEntity(entityId) ?: return null
    val currentCard = container.get<CardComponent>() ?: return null
    val copier = container.copiableCardComponent()!!
    val copiedCard = CopyExceptionApplier.apply(targetCard, exceptions, resolvingTriggeredAbility,
        copier.colors, copier.baseStats)
        .copy(ownerId = currentCard.ownerId, isDoubleFaced = currentCard.isDoubleFaced)

    // If this permanent is already a copy, keep the existing pre-copy snapshot
    // so a chain of copy effects still reverts to the printed identity on exit.
    val existingCopyOf = container.get<CopyOfComponent>()
    val originalCardSnapshot = existingCopyOf?.originalCardComponent ?: container.ownCardUnderTextExchange() ?: container.get<com.wingedsheep.engine.state.components.identity.FlippedComponent>()?.unflippedCard ?: currentCard
    val originalDefinitionId =
        existingCopyOf?.originalCardDefinitionId ?: currentCard.cardDefinitionId

    return state.updateEntity(entityId) { c ->
        var updated = c.recordCopyLayer(copiedCard, duration, controllerId, attachedSourceId)
            .withCopyIdentity(copiedCard, cardRegistry)
            .with(
                CopyOfComponent(
                    originalCardDefinitionId = originalDefinitionId,
                    copiedCardDefinitionId = targetCard.cardDefinitionId,
                    originalCardComponent = originalCardSnapshot
                )
            )
        // Tag the temporary-copy revert marker. Branch with concrete types so each is stored
        // under its own component key (`with` is a reified generic).
        when (duration) {
            Duration.EndOfTurn -> updated = updated.with(RevertCopyAtEndOfTurnComponent)
            Duration.UntilNextEndStep -> updated = updated.with(RevertCopyAtNextEndStepComponent)
            Duration.UntilTurnedFaceDown -> updated = updated.with(
                com.wingedsheep.engine.state.components.identity.RevertCopyWhenTurnedFaceDownComponent
            )
            Duration.UntilYourNextTurn -> updated = updated.with(
                RevertCopyAtYourNextTurnComponent(controllerId)
            )
            Duration.WhileSourceAttachedToAffected, Duration.WhileSourceAttached -> if (attachedSourceId != null) {
                updated = updated.with(CopyWhileAttachedComponent(attachedSourceId))
            }
            else -> {}
        }
        updated
    }
}

/** The copy durations keyed to the effect's source staying attached — `AttachedCopyExpiryCheck`'s. */
internal fun Duration.isAttachmentKeyed(): Boolean =
    this == Duration.WhileSourceAttachedToAffected || this == Duration.WhileSourceAttached

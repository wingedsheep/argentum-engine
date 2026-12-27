package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.identity.copiableContainer
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.state.components.stack.snapshotFor
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Whether a value read of an [EffectTarget.SingleEntity] falls back to last-known information
 * (CR 113.7a / 603.10 / 608.2h) when its referenced permanent is no longer on the battlefield, or
 * only ever reads the live board.
 *
 * Declared as one exhaustive mapping ([lkiPolicyFor]) so that adding a new
 * [EffectTarget.SingleEntity] is a compile error until its last-known behavior is classified — the
 * fallback can no longer be silently forgotten, nor silently applied where it must not be.
 * Filtered enumeration (Gather / ForEach) is deliberately not modeled here at all: it reads the
 * live battlefield, and a permanent that has left simply is not in the set.
 *
 * This governs value reads only. An *action* aimed at an object that has changed zones does
 * nothing (CR 400.7) — [TargetResolutionUtils.resolveTarget] gates that, not this policy.
 */
enum class LkiPolicy {
    /** Always read the live board; a departed permanent reads as absent (targets, iteration, Amass). */
    LIVE_ONLY,

    /** Read live while on the battlefield; once it has left, read the captured [EntitySnapshot]. */
    LIVE_THEN_LKI,

    /**
     * Read live; once gone, read the snapshot *this resolution* captured when one of its own
     * instructions moved the object off the battlefield ([EffectContext.departedPermanents],
     * CR 608.2h) — and only that. Unlike [LIVE_THEN_LKI] it never falls back to the battlefield-exit
     * snapshot the card itself carries: a loop over graveyard cards that died last turn visits new
     * objects (CR 400.7) whose current characteristics are the answer. This is what lets "for each
     * permanent exiled this way, … a card that shares a card type with it" (Chaotic Transformation)
     * see an exiled token's types and an animated land's Creature type, and what lets a chosen
     * target bounced by an earlier instruction be copied as it last existed (Absorb Identity).
     */
    LIVE_THEN_OWN_MOVE_LKI,
}

fun lkiPolicyFor(reference: EffectTarget.SingleEntity): LkiPolicy = when (reference) {
    // A self-sacrificing/exiling source (or granter), the triggering permanent of a dies/leaves
    // trigger, the host of an Aura/Equipment that detached, and cost-paid permanents (sacrificed /
    // tapped / chosen) are all routinely read after they have left the battlefield
    // (CR 113.7a / 608.2h).
    EffectTarget.Self,
    EffectTarget.GrantingSource,
    EffectTarget.TriggeringEntity,
    EffectTarget.EnchantedCreature,
    EffectTarget.EquippedCreature,
    EffectTarget.EnchantedPermanent,
    is EffectTarget.SacrificedAsCost,
    is EffectTarget.TappedAsCost,
    // A permanent exiled as a cost is read as it last was on the battlefield; a card exiled from
    // another zone has no snapshot and falls through to the card it is in exile.
    is EffectTarget.ExiledAsCost,
    is EffectTarget.PipelineTarget,
    // Never on the battlefield either, but its read is the in-hand capture — its live object may
    // since have been cast or discarded (Titan's Presence's ruling: "as it last existed in your hand").
    is EffectTarget.RevealedAsCost,
    // Likewise: "that card" is the card the cost moved, wherever it has gone since.
    is EffectTarget.PutIntoGraveyardAsCost,
    -> LkiPolicy.LIVE_THEN_LKI

    // A loop's current object is read live — unless this very resolution moved it off the
    // battlefield ("for each permanent exiled this way"), when it is read as it last existed there.
    EffectTarget.IterationEntity -> LkiPolicy.LIVE_THEN_OWN_MOVE_LKI
    // A chosen target is read live — a target that left before resolution is simply gone
    // (CR 608.2b) — unless an earlier instruction of this resolution moved it: "Return target
    // creature to its owner's hand. You may have Shapeshifters you control become copies of that
    // creature" (Absorb Identity) copies it as it last existed on the battlefield (CR 608.2h).
    is EffectTarget.ContextTarget,
    is EffectTarget.BoundVariable,
    -> LkiPolicy.LIVE_THEN_OWN_MOVE_LKI

    // Targets are re-validated at resolution (a departed target fizzles, CR 608.2b); Amass
    // references only ever name a live permanent; Ring-bearer must be on the battlefield; a
    // chosen creature or an attachment host is read where it is now.
    EffectTarget.AffectedEntity,
    EffectTarget.AmassedArmy,
    EffectTarget.ChosenCreature,
    EffectTarget.TokenCreator,
    EffectTarget.AttachedToTriggeringPermanent,
    // The attacked player or planeswalker is read where it is now; the attacker's own departure
    // is already handled by the resolver's snapshot fallback.
    is EffectTarget.AttackedBy,
    is EffectTarget.SpecificEntity,
    is EffectTarget.RingBearer,
    // A library card, an Imprint pile's card and a discarded card are *never* on the battlefield —
    // their characteristics are the printed ones. There is nothing to snapshot, and asking for one
    // would be wrong: the read must fall through to base characteristics, which is what LIVE_ONLY
    // does.
    is EffectTarget.LibraryTop,
    is EffectTarget.LinkedExiledCard,
    is EffectTarget.DiscardedAsCost,
    // The spell or ability that did the targeting is a stack object, never a permanent.
    EffectTarget.TargetingSource,
    // The source of an ability on the stack is read where it is now: a source that left the
    // battlefield names nothing ("if a permanent's ability is countered this way").
    is EffectTarget.SourceOfAbility,
    // The damage source is read where it is now; a departed one is simply gone (no snapshot taken).
    EffectTarget.DamageSource,
    EffectTarget.DamageRecipient,
    -> LkiPolicy.LIVE_ONLY
}

/**
 * The captured [EntitySnapshot] backing a [LkiPolicy.LIVE_THEN_LKI] [reference] that resolved to
 * [entityId] after it left the battlefield, or null if none was captured (the read then falls
 * through to base characteristics). Triggering- and enchanted-creature last-known P/T are still
 * carried as scalars on [EffectContext] and resolved at their own read sites, so they — like every
 * reference with no captured snapshot — return null here.
 */
fun EffectContext.lkiSnapshotFor(reference: EffectTarget.SingleEntity, entityId: EntityId): EntitySnapshot? =
    when (reference) {
        is EffectTarget.SacrificedAsCost -> sacrificedPermanents.snapshotFor(entityId)
        is EffectTarget.TappedAsCost -> tappedEntitySnapshots.snapshotFor(entityId)
        is EffectTarget.ExiledAsCost -> exiledAsCostSnapshots.snapshotFor(entityId)
        is EffectTarget.RevealedAsCost -> revealedAsCostSnapshots.snapshotFor(entityId)
        is EffectTarget.PutIntoGraveyardAsCost -> putIntoGraveyardAsCostSnapshots.snapshotFor(entityId)
        is EffectTarget.PipelineTarget -> chosenEntitySnapshots.snapshotFor(entityId)
        EffectTarget.TriggeringEntity -> triggerContext?.triggeringLastKnownSnapshot?.takeIf { it.entityId == entityId }
        EffectTarget.Self -> lastKnownSourceSnapshot?.takeIf { it.entityId == entityId }
        // The host a departed Aura/Equipment was last attached to, once that host has left too.
        EffectTarget.EnchantedCreature, EffectTarget.EquippedCreature, EffectTarget.EnchantedPermanent ->
            departedSourceSnapshot()?.attachedHost?.takeIf { it.entityId == entityId }
        // The latest departure wins: an object this resolution blinked and then moved again.
        EffectTarget.IterationEntity, is EffectTarget.ContextTarget, is EffectTarget.BoundVariable ->
            departedPermanents.lastOrNull { it.entityId == entityId }
        else -> null
    }

/**
 * The snapshot a value read of [reference], resolved to [entityId], takes instead of the live object — null
 * when it reads the live object, or when nothing was captured and only base characteristics are left. One
 * rule for every characteristic read off a reference (CR 113.7a / 603.10 / 608.2h), per [lkiPolicyFor].
 */
fun EffectContext.lastKnownRead(
    reference: EffectTarget.SingleEntity, entityId: EntityId, state: GameState,
): EntitySnapshot? {
    val policy = lkiPolicyFor(reference)
    if (policy == LkiPolicy.LIVE_ONLY) return null
    val staleSource = reference == EffectTarget.Self &&
        if (objectReferences.captured) {
            !objectReferences.isCurrent(objectReferences.source, state)
        } else {
            sourceBattlefieldTimestamp != null && sourceBattlefieldTimestamp !=
                state.getEntity(entityId)?.get<BattlefieldEntryTimestampComponent>()?.timestamp
        }
    val captured = lkiSnapshotFor(reference, entityId)
    val onBattlefield = entityId in state.getBattlefield()
    // A loop's object back on the battlefield is the new object the loop is visiting (it was returned by
    // this resolution) — read it live, never its old capture. That goes for LIVE_THEN_OWN_MOVE_LKI as a
    // whole, which also takes only the capture of this resolution's own move: a card that left the
    // battlefield some other time is a new object.
    if (policy == LkiPolicy.LIVE_THEN_OWN_MOVE_LKI) return captured.takeIf { !onBattlefield }
    // A triggered ability that functions only off the battlefield (CR 113.6b — one an exiled card gained
    // there, Cosima, God of the Voyage) reads its source where it is: the card's battlefield-exit snapshot
    // describes an earlier object.
    val sourceLiveOffBattlefield = reference == EffectTarget.Self && !staleSource &&
        resolvingTriggeredAbility?.activeZones?.let { Zone.BATTLEFIELD !in it } == true
    val capturedObjectLeft = captured?.objectRef?.let { !state.isCurrentObject(it) } == true
    if (sourceLiveOffBattlefield || (onBattlefield && !staleSource && !capturedObjectLeft)) return null
    // A reference-specific capture (the cost-paid snapshot) wins; otherwise the departed object's own
    // battlefield-exit snapshot, which the entity carries until its next zone change — Archfiend of the
    // Dross killed with its upkeep trigger on the stack counts the oil counters it left with (ruling
    // 2023-02-04).
    return captured ?: state.getEntity(entityId)?.get<LastKnownPermanentComponent>()?.snapshot
}

/**
 * The source as it last existed on the battlefield: the snapshot stamped on its ability when it
 * left, or — for an ability its own departure triggered — the one the trigger carries.
 */
fun EffectContext.departedSourceSnapshot(): EntitySnapshot? =
    lastKnownSourceSnapshot?.takeIf { it.entityId == sourceId }
        ?: triggerContext?.triggeringLastKnownSnapshot?.takeIf { it.entityId == sourceId }

/**
 * The copiable values of the ability's source as it last existed on the battlefield (CR 608.2h,
 * CR 707.2), once it is no longer that permanent: what "a token that's a copy of it" names, for an
 * ability the source's own departure triggered (Chronozoa) as for one it left behind on the stack.
 * A source that died as a copy is copied as what it was copying, and a token that has ceased to
 * exist (CR 704.5d) is still copied. Null while the source is still there, or when it never was a
 * permanent (a card copying itself from a graveyard): those read the live object.
 */
fun EffectContext.departedSourceCopiableContainer(state: GameState): ComponentContainer? =
    departedSourceSnapshot()
        ?.takeIf { sourceReferenceLost || sourceId !in state.getBattlefield() }
        ?.copiableContainer()

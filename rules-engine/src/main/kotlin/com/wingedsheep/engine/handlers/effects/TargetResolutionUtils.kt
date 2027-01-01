package com.wingedsheep.engine.handlers.effects
import com.wingedsheep.engine.state.components.player.DamageReceivedSourcesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureOf
import com.wingedsheep.engine.state.components.battlefield.currentIn
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.LinkedTargetPlayers
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Utility functions for resolving effect targets from symbolic references to concrete entity IDs.
 *
 * Targets in MTG are late-bound: effects reference targets symbolically
 * (e.g., ContextTarget(0) = "the first target chosen at cast time") and these
 * are resolved at execution time against the current game state.
 */
object TargetResolutionUtils {

    /**
     * Resolve [effectTarget] for an instruction that **acts** on the entity, using [context]
     * alone. References that need the game state (attachments, the top of a library, a linked
     * exile pile, controller lookups, …) resolve to null here — use the overload taking a
     * [GameState] for those.
     *
     * An action aimed at the source, the triggering object or a loop's current object resolves to
     * nothing once that object has changed zones (CR 400.7); see [resolveEntity] for value reads,
     * which don't gate.
     */
    fun resolveTarget(effectTarget: EffectTarget, context: EffectContext): EntityId? =
        if (isLostObject(effectTarget, context, state = null)) null
        else entityOf(effectTarget, context, state = null, projected = null)

    /**
     * Resolve [effectTarget] for an instruction that **acts** on the entity. Like the
     * context-only overload, but resolves every reference, consulting [state] for relational ones,
     * and checks the identity-captured objects against [state] as well as against the flags frozen
     * on [context].
     */
    fun resolveTarget(effectTarget: EffectTarget, context: EffectContext, state: GameState): EntityId? =
        if (isLostObject(effectTarget, context, state)) null
        else entityOf(effectTarget, context, state, projected = null)

    /**
     * Resolve [reference] for a **value read** — a characteristic comparison, an
     * `EntityProperty`, the colors a loop iterates. Unlike [resolveTarget] this does not drop an
     * object that has changed zones: the reader falls back to last-known information for it
     * (CR 608.2h, [lkiPolicyFor]).
     *
     * [projected] is the projection a mid-projection caller is building, used where a controller
     * has to be read from it rather than from [GameState.projectedState].
     */
    fun resolveEntity(
        reference: EffectTarget.SingleEntity,
        context: EffectContext,
        state: GameState,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
    ): EntityId? = entityOf(reference, context, state, projected)

    /**
     * Whether [target] names the source, the triggering object, a loop's current object, or an id a
     * delayed trigger bound to its object, and that object has since become a new object (CR 400.7). [state] is null for the context-only
     * resolution, which reads the flags [EffectContext] froze at the start of the instruction.
     */
    fun isLostObject(target: EffectTarget, context: EffectContext, state: GameState?): Boolean {
        val references = context.objectReferences
        return when (target) {
            EffectTarget.Self -> context.sourceReferenceLost ||
                (state != null && !references.isCurrent(references.source, state))
            EffectTarget.TriggeringEntity -> context.triggeringReferenceLost || (state != null &&
                context.triggeringEntityId !in state.turnOrder && !references.isCurrent(references.triggering, state))
            EffectTarget.IterationEntity -> context.iterationReferenceLost ||
                (state != null && references.iteration != null && !references.isIterationCurrent(state))
            is EffectTarget.SpecificEntity -> state != null && references.isBoundLost(target.entityId, state)
            EffectTarget.GrantingSource -> state != null && references.isGranterLost(state)
            EffectTarget.DamageSource -> state != null && references.isDamageSourceLost(state)
            EffectTarget.AttachedToTriggeringPermanent -> state != null &&
                context.triggerContext?.unattachedFromObject?.let { !references.isCurrent(it, state) } == true
            // The host of an Aura/Equipment that has itself left: the object it was last attached to.
            EffectTarget.EnchantedCreature,
            EffectTarget.EquippedCreature,
            EffectTarget.EnchantedPermanent -> state != null &&
                lastKnownHostRef(context, state)?.let { !references.isCurrent(it, state) } == true
            else -> false
        }
    }

    /**
     * The one mapping from a reference to the entity it names. Every resolution — actions, value
     * reads, predicate evaluation — goes through here; the entry points above differ only in the
     * identity gate they apply first. [state] is null when resolving from the context alone, and
     * every reference that needs the game state then names nothing.
     */
    private fun entityOf(
        target: EffectTarget,
        context: EffectContext,
        state: GameState?,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState?,
    ): EntityId? = when (target) {
        EffectTarget.Self -> context.sourceId
        EffectTarget.GrantingSource -> context.granterId
        EffectTarget.Controller -> context.controllerId
        is EffectTarget.ContextTarget -> context.positionalTarget(target.index)?.toEntityId()
        is EffectTarget.BoundVariable -> context.pipeline.namedTargets[target.name]?.toEntityId()
        is EffectTarget.SpecificEntity -> target.entityId
        EffectTarget.TriggeringEntity -> context.triggeringEntityId
        EffectTarget.TargetingSource -> context.triggerContext?.targetingSourceEntityId
        EffectTarget.DamageSource -> context.triggerContext?.damageSourceId
        EffectTarget.DamageRecipient -> context.triggerContext?.damageRecipientId
        is EffectTarget.DiscardedAsCost -> context.discardedAsCostCards.getOrNull(target.index)
        is EffectTarget.RevealedAsCost -> context.revealedAsCostSnapshots.getOrNull(target.index)?.entityId
        is EffectTarget.PutIntoGraveyardAsCost ->
            context.putIntoGraveyardAsCostSnapshots.getOrNull(target.index)?.entityId
        is EffectTarget.SacrificedAsCost -> context.sacrificedPermanents.getOrNull(target.index)?.entityId
        is EffectTarget.TappedAsCost -> context.tappedPermanents.getOrNull(target.index)
        is EffectTarget.ExiledAsCost -> context.exiledAsCostCards.getOrNull(target.index)
        is EffectTarget.PipelineTarget ->
            context.pipeline.storedCollections[target.collectionName]?.getOrNull(target.index)
        EffectTarget.AmassedArmy ->
            context.pipeline.storedCollections[EffectTarget.AmassedArmy.STORAGE_KEY]?.firstOrNull()
        EffectTarget.AffectedEntity -> context.affectedEntityId
        EffectTarget.IterationEntity -> context.iterationEntityId
        is EffectTarget.LibraryTop -> state?.let { resolveLibraryTop(target.player, context, it, projected) }
        EffectTarget.EnchantedCreature,
        EffectTarget.EquippedCreature,
        EffectTarget.EnchantedPermanent -> state?.let { attachmentHost(context, it) }
        EffectTarget.ChosenCreature -> state?.let { chosenCreature(context, it) }
        EffectTarget.TokenCreator -> state?.let { tokenCreator(context, it) }
        is EffectTarget.LinkedExiledCard -> state?.let {
            com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileLookup
                .exiledCard(it, context.sourceId, target.index)
        }
        is EffectTarget.RingBearer -> state?.let { ringBearer(target.player, context, it, projected) }
        EffectTarget.AttachedToTriggeringPermanent -> state?.let { attachedToTriggeringPermanent(context, it) }
        is EffectTarget.AttackedBy -> state?.let { s ->
            entityOf(target.attacker, context, s, projected)?.let { attackedPlayerOrPlaneswalker(s, it) }
        }
        is EffectTarget.SourceOfAbility -> state?.let { s ->
            entityOf(target.ability, context, s, projected)?.let { abilitySourcePermanent(s, it) }
        }
        EffectTarget.TargetController -> state?.let { s ->
            context.targets.firstOrNull()?.let { controllerOfTarget(s, it) }
        }
        EffectTarget.ControllerOfTriggeringEntity -> state?.let { controllerOfTriggeringEntity(context, it) }
        is EffectTarget.ControllerOfPipelineTarget -> state?.let { s ->
            context.pipeline.storedCollections[target.collectionName]?.getOrNull(target.index)
                ?.let { controllerOf(s, it) }
        }
        // A single-player reference names that player; a plural one ("each opponent") names no
        // single entity and goes through [resolvePlayerTargets].
        is EffectTarget.PlayerRef -> state?.let { resolvePlayerRef(target.player, context, it, projected) }
        // Sets of objects name no single entity: the group resolvers handle them.
        // Inside a damage replacement ControllerOfDamageSource is resolved by the damage pipeline
        // from the damage in flight; inside a damage trigger it is the source's controller.
        EffectTarget.ControllerOfDamageSource -> state?.let { damageSourceController(context, it) }
        is EffectTarget.LastDamageSourceController -> state?.getEntity(context.controllerId)
            ?.get<DamageReceivedSourcesThisTurnComponent>()?.noncombatSources
            ?.lastOrNull { it.matches(target.filter, context.controllerId, state) }
            ?.sourceControllerId?.takeIf { it in state.activePlayers }
        is EffectTarget.GroupRef,
        EffectTarget.EachDamagedBySourceThisGame -> null
    }

    /**
     * [EffectTarget.SourceOfAbility]: the permanent the activated or triggered ability
     * [abilityId] on the stack came from, or null when [abilityId] is a spell, has left the stack,
     * or came from an object that isn't (or is no longer) a permanent on the battlefield.
     */
    private fun abilitySourcePermanent(state: GameState, abilityId: EntityId): EntityId? {
        val ability = state.getEntity(abilityId) ?: return null
        val activated = ability.get<ActivatedAbilityOnStackComponent>()
        val triggered = ability.get<TriggeredAbilityOnStackComponent>()
        val sourceId = activated?.sourceId ?: triggered?.sourceId ?: return null
        if (sourceId !in state.getBattlefield()) return null
        // A source that left and came back since the ability was put on the stack, or that entered
        // since it was activated from another zone, is a new object (CR 400.7): it isn't the
        // permanent whose ability this is.
        val origin = (activated?.objectReferences ?: triggered?.objectReferences)?.origin
        if (origin != null && !state.isCurrentObject(origin)) return null
        val stamped = activated?.sourceBattlefieldTimestamp ?: triggered?.sourceBattlefieldTimestamp
        val current = state.getEntity(sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()?.timestamp
        return sourceId.takeIf { stamped == null || stamped == current }
    }

    /**
     * "The chosen creature": the creature the source chose as it entered, while it is still that
     * object (CR 400.7). The source's own leaves trigger reads the choice frozen on its departure,
     * since the live bag went with the old object — and a returned source has chosen anew.
     */
    private fun chosenCreature(context: EffectContext, state: GameState): EntityId? {
        val trigger = context.triggerContext
        trigger?.lastKnownChosenCreature
            ?.takeIf { trigger.triggeringEntityId == context.sourceId }
            ?.let { return it.currentIn(state) }
        return context.sourceId?.let { state.chosenCreatureOf(it) }
    }

    /**
     * The permanent that created the source token, while it is still that object on the
     * battlefield (CR 400.7). A creator that left — even one that came back — names nothing, so a
     * count read off it is 0 (Gutter Grime's Oozes become 0/0).
     */
    private fun tokenCreator(context: EffectContext, state: GameState): EntityId? {
        val stamp = context.sourceId?.let { state.getEntity(it) }
            ?.get<com.wingedsheep.engine.state.components.identity.CreatedByComponent>() ?: return null
        val creator = stamp.creatorId
        if (creator !in state.getBattlefield()) return null
        // A phased-out creator is treated as though it doesn't exist.
        if (state.getEntity(creator)?.has<com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent>() == true) return null
        val generation = stamp.creatorGeneration ?: return creator
        return creator.takeIf { state.objectRef(it)?.generation == generation }
    }

    /**
     * The permanent the source Aura/Equipment is attached to. Once the attachment itself is gone —
     * its own ability paid for it — "enchanted creature" means the host it was attached to as it
     * last existed on the battlefield (CR 608.2h): Thrull Retainer's "Sacrifice this Aura:
     * Regenerate enchanted creature" has already unattached itself by the time the regeneration
     * shield is created, and reading the live link there answers "nothing".
     */
    private fun attachmentHost(context: EffectContext, state: GameState): EntityId? {
        departedAttachment(context, state)?.let { return it.attachedTo }
        val container = context.sourceId?.let { state.getEntity(it) } ?: return null
        return container.get<AttachedToComponent>()?.targetId
            ?: container.get<LastKnownPermanentComponent>()?.snapshot?.attachedTo
    }

    /**
     * The object identity of the host [attachmentHost] names once the source attachment has itself
     * left the battlefield, or null while it is still there (its host is then read live) or when
     * none was captured.
     */
    fun lastKnownHostRef(context: EffectContext, state: GameState): ObjectRef? =
        departedAttachment(context, state)?.attachedToRef

    /**
     * The source Aura/Equipment as it last existed on the battlefield (CR 608.2h), once it has left.
     * A source that came back — and may be attached to something else by now — is a new object
     * (CR 400.7), so its live link doesn't answer for the old one.
     */
    private fun departedAttachment(context: EffectContext, state: GameState): EntitySnapshot? {
        val sourceId = context.sourceId ?: return null
        val source = context.objectReferences.source
        val container = state.getEntity(sourceId)
        val stale = source != null && !context.objectReferences.isCurrent(source, state)
        if (!stale && container?.get<AttachedToComponent>() != null) return null
        val snapshot = context.departedSourceSnapshot()
            ?: container?.get<LastKnownPermanentComponent>()?.snapshot
                ?.takeIf { !stale || it.objectRef == source }
        return snapshot?.takeIf { it.attachedTo != null }
    }

    /**
     * "Its controller": now, or — once the named object has left the battlefield, or the stack —
     * as it last existed there.
     */
    private fun controllerOf(reference: EffectTarget.SingleEntity, context: EffectContext, state: GameState): EntityId? {
        val chosen = chosenTargetOf(reference, context)
        // A mixed player/permanent target reads as "that player or that permanent's controller".
        if (chosen is ChosenTarget.Player) return chosen.playerId
        val id = chosen?.toEntityId() ?: resolveEntity(reference, context, state) ?: return null
        if (reference == EffectTarget.DamageRecipient) return damageRecipientController(id, context, state)
        if (reference == EffectTarget.TriggeringEntity) damageSourceControllerOfTrigger(context, state)?.let { return it }
        val lastKnown = context.lkiSnapshotFor(reference, id)
            ?.takeIf { isLostObject(reference, context, state) }
        return lastKnown?.controllerId ?: chosen?.let { controllerOfTarget(state, it) } ?: controllerOf(state, id)
    }

    /** The target [reference] names when it is a chosen target, as it was chosen. */
    fun chosenTargetOf(reference: EffectTarget.SingleEntity, context: EffectContext): ChosenTarget? = when (reference) {
        is EffectTarget.ContextTarget ->
            if (reference.index == 0) context.targets.firstOrNull() else context.positionalTarget(reference.index)
        is EffectTarget.BoundVariable -> context.pipeline.namedTargets[reference.name]
        else -> null
    }

    /**
     * The controller of a chosen target. A target chosen as a spell or ability on the stack is
     * controlled by the player who cast or activated it, also once it has left the stack without
     * resolving (CR 608.2h): a countered card sits in its *owner's* graveyard, and a countered
     * ability has ceased to exist. Any other target reads [controllerOf]'s ladder.
     */
    fun controllerOfTarget(state: GameState, target: ChosenTarget): EntityId? = when (target) {
        is ChosenTarget.Spell -> lastKnownStackObjectController(state, target.spellEntityId)
            ?: controllerOf(state, target.spellEntityId)
        else -> controllerOf(state, target.toEntityId())
    }

    /**
     * "That creature's controller" for the permanent a deals-damage trigger's damage was dealt to:
     * its controller now while it is still on the battlefield, else its controller when it was dealt
     * the damage (CR 608.2h) — a creature that died to that damage is in its owner's graveyard, or
     * gone altogether if it was a token.
     */
    private fun damageRecipientController(recipientId: EntityId, context: EffectContext, state: GameState): EntityId? {
        if (recipientId in state.getBattlefield()) state.projectedState.getController(recipientId)?.let { return it }
        return context.triggerContext?.damageRecipientControllerId ?: controllerOf(state, recipientId)
    }

    /** "Its owner": a card's owner wherever it is, else the one captured before it ceased to exist. */
    private fun ownerOf(reference: EffectTarget.SingleEntity, context: EffectContext, state: GameState): EntityId? {
        val id = when (reference) {
            is EffectTarget.ContextTarget ->
                (if (reference.index == 0) context.targets.firstOrNull() else context.positionalTarget(reference.index))?.toEntityId()
            else -> resolveEntity(reference, context, state)
        } ?: return null
        return state.getEntity(id)?.get<CardComponent>()?.ownerId
            ?: context.lkiSnapshotFor(reference, id)?.ownerId
            ?: context.departedSourceSnapshot()?.takeIf { reference == EffectTarget.Self }?.ownerId
            ?: context.departedPermanents.lastOrNull { it.entityId == id }?.ownerId
    }

    /**
     * The creature carrying [player]'s Ring-bearer designation, on the battlefield under their
     * control (CR 701.54). Null when the player has no Ring-bearer.
     */
    private fun ringBearer(
        player: Player,
        context: EffectContext,
        state: GameState,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState?,
    ): EntityId? {
        val ownerId = when (player) {
            Player.AnOpponent, Player.EachOpponent, Player.TargetOpponent, Player.TargetPlayer ->
                state.getOpponents(context.controllerId).firstOrNull()
            else -> context.controllerId
        } ?: return null
        return state.getBattlefield().firstOrNull { id ->
            val entity = state.getEntity(id) ?: return@firstOrNull false
            entity.get<com.wingedsheep.engine.state.components.identity.RingBearerComponent>()?.ownerId == ownerId &&
                controllerOf(state, id, projected) == ownerId
        }
    }

    private fun attachedToTriggeringPermanent(context: EffectContext, state: GameState): EntityId? {
        // "Becomes unattached": the host recorded when the trigger fired is the only right
        // answer — the live link is by now either gone or, if the unattach was caused by
        // equipping the attachment elsewhere, pointing at the *new* host. Scoped to the
        // battlefield so a former host that has itself left resolves to nothing, which is
        // Stitcher's Graft's "the triggered ability won't do anything in that case".
        context.triggerContext?.unattachedFromEntityId?.let {
            return it.takeIf { id -> id in state.getBattlefield() }
        }
        // "Enters attached to": the host the attachment entered on, recorded when its own enters
        // trigger fired — "that creature" stays the first one even if the Aura moved since.
        context.triggerContext?.enteredAttachedToEntityId?.let {
            return it.takeIf { id -> id in state.getBattlefield() }
        }
        // "Becomes attached": the triggering entity is the attachment, and the host is its
        // current attachment target. Reading it live means a "for as long as attached" payoff
        // does nothing if the attachment has already moved or left (CR 611.2b) — what Eriette
        // and Assimilation Aegis want.
        val attachmentId = context.triggeringEntityId ?: return null
        return state.getEntity(attachmentId)?.get<AttachedToComponent>()?.targetId
    }

    /**
     * The damage source's controller when the triggering entity *is* the damage source ("whenever
     * a source deals damage to this creature, that source's controller …" — Belltower Sphinx).
     * Its controller now while it is still the object that dealt the damage; otherwise the
     * controller captured with the damage (CR 608.2h) — a burn spell has left the stack by the
     * time the trigger resolves and the card in the graveyard only knows its owner, and a source
     * that left and came back is a new object (CR 400.7).
     */
    private fun damageSourceControllerOfTrigger(context: EffectContext, state: GameState): EntityId? {
        val trigger = context.triggerContext ?: return null
        val sourceId = trigger.damageSourceId?.takeIf { it == context.triggeringEntityId } ?: return null
        if (sourceId in state.getBattlefield() &&
            context.objectReferences.isCurrent(context.objectReferences.triggering, state)
        ) state.projectedState.getController(sourceId)?.let { return it }
        return trigger.damageSourceControllerId ?: controllerOf(state, sourceId)
    }

    /**
     * "That creature's controller" in a deals-damage trigger: the source's controller now if it is
     * still on the battlefield, else its controller when it dealt the damage (CR 608.2h) — a token
     * that died to the same combat damage no longer exists to be asked.
     */
    private fun damageSourceController(context: EffectContext, state: GameState): EntityId? {
        val trigger = context.triggerContext ?: return null
        val sourceId = trigger.damageSourceId ?: return null
        if (sourceId in state.getBattlefield()) state.projectedState.getController(sourceId)?.let { return it }
        return trigger.damageSourceControllerId ?: controllerOf(state, sourceId)
    }

    private fun controllerOfTriggeringEntity(context: EffectContext, state: GameState): EntityId? {
        damageSourceControllerOfTrigger(context, state)?.let { return it }
        if (!context.objectReferences.isCurrent(context.objectReferences.triggering, state)) {
            // The triggering permanent has left the battlefield since it triggered: "its
            // controller" is its last-known controller (CR 608.2h) — the creature that dealt the
            // monarch combat damage and was then destroyed in response still crowns its controller.
            // The triggering *player* is a different person for damage triggers (the player who was
            // dealt the damage), so it is only the fallback for objects that never were permanents.
            context.triggeringEntityId
                ?.let { state.getEntity(it)?.get<LastKnownPermanentComponent>()?.snapshot?.controllerId }
                ?.let { return it }
            context.triggerContext?.triggeringLastKnownSnapshot
                ?.takeIf { it.entityId == context.triggeringEntityId }
                ?.controllerId?.let { return it }
            return context.triggeringPlayerId
        }
        val triggerId = context.triggeringEntityId ?: return null
        val entity = state.getEntity(triggerId) ?: return null
        state.projectedState.getController(triggerId)?.let { return it }
        entity.get<SpellOnStackComponent>()?.let { return it.casterId }
        entity.get<ControllerComponent>()?.playerId?.let { return it }
        // An activated ability's stack entity is a bare container with no
        // ControllerComponent. "That artifact's controller" (Haunting Wind, Artifact
        // Possession) means the controller of the ability's SOURCE permanent — fall
        // through to it, or to the ability's own controller as last-known information
        // if the source has left the battlefield.
        entity.get<ActivatedAbilityOnStackComponent>()?.let { ability ->
            return controllerOf(state, ability.sourceId) ?: ability.controllerId
        }
        // The triggering permanent may itself have left the battlefield: last-known
        // controller (CR 608.2h) before the owner.
        entity.get<LastKnownPermanentComponent>()?.snapshot?.controllerId?.let { return it }
        return entity.get<CardComponent>()?.ownerId
    }

    /**
     * The first chosen target that is a player. "Target player" / "target opponent"
     * references resolve through the bound targets — never through turn order.
     */
    private fun firstPlayerTarget(context: EffectContext): EntityId? =
        context.targets.firstOrNull { it is ChosenTarget.Player }?.toEntityId()
            ?: context.targets.firstOrNull()?.toEntityId()

    /**
     * "Defending player" for an effect (CR 506.2, 508.5): the player bound into the context by a
     * combat check, else the player the *triggering* attacker is attacking, else the one the source
     * is attacking. The triggering attacker wins over the source because an ability that refers to
     * both an attacking creature and a defending player means that creature's defender (CR 508.5):
     * "Whenever a Dragon you control attacks, creatures defending player controls get -1/-1"
     * (Silumgar, the Drifting Death) answers with that Dragon's defender in multiplayer, even when
     * Silumgar itself attacks someone else. For "whenever this attacks" both are the same creature.
     * Outside combat the last resort is the trigger's player — the damaged player of a "deals combat
     * damage to a player" trigger whose source has since left.
     *
     * [projected] is the in-flight projection when this is read while projecting; see [playerDefending].
     */
    fun resolveDefendingPlayer(
        context: EffectContext,
        state: GameState,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
    ): EntityId? {
        context.defendingPlayerId?.let { return it }
        defendingPlayerOfAttacker(state, context.triggeringEntityId, projected)?.let { return it }
        // The attacker left combat without a trace (a token that ceased to exist): whom it attacked as the trigger fired.
        context.triggerContext?.capturedAttackerDefenders?.get(context.triggeringEntityId)
            ?.let { playerDefending(state, it, projected) }?.let { return it }
        defendingPlayerOfAttacker(state, context.sourceId, projected)?.let { return it }
        return (context.triggeringPlayerId ?: context.triggeringEntityId)
            ?.takeIf { it in state.turnOrder }
    }

    /**
     * The combat half of [resolveDefendingPlayer], shared with target-filter evaluation (which has
     * no [EffectContext]): the triggering attacker's defending player, else the source's (CR 508.5).
     * Also covers a source that never attacks — an Equipment or Aura whose "whenever equipped
     * creature attacks" fired reads the equipped attacker (Nuka-Nuke Launcher).
     */
    fun defendingPlayerOfTriggerOrSource(
        state: GameState,
        triggeringEntityId: EntityId?,
        sourceId: EntityId?,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
    ): EntityId? =
        defendingPlayerOfAttacker(state, triggeringEntityId, projected)
            ?: defendingPlayerOfAttacker(state, sourceId, projected)

    /**
     * The player a creature [controllerId] puts onto the battlefield "tapped and attacking"
     * attacks (CR 508.4): the source's defending player when that is one of [controllerId]'s
     * opponents, else an opponent already defending in this combat, else the first opponent.
     *
     * [resolveDefendingPlayer] alone isn't enough: when the source isn't attacking, it falls
     * back to the trigger's player, and for "whenever you attack" (Warren Warleader) that is
     * the attacker — the token would attack its own controller and be unblockable.
     */
    fun defenderForEnteringAttacker(context: EffectContext, state: GameState, controllerId: EntityId): EntityId? {
        val opponents = state.getOpponents(controllerId)
        resolveDefendingPlayer(context, state)?.takeIf { it in opponents }?.let { return it }
        val defending = com.wingedsheep.engine.mechanics.combat.CombatDefenders.defendingPlayers(state)
        return opponents.firstOrNull { it in defending } ?: opponents.firstOrNull()
    }

    /**
     * The player [attackerId] is attacking (CR 802.2a), read from combat: its own
     * `AttackingComponent` while it is still on the battlefield, else the defender frozen into its
     * battlefield-exit snapshot. A creature attacking a planeswalker or battle maps to that
     * permanent's controller / protector — "defending player" is always a player.
     *
     * The frozen leg is the rule's own second clause: once the creature "is no longer attacking",
     * the defending player is still the one it *was* attacking before it left combat. That is what
     * lets an ability which sacrifices its own source *before* naming the defending player still
     * find them (Mindstab Thrull, Necrite) — the sacrifice tears the live component down
     * mid-resolution, and every read after it would otherwise fall through to the ability's
     * controller, the attacking player, the one player it cannot be.
     */
    fun defendingPlayerOfAttacker(
        state: GameState,
        attackerId: EntityId?,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
    ): EntityId? {
        return attackedDefender(state, attackerId)?.let { playerDefending(state, it, projected) }
    }

    /**
     * The defending player for an attack on [defenderId], a player, planeswalker or battle.
     *
     * A planeswalker's controller comes from [projected], which a caller running *inside* projection
     * must supply: asking the state for its projection there would start the same projection again.
     */
    fun playerDefending(
        state: GameState,
        defenderId: EntityId,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
    ): EntityId? {
        // A player defends as themselves, a planeswalker for its controller, and a battle for its
        // protector (CR 310.9d) — which for a Siege is not its controller.
        if (defenderId in state.turnOrder) return defenderId
        return com.wingedsheep.engine.mechanics.battle.Battles.protectorOf(state, defenderId)
            ?: controllerOf(state, defenderId, projected)
    }

    /** The player, planeswalker or battle [attackerId] is attacking — live, else from its exit snapshot. */
    private fun attackedDefender(state: GameState, attackerId: EntityId?): EntityId? {
        val container = attackerId?.let { state.getEntity(it) } ?: return null
        return container.get<AttackingComponent>()?.defenderId
            ?: container.get<LastKnownPermanentComponent>()?.snapshot?.attackedDefenderId
    }

    /**
     * [EffectTarget.AttackedBy]: the player or planeswalker [attackerId] is (or, having left the
     * battlefield, was) attacking. A battle is neither, so it names nothing (Raid Bombardment's
     * ruling); so does a planeswalker that has since left the battlefield.
     */
    private fun attackedPlayerOrPlaneswalker(state: GameState, attackerId: EntityId): EntityId? {
        val defenderId = attackedDefender(state, attackerId) ?: return null
        if (defenderId in state.turnOrder) return defenderId
        return defenderId.takeIf {
            it in state.getBattlefield() && state.projectedState.isPlaneswalker(it)
        }
    }

    /**
     * Central single-player resolution for a [Player] reference. Every executor that
     * maps a `Player` to one concrete player id goes through here — per-executor copies
     * of this switch are what made `EffectContext.opponentId` so hard to kill.
     *
     * Multi-player references ([Player.Each], [Player.EachOpponent],
     * [Player.ActivePlayerFirst]) return `null`: they have no single-player meaning and
     * must be resolved through [resolvePlayers].
     */
    fun resolvePlayerRef(
        player: Player,
        context: EffectContext,
        state: GameState,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
    ): EntityId? {
        return when (player) {
            Player.You -> context.controllerId
            Player.TargetPlayer, Player.TargetOpponent, Player.Any -> firstPlayerTarget(context)
            is Player.ContextPlayer -> context.positionalTarget(player.index)?.toEntityId()
            is Player.BoundVariable -> context.pipeline.namedTargets[player.name]?.toEntityId()
            Player.TriggeringPlayer -> context.triggeringPlayerId ?: context.triggeringEntityId
            Player.ActivePlayer -> state.activePlayerId
            Player.Candidate -> context.candidatePlayerId
            Player.AnOpponent -> state.getOpponents(context.controllerId).firstOrNull()
            Player.DefendingPlayer -> resolveDefendingPlayer(context, state, projected)
            // A promise survives the recipient leaving, but no effect can act on that player.
            Player.ChosenOpponent -> context.chosenOpponent(state)?.takeIf { it in state.activePlayers }
            Player.ChosenPlayer -> context.chosenPlayer(state)
            is Player.Neighbor -> resolvePlayerRef(player.from, context, state, projected)?.let { from ->
                if (from !in state.activePlayers) return null
                val others = state.turnOrderStartingWith(from).drop(1)
                val seats = if ((player.direction == com.wingedsheep.sdk.scripting.references.SeatDirection.LEFT) != state.turnOrderReversed) others
                    else others.asReversed()
                seats.firstOrNull { !player.opponentsOnly || state.isOpponentOf(from, it) }
            }
            Player.EnchantedPlayer -> enchantedPlayer(context, state)
            is Player.OwnerOf -> ownerOf(player.entity, context, state)
            // "You", read off the source instead of the context — the one reference that survives
            // a per-player rebind of controllerId (CountPlayersWith / ForEach-over-players).
            // Falls back to the context controller for sources that aren't on the battlefield
            // (a resolving spell), where the two always agree anyway.
            Player.ControllerOfSource -> context.effectControllerId ?: context.sourceId
                ?.let { controllerOf(state, it, projected) }
                ?: context.controllerId
            is Player.ControllerOf -> controllerOf(player.entity, context, state)
            // The controller of the Aura/Equipment that granted the resolving ability — not the
            // bearer's controller, who activated it (Hold for Ransom). [controllerOf]'s ladder ends
            // in last-known controller, so an earlier "sacrifice it" step doesn't lose the player
            // (a token granter has ceased to exist: the departed snapshot answers).
            Player.ControllerOfGrantingSource -> context.granterId?.let { id ->
                controllerOf(state, id, projected)
                    ?: context.departedPermanents.lastOrNull { it.entityId == id }?.controllerId
            }
            // "its controller", inside a ForEach over entities — the loop's current entity, not the
            // effect's source or its chosen target.
            // A loop's object this resolution moved off the battlefield answers with the controller
            // captured as it left (CR 608.2h) even once it has ceased to exist — an exiled token.
            Player.ControllerOfIterationEntity -> context.iterationEntityId?.let { id ->
                controllerOf(state, id, projected)
                    ?: context.departedPermanents.lastOrNull { it.entityId == id }?.controllerId
            }
            // "its controller" for the permanent a continuous effect is modifying.
            Player.ControllerOfAffectedEntity -> context.affectedEntityId
                ?.let { controllerOf(state, it, projected) }
            // The other end of a becomes-target trigger: whoever controls the spell or ability
            // that did the targeting (Fractured Loyalty). The trigger context carries the
            // targeting stack object; [stackObjectController] reads it while it is still on the
            // stack, and [controllerOf] supplies last-known information once it has left.
            // A discard's cause is stamped on the event as a controller id instead (Psychic Purge):
            // the causing sorcery or ability has usually left the stack by resolution.
            Player.ControllerOfCause -> context.triggerContext?.let { tc ->
                tc.targetingSourceEntityId?.let { lastKnownStackObjectController(state, it) ?: controllerOf(state, it) }
                    ?: tc.causeControllerId
            }
            // "That source's controller", for the pipelines that are keyed by Player rather than
            // EffectTarget (Belltower Sphinx's mill). Same entity the EffectTarget form reads, and
            // [controllerOf]'s ladder ends in last-known controller then owner — which is what
            // makes it work for a burn spell that has already left the stack by resolution
            // (CR 608.2h). Distinct from [Player.TriggeringPlayer], which reads the context's
            // *player* slot and is null when the thing that triggered the ability was an object.
            Player.ControllerOfTriggeringEntity -> damageSourceControllerOfTrigger(context, state)
                ?: context.triggeringEntityId?.let { id ->
                    // A token may have ceased to exist, or a new object may occupy its old id.
                    context.triggerContext?.triggeringLastKnownSnapshot?.takeIf {
                        it.entityId == id && !context.objectReferences.isCurrent(context.objectReferences.triggering, state)
                    }?.controllerId ?: controllerOf(state, id)
                }
            // A group has no single player; [resolvePlayers] lists it. Collapsing one to its first
            // player would silently leave out the others.
            Player.Each, Player.EachOpponent, Player.EachOtherPlayer, Player.EachTeammate, Player.EachDefendingPlayer, Player.EachAttackedPlayer, Player.ActivePlayerFirst,
            Player.EachStartingWithYou, Player.EachStartingWithNextOpponent,
            Player.EachTargetedPlayer, Player.OwnersOfLinkedExile -> null
            // One recorded player is that player ("a single graveyard", Jötun Grunt); several are a group.
            is Player.InCollection -> playersInCollection(state, context, player.collection).singleOrNull()
            Player.TargetedByLinkedAbility -> LinkedTargetPlayers.of(state, context).singleOrNull()
        }
    }

    /**
     * The players a `StorePlayer` step recorded in the pipeline collection [collection]
     * ([Player.InCollection]), in APNAP order (CR 101.4), skipping anyone who has left the game.
     * A missing or empty collection is nobody.
     */
    fun playersInCollection(state: GameState, context: EffectContext, collection: String): List<EntityId> {
        val recorded = context.pipeline.storedCollections[collection].orEmpty().toSet()
        if (recorded.isEmpty()) return emptyList()
        return state.apnapOrder.filter { it in recorded }
    }

    /**
     * Distinct owners of the cards still in the effect source's linked-exile pile
     * ([com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent], populated by
     * `Effects.ExileLinkedToSource`). Backs [Player.OwnersOfLinkedExile]. The component persists across
     * the source's own zone change, so this resolves correctly from a leaves-the-battlefield
     * trigger. Only cards still in an exile zone count (a token that ceased to exist, or a card that
     * has since left exile, drops out); owners are deduplicated so a player owning several exiled
     * cards is listed once. Empty — never "all players" — when nothing qualifies.
     */
    fun linkedExileOwners(state: GameState, context: EffectContext): List<EntityId> {
        val sourceId = context.sourceId ?: return emptyList()
        val linked = state.getEntity(sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>()
            ?: return emptyList()
        return linked.exiledIds
            .filter { id ->
                state.zones.any { (zone, cards) ->
                    zone.zoneType == com.wingedsheep.sdk.core.Zone.EXILE && id in cards
                }
            }
            .mapNotNull { id ->
                val container = state.getEntity(id)
                container?.get<OwnerComponent>()?.playerId
                    ?: container?.get<CardComponent>()?.ownerId
            }
            .distinct()
    }

    /**
     * Resolve a player target from the effect target definition and context.
     */
    fun resolvePlayerTarget(effectTarget: EffectTarget, context: EffectContext): EntityId? {
        return when (effectTarget) {
            is EffectTarget.Controller -> context.controllerId
            is EffectTarget.ContextTarget -> context.positionalTarget(effectTarget.index)?.toEntityId()
            is EffectTarget.BoundVariable -> context.pipeline.namedTargets[effectTarget.name]?.toEntityId()
            is EffectTarget.PipelineTarget ->
                context.pipeline.storedCollections[effectTarget.collectionName]?.getOrNull(effectTarget.index)
            is EffectTarget.PlayerRef -> when (effectTarget.player) {
                Player.You -> context.controllerId
                Player.TargetPlayer, Player.TargetOpponent, Player.Any -> firstPlayerTarget(context)
                Player.TriggeringPlayer -> context.triggeringPlayerId ?: context.triggeringEntityId
                else -> null
            }
            else -> null
        }
    }

    /**
     * The player the source Aura is attached to (CR 303 enchant player), or `null` when the source
     * isn't attached to a player. Reads the source's [AttachedToComponent] target and confirms it
     * is a player (in [GameState.turnOrder]). Used to resolve [Player.EnchantedPlayer].
     */
    fun enchantedPlayer(context: EffectContext, state: GameState): EntityId? =
        enchantedPlayer(context.sourceId, state, context.lastKnownSourceSnapshot)

    /**
     * [enchantedPlayer] by source id. Once the Aura has left the battlefield, "enchanted player" is
     * the player it was attached to as it last existed there (CR 608.2h): Overencumbered's ETB
     * still hands its tokens to the remembered opponent when the Aura is destroyed in response.
     * The battlefield-exit snapshot is per-object, so a re-entered Aura never answers with its
     * previous incarnation's player.
     */
    fun enchantedPlayer(sourceId: EntityId?, state: GameState, lastKnownSource: EntitySnapshot? = null): EntityId? {
        if (sourceId == null) return null
        val container = state.getEntity(sourceId)
        val hostId = container?.get<AttachedToComponent>()?.targetId
            ?: container?.get<LastKnownPermanentComponent>()?.snapshot?.attachedTo
            ?: lastKnownSource?.takeIf { it.entityId == sourceId }?.attachedTo
        return hostId?.takeIf { it in state.turnOrder }
    }

    /**
     * The controller of [entityId] wherever the entity is. A spell on the stack is controlled by
     * its caster ([SpellOnStackComponent.casterId] — the stack object's [ControllerComponent]
     * still reflects the owner when a player casts a card they don't own). A battlefield
     * permanent reads the *projected* controller: control-changing effects (Threaten, Empress
     * Galina) live in Layer 2 and never touch the base [ControllerComponent]. An entity that has
     * left the battlefield reads its last-known controller (CR 608.2h,
     * [LastKnownPermanentComponent]) — so "Destroy target creature. Its controller creates two
     * Map tokens." credits the controller-at-death, not the owner. Finally falls back to the
     * owner (cards that never were permanents, e.g. a discarded card).
     */
    /**
     * The controller of a **stack object** — the caster of a spell, or the controller of an
     * activated or triggered ability. Returns `null` for anything that is not a stack object,
     * so callers can fall through to a battlefield/last-known lookup.
     *
     * A stack object's own [ControllerComponent] is not authoritative: it still reflects the
     * owner when a player casts a card they don't own, which is why each of the three stack
     * components carries its own controller field.
     */
    fun stackObjectController(state: GameState, entityId: EntityId): EntityId? {
        val container = state.getEntity(entityId) ?: return null
        return container.get<SpellOnStackComponent>()?.casterId
            ?: container.get<ActivatedAbilityOnStackComponent>()?.controllerId
            ?: container.get<TriggeredAbilityOnStackComponent>()?.controllerId
    }

    /**
     * [stackObjectController], or — once the stack object left the stack without resolving
     * (countered, exiled, returned to hand) — its controller as it last existed there
     * ([GameState.departedSpells], [GameState.departedAbilities]; CR 608.2h). Null for an entity that
     * is not, and was not this turn, a stack object. Only for a reference that names the object *as*
     * a stack object (a spell target, the spell that did the targeting): the card it became is a
     * new object (CR 400.7), whose controller is [controllerOf]'s.
     */
    fun lastKnownStackObjectController(state: GameState, entityId: EntityId): EntityId? =
        stackObjectController(state, entityId)
            ?: state.departedSpells[entityId]?.spell?.get<SpellOnStackComponent>()?.casterId
            ?: state.departedAbilities[entityId]?.ability?.let {
                it.get<ActivatedAbilityOnStackComponent>()?.controllerId
                    ?: it.get<TriggeredAbilityOnStackComponent>()?.controllerId
            }

    /**
     * The controller of [entityId] in any zone: a stack object's caster / controller, else the
     * [projected] controller, the base one, the last-known one, and finally the owner.
     */
    internal fun controllerOf(
        state: GameState,
        entityId: EntityId,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
    ): EntityId? {
        val entity = state.getEntity(entityId) ?: return null
        // A targeted activated/triggered ability on the stack is a bare container with no
        // ControllerComponent: "its controller" (Ertai Resurrected) is the ability's controller.
        return entity.get<SpellOnStackComponent>()?.casterId
            ?: entity.get<ActivatedAbilityOnStackComponent>()?.controllerId
            ?: entity.get<TriggeredAbilityOnStackComponent>()?.controllerId
            ?: (projected ?: state.projectedState).getController(entityId)
            ?: entity.get<ControllerComponent>()?.playerId
            ?: entity.get<LastKnownPermanentComponent>()?.snapshot?.controllerId
            ?: entity.get<CardComponent>()?.ownerId
    }

    /**
     * Resolve a player target with access to game state (for relational references like OwnerOf/ControllerOf).
     */
    fun resolvePlayerTarget(effectTarget: EffectTarget, context: EffectContext, state: GameState): EntityId? {
        // Player references get the full state-aware resolution (combat derivation,
        // chosen-opponent slots, relational owner/controller lookups).
        if (effectTarget is EffectTarget.PlayerRef) {
            return resolvePlayerRef(effectTarget.player, context, state)
        }

        // Try stateless resolution first
        resolvePlayerTarget(effectTarget, context)?.let { return it }

        // A player pinned by entity id. Used when an executor computes a set of players at
        // resolution and lowers the choice between them into a sub-effect — there is no symbolic
        // reference that could name the answer, so the id is carried directly (Loxodon
        // Peacekeeper's tie-break). Guarded on turn order so a permanent's id can never be
        // mistaken for a player.
        if (effectTarget is EffectTarget.SpecificEntity) {
            return effectTarget.entityId.takeIf { it in state.turnOrder }
        }

        // Handle TargetController: resolve the first target, then look up its controller
        if (effectTarget is EffectTarget.TargetController) {
            return context.targets.firstOrNull()?.let { controllerOfTarget(state, it) }
        }

        // "Its controller" as a *player* reference — the controller of the entity that fired the
        // trigger (Gonti, Night Minister: the creature that dealt the combat damage). The entity
        // resolver already walks projected controller → base controller → ability source →
        // last-known controller → owner, so this delegates rather than duplicating that ladder.
        // "That creature's controller" in a damage trigger delegates the same way.
        if (effectTarget is EffectTarget.ControllerOfTriggeringEntity ||
            effectTarget is EffectTarget.ControllerOfDamageSource ||
            effectTarget is EffectTarget.LastDamageSourceController) {
            return resolveTarget(effectTarget, context, state)
        }

        // Handle ControllerOfPipelineTarget: look up controller of the pipeline-stored entity
        if (effectTarget is EffectTarget.ControllerOfPipelineTarget) {
            val targetEntityId = context.pipeline.storedCollections[effectTarget.collectionName]?.getOrNull(effectTarget.index) ?: return null
            return controllerOf(state, targetEntityId)
        }

        return null
    }

    /**
     * Every player [player] names, or nobody when it names nobody: "up to one target player" with no
     * player chosen, a target that became illegal, an empty collection. The one place a reference turns
     * into a list. There is no `else`, so a new [Player] doesn't compile until it says whom it means.
     *
     * Players who have left the game are left out, and a group comes in turn order unless the reference
     * names another one ([Player.ActivePlayerFirst]). A caller that wants something else, such as APNAP
     * order or a tally that still counts a departed player, says so itself.
     */
    fun resolvePlayers(
        player: Player,
        context: EffectContext,
        state: GameState,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
    ): List<EntityId> = when (player) {
        Player.Each, Player.Any -> state.activePlayers
        Player.ActivePlayerFirst -> state.apnapOrder
        Player.EachStartingWithYou -> state.turnOrderStartingWith(context.controllerId)
        Player.EachStartingWithNextOpponent -> state.turnOrderStartingWithNextOpponent(context.controllerId)
        Player.EachOpponent -> state.getOpponents(context.controllerId)
        Player.EachOtherPlayer -> state.getOtherPlayers(context.controllerId)
        Player.EachTeammate -> state.getTeammates(context.controllerId)
        Player.EachDefendingPlayer ->
            com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
        Player.EachAttackedPlayer ->
            com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state)
        // "Those players". Targets that became illegal are already absent from `context.targets`.
        Player.EachTargetedPlayer -> context.targets.filterIsInstance<ChosenTarget.Player>().map { it.playerId }.distinct()
        is Player.InCollection -> playersInCollection(state, context, player.collection)
        Player.TargetedByLinkedAbility -> LinkedTargetPlayers.of(state, context)
        Player.OwnersOfLinkedExile -> linkedExileOwners(state, context)
        // A target that isn't a player is nobody here; its controller is [Player.ControllerOf].
        is Player.ContextPlayer -> listOfNotNull((context.positionalTarget(player.index) as? ChosenTarget.Player)?.playerId)
        is Player.BoundVariable -> listOfNotNull((context.pipeline.namedTargets[player.name] as? ChosenTarget.Player)?.playerId)
        Player.You, Player.TargetPlayer, Player.TargetOpponent, Player.TriggeringPlayer, Player.ActivePlayer,
        Player.Candidate, Player.AnOpponent, Player.DefendingPlayer, Player.ChosenOpponent, Player.ChosenPlayer,
        Player.EnchantedPlayer, is Player.Neighbor, is Player.OwnerOf, is Player.ControllerOf,
        Player.ControllerOfSource, Player.ControllerOfGrantingSource, Player.ControllerOfIterationEntity,
        Player.ControllerOfAffectedEntity, Player.ControllerOfCause, Player.ControllerOfTriggeringEntity ->
            listOfNotNull(resolvePlayerRef(player, context, state, projected))
    }

    /**
     * Resolve a player target to a list of player IDs (for multi-player effects like "each player").
     */
    fun resolvePlayerTargets(effectTarget: EffectTarget, state: GameState, context: EffectContext): List<EntityId> {
        return when (effectTarget) {
            is EffectTarget.Controller -> listOf(context.controllerId)
            is EffectTarget.BoundVariable -> context.pipeline.namedTargets[effectTarget.name]?.toEntityId()?.let { listOf(it) } ?: emptyList()
            is EffectTarget.PipelineTarget -> {
                context.pipeline.storedCollections[effectTarget.collectionName]?.getOrNull(effectTarget.index)
                    ?.let { listOf(it) } ?: emptyList()
            }
            is EffectTarget.ControllerOfPipelineTarget -> {
                val targetEntityId = context.pipeline.storedCollections[effectTarget.collectionName]?.getOrNull(effectTarget.index) ?: return emptyList()
                controllerOf(state, targetEntityId)?.let { listOf(it) } ?: emptyList()
            }
            is EffectTarget.PlayerRef -> resolvePlayers(effectTarget.player, context, state)
            // Use the state-aware resolver so state-dependent targets (e.g. TargetController,
            // which reads the target spell/permanent's controller) resolve here too. It tries
            // the stateless path first, so this stays a superset of the previous behavior.
            else -> resolvePlayerTarget(effectTarget, context, state)?.let { listOf(it) } ?: emptyList()
        }
    }

    /** Library membership is read live, without revealing the card or retaining an old top. */
    fun resolveLibraryTop(
        player: Player,
        context: EffectContext,
        state: GameState,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null
    ): EntityId? {
        val playerId = if (player == Player.ControllerOfSource && projected != null) {
            context.sourceId?.let { projected.getController(it) } ?: context.controllerId
        } else resolvePlayerRef(player, context, state, projected)
        return playerId?.takeIf { it in state.turnOrder }?.let { state.getLibrary(it).firstOrNull() }
    }

    /**
     * Convert a ChosenTarget to an EntityId.
     */
    fun ChosenTarget.toEntityId(): EntityId = when (this) {
        is ChosenTarget.Player -> playerId
        is ChosenTarget.Permanent -> entityId
        is ChosenTarget.Card -> cardId
        is ChosenTarget.Spell -> spellEntityId
    }
}

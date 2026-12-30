package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.RevealTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayFromTopWithAlternativeCost
import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.core.CardPlottedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.AfterResolveDestinationComponent
import com.wingedsheep.engine.state.components.identity.PlayWithCostIncreaseComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.state.components.identity.PlottedComponent
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.engine.state.permissions.addMayPlayPermission
import com.wingedsheep.engine.state.permissions.revokeSupersededPermissionsFromSource
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.conditions.SourcePlottedOnPriorTurn
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect
import com.wingedsheep.sdk.scripting.effects.GrantPlayWithCostIncreaseEffect
import com.wingedsheep.sdk.scripting.effects.GrantPlayWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.MakePlottedEffect
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for GrantMayPlayFromExileEffect.
 *
 * Registers a [MayPlayPermission] on the game state targeting the cards in the named
 * collection, granting the controller permission to play them from exile. The expiry
 * is encoded on the permission (until end of turn, until a future step, or permanent).
 */
class GrantMayPlayFromExileExecutor(private val registry: com.wingedsheep.engine.registry.CardRegistry) : EffectExecutor<GrantMayPlayFromExileEffect> {

    override val effectType: KClass<GrantMayPlayFromExileEffect> = GrantMayPlayFromExileEffect::class

    override fun execute(
        state: GameState,
        effect: GrantMayPlayFromExileEffect,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId
        val collection = effect.from?.let { context.pipeline.storedCollections[it] }.orEmpty()
        if (collection.isEmpty() && effect.includeMatchingExiledCards == null) return EffectResult.success(state)

        effect.foretellCostReduction?.let { reduction ->
            var marked = state
            for (cardId in collection) {
                if (cardId !in state.getExile(controllerId)) continue
                val card = state.getEntity(cardId)?.get<CardComponent>() ?: continue
                val def = registry.getCard(card.cardDefinitionId) ?: continue
                val printed = def.keywordAbilities
                    .filterIsInstance<com.wingedsheep.sdk.scripting.KeywordAbility.Foretell>().firstOrNull()?.cost
                val granted = card.manaCost.takeUnless { def.hasNoManaCost || card.typeLine.isLand }
                    ?.reduceGeneric(reduction)
                marked = com.wingedsheep.engine.mechanics.ForetellGrants.markForetold(
                    marked, cardId, controllerId, granted ?: printed,
                    com.wingedsheep.engine.mechanics.ForetellGrants.reducedFaceCosts(def, reduction),
                    otherCost = printed,
                )
            }
            return EffectResult.success(marked)
        }

        // Turn-keyed windows ("until your next turn") follow the *activating* player, not
        // necessarily the player who may play the cards. They coincide for a single-player
        // impulse, but diverge when the grant runs inside a per-player loop that rebinds the
        // controller to each card's owner (Memory Vessel): the effect controller is the
        // activating player whose next turn closes the window for everyone. effectControllerId
        // survives the per-player rebinding (the source itself may already be in exile from a
        // cost, so it can't be read off the source's ControllerComponent).
        val activatingPlayer = context.effectControllerId ?: controllerId

        val (isPermanent, supersedesSameSource, endsWhenSourceUncontrolled,
            endsWhenSourceLeavesBattlefield) = cleanupBehaviorFor(effect.expiry)

        // CR 611.2b: a "for as long as ..." duration that is already over when the effect would
        // first be applied means the effect does nothing at all — the rule's own Master Thief
        // example. If the granting permanent has left the battlefield, or been stolen, while this
        // ability sat on the stack, the window never opens and no permission is created. Without
        // this the grant would be born already-dead and merely revoked on the next SBA pass, which
        // is observably different: the card would be castable during that window.
        if (endsWhenSourceUncontrolled || endsWhenSourceLeavesBattlefield) {
            val sourceId = context.sourceId
            // A source that left and returned is a new object, as gone as one that stayed away.
            val sourceGone = sourceId == null || context.sourceReferenceLost ||
                !state.getBattlefield().contains(sourceId)
            // The controller half applies only to "for as long as you control it"; the
            // battlefield-only window is deliberately blind to who holds the source, because the
            // grantee often isn't its controller at all (Shared Fate grants to opponents).
            val sourceStolen = endsWhenSourceUncontrolled && !sourceGone &&
                state.projectedState.getController(sourceId) != activatingPlayer
            if (sourceGone || sourceStolen) {
                return EffectResult.success(state)
            }
        }

        var newState = state

        // Superseding grant: this source (e.g. Superior Foes of Spider-Man) exiling another card
        // revokes the play permission on the card it previously exiled — only the latest stays
        // playable. Revoke the prior same-source grant before registering the new one. Requires a
        // real source id to identify siblings; without one the grant just persists like Permanent.
        if (supersedesSameSource) {
            context.sourceId?.let { newState = newState.revokeSupersededPermissionsFromSource(it) }
        }

        // "If a spell cast this way would be put into a graveyard, exile it instead" (Nita,
        // Forum Conciliator). Stamp the granted cards now; StackResolver honors
        // AfterResolveDestinationComponent on resolution / counter / fizzle, redirecting it.
        effect.insteadOfGraveyard?.let { destination ->
            for (cardId in collection) {
                newState = newState.updateEntity(cardId) { container ->
                    container.with(AfterResolveDestinationComponent(destination = destination))
                }
            }
        }

        // ownerControls (Suspend Aggression): each exiled card's *owner* — not the effect's
        // controller — may play it, and any turn-keyed expiry ("until the end of their next turn")
        // is measured against that owner's own turns. Group cards by owner and grant one permission
        // per owner, keyed to that owner; otherwise grant a single permission to the recipient —
        // the controller unless the effect names another player (Gonti, Night Minister grants to
        // the damaging creature's controller). An unresolvable recipient falls back to the
        // controller rather than dropping the grant silently.
        val recipientId = if (effect.recipient == EffectTarget.Controller) {
            controllerId
        } else {
            context.resolvePlayerTarget(effect.recipient, newState) ?: controllerId
        }
        val groups: Map<EntityId, List<EntityId>> = if (effect.ownerControls) {
            collection.groupBy { cardId ->
                newState.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: controllerId
            }
        } else {
            mapOf(recipientId to collection)
        }

        for ((grantee, cardIds) in groups) {
            // Turn boundaries for an owner-controlled grant follow that owner; for the default
            // controller grant they follow the activating player (Memory Vessel rebinding).
            val expiryAnchor = if (effect.ownerControls) grantee else activatingPlayer
            val expiresAfterTurn = expiresAfterTurnFor(newState, expiryAnchor, effect.expiry)
            // The window's "you" is stored only when it differs from the grantee, EXCEPT for a
            // source-keyed window: "for as long as **you** control this" always means the player
            // whose ability granted it, even under `ownerControls`, where the anchor would
            // otherwise collapse to each card's owner and revoke the grant on the first SBA pass
            // (the owner does not control the source). Pinning it here is what makes
            // EndedDurationExpiryCheck's `expiryControllerId ?: controllerId` resolve to the
            // granting player in every grouping.
            val expiryControllerId = when {
                endsWhenSourceUncontrolled -> activatingPlayer
                expiryAnchor != grantee -> expiryAnchor
                else -> null
            }

            val (permId, stateWithPerm) = newState.newEntity()
            newState = stateWithPerm

            // "When you play a card this way, …" rider (Fires of Mount Doom). Register an
            // event-based delayed triggered ability linked to the permission via a shared id;
            // playing a granted card emits a CardPlayedFromPermissionEvent carrying that id,
            // which fires the rider on the stack. EndOfTurn expiry mirrors the impulse grant's
            // own end-of-turn cleanup.
            val riderLinkId: String? = effect.onPlayRider?.let { rider ->
                val sourceId = context.sourceId ?: return@let null
                val linkId = "may-play-rider-${permId.value}"
                newState = newState.addDelayedTrigger(
                    DelayedTriggeredAbility(
                        id = linkId,
                        effect = rider,
                        objectReferences = context.objectReferences,
                        sourceId = sourceId,
                        sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "",
                        controllerId = controllerId,
                        trigger = TriggerSpec(EventPattern.CardPlayedFromPermissionEvent),
                        expiry = DelayedTriggerExpiry.EndOfTurn,
                        fireOnce = false,
                    )
                )
                linkId
            }

            newState = newState.addMayPlayPermission(
                MayPlayPermission(
                    id = permId,
                    cardIds = cardIds.toSet(),
                    controllerId = grantee,
                    sourceId = context.sourceId,
                    condition = effect.condition,
                    withAnyManaType = effect.withAnyManaType,
                    withAnyManaColor = effect.withAnyManaColor,
                    spendAsAnyColor = effect.spendAsAnyColor,
                    asThoughFlash = effect.asThoughFlash,
                    entersTapped = effect.entersTapped,
                    permanent = isPermanent,
                    expiresAfterTurn = expiresAfterTurn,
                    expiresAtStep = expiresAtStepFor(effect.expiry),
                    onlyOnClosingTurn = (effect.expiry as? MayPlayExpiry.UntilControllerStep)?.onlyOnClosingTurn == true,
                    riderLinkId = riderLinkId,
                    expiryControllerId = expiryControllerId,
                    supersededBySameSource = supersedesSameSource,
                    endsWhenSourceUncontrolled = endsWhenSourceUncontrolled,
                    endsWhenSourceLeavesBattlefield = endsWhenSourceLeavesBattlefield,
                    sourceObject = context.sourceId
                        ?.takeIf {
                            endsWhenSourceUncontrolled || endsWhenSourceLeavesBattlefield ||
                                effect.condition != null
                        }
                        ?.let {
                            if (context.sourceReferenceLost) context.objectReferences.source
                            else newState.objectRef(it)
                        },
                    nonLandOnly = effect.nonLandOnly,
                    castFaceIndex = effect.castFaceIndex,
                    castColorRestriction = effect.castColorRestriction,
                    castColorCount = effect.castColorCount,
                    affinityFor = effect.affinityFor,
                    genericCostReduction = effect.genericCostReduction,
                    grantsUndaunted = effect.grantsUndaunted,
                    castSpellTypes = effect.castSpellTypes,
                    playsRemaining = effect.maxPlays,
                    withoutPayingManaCost = effect.withoutPayingManaCost,
                    includeMatchingExiledCards = effect.includeMatchingExiledCards,
                    castTypeHistory = if (effect.onePerCardType) emptyList() else null,
                    timestamp = state.timestamp,
                )
            )

            // A card you may play is a card you may look at. Face-down exile (Shared Fate's
            // "exiles the top card of one of their opponents' libraries face down instead") hides
            // the card from everyone, so without this the grantee would hold a permission over an
            // object they cannot identify — and every printed card of this shape says both halves
            // in one breath ("Each player may look at cards they exiled with this enchantment, and
            // they may play … from among those cards"; hideaway; foretell). Additive, so a card
            // already visible to other players stays visible to them.
            for (cardId in cardIds) {
                newState = newState.updateEntity(cardId) { container ->
                    val revealed = container.get<RevealedToComponent>()
                    container.with(revealed?.withPlayer(grantee) ?: RevealedToComponent.to(grantee))
                }
            }

            // Airbend: each granted card is castable for a fixed cost (e.g. {2}) instead of its
            // printed mana cost, by the grantee, for as long as it stays exiled. Stamp the cost
            // component the enumerator / cast handler read when computing the spell's cost.
            //
            // Hama, the Bloodbender: the fixed cost is `{its mana value}` computed per card
            // ([fixedAlternativeCostIsManaValue]) and paid as a waterbend ([waterbend]) — its whole
            // generic may be paid by tapping artifacts/creatures. A literal fixed cost and the
            // mana-value cost are mutually exclusive.
            if (effect.fixedAlternativeManaCost != null || effect.fixedAlternativeCostIsManaValue) {
                for (cardId in cardIds) {
                    val fixedCost = effect.fixedAlternativeManaCost
                        ?: com.wingedsheep.sdk.core.ManaCost.parse(
                            "{${newState.getEntity(cardId)?.get<CardComponent>()?.manaCost?.cmc ?: 0}}"
                        )
                    newState = newState.updateEntity(cardId) { container ->
                        container.with(
                            PlayWithFixedAlternativeManaCostComponent(
                                controllerId = grantee,
                                fixedCost = fixedCost,
                                waterbend = effect.waterbend
                            )
                        )
                    }
                }
            }
        }

        return EffectResult.success(newState)
    }

    /**
     * The [MayPlayPermission] lifecycle flags implied by a [MayPlayExpiry].
     *
     * @param permanent exempt from end-of-turn cleanup ([MayPlayPermission.permanent]).
     * @param supersededBySameSource ended when the same source grants again
     *   ([MayPlayPermission.supersededBySameSource]).
     * @param endsWhenSourceUncontrolled ended when its "you" stops controlling the source
     *   ([MayPlayPermission.endsWhenSourceUncontrolled]).
     * @param endsWhenSourceLeavesBattlefield ended when the source leaves the battlefield, whoever
     *   controls it ([MayPlayPermission.endsWhenSourceLeavesBattlefield]).
     */
    private data class CleanupBehavior(
        val permanent: Boolean,
        val supersededBySameSource: Boolean,
        val endsWhenSourceUncontrolled: Boolean,
        val endsWhenSourceLeavesBattlefield: Boolean = false,
    )

    /**
     * Derived by one exhaustive `when` rather than a chain of independent `is` checks, because the
     * flags are not independent: every expiry that is *not* turn-keyed must set `permanent`
     * or the cleanup pass takes the permission before its real end condition can. Deriving them
     * separately let a new variant default silently to "expires this turn"; here the compiler
     * rejects a new [MayPlayExpiry] until its cleanup behaviour is stated.
     */
    private fun cleanupBehaviorFor(expiry: MayPlayExpiry): CleanupBehavior = when (expiry) {
        // Turn-keyed: cleanup owns them, so none of the revocation flags apply.
        MayPlayExpiry.EndOfTurn,
        is MayPlayExpiry.UntilControllerStep -> CleanupBehavior(false, false, false)
        // "for as long as it remains exiled" — nothing but casting the card ends it.
        MayPlayExpiry.Permanent -> CleanupBehavior(true, false, false)
        // "Until you exile another card with this permanent" persists across turns like a
        // permanent grant, so it is exempt from end-of-turn cleanup; the superseding revocation
        // is what ends it, not a turn boundary.
        MayPlayExpiry.UntilSourceExilesAnother -> CleanupBehavior(true, true, false)
        // "for as long as you control this [permanent]" — not turn-keyed, so cleanup must skip it;
        // EndedDurationExpiryCheck revokes it instead.
        is MayPlayExpiry.WhileYouControlSource -> CleanupBehavior(true, false, true)
        // "for as long as this permanent remains on the battlefield" — same shape, minus the
        // controller half, so a grant held by someone who never controls the source survives.
        is MayPlayExpiry.WhileSourceOnBattlefield -> CleanupBehavior(true, false, false, true)
    }

    /**
     * Translate a [MayPlayExpiry] into the turn whose cleanup will remove the permission.
     * Returns `null` for [MayPlayExpiry.EndOfTurn] (default handling: cleared this cleanup),
     * for [MayPlayExpiry.Permanent], for [MayPlayExpiry.UntilSourceExilesAnother], and for
     * [MayPlayExpiry.WhileYouControlSource] (all flagged permanent and skipped by cleanup — the
     * last two are ended by revocation, on same-source exile and on losing the source respectively).
     */
    private fun expiresAfterTurnFor(
        state: GameState,
        controllerId: EntityId,
        expiry: MayPlayExpiry
    ): Int? = when (expiry) {
        MayPlayExpiry.EndOfTurn,
        MayPlayExpiry.Permanent,
        MayPlayExpiry.UntilSourceExilesAnother -> null
        // Source-keyed, not turn-keyed: revoked by EndedDurationExpiryCheck, never by cleanup.
        is MayPlayExpiry.WhileYouControlSource,
        is MayPlayExpiry.WhileSourceOnBattlefield -> null
        is MayPlayExpiry.UntilControllerStep -> resolveControllerStepTurn(state, controllerId, expiry)
    }
}

/**
 * Resolve the earliest turn on which "the controller's next [step]" can begin, given the current
 * step and active player. The permission ends as that step begins on the first qualifying turn
 * ([expiresAtStepFor]); a CLEANUP window ends at that turn's cleanup.
 *
 * This is a *floor*, not an exact turn: the expiry check in
 * [com.wingedsheep.engine.core.CleanupPhaseManager] also requires `isActiveTurnFor(controllerId)`, so the permission dies at the cleanup of the first turn the
 * controller actually takes at or after this number. That pairing is what keeps the answer right
 * across skipped turns, extra turns and eliminated seats — none of which a turn count computed
 * from seat positions would survive.
 *
 * So the whole question is only ever "does the current turn still count?": if it does, this
 * turn's cleanup is the deadline; otherwise the deadline is the controller's next turn, which is
 * some turn strictly after this one. Since [GameState.turnNumber] counts player turns, that is
 * just `turnNumber + 1`.
 */
internal fun resolveControllerStepTurn(
    state: GameState,
    controllerId: EntityId,
    expiry: MayPlayExpiry.UntilControllerStep
): Int {
    val onControllerTurn = state.isActiveTurnFor(controllerId)
    val targetReachedThisTurn = state.step.ordinal >= expiry.step.ordinal
    val thisTurnStillCounts = onControllerTurn && expiry.includeCurrentTurn && !targetReachedThisTurn

    // This turn's matching step still counts — expire this turn. Otherwise the
    // controller's next turn is the deadline, and every later turn number qualifies as a floor.
    return if (thisTurnStillCounts) state.turnNumber else state.turnNumber + 1
}

/**
 * The step whose beginning closes an [MayPlayExpiry.UntilControllerStep] window ("until your next
 * end step" ends as that end step begins), or null when cleanup is the deadline — a CLEANUP window
 * ("until the end of your next turn") and every non-step expiry. Paired with
 * [resolveControllerStepTurn]'s floor; see `CleanupPhaseManager.expireStepKeyedPermissions`.
 */
internal fun expiresAtStepFor(expiry: MayPlayExpiry): Step? =
    (expiry as? MayPlayExpiry.UntilControllerStep)?.step?.takeIf { it != Step.CLEANUP }

/**
 * Executor for [MakePlottedEffect] (CR 718).
 *
 * Plots every card in the named collection. The cards are already in exile (a preceding
 * pipeline step moved them there). For each card this stamps a [PlottedComponent] +
 * [PlayWithoutPayingCostComponent] (permanent) and registers a permanent [MayPlayPermission]
 * gated by [SourcePlottedOnPriorTurn], reproducing the state the [PlotCardHandler] special
 * action produces — minus the plot-cost payment, which the Plot keyword charges and an
 * effect-driven plot (e.g. Make Your Own Luck) does not. Emits a [CardPlottedEvent] per card
 * so "when this card becomes plotted" triggers fire (TriggerDetector.detectPlottedCardTriggers).
 *
 * The controller of the plotted card (who may later cast it for free) is the effect's
 * controller, matching CR 718.2 — the player who caused the card to become plotted.
 */
class MakePlottedExecutor : EffectExecutor<MakePlottedEffect> {

    override val effectType: KClass<MakePlottedEffect> = MakePlottedEffect::class

    override fun execute(
        state: GameState,
        effect: MakePlottedEffect,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId
        val collection = context.pipeline.storedCollections[effect.from] ?: emptyList()
        if (collection.isEmpty()) return EffectResult.success(state)

        var newState = state
        val events = mutableListOf<GameEvent>()
        for (cardId in collection) {
            val cardComponent = newState.getEntity(cardId)?.get<CardComponent>()
            val cardName = cardComponent?.name ?: "card"
            // CR 718.2: a plotted card's owner is the player who may later cast it for free.
            // For "you plot a card you own" effects the owner is the controller anyway; for
            // "exile target spell, it becomes plotted" (Aven Interrupter) the spell's owner —
            // not the player who plotted it — gets the free-cast permission.
            val plottedController =
                if (effect.ownerControls) (cardComponent?.ownerId ?: controllerId) else controllerId
            newState = newState.updateEntity(cardId) { container ->
                container
                    .with(PlottedComponent(controllerId = plottedController, turnPlotted = newState.turnNumber))
                    .with(PlayWithoutPayingCostComponent(controllerId = plottedController, permanent = true))
            }
            val (permId, stateWithPerm) = newState.newEntity()
            newState = stateWithPerm.addMayPlayPermission(
                MayPlayPermission(
                    id = permId,
                    cardIds = setOf(cardId),
                    controllerId = plottedController,
                    sourceId = cardId,
                    condition = SourcePlottedOnPriorTurn,
                    permanent = true,
                    timestamp = newState.timestamp,
                )
            )
            events.add(CardPlottedEvent(plottedController, cardId, cardName))
        }

        return EffectResult.success(newState, events)
    }
}

/**
 * Executor for GrantPlayWithoutPayingCostEffect.
 *
 * Marks all cards in a named collection with PlayWithoutPayingCostComponent,
 * allowing the controller to play them without paying mana cost until end of turn.
 */
class GrantPlayWithoutPayingCostExecutor : EffectExecutor<GrantPlayWithoutPayingCostEffect> {

    override val effectType: KClass<GrantPlayWithoutPayingCostEffect> = GrantPlayWithoutPayingCostEffect::class

    override fun execute(
        state: GameState,
        effect: GrantPlayWithoutPayingCostEffect,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId
        val collection = context.pipeline.storedCollections[effect.from] ?: emptyList()

        // Same anchor and turn math as GrantMayPlayFromExileExecutor, so a waiver given the paired
        // grant's expiry ends at the same cleanup. Every non-turn-keyed expiry is ended by the
        // paired permission's revocation, never by cleanup, so the waiver itself is permanent.
        // ownerControls ("its owner may cast it without paying its mana cost" — Release to the
        // Wind): each card's waiver belongs to its owner, and a turn-keyed expiry follows that
        // owner's turns, exactly as the paired GrantMayPlayFromExile(ownerControls) groups it.
        val activatingPlayer = context.effectControllerId ?: controllerId
        fun waiverFor(grantee: EntityId): PlayWithoutPayingCostComponent {
            val anchor = if (effect.ownerControls) grantee else activatingPlayer
            return when (val expiry = effect.expiry) {
                MayPlayExpiry.EndOfTurn -> PlayWithoutPayingCostComponent(controllerId = grantee)
                is MayPlayExpiry.UntilControllerStep -> PlayWithoutPayingCostComponent(
                    controllerId = grantee,
                    expiresAfterTurn = resolveControllerStepTurn(state, anchor, expiry),
                    expiresAtStep = expiresAtStepFor(expiry),
                    expiryControllerId = anchor.takeIf { it != grantee },
                )
                MayPlayExpiry.Permanent,
                MayPlayExpiry.UntilSourceExilesAnother,
                is MayPlayExpiry.WhileYouControlSource,
                is MayPlayExpiry.WhileSourceOnBattlefield ->
                    PlayWithoutPayingCostComponent(controllerId = grantee, permanent = true)
            }
        }

        var newState = state
        for (cardId in collection) {
            val grantee = if (effect.ownerControls) {
                newState.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: controllerId
            } else controllerId
            if (effect.fromLibraryTop) {
                if (newState.getLibrary(grantee).firstOrNull() != cardId) continue
                // Use the same permission for land plays, spell costs and action enumeration.
                val grants = listOf(PlayFromTopWithAlternativeCost(withoutPayingManaCost = true), RevealTopOfLibrary)
                    .map { ability ->
                        GrantedStaticAbility(
                            grantee, ability, Duration.EndOfTurn, context.sourceId, grantee,
                            whileLibraryTop = cardId
                        )
                    }
                newState = newState.copy(grantedStaticAbilities = newState.grantedStaticAbilities + grants)
                continue
            }
            val component = waiverFor(grantee)
            newState = newState.updateEntity(cardId) { container -> container.with(component) }
        }

        return EffectResult.success(newState)
    }
}

/**
 * Executor for GrantPlayWithCostIncreaseEffect.
 *
 * Stamps PlayWithCostIncreaseComponent on every card in the named collection so that
 * when [context.controllerId] later casts the card, [GrantPlayWithCostIncreaseEffect.amount]
 * generic mana is added to the spell's cost. Mirrors [GrantPlayWithoutPayingCostExecutor]
 * but pushes a cost upwards rather than waiving it.
 */
class GrantPlayWithCostIncreaseExecutor : EffectExecutor<GrantPlayWithCostIncreaseEffect> {

    override val effectType: KClass<GrantPlayWithCostIncreaseEffect> = GrantPlayWithCostIncreaseEffect::class

    override fun execute(
        state: GameState,
        effect: GrantPlayWithCostIncreaseEffect,
        context: EffectContext
    ): EffectResult {
        if (effect.amount <= 0) return EffectResult.success(state)
        val controllerId = context.controllerId
        val collection = context.pipeline.storedCollections[effect.from] ?: emptyList()

        val tax = com.wingedsheep.sdk.core.ManaCost.parse("{${effect.amount}}")
        var newState = state
        for (cardId in collection) {
            // "Costs {N} more to cast this way": tie the tax to the newest permission this source
            // granted the controller over the card (the grant this effect is paired with), so it
            // lapses with that permission. No such grant leaves a zone-long tax, as before.
            val grantedPermissionId = context.sourceId?.let { sourceId ->
                state.mayPlayPermissions
                    .filter { it.sourceId == sourceId && it.controllerId == controllerId && cardId in it.cardIds }
                    .maxByOrNull { it.timestamp }
                    ?.id
            }
            newState = newState.updateEntity(cardId) { container ->
                container.with(
                    PlayWithCostIncreaseComponent(
                        controllerId = controllerId,
                        cost = tax,
                        unlessAnyTargetMatches = effect.unlessTargets,
                        grantedPermissionId = grantedPermissionId,
                    )
                )
            }
        }

        return EffectResult.success(newState)
    }
}

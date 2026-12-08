package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.ActiveReplacement
import com.wingedsheep.engine.replacement.ActiveReplacements
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.FaceDownModeComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectEntryController
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode

/**
 * "If a creature would enter the battlefield under an opponent's control, it enters under your
 * control instead" — [RedirectEntryController] (Gather Specimens; Crafty Cutpurse's token form).
 *
 * Every entry seam asks this object who an entrant really enters under, *before* any other
 * replacement that modifies how it enters gets a look: a resolving permanent spell
 * (`PermanentSpellResolver`, before its as-enters questions, which the new controller answers), a
 * card an effect puts onto the battlefield (`EffectEntryChoices` / `ZoneTransitionService`), a land
 * played (`PlayLandHandler` — Dryad Arbor), and a token being created
 * (`TokenCreationReplacementHelper.redirectController`, which keeps its own question when the order
 * matters).
 *
 * Printed and granted redirects are both read ([ActiveReplacements]). One applies when its
 * would-be-controller player matches the current would-be controller (relative to the redirect's
 * own controller), that controller isn't already the redirect's, and its filter matches the
 * [Entrant] — the object as it would enter. Each applies at most once (CR 614.5), so in two-player
 * both players' redirects bring the entrant back to its original controller.
 *
 * Ordering is only asked for at token creation. At every other seam ([resolve]) several applicable
 * redirects apply in [ActiveReplacements] (grant / timestamp) order rather than the would-be
 * controller choosing (CR 616.1) — a known simplification that changes the outcome only with three
 * or more players and redirects from two or more of them (Gather Specimens' "chooses one" ruling).
 */
object EntryControllerRedirects {

    /**
     * The entering object as the redirect's filter judges it: [entityId] in [state], which may be a
     * scratch state (a token's throwaway probe, a card standing on the battlefield as it would
     * enter).
     */
    class Entrant(val state: GameState, val entityId: EntityId)

    /** Every active redirect — empty, and cheap, in almost every game. */
    fun candidates(state: GameState, eligibleSources: Set<EntityId>? = null): List<ActiveReplacement> =
        ActiveReplacements.all(state) { it is RedirectEntryController }
            .filter { eligibleSources == null || it.sourceId in eligibleSources }

    /**
     * A token about to be created with [prospective]'s characteristics under [controllerId]: a
     * scratch entity carrying the would-be token's [CardComponent] (plus [TokenComponent] and its
     * controller) in a throwaway copy of [state] — the same probe token substitutions judge by.
     */
    fun tokenEntrant(state: GameState, prospective: CardComponent, controllerId: EntityId): Entrant {
        val (probeId, withProbe) = state.newEntity()
        return Entrant(
            withProbe.withEntity(
                probeId,
                ComponentContainer.of(
                    prospective.copy(ownerId = controllerId),
                    TokenComponent,
                    ControllerComponent(controllerId)
                )
            ),
            probeId
        )
    }

    /**
     * An existing card (a resolving spell, a card being put onto or played to the battlefield) as
     * it would exist on the battlefield under [controllerId] (CR 614.12): its own static abilities
     * installed, with the effect's "enters as" rider ([entersWith]) and printed "enters as" types
     * applied, or — [faceDown] — as the 2/2 nameless, typeless creature a face-down permanent is
     * (CR 708.2a), or what [faceDownMode]'s characteristics make it.
     *
     * No copy effect is applied: the redirect applies before any other replacement that modifies
     * how the object enters — Clone's copy choice is then made by the new controller (the Gather
     * Specimens ruling) — so every seam judges the same, pre-copy entrant.
     */
    fun cardEntrant(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        faceDown: Boolean = false,
        faceDownMode: FaceDownMode? = null,
        entersWith: EntersWithCharacteristics? = null,
    ): Entrant {
        var scratch = EntryCharacteristics.standingOnBattlefield(state, entityId, controllerId)
        if (faceDown) {
            scratch = scratch.updateEntity(entityId) { c ->
                val down = c.with(FaceDownComponent).with(ControllerComponent(controllerId))
                if (faceDownMode != null) down.with(FaceDownModeComponent(faceDownMode, entersWith)) else down
            }
            return Entrant(scratch, entityId)
        }
        val statics = StaticAbilityHandler(cardRegistry)
        scratch = scratch.updateEntity(entityId) {
            statics.addContinuousEffectComponent(it.with(ControllerComponent(controllerId)))
        }
        entersWith?.let {
            scratch = com.wingedsheep.engine.handlers.effects.zones.CharacteristicsEntry.apply(scratch, entityId, controllerId, it)
        }
        scratch = EntersWithReplacements.applyEntersAsToScratch(scratch, entityId, controllerId, cardRegistry, predicateEvaluator)
        return Entrant(scratch, entityId)
    }

    /** Whether [active] redirects [entrant], currently about to enter under [currentControllerId]. */
    fun applies(
        state: GameState,
        active: ActiveReplacement,
        currentControllerId: EntityId,
        entrant: () -> Entrant,
        predicateEvaluator: PredicateEvaluator,
    ): Boolean {
        if (active.controllerId == currentControllerId) return false
        val redirect = active.effect as? RedirectEntryController ?: return false
        if (!predicateEvaluator.matchesPlayer(
                state, state.projectedState, redirect.wouldBeController, currentControllerId,
                PredicateContext(controllerId = active.controllerId)
            )
        ) return false
        if (redirect.filter == GameObjectFilter.Any) return true
        val probe = entrant()
        return predicateEvaluator.matches(
            probe.state, probe.state.projectedState, probe.entityId, redirect.filter,
            PredicateContext(controllerId = active.controllerId, sourceId = active.sourceId)
        )
    }

    /** Every player the entrant could end up under, over all orders the choosers could apply [remaining] in. */
    fun reachableControllers(
        state: GameState,
        current: EntityId,
        remaining: List<ActiveReplacement>,
        entrant: () -> Entrant,
        predicateEvaluator: PredicateEvaluator,
    ): Set<EntityId> {
        val applicable = remaining.filter { applies(state, it, current, entrant, predicateEvaluator) }
        if (applicable.isEmpty()) return setOf(current)
        return applicable.flatMapTo(mutableSetOf()) {
            reachableControllers(state, it.controllerId, remaining - it, entrant, predicateEvaluator)
        }
    }

    /**
     * The player an object that would enter under [wouldBeControllerId] actually enters under.
     * [entrant] is built only if a redirect with a filter is active.
     *
     * Without a question: several applicable redirects apply in [ActiveReplacements] (grant /
     * timestamp) order rather than the would-be controller choosing. In a two-player game the
     * outcome is the same in every order; with three or more players and redirects from two or
     * more of them it can differ from the would-be controller's choice. Token creation asks instead
     * (`TokenCreationReplacementHelper.redirectController`).
     */
    fun resolve(
        state: GameState,
        wouldBeControllerId: EntityId,
        entrant: () -> Entrant,
        predicateEvaluator: PredicateEvaluator,
    ): EntityId {
        val candidates = candidates(state)
        if (candidates.isEmpty()) return wouldBeControllerId
        val probe by lazy(LazyThreadSafetyMode.NONE, entrant)
        val lazyEntrant = { probe }
        var current = wouldBeControllerId
        var remaining = candidates
        while (remaining.isNotEmpty()) {
            val pick = remaining.firstOrNull { applies(state, it, current, lazyEntrant, predicateEvaluator) } ?: break
            current = pick.controllerId
            remaining = remaining - pick
        }
        return current
    }

    /**
     * [resolve] for an existing card entering under [wouldBeControllerId] — the shape every
     * non-token entry seam needs.
     */
    fun resolveCard(
        state: GameState,
        entityId: EntityId,
        wouldBeControllerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        faceDown: Boolean = false,
        faceDownMode: FaceDownMode? = null,
        entersWith: EntersWithCharacteristics? = null,
    ): EntityId = resolve(state, wouldBeControllerId, {
        cardEntrant(
            state, entityId, wouldBeControllerId, cardRegistry, predicateEvaluator,
            faceDown, faceDownMode, entersWith
        )
    }, predicateEvaluator)
}

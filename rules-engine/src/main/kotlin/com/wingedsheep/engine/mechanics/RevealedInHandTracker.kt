package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SpellCastEvent
import com.wingedsheep.engine.core.StepChangedEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * Keeps opponents informed of cards whose identity became public *as they entered their
 * owner's hand*, and lets that knowledge expire the way it does on MTGO/Arena: a card a
 * player reveals into their hand, or returns to their hand from a public zone, stays
 * face-up to opponents until that player **plays a card with the same name** — at which
 * point the opponent can no longer tell the known copy from the one just played, so the
 * knowledge is forgotten.
 *
 * Visibility itself is the existing [RevealedToComponent] mechanism consulted by
 * [com.wingedsheep.engine.view.ClientStateTransformer]; this tracker only manages the
 * *lifecycle* of that component for cards sitting in the [Zone.HAND]:
 *
 *  - **Reveal into hand** — a [CardsRevealedEvent] for a card now in its owner's hand
 *    (CR 701.16: revealing shows the card to every player), and **return to hand from a
 *    public zone** — a [ZoneChangeEvent] into [Zone.HAND] from the battlefield, a
 *    graveyard, or the stack — mark the card known to the whole table.
 *  - **Playing a same-named card from hand** — a [SpellCastEvent] whose spell was cast
 *    from hand, or a land played from hand — forgets every still-known copy of that name
 *    in the player's hand.
 *  - **Played with revealed** — a card under a [com.wingedsheep.sdk.scripting.effects.RevealCardInHandEffect]
 *    (see [HandObjectRestrictions]) is still being shown, so a same-named play doesn't forget it.
 *    The restriction shows the card for that window by itself and leaves nothing behind here: when
 *    it ends, the card stays known only if it was known anyway (returned from a public zone).
 *  - **Leaving the hand** — a [ZoneChangeEvent] out of [Zone.HAND] to anywhere but a library
 *    drops that card's hand-knowledge, so it can't leak once the card is hidden again (e.g. cast
 *    face-down). A move *into* a library is left alone: `ZoneTransitionService` has already
 *    replaced the audience with whoever knows that library slot, and overwriting it here would
 *    blind the mover to a card they legitimately watched go in.
 *  - **A hidden put-back** — a card leaving a hand for a library without the whole table
 *    knowing it forgets every still-known card left in that hand: an onlooker saw *a* card go
 *    back but not which, so the known ones are no longer identifiable (the face-down-cast
 *    analogue is [com.wingedsheep.engine.mechanics.stack.SpellCaster]'s morph clear).
 *
 * It deliberately does **not** touch library/face-down reveals: a private tutor to hand
 * (a [Zone.LIBRARY] → [Zone.HAND] move with no reveal) stays hidden, returns from
 * [Zone.EXILE]/[Zone.SIDEBOARD] are left alone (a face-down-exiled card must not leak),
 * and only cards currently in a hand are ever marked or cleared.
 *
 * Pure and event-driven: it runs once over each action's emitted events from
 * [com.wingedsheep.engine.core.ActionProcessor], so it replays deterministically.
 */
object RevealedInHandTracker {

    /**
     * Zones whose contents are public knowledge, so a card returning from them to a hand
     * keeps being known to opponents. [Zone.EXILE]/[Zone.COMMAND] are excluded: cards can
     * sit face-down in exile, and marking those known on return would leak their identity.
     */
    private val PUBLIC_RETURN_SOURCES = setOf(Zone.BATTLEFIELD, Zone.GRAVEYARD, Zone.STACK)

    /**
     * Apply the hand-reveal lifecycle for the events an action produced, returning the
     * (possibly updated) result. A no-op for results without events (errors, plain passes).
     */
    fun applyAfterAction(result: ExecutionResult): ExecutionResult {
        if (result.events.isEmpty()) return result
        var state = result.state
        for (event in result.events) {
            state = when (event) {
                is CardsRevealedEvent -> onCardsRevealed(state, event)
                is ZoneChangeEvent -> onZoneChange(state, event)
                is SpellCastEvent -> onSpellCast(state, event)
                is StepChangedEvent -> HandObjectRestrictions.expireAsStepBegins(state, event.newStep)
                else -> state
            }
        }
        return if (state === result.state) result else result.copy(state = state)
    }

    private fun onCardsRevealed(state: GameState, event: CardsRevealedEvent): GameState {
        // Shown for a stated duration and no longer: the restriction on the card does the showing.
        if (event.heldRevealed) return state
        val inHand = event.cardIds.filter { isInOwnersHand(state, it) }
        if (inHand.isEmpty()) return state
        return LibraryRevealUtils.markRevealed(state, inHand, state.turnOrder)
    }

    private fun onZoneChange(state: GameState, event: ZoneChangeEvent): GameState {
        // Returned to hand from a public zone → known to the whole table.
        if (event.toZone == Zone.HAND && event.fromZone in PUBLIC_RETURN_SOURCES) {
            return if (isInOwnersHand(state, event.entityId)) {
                LibraryRevealUtils.markRevealed(state, listOf(event.entityId), state.turnOrder)
            } else {
                state
            }
        }
        // Left the hand → it is a new object (CR 400.7): any restriction pinned to the hand object
        // ("plays with that card revealed … and can't play it") ends with it.
        val afterLeaving = if (event.fromZone == Zone.HAND && event.toZone != Zone.HAND)
            HandObjectRestrictions.dropStale(state, event.entityId) else state
        return onLeftHand(afterLeaving, event)
    }

    private fun onLeftHand(state: GameState, event: ZoneChangeEvent): GameState {
        // Left the hand → forget this card's hand-knowledge so it can't leak once hidden.
        //
        // A library destination is the exception, and deliberately so: ZoneTransitionService has
        // already *replaced* the card's audience with whoever legitimately knows that library slot
        // (LibraryRevealUtils.placementAudience — nobody on a shuffle, the mover on a hand
        // put-back like Conch Horn, the table on a public move). Clearing here would wipe that
        // authoritative answer and blind the player to the card they just chose to put back.
        // Leaks are prevented by that replace, not by this clear.
        if (event.fromZone == Zone.HAND && event.toZone != Zone.LIBRARY) {
            var newState = LibraryRevealUtils.clearReveals(state, listOf(event.entityId))
            // A land enters the battlefield straight from hand (it is never cast), so the
            // land play itself is the "play a same-named card" trigger.
            if (event.toZone == Zone.BATTLEFIELD) {
                newState = forgetSameNamedInHand(newState, event.ownerId, event.entityName)
            }
            return newState
        }
        // A hidden put-back (Brainstorm) leaves onlookers unable to tell which card went: if any
        // player doesn't know the card now in the library, every known card still in the hand
        // could have been the one, so none of them is identifiable any more.
        if (event.fromZone == Zone.HAND && event.toZone == Zone.LIBRARY) {
            val audience = state.getEntity(event.entityId)?.get<RevealedToComponent>()?.playerIds.orEmpty()
            if (!audience.containsAll(state.turnOrder)) return forgetKnownInHand(state, event.ownerId)
        }
        return state
    }

    private fun onSpellCast(state: GameState, event: SpellCastEvent): GameState {
        // The card has left its hand. Dropping that hand-knowledge also stops a
        // bounced-then-cast-face-down card from leaking its real identity.
        var newState = HandObjectRestrictions.dropStale(state, event.spellEntityId)
        newState = LibraryRevealUtils.clearReveals(newState, listOf(event.spellEntityId))
        val castFromZone = state.getEntity(event.spellEntityId)
            ?.get<SpellOnStackComponent>()?.castFromZone
        // Only a card played *from hand* makes the known copies of its name ambiguous;
        // casting the same name from the graveyard/exile leaves the hand copy identifiable.
        if (castFromZone == Zone.HAND) {
            // The card's own name, not a split half's stack name: casting Wear makes every
            // revealed Wear // Tear in that hand ambiguous.
            val cardName = state.getEntity(event.spellEntityId)?.get<CardComponent>()?.name ?: event.underlyingCardName
            newState = forgetSameNamedInHand(newState, event.casterId, cardName)
        }
        return newState
    }

    /** Forget every still-known card named [name] in [playerId]'s hand. */
    private fun forgetSameNamedInHand(state: GameState, playerId: EntityId, name: String): GameState =
        forgetKnownInHand(state, playerId) { it.get<CardComponent>()?.name == name }

    /** Forget every still-known card in [playerId]'s hand that matches [which]. */
    private fun forgetKnownInHand(
        state: GameState,
        playerId: EntityId,
        which: (ComponentContainer) -> Boolean = { true },
    ): GameState {
        val known = state.getHand(playerId).filter { cardId ->
            val container = state.getEntity(cardId) ?: return@filter false
            container.get<RevealedToComponent>() != null &&
                which(container) &&
                // A card being *played with revealed* is still on show — nothing to forget.
                !HandObjectRestrictions.isPinnedRevealed(state, cardId)
        }
        if (known.isEmpty()) return state
        return LibraryRevealUtils.clearReveals(state, known)
    }

    private fun isInOwnersHand(state: GameState, cardId: EntityId): Boolean {
        val ownerId = state.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: return false
        return cardId in state.getHand(ownerId)
    }
}

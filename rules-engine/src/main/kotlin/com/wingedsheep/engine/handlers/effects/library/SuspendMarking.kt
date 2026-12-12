package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.sdk.model.EntityId

/**
 * Mark the exiled card [cardId] suspended (CR 702.62) — the one tail shared by every way a card
 * becomes suspended: a granted suspend ([GrantSuspendExecutor]), the special action from hand
 * (`SuspendCardFromHandHandler`), and a spell that exiles itself with time counters as it resolves
 * (`spell { selfExile(timeCounters = n) }`).
 *
 * The [SuspendedComponent] marker is what makes the engine grant the exile-side countdown and
 * last-counter cast triggered abilities; the cast trigger also gives a creature spell its haste
 * (see [com.wingedsheep.sdk.scripting.Suspend]).
 *
 * Neither moves the card nor adds time counters; callers do both first.
 */
internal fun GameState.markSuspended(cardId: EntityId): GameState =
    updateEntity(cardId) { it.with(SuspendedComponent) }

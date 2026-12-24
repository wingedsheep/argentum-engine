package com.wingedsheep.engine.handlers.effects.damage

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId

/**
 * Whether a redirection shield applies to damage about to be dealt to [targetId].
 *
 * A filter shield protects a *class* and is read off projected state from its controller's side,
 * so a creature that arrived after the shield was created is covered, an animated land counts
 * while it is one, a player only when the shield lists it, and never the shield's own recipient — "all damage
 * that would be dealt to creatures you control is dealt to that creature instead" leaves the
 * damage already headed for that creature where it is. Any other shield protects the entities
 * it was created with (an empty list meaning "anything").
 *
 * A shield whose **recipient** has since left the battlefield covers nothing: there is no
 * object left for the damage to be dealt to "instead", so the original recipient takes it
 * (CR 614.9; Razia, Boros Archangel's ruling "if either target creature leaves the battlefield
 * before damage is dealt, that damage won't be redirected"). A player recipient never leaves.
 */
internal fun redirectShieldCovers(
    state: GameState,
    floating: ActiveFloatingEffect,
    mod: SerializableModification.RedirectNextDamage,
    targetId: EntityId,
    predicateEvaluator: PredicateEvaluator,
    recipient: EntityId = DamageUtils.redirectRecipient(state, mod)
): Boolean {
    val projected = state.projectedState
    fun validRecipient(id: EntityId): Boolean = id in state.turnOrder ||
        (id in state.getBattlefield() && (projected.isCreature(id) || projected.isPlaneswalker(id) || projected.isBattle(id)))
    if (mod.chosenSource != null) {
        // Damage already headed for the shield's own recipient has nowhere else to go. Without
        // this an every-recipient shield (Reverberation) would redirect its redirected damage again.
        if (targetId == recipient) return false
        if (mod.protectedRef != null && !state.isCurrentObject(mod.protectedRef)) return false
        if (!validRecipient(targetId)) return false
    }
    // The recipient as an object: one that left and came back is a new object (CR 400.7).
    if (mod.redirectToRef != null && !state.isCurrentObject(mod.redirectToRef)) return false
    if (state.getEntity(recipient) == null) return false
    // CR 614.9: damage isn't redirected to a permanent that has left the battlefield or is no
    // longer a battle, creature or planeswalker — Gideon's Sacrifice's "(if it's still a creature
    // or planeswalker)", and every other redirection shield's unprinted equivalent.
    if (!validRecipient(recipient)) return false
    val filter = mod.protectedFilter
    return if (filter != null) {
        // The listed targets and the filtered class together: Gideon's Sacrifice's "you and
        // permanents you control" lists the player and filters the permanents.
        targetId != recipient && (targetId in floating.effect.affectedEntities ||
            targetId in state.getBattlefield() && predicateEvaluator.matches(
                state, projected, targetId, filter,
                PredicateContext(controllerId = floating.controllerId, sourceId = floating.sourceId)
            ))
    } else {
        floating.effect.affectedEntities.isEmpty() || targetId in floating.effect.affectedEntities
    }
}

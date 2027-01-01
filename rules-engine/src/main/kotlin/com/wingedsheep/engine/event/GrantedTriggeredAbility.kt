package com.wingedsheep.engine.event

import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.Serializable

/**
 * A triggered ability that has been granted to an entity temporarily.
 *
 * Used for effects like Commando Raid that grant triggered abilities
 * until end of turn. Stored in GameState.grantedTriggeredAbilities
 * and checked by TriggerDetector when looking up abilities for entities.
 *
 * @property entityId The entity that has the granted ability
 * @property ability The triggered ability that was granted
 * @property duration How long the grant lasts
 * @property sourceId The permanent (or spell) whose effect made the grant, when there is one.
 *   Only the *source-keyed* "for as long as …" durations read it — `WhileSourceOnBattlefield`,
 *   `WhileSourceTapped`, `WhileSourceAttachedToAffected` — which
 *   [com.wingedsheep.engine.mechanics.sba.permanent.EndedDurationExpiryCheck] uses to end the
 *   grant. Null for a grant made by a spell that is already gone (Makeshift Mannequin) and for
 *   the token-creation grants, whose duration is `Permanent`.
 * @property timestamp The layer-6 timestamp of the ability-adding effect behind the grant. The grant
 *   is suppressed while the entity has lost all abilities to an effect with a *later* timestamp
 *   (CR 613.7: within a layer, effects apply in timestamp order), and survives an earlier one. Null
 *   for an ability that is part of the object itself — a token's own, or a copy's "except it has …"
 *   — which any "loses all abilities" effect takes, as it does a printed one.
 * @property controllerId The "you" of the grant's [duration]: the controller of the effect that made
 *   it. "For as long as you control …" ends when this player no longer does (CR 611.2b).
 */
@Serializable
data class GrantedTriggeredAbility(
    val entityId: EntityId,
    val ability: TriggeredAbility,
    val duration: Duration,
    val sourceId: EntityId? = null,
    val timestamp: Long? = null,
    val controllerId: EntityId? = null
) {
    /**
     * [ability] as the entity now has it, whose text [ownText] changes. That reaches only an ability
     * of the entity itself ([timestamp] is null, CR 612.4), never one it gained (CR 612.3).
     */
    fun abilityWith(ownText: TextReplacer?): TriggeredAbility =
        if (timestamp != null || ownText == null) ability else ability.applyTextReplacement(ownText)
}

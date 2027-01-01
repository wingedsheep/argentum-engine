package com.wingedsheep.engine.event

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.StaticAbility
import kotlinx.serialization.Serializable

/**
 * A static ability that has been granted to an entity temporarily.
 *
 * Used for effects like Full Steam Ahead that grant a static ability (e.g.
 * "can't be blocked by more than one creature") until end of turn. Stored in
 * [com.wingedsheep.engine.state.GameState.grantedStaticAbilities] and read at the
 * point of use — combat blocker validation consults granted
 * [com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan] alongside the creature's
 * printed static abilities.
 *
 * Mirrors [GrantedTriggeredAbility] and [GrantedActivatedAbility]: the record is consulted where
 * it matters (combat, restrictions) for the halves that never lower to a continuous effect, and —
 * when [layerTimestamp] is set — its layer-system half is also projected onto the holder.
 *
 * @property entityId The entity that has the granted ability
 * @property ability The static ability that was granted
 * @property duration How long the grant lasts
 * @property sourceId The permanent whose effect handed out the grant — see
 *   [GrantedActivatedAbility.sourceId]. Required for source-keyed "for as long as …" durations so
 *   `EndedDurationExpiryCheck` can drop the grant when its source leaves the battlefield; null for
 *   durations that need no source.
 * @property controllerId The player who controlled the granting effect. Keys
 *   [Duration.UntilYourNextTurn] expiry to *that* player's next turn (Nahiri, the Unforgiving's +1
 *   aimed at an opponent's creature), not to the granted entity's controller, and is the "you" of
 *   "for as long as you control …" (CR 611.2b) unless [whileControlledBy] names another. Null for durations that don't need it.
 * @property layerTimestamp Non-null when the grant is a real ability the permanent gained from a
 *   resolving effect ([com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect] on a
 *   battlefield permanent): `StateProjector` then lowers its layer-system part (can't block, can't
 *   attack, keyword grants, P/T changes, ...) into continuous effects sourced from the holder, at
 *   this timestamp — the later of the holder's and the grant's (CR 613.7a). Null for records that
 *   only mirror statics already baked into the holder's `ContinuousEffectSourceComponent` (a
 *   token's own statics), which must not be applied a second time, and for
 *   player-anchored grants, which have no object to project onto. A graveyard card's grant carries
 *   the grant's own timestamp, which is not projected but decides whether the grant outlived
 *   "Cards in graveyards lose all abilities" (CR 613.7).
 * @property isAbility False when the effect only states a quality of the permanent ("target creature
 *   can't be blocked this turn"): no ability it has, so it still has no abilities (CR 113.12).
 */
@Serializable
data class GrantedStaticAbility(
    val entityId: EntityId,
    val ability: StaticAbility,
    val duration: Duration,
    val sourceId: EntityId? = null,
    val controllerId: EntityId? = null,
    val layerTimestamp: Long? = null,
    val isAbility: Boolean = true,
    /** Turn floor for a grant waiting for the affected player's next turn. */
    val startsAfterTurn: Int? = null,
    /**
     * Who has to keep control for a "for as long as … control …" [duration] to last, if not
     * [controllerId]. Vislor Turlough is goaded by you "for as long as they control it": the player who
     * controlled [entityId] when it was given this.
     */
    val whileControlledBy: EntityId? = null,
    /** A player grant that ends the first time this card leaves the top of their library. */
    val whileLibraryTop: EntityId? = null
) {
    /** The player who has to keep control for a "for as long as … control …" [duration] to last. */
    val durationPlayer: EntityId? get() = whileControlledBy ?: controllerId

    /**
     * This grant as [state] has it: a permanent's own ability kept here (one with no [layerTimestamp], a
     * token's) with the permanent's text changes, any other as it was given (CR 612.3, 612.4).
     */
    fun asItReads(state: GameState): GrantedStaticAbility {
        if (layerTimestamp != null) return this
        val text = TextChanges.of(state, entityId) ?: return this
        val changed = ability.applyTextReplacement(text)
        return if (changed === ability) this else copy(ability = changed)
    }
}

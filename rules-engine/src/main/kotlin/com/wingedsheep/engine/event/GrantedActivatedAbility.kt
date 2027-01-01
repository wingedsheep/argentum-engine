package com.wingedsheep.engine.event

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.Serializable

/**
 * An activated ability that has been granted to an entity temporarily.
 *
 * Used for effects like Run Wild that grant activated abilities
 * until end of turn. Stored in GameState.grantedActivatedAbilities
 * and checked by GameSession when computing legal actions and by
 * ActivateAbilityHandler when validating/executing activations.
 *
 * @property entityId The entity that has the granted ability
 * @property ability The activated ability that was granted
 * @property duration How long the grant lasts
 * @property sourceId The permanent whose effect handed out the grant, mirroring
 *   [com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect.sourceId]. Required for
 *   source-keyed "for as long as …" durations ([Duration.WhileSourceOnBattlefield] and friends):
 *   without it `EndedDurationExpiryCheck` cannot tell when the gate has closed, and the grant would
 *   outlive its source (Kitesail Larcenist's Treasure mana ability surviving Kitesail's death).
 *   Null for grants whose duration needs no source (`Permanent`, `EndOfTurn`, affected-keyed gates).
 * @property sourceObject The exact rules object the source was when the grant was made — set only
 *   for [Duration.UntilSourceCastFromExile], which ends when *that* exiled object is cast. A source
 *   that leaves exile any other way becomes a new object (CR 400.7) and no later cast matches, so
 *   the grant lasts indefinitely; null (the source wasn't in exile at grant time) means the same.
 * @property controllerId The "you" of the grant's [duration]: the controller of the effect that made
 *   it. [Duration.UntilYourNextTurn] ends on this player's turn, whoever controls the grantee by then
 *   (Song of Freyalise). [Duration.WhileYouControlSource] watches this player's control of the source
 *   ("target artifact you control gains '…' for as long as you control Quicksmith Spy"):
 *   `EndedDurationExpiryCheck` removes the grant once [sourceId] leaves the
 *   battlefield or its *projected* controller stops being this player (CR 611.2b). A
 *   [Duration.WhileYouControlSource] grant without it has no "you" to compare and fails closed.
 * @property timestamp When the grant was made — its layer-6 timestamp, so a later "loses all abilities"
 *   or "Cards in graveyards lose all abilities" takes it and an earlier one doesn't (CR 613.7). Null
 *   for an ability of the object itself that lives in this store (a token's own mana ability, a copy
 *   exception), which goes with its other abilities. Read through
 *   [com.wingedsheep.engine.mechanics.durations.GrantDurationGate].
 */
@Serializable
data class GrantedActivatedAbility(
    val entityId: EntityId,
    val ability: ActivatedAbility,
    val duration: Duration,
    val sourceId: EntityId? = null,
    val sourceObject: ObjectRef? = null,
    val controllerId: EntityId? = null,
    val timestamp: Long? = null,
    /** Who may activate it, in addition to the ordinary requirements for activating an ability. */
    val restrictedActivatorId: EntityId? = null,
    /** Only [controllerId] may spend this color as any color on this particular grant. */
    val substituteColor: com.wingedsheep.sdk.core.Color? = null,
) {
    /**
     * [ability] as the entity now has it, whose text [ownText] changes. That reaches only an ability
     * of the entity itself ([timestamp] is null, CR 612.4), never one it gained (CR 612.3).
     */
    fun abilityWith(ownText: TextReplacer?): ActivatedAbility =
        if (timestamp != null || ownText == null) ability else ability.applyTextReplacement(ownText)

    /** [abilityWith] the entity's text changes in [state]. */
    fun abilityIn(state: GameState): ActivatedAbility =
        if (timestamp != null) ability else abilityWith(TextChanges.of(state, entityId))
}

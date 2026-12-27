package com.wingedsheep.engine.event

import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.events.Recipient
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * A replacement effect that has been granted temporarily, anchored to an entity.
 *
 * Used for "this turn" replacement riders created by a resolving ability — e.g. Forgotten
 * Cellar ("if a card would be put into your graveyard from anywhere this turn, exile it
 * instead"), which grants a [com.wingedsheep.sdk.scripting.RedirectZoneChange] until end of
 * turn. Stored in [com.wingedsheep.engine.state.GameState.grantedReplacementEffects] and read
 * at the point of use — the zone-change redirect path consults granted
 * [com.wingedsheep.sdk.scripting.RedirectZoneChange] alongside permanents' printed replacement
 * effects.
 *
 * Mirrors [GrantedStaticAbility]: replacement effects are checked where they matter (zone
 * movement) rather than projected onto the entity via the layer system, so a GameState-keyed
 * record is the right channel.
 *
 * @property entityId The permanent the grant is anchored to (its controller scopes "you")
 * @property controllerId The player who controls the grant — used for owner/controller filters
 * @property replacement The replacement effect that was granted
 * @property duration How long the grant lasts. A [Duration.NextUse] grant is one-shot ("the next
 *   time one or more enchantment creatures you control enter this turn, …" — Storyweave): the read
 *   site that applies it marks it [spent], and [com.wingedsheep.engine.replacement.ActiveReplacements.purgeSpent]
 *   drops it once the event it modified is over; unspent, it expires in the cleanup step. The damage
 *   replacements do the same within one damage event ("the next time damage would be dealt to target
 *   creature this turn, destroy that creature instead" — Kill-Suit Cultist).
 * @property spent True once a [Duration.NextUse] grant has modified an event. It keeps applying to
 *   the rest of that same event (every object entering simultaneously gets the counters), and is
 *   removed at the next event boundary.
 * @property referenceSnapshot The copiable values (and battlefield visit) of the object a granted
 *   [com.wingedsheep.sdk.scripting.EntersAsCopy.copyOf] names, captured when the grant was made — the
 *   last-known information an entrant copies if that object has left the battlefield by then and no
 *   later departure snapshot of the same visit survives (a token that ceased to exist).
 * @property holderRef [entityId] as the object it was when the grant was made. "That creature deals
 *   triple damage" (Jeska, Thrice Reborn) is about that object: the damage chain matches the holder by
 *   it, so the card come back as a new object isn't covered, while damage the object it was still
 *   deals after leaving is (CR 400.7).
 */
@Serializable
data class GrantedReplacementEffect(
    val entityId: EntityId,
    val controllerId: EntityId,
    val replacement: ReplacementEffect,
    val duration: Duration,
    val spent: Boolean = false,
    val referenceSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    @OptIn(ExperimentalSerializationApi::class)
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val holderRef: ObjectRef? = null,
) {
    /**
     * True when this grant is about [holder] alone rather than a floating rider, so it ends when the
     * holder becomes a new object (CR 400.7).
     */
    fun isSelfScopedTo(holder: EntityId): Boolean = entityId == holder && replacement.concernsHolderAlone()
}

/**
 * Whether this replacement, granted to an object, can only ever apply to that object: a `selfOnly`
 * [RedirectZoneChange] redirects only its holder, and a [Recipient.Self] damage replacement watches
 * only damage dealt to it.
 */
internal fun ReplacementEffect.concernsHolderAlone(): Boolean =
    (this as? RedirectZoneChange)?.selfOnly == true ||
        (appliesTo as? EventPattern.DamageEvent)?.recipient == Recipient.Self

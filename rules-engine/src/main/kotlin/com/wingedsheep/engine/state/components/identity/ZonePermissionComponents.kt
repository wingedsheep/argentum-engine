package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.state.Component
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import kotlinx.serialization.Serializable

/**
 * Tracks which players have been revealed this card's identity.
 * Used for "look at opponent's hand" effects where the viewing player
 * should continue to see those cards even though they're in a hidden zone.
 */
@Serializable
data class RevealedToComponent(
    val playerIds: Set<EntityId>
) : Component {
    fun withPlayer(playerId: EntityId): RevealedToComponent =
        copy(playerIds = playerIds + playerId)

    fun isRevealedTo(playerId: EntityId): Boolean = playerId in playerIds

    companion object {
        fun to(playerId: EntityId): RevealedToComponent =
            RevealedToComponent(setOf(playerId))
    }
}

/**
 * The players who may look under a face-down card **while it is in exile** — the
 * "You may look at that card for as long as it remains exiled" rider (Jacob Hauken, Inspector;
 * Hauken's Insight).
 *
 * CR 708.5 grants nothing here ("You can't look at face-down cards in any other zone"), so every
 * peek into face-down exile comes from an effect that names its grantee. This component is that
 * grant in its plainest form — knowledge with no attached permission to play the card — and sits
 * alongside the two grants [com.wingedsheep.engine.view.Visibility] already honours: foretell
 * (via [ForetoldComponent]) and an active may-play permission.
 *
 * Read only from the exile branch of the face-down visibility check, so the grant is exile-scoped
 * by construction: a card that leaves exile stops being covered by it, which is exactly what "for
 * as long as it remains exiled" says.
 *
 * @param playerIds The players entitled to look. Accumulates — two effects can each grant a look
 *   at the same exiled card.
 */
@Serializable
data class MayLookAtInExileComponent(
    val playerIds: Set<EntityId>
) : Component {
    fun withPlayer(playerId: EntityId): MayLookAtInExileComponent =
        copy(playerIds = playerIds + playerId)

    fun mayLook(playerId: EntityId): Boolean = playerId in playerIds

    companion object {
        fun to(playerId: EntityId): MayLookAtInExileComponent =
            MayLookAtInExileComponent(setOf(playerId))
    }
}

/**
 * Marks a card in exile as castable via its warp ability.
 * Applied when a warped permanent is exiled by the warp end-step trigger.
 * The card can be re-cast for its warp cost from exile, and the warp loop continues.
 *
 * @param controllerId The player who may cast this card from exile via warp.
 */
@Serializable
data class WarpExiledComponent(
    val controllerId: EntityId
) : Component

/**
 * Marks a card in exile as "plotted" (CR 718, Outlaws of Thunder Junction).
 *
 * Applied when a player pays the plot cost and exiles a card from their hand via the
 * Plot keyword's special action. Carries [turnPlotted] = `state.turnNumber` at the
 * moment the card was plotted, so the `SourcePlottedOnPriorTurn` condition gating
 * the cast-from-exile permission can enforce CR 718.2 ("you can't cast a plotted
 * card on the same turn it became plotted").
 *
 * @param controllerId The player who plotted the card.
 * @param turnPlotted The `GameState.turnNumber` on which the card was plotted.
 */
@Serializable
data class PlottedComponent(
    val controllerId: EntityId,
    val turnPlotted: Int,
) : Component

/**
 * Marks a card in exile as "foretold" (CR 702.143, Kaldheim).
 *
 * Applied when a player pays {2} and exiles a card face down from their hand via the
 * Foretell keyword's special action. Carries [turnForetold] = `state.turnNumber` at the
 * moment the card was foretold, so the `SourceForetoldOnPriorTurn` condition gating the
 * cast-from-exile permission can enforce "cast it on a later turn" (CR 702.143a — the
 * card may only be cast after the turn it was foretold has ended).
 *
 * The card is also stamped with a [FaceDownComponent] (hidden from opponents in exile,
 * visible to its owner) and a
 * [PlayWithFixedAlternativeManaCostComponent] carrying the foretell cost, so the existing
 * cast-from-exile machinery lets the owner cast it for its foretell cost later.
 *
 * @param controllerId The player who foretold the card (may cast it later).
 * @param turnForetold The `GameState.turnNumber` on which the card was foretold.
 */
@Serializable
data class ForetoldComponent(
    val controllerId: EntityId,
    val turnForetold: Int,
) : Component

/**
 * Marks a card as playable without paying its mana cost.
 * Applied by effects like Mind's Desire, Cascade, Omniscience.
 * This only waives the mana cost — the card must still be in a zone where it can
 * be played (hand, or exile with a may-play permission).
 *
 * @param controllerId The player who may play this card for free.
 * @param permanent If true, this permission persists indefinitely (not cleaned up at end of turn).
 *   Used for "for as long as it remains exiled" effects like Kheru Spellsnatcher / Spelljack.
 * @param expiresAfterTurn When set, the waiver survives cleanup until the first turn of
 *   [expiryControllerId] (or [controllerId]) at or after this turn number — the same floor
 *   [com.wingedsheep.engine.state.permissions.MayPlayPermission.expiresAfterTurn] uses, so a free
 *   play granted "until the end of your next turn" (Ignite the Future) ends with its permission.
 * @param expiryControllerId The player whose turns measure [expiresAfterTurn], when not [controllerId].
 * @param expiresAtStep The step whose beginning ends the waiver on its qualifying turn, mirroring
 *   [com.wingedsheep.engine.state.permissions.MayPlayPermission.expiresAtStep].
 */
@Serializable
data class PlayWithoutPayingCostComponent(
    val controllerId: EntityId,
    val permanent: Boolean = false,
    val expiresAfterTurn: Int? = null,
    val expiryControllerId: EntityId? = null,
    val expiresAtStep: com.wingedsheep.sdk.core.Step? = null
) : Component

/**
 * Marks a card in exile as requiring an additional cost when cast.
 * Used with a may-play permission + [PlayWithoutPayingCostComponent] to model
 * "may cast by paying [cost] rather than its mana cost" — the mana is waived,
 * but this non-mana cost must still be paid.
 *
 * Used by The Infamous Cruelclaw ("may cast that card by discarding a card
 * rather than paying its mana cost").
 *
 * @param controllerId The player who has this cost obligation when casting.
 * @param additionalCosts The costs that must be paid (e.g., discard a card).
 */
@Serializable
data class PlayWithAdditionalCostComponent(
    val controllerId: EntityId,
    val additionalCosts: List<com.wingedsheep.sdk.scripting.AdditionalCost>
) : Component

/**
 * Marks a card as costing more to cast for the specified player.
 * Used by effects like Soul Partition that let a card's owner play it from exile
 * but tax opponents of the effect's controller, and by a resolution-time cast "by paying {R}{R}
 * in addition to its other costs" (Ogre Battlecaster) — an additional mana cost (CR 601.2f), so it
 * is added on top of whichever base the cast uses.
 *
 * @param controllerId The player who has this cost increase when casting.
 * @param cost Mana added to the spell's cost — generic for a tax, colored for an additional cost.
 * @param unlessAnyTargetMatches The tax is waived when any of the spell's chosen permanent targets
 *   matches this filter (a creature *spell* it targets is not "a creature you control") — "if that spell doesn't target a creature you control, it costs {8} more" (Mavinda,
 *   Students' Advocate). Null taxes every cast.
 * @param grantedPermissionId The [com.wingedsheep.engine.state.permissions.MayPlayPermission] the
 *   tax was stamped alongside ("costs {8} more to cast **this way**"): honoured only while that
 *   permission exists, so a card left uncast in a graveyard isn't taxed by a later turn's cast.
 *   Null for a tax that lives as long as the card's zone (Soul Partition, Lightstall Inquisitor).
 */
@Serializable
data class PlayWithCostIncreaseComponent(
    val controllerId: EntityId,
    val cost: com.wingedsheep.sdk.core.ManaCost,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val unlessAnyTargetMatches: com.wingedsheep.sdk.scripting.GameObjectFilter? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val grantedPermissionId: EntityId? = null,
) : Component {
    /** True when this tax can price [playerId]'s cast in [state] — see [grantedPermissionId]. */
    fun appliesTo(state: com.wingedsheep.engine.state.GameState, playerId: EntityId): Boolean =
        controllerId == playerId &&
            (grantedPermissionId == null || state.mayPlayPermissions.any { it.id == grantedPermissionId })

    /** A generic-mana tax of [amount] (Soul Partition's {2}). */
    constructor(controllerId: EntityId, amount: Int) :
        this(controllerId, com.wingedsheep.sdk.core.ManaCost.parse("{$amount}"))
}

/**
 * Marks a card as costing **less** to cast for the specified player, for one resolution-time cast —
 * "you may cast it. It costs {4} less to cast this way" (Uvilda, Dean of Perfection). A cost
 * reduction (CR 601.2f): applied after the base and every increase, and it takes only generic mana
 * off, never a colored requirement. Stamped by the cast-from-collection executor when its effect
 * carries a `costReduction`, stripped once the cast is made or abandoned.
 *
 * @param controllerId The player whose cast is discounted.
 * @param genericReduction The generic mana taken off the total cost.
 * @param grantedPermissionId The one-shot permission the discount was stamped with; honoured only
 *   while it exists, like [PlayWithFixedAlternativeManaCostComponent.grantedPermissionId].
 */
@Serializable
data class PlayWithCostReductionComponent(
    val controllerId: EntityId,
    val genericReduction: Int,
    val grantedPermissionId: EntityId,
) : Component {
    /** True when this discount prices [playerId]'s cast in [state]. */
    fun appliesTo(state: com.wingedsheep.engine.state.GameState, playerId: EntityId): Boolean =
        controllerId == playerId && state.mayPlayPermissions.any { it.id == grantedPermissionId }
}

/**
 * Marks a card in exile as castable for a *fixed alternative* mana cost — paid **instead of**
 * its printed mana cost — by the specified player, for as long as it remains exiled. Unlike
 * [PlayWithCostIncreaseComponent] (which adds generic mana on top of the printed cost), this
 * *replaces* the cost: a 6-drop and a 2-drop both cost [fixedCost]. Models the Airbend keyword
 * (Avatar: The Last Airbender): "While it's exiled, its owner may cast it for {2} rather than its
 * mana cost." Stamped by [com.wingedsheep.engine.handlers.effects.library.GrantMayPlayFromExileExecutor]
 * when the granting effect carries a `fixedAlternativeManaCost`, and read by the cast enumerator
 * (`CastFromZoneEnumerator`) and the cast handler (`CastSpellHandler`) when computing the cost.
 *
 * @param controllerId The player who may cast the card for [fixedCost].
 * @param fixedCost The whole mana cost paid in place of the card's printed cost.
 * @param waterbend When true, [fixedCost] is paid as a **waterbend** cost (Avatar: The Last
 *   Airbender, CR 701.67): while paying its generic the caster may tap untapped artifacts and
 *   creatures they control, each paying {1}. Because the whole fixed cost is generic (e.g. Hama,
 *   the Bloodbender exiles a card and lets you recast it by waterbending {its mana value}), the
 *   entire cost is waterbend-reducible. The cast handler and enumerator surface the tap-to-help
 *   option and reduce the cost by the tapped permanents through the shared
 *   [com.wingedsheep.engine.mechanics.mana.AlternativePaymentHandler] machinery.
 * @param grantedPermissionId Set for a one-shot resolution-time cast (Jadzi's "cast it by paying
 *   {1}"): the stamp is honoured only while that [com.wingedsheep.engine.state.permissions.MayPlayPermission]
 *   exists, so a cast cancelled mid-announcement can't leave the card discounted for a later cast.
 *   Null for stamps that live as long as the card's zone (airbend, foretell, madness).
 * @param faceCosts The fixed cost of casting one of the card's alternative faces, by face name,
 *   where it differs from [fixedCost] — a foretell cost granted as "its mana cost reduced by {2}"
 *   (Dream Devourer) is each face's own cost reduced (a modal DFC's back, an Adventure). A face
 *   absent from the map is cast for [fixedCost]. Read through [costFor].
 */
@Serializable
data class PlayWithFixedAlternativeManaCostComponent(
    val controllerId: EntityId,
    val fixedCost: com.wingedsheep.sdk.core.ManaCost,
    val waterbend: Boolean = false,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val grantedPermissionId: EntityId? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val faceCosts: Map<String, com.wingedsheep.sdk.core.ManaCost> = emptyMap(),
    /** An additional price for the primary face, e.g. its printed foretell alongside a granted one. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val otherFixedCost: com.wingedsheep.sdk.core.ManaCost? = null,
) : Component {
    /** The fixed cost of casting the face named [castFaceName] (null: the primary face). */
    fun costFor(castFaceName: String?, useOther: Boolean = false): com.wingedsheep.sdk.core.ManaCost =
        if (useOther && castFaceName == null) otherFixedCost ?: fixedCost
        else castFaceName?.let { faceCosts[it] } ?: fixedCost

    /** True when this stamp prices [playerId]'s cast in [state] — see [grantedPermissionId]. */
    fun appliesTo(state: com.wingedsheep.engine.state.GameState, playerId: EntityId): Boolean =
        controllerId == playerId &&
            (grantedPermissionId == null || state.mayPlayPermissions.any { it.id == grantedPermissionId })
}

/**
 * Marks a spell so that if it would be put into a graveyard after resolving, being countered or
 * fizzling, it goes to [destination] instead. Used by effects like Daring Waverider that grant
 * one-shot free casts from exile with "exile it instead" clauses, and by Kylox's Voltstrider,
 * whose cast-from-the-linked-pile rider reads "put it on the bottom of its owner's library
 * instead".
 *
 * The [StackResolver] checks for this component at each of the four points a spell can leave the
 * stack for a graveyard (resolve, paused-resolve, fizzle, counter). It is stamped on the *card*
 * rather than registered as a continuous effect, so it is scoped to the one spell the granting
 * effect is casting and travels with it onto the stack.
 *
 * @param destination Where the card goes instead of its owner's graveyard. Defaults to
 *   [AfterResolveDestination.EXILE] — every rider that predates the enum is an "exile it
 *   instead" one, and the extras below are all exile-only riders. `BOTTOM_OF_LIBRARY` is Kylox's
 *   Voltstrider's cast-this-way rider, `HAND` Soulfire Grand Master's next-spell rider.
 * @param withCounters Counter types to add to the card after it is exiled (one of each).
 *   Used by Goliath Daydreamer's "exile that card with a dream counter on it" wording.
 * @param linkedSourceId When set, the spell is added to this permanent's
 *   [com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent] once
 *   it actually lands in exile, so the UI can show the exiled cards tethered under
 *   the source permanent (e.g. Goliath Daydreamer's "exile that card with a dream
 *   counter on it" pile). Only applied when the spell actually resolves into exile.
 * @param exiledRider What happens to the card once it lands in exile as the spell resolves
 *   ([com.wingedsheep.sdk.scripting.effects.MarkSpellExileOnResolveEffect]): it becomes *plotted*
 *   (CR 702.170) for its owner (Lilah, Undefeated Slickshot), or a delayed trigger returns it to its
 *   owner's hand at the beginning of the next end step (Feather, the Redeemed). Only applied when the
 *   card actually lands in exile.
 * @param everyStackExit When true, the rider covers *every* way the spell leaves the stack, not just
 *   the graveyard-bound ones — a bounce to hand or a put-into-library is sent to [destination] too.
 *   That is the "instead of putting it anywhere else any time it would leave the stack" clause of
 *   aftermath (CR 702.127a) and a granted jump-start (CR 702.133a); read through
 *   [com.wingedsheep.engine.mechanics.stack.StackExitRider].
 */
@Serializable
data class AfterResolveDestinationComponent(
    val destination: AfterResolveDestination = AfterResolveDestination.EXILE,
    val withCounters: List<com.wingedsheep.sdk.core.CounterType> = emptyList(),
    /**
     * When true, the spell only goes to [destination] if it actually resolves. If it is
     * countered or fizzles, it goes to its owner's graveyard normally. Used by
     * Goliath Daydreamer per ruling: "If a spell is countered or otherwise fails
     * to resolve, Goliath Daydreamer's first ability won't exile it."
     */
    val onlyIfResolved: Boolean = false,
    val linkedSourceId: EntityId? = null,
    val exiledRider: com.wingedsheep.sdk.scripting.effects.ExiledSpellRider? = null,
    val grantSuspend: Boolean = false,
    val everyStackExit: Boolean = false,
    val linkedExileSource: com.wingedsheep.engine.state.ObjectRef? = null
) : Component {
    /** The zone [destination] names — the members differ in placement, not only in zone. */
    val zone: com.wingedsheep.sdk.core.Zone
        get() = when (destination) {
            AfterResolveDestination.EXILE -> com.wingedsheep.sdk.core.Zone.EXILE
            AfterResolveDestination.BOTTOM_OF_LIBRARY -> com.wingedsheep.sdk.core.Zone.LIBRARY
            AfterResolveDestination.HAND -> com.wingedsheep.sdk.core.Zone.HAND
        }
}

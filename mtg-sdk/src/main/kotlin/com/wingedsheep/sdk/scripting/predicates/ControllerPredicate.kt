package com.wingedsheep.sdk.scripting.predicates

import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.references.Player
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Predicates for matching controller/owner relationships.
 * These predicates check who controls or owns a permanent.
 *
 * ControllerPredicates are composed into GameObjectFilter for use in effects, targeting, and counting.
 */
@Serializable
sealed interface ControllerPredicate {
    val description: String

    // =============================================================================
    // Controller Predicates
    // =============================================================================

    /** Controlled by the ability's controller */
    @SerialName("ControlledByYou")
    @Serializable
    data object ControlledByYou : ControllerPredicate {
        override val description: String = "you control"
    }

    /** Controlled by an opponent of the ability's controller */
    @SerialName("ControlledByOpponent")
    @Serializable
    data object ControlledByOpponent : ControllerPredicate {
        override val description: String = "an opponent controls"
    }

    /** Controlled by any player (no restriction) */
    @SerialName("ControlledByAny")
    @Serializable
    data object ControlledByAny : ControllerPredicate {
        override val description: String = ""
    }

    /**
     * Controlled by the active player (the player whose turn it is). Useful for
     * "each player's upkeep, do X to permanents that player controls" patterns,
     * where the upkeep player is the active player (Temporal Distortion).
     */
    @SerialName("ControlledByActivePlayer")
    @Serializable
    data object ControlledByActivePlayer : ControllerPredicate {
        override val description: String = "the active player controls"
    }

    /** Unlike [ControlledByActivePlayer] or [ControlledByDefendingPlayer], the title can change
     * mid-step and can have no holder. */
    @SerialName("ControlledByDesignationHolder")
    @Serializable
    data class ControlledByDesignationHolder(
        val designation: com.wingedsheep.sdk.core.PlayerDesignation,
    ) : ControllerPredicate {
        override val description: String = "${designation.noun} controls"
    }

    /** Any defending player during combat, relative to the active player and attack mode. */
    @SerialName("ControlledByDefendingPlayer")
    @Serializable
    data object ControlledByDefendingPlayer : ControllerPredicate {
        override val description: String = "defending player controls"
    }

    /** Controlled by the targeted opponent */
    @SerialName("ControlledByTargetOpponent")
    @Serializable
    data object ControlledByTargetOpponent : ControllerPredicate {
        override val description: String = "target opponent controls"
    }

    /** Controlled by the targeted player */
    @SerialName("ControlledByTargetPlayer")
    @Serializable
    data object ControlledByTargetPlayer : ControllerPredicate {
        override val description: String = "target player controls"
    }

    /**
     * Controlled by the player associated with the current trigger — the damaged player for a
     * combat/damage trigger, the event's player otherwise (resolved from the effect context's
     * `triggeringPlayerId`, falling back to `triggeringEntityId` for damage triggers where the
     * damaged player rides on the triggering entity).
     *
     * The control sibling of [OwnedByTriggeringPlayer] for the *non-targeted* "that player"
     * wording where control (not ownership) is what matters: Dreadmaw's Ire grants "whenever this
     * creature deals combat damage to a player, destroy target artifact **that player** controls" —
     * "that player" is the player just damaged, without the ability targeting them. Reads projected
     * control, so it tracks control-changing effects (unlike the owner-based sibling).
     */
    @SerialName("ControlledByTriggeringPlayer")
    @Serializable
    data object ControlledByTriggeringPlayer : ControllerPredicate {
        override val description: String = "that player controls"
    }

    /**
     * Controlled by the player referenced by an explicit [EffectTarget].
     *
     * Use this when a filter needs to scope to a specific named/bound player target
     * picked earlier in the same spell or ability — e.g., modal Commands where one
     * mode says "creatures target player controls". Keeps the target→filter wiring
     * explicit instead of relying on implicit "first player target" inference.
     *
     * It is also the general escape hatch for a player scope that is neither "you" nor a chosen
     * target: `PlayerRef(Player.DefendingPlayer)` for "defending player controls" (Necrite),
     * `PlayerRef(Player.EnchantedPlayer)` for "enchanted player controls" (Radiant Restraints).
     * The description follows [target] rather than being fixed at "target player" — those two
     * readings are not targeting anyone, and a filter that says so is the one shown to players.
     */
    @SerialName("ControlledByReferencedPlayer")
    @Serializable
    data class ControlledByReferencedPlayer(
        val target: EffectTarget,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val opponentOf: Boolean = false,
    ) : ControllerPredicate {
        override val description: String = if (opponentOf) "an opponent of ${target.description} controls"
            else "${target.description} controls"
    }

    // =============================================================================
    // Owner Predicates
    // =============================================================================

    /** Owned by the ability's controller */
    @SerialName("OwnedByYou")
    @Serializable
    data object OwnedByYou : ControllerPredicate {
        override val description: String = "you own"
    }

    /** Owned by an opponent */
    @SerialName("OwnedByOpponent")
    @Serializable
    data object OwnedByOpponent : ControllerPredicate {
        override val description: String = "an opponent owns"
    }

    /**
     * Owned by the targeted player (the spell/ability's "target player").
     *
     * The owner sibling of [ControlledByTargetPlayer]. Use this for the "all artifacts target
     * player **owns**" wording (Hurkyl's Recall, Drafna's Restoration): once control of a
     * permanent has changed, "owns" ≠ "controls", and the spell may target either player, so
     * neither [OwnedByYou]/[OwnedByOpponent] (fixed relative to the caster) nor
     * [ControlledByTargetPlayer] (control, not ownership) captures it. Matches against the
     * card's immutable `ownerId`, so it works for permanents on the battlefield regardless of
     * who controls them, and for cards in other zones (graveyard/exile) that have no controller.
     */
    @SerialName("OwnedByTargetPlayer")
    @Serializable
    data object OwnedByTargetPlayer : ControllerPredicate {
        override val description: String = "target player owns"
    }

    /**
     * Owned by the player associated with the current trigger — the damaged player for a
     * combat/damage trigger, the event's player otherwise (resolved from the effect context's
     * `triggeringPlayerId`).
     *
     * The owner sibling of [ControlledByTargetPlayer] for the *non-targeted* "that player"
     * wording: Fire Lord Sozin's "put any number of target creature cards … from **that
     * player's** graveyard" reads "that player" as the player Sozin just damaged, without the
     * ability targeting them. Matches the card's immutable `ownerId`, so it works for cards in a
     * graveyard (which have no controller).
     */
    @SerialName("OwnedByTriggeringPlayer")
    @Serializable
    data object OwnedByTriggeringPlayer : ControllerPredicate {
        override val description: String = "that player owns"
    }

    /**
     * Owned by the player referenced by [target] — the owner sibling of
     * [ControlledByReferencedPlayer]. `PlayerRef(Player.OwnerOfSource)` is "with the same owner as
     * this": a mutating creature spell targets "a non-Human creature with the same owner as this
     * spell" (CR 702.140a), which is not [OwnedByYou] once someone casts a card they don't own.
     * Matches the card's immutable `ownerId`, so it works in every zone.
     */
    @SerialName("OwnedByReferencedPlayer")
    @Serializable
    data class OwnedByReferencedPlayer(val target: EffectTarget) : ControllerPredicate {
        override val description: String =
            if (((target as? EffectTarget.PlayerRef)?.player as? Player.OwnerOf)?.entity == EffectTarget.Self) "with the same owner"
            else "${target.description} owns"
    }

    // =============================================================================
    // Composite / Logical Combinators
    // =============================================================================
    // Mirror StatePredicate's And/Or/Not. These let one filter express heterogeneous
    // controller/owner relationships ("you own but don't control", "you or the targeted
    // player controls") without falling back to the recursive anyOf union.

    @SerialName("ControllerAnd")
    @Serializable
    data class And(val predicates: List<ControllerPredicate>) : ControllerPredicate {
        override val description: String = predicates.joinToString(" and ") { it.description }
    }

    @SerialName("ControllerOr")
    @Serializable
    data class Or(val predicates: List<ControllerPredicate>) : ControllerPredicate {
        override val description: String = predicates.joinToString(" or ") { it.description }
    }

    @SerialName("ControllerNot")
    @Serializable
    data class Not(val predicate: ControllerPredicate) : ControllerPredicate {
        override val description: String = when (predicate) {
            ControlledByYou -> "you don't control"
            ControlledByOpponent -> "your team controls"
            OwnedByYou -> "you don't own"
            else -> "not ${predicate.description}"
        }
    }
}

/**
 * Structural fold for evaluating a [ControllerPredicate] tree against site-specific leaf
 * semantics. The combinators ([ControllerPredicate.And] / [ControllerPredicate.Or] /
 * [ControllerPredicate.Not]) recurse here; every leaf predicate is delegated to [leaf].
 *
 * The engine evaluates controller predicates in several contexts with different controller
 * notions (live projected state, zone-change last-known-controller snapshots, grant-provider
 * fast paths). Each site supplies only its own leaf semantics and shares the combinator
 * logic through this fold, so a composed predicate behaves consistently everywhere.
 *
 * **Unsupported leaves.** A site that can't evaluate a leaf kind returns `null` ("unknown"),
 * NOT `true` — unknowns propagate through the combinators with three-valued (Kleene) logic
 * and only resolve to "don't constrain" (match) at the root. This keeps "the site ignores
 * predicates it can't see" consistent under negation: with a boolean leaf fallback,
 * `Not(unsupported)` would flip the fail-open into rejecting everything.
 */
fun ControllerPredicate.evaluateWith(leaf: (ControllerPredicate) -> Boolean?): Boolean =
    evaluateOrUnknown(leaf) ?: true

private fun ControllerPredicate.evaluateOrUnknown(leaf: (ControllerPredicate) -> Boolean?): Boolean? = when (this) {
    is ControllerPredicate.And -> {
        val branches = predicates.map { it.evaluateOrUnknown(leaf) }
        if (false in branches) false else if (null in branches) null else true
    }
    is ControllerPredicate.Or -> {
        val branches = predicates.map { it.evaluateOrUnknown(leaf) }
        if (true in branches) true else if (null in branches) null else false
    }
    is ControllerPredicate.Not -> predicate.evaluateOrUnknown(leaf)?.let { !it }
    else -> leaf(this)
}

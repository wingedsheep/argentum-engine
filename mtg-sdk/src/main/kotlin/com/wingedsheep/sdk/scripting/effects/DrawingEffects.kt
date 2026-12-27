package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Card Drawing Effects
// =============================================================================

/**
 * Draw cards effect.
 * "Draw X cards" or "Target player draws X cards"
 */
@SerialName("DrawCards")
@Serializable
data class DrawCardsEffect(
    val count: DynamicAmount,
    val target: EffectTarget = EffectTarget.Controller
) : Effect {
    /** Convenience constructor for fixed amounts */
    constructor(count: Int, target: EffectTarget = EffectTarget.Controller) : this(DynamicAmount.Fixed(count), target)

    override val description: String = when (target) {
        EffectTarget.Controller -> when (val c = count) {
            is DynamicAmount.Fixed -> "Draw ${if (c.amount == 1) "a card" else "${c.amount} cards"}"
            else -> "Draw cards equal to ${c.description}"
        }
        else -> "${target.description.replaceFirstChar { it.uppercase() }} draws " + when (val c = count) {
            is DynamicAmount.Fixed -> if (c.amount == 1) "a card" else "${c.amount} cards"
            else -> "cards equal to ${c.description}"
        }
    }

    override fun runtimeDescription(resolver: (DynamicAmount) -> Int?): String {
        val resolved = resolver(count)
        // Undeterminable count keeps its own wording and stays plural — "draw cards equal to …".
        val cardText = when {
            resolved == null -> "${count.description} cards"
            resolved == 1 -> "a card"
            else -> "$resolved cards"
        }
        return when (target) {
            EffectTarget.Controller -> "Draw $cardText"
            else -> "${target.description.replaceFirstChar { it.uppercase() }} draws $cardText"
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCount = count.applyTextReplacement(replacer)
        return if (newCount !== count) copy(count = newCount) else this
    }
}


/**
 * Look at target player's hand.
 * Used for Ingenious Thief and similar "peek" effects.
 */
@SerialName("LookAtTargetHand")
@Serializable
data class LookAtTargetHandEffect(
    val target: EffectTarget = EffectTarget.PlayerRef(Player.TargetPlayer),
    val randomCount: Int? = null
) : Effect {
    override val description: String = if (randomCount == null) "Look at ${target.description}'s hand"
        else "Look at $randomCount random card(s) in ${target.description}'s hand"
}

/**
 * Scope for looking at face-down creatures.
 */
@Serializable
enum class FaceDownLookScope {
    /** Look at a single target face-down creature. */
    SINGLE_TARGET,
    /** Look at all face-down creatures controlled by the target player. */
    ALL_CONTROLLED_BY_TARGET_PLAYER
}

/**
 * Look at face-down creature(s).
 *
 * When [scope] is [FaceDownLookScope.SINGLE_TARGET], looks at the single face-down
 * creature identified by [target]. When [scope] is [FaceDownLookScope.ALL_CONTROLLED_BY_TARGET_PLAYER],
 * looks at all face-down creatures controlled by the player identified by [target].
 *
 * In both cases, marks the face-down creature(s) as revealed to the controller of the ability.
 *
 * @property target The creature (SINGLE_TARGET) or player (ALL_CONTROLLED_BY_TARGET_PLAYER)
 * @property scope Whether to look at one creature or all of a player's face-down creatures
 */
@SerialName("LookAtFaceDown")
@Serializable
data class LookAtFaceDownEffect(
    val target: EffectTarget,
    val scope: FaceDownLookScope
) : Effect {
    override val description: String = when (scope) {
        FaceDownLookScope.SINGLE_TARGET -> "Look at target face-down creature"
        FaceDownLookScope.ALL_CONTROLLED_BY_TARGET_PLAYER ->
            "Look at any face-down creatures ${target.description} controls"
    }
}

/**
 * Each player discards a card, then each player who didn't discard a creature card loses life.
 * Used for Strongarm Tactics.
 *
 * @property lifeLoss Life lost by each player who didn't discard a creature card
 */
@SerialName("EachPlayerDiscardsOrLoseLife")
@Serializable
data class EachPlayerDiscardsOrLoseLifeEffect(
    val lifeLoss: Int = 4
) : Effect {
    override val description: String =
        "Each player discards a card. Then each player who didn't discard a creature card this way loses $lifeLoss life."
}

/**
 * Each player returns a permanent they control to its owner's hand.
 * Used as a replacement effect for Words of Wind:
 * "each player returns a permanent they control to its owner's hand instead"
 */
@SerialName("EachPlayerReturnsPermanentToHand")
@Serializable
data object EachPlayerReturnsPermanentToHandEffect : Effect {
    override val description: String =
        "each player returns a permanent they control to its owner's hand"
}

/**
 * How many of a player's draws a [ReplaceNextDrawWithEffect] shield replaces.
 */
@Serializable
enum class DrawReplacementSpan {
    /** "The next time … would draw a card this turn" — a one-shot shield, spent when it applies. */
    NEXT_DRAW,

    /** "Until end of turn, if … would draw a card" — replaces every draw for the rest of the turn. */
    EACH_DRAW_THIS_TURN
}

/**
 * Generic draw-replacement effect for the "Words of" cycle.
 *
 * Wraps any atomic effect as a draw replacement shield:
 * "The next time you would draw a card this turn, [replacementEffect] instead."
 *
 * Examples:
 * ```kotlin
 * // Words of Worship: gain 5 life
 * ReplaceNextDrawWithEffect(replacementEffect = Effects.GainLife(5))
 *
 * // Words of Wind: each player returns a permanent to hand
 * ReplaceNextDrawWithEffect(replacementEffect = Effects.EachPlayerReturnPermanentToHand())
 *
 * // Words of Waste: each opponent discards a card
 * ReplaceNextDrawWithEffect(replacementEffect = Effects.EachOpponentDiscards(1))
 *
 * // Words of War: deal 2 damage to any target
 * ReplaceNextDrawWithEffect(replacementEffect = Effects.DealDamage(2, EffectTarget.ContextTarget(0)))
 *
 * // Words of Wilding: create a 2/2 green Bear token
 * ReplaceNextDrawWithEffect(replacementEffect = Effects.CreateToken(2, 2, setOf(Color.GREEN), setOf("Bear")))
 * ```
 *
 * The shield is aimed at [player]'s next draw — the controller by default. Aiming it at another
 * player ("at the beginning of each opponent's upkeep, the next time **they** would draw a card
 * this turn, instead they exile the top card of their library" — Urabrask, Heretic Praetor) leaves
 * the replacement controlled by this effect's controller, and the replacement effect reads the
 * player whose draw it replaced as [com.wingedsheep.sdk.scripting.references.Player.TriggeringPlayer]
 * ("that player" / "they").
 *
 * [span] says how many draws the shield replaces: only the next one ([DrawReplacementSpan.NEXT_DRAW],
 * the shield is spent when it applies), or every draw that player would make for the rest of the turn
 * ([DrawReplacementSpan.EACH_DRAW_THIS_TURN] — Plagiarize: "Until end of turn, if target player would
 * draw a card, instead that player skips that draw and you draw a card"). A turn-long shield applies
 * to each draw separately and is never spent; it ends at the cleanup step.
 *
 * @property replacementEffect The effect executed instead of the draw
 * @property player The player whose draw is replaced, resolved when the shield is created
 * @property span The next draw only, or every draw for the rest of the turn
 */
@SerialName("ReplaceNextDrawWith")
@Serializable
data class ReplaceNextDrawWithEffect(
    val replacementEffect: Effect,
    val player: EffectTarget = EffectTarget.Controller,
    val span: DrawReplacementSpan = DrawReplacementSpan.NEXT_DRAW
) : Effect {
    override val description: String = describe(replacementEffect.description.replaceFirstChar { it.lowercase() })

    private fun describe(instead: String): String = when (span) {
        DrawReplacementSpan.NEXT_DRAW ->
            if (player == EffectTarget.Controller) {
                "The next time you would draw a card this turn, $instead instead"
            } else {
                "The next time ${player.description} would draw a card this turn, instead $instead"
            }
        DrawReplacementSpan.EACH_DRAW_THIS_TURN ->
            if (player == EffectTarget.Controller) {
                "Until end of turn, if you would draw a card, $instead instead"
            } else {
                "Until end of turn, if ${player.description} would draw a card, instead that player skips that draw and $instead"
            }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newReplacement = replacementEffect.applyTextReplacement(replacer)
        return if (newReplacement !== replacementEffect) copy(replacementEffect = newReplacement) else this
    }
}

/**
 * Draw up to N cards effect.
 * "Draw up to N cards" - the player chooses how many (0 to maxCards).
 *
 * @property maxCards Maximum number of cards the player may draw
 * @property target The player who draws
 * @property storeNotDrawnAs If set, stores the number of cards NOT drawn (maxCards - chosen)
 *   as a named numeric variable in the effect context for subsequent pipeline effects
 */
@SerialName("DrawUpTo")
@Serializable
data class DrawUpToEffect(
    val maxCards: Int,
    val target: EffectTarget = EffectTarget.Controller,
    val storeNotDrawnAs: String? = null
) : Effect {
    override val description: String = buildString {
        when (target) {
            EffectTarget.Controller -> append("Draw up to $maxCards cards")
            else -> append("${target.description.replaceFirstChar { it.uppercase() }} draws up to $maxCards cards")
        }
    }
}

/**
 * Each player draws cards equal to the damage they dealt this turn (via sources they
 * controlled) to the trigger's source. Reads the per-player damage map captured on the
 * trigger context at leave-battlefield time. Used for Grothama, All-Devouring's
 * LTB ability.
 */
@SerialName("EachPlayerDrawsForDamageDealtToSource")
@Serializable
data object EachPlayerDrawsForDamageDealtToSourceEffect : Effect {
    override val description: String =
        "Each player draws cards equal to the amount of damage dealt to this creature this turn by sources they controlled"
}

/**
 * Reveal a player's hand (publicly visible to all players).
 * This is an atomic effect that just reveals - use with CompositeEffect for
 * "reveal and do something based on what's revealed" patterns.
 *
 * Example: Baleful Stare = CompositeEffect(RevealHandEffect, DrawCardsEffect(count))
 */
@SerialName("RevealHand")
@Serializable
data class RevealHandEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = when (target) {
        EffectTarget.Controller -> "Reveal your hand"
        else -> "${target.description.replaceFirstChar { it.uppercase() }} reveals their hand"
    }
}

/**
 * "That player plays with that card revealed in their hand" for [duration] — one card in a hand
 * stays face up to every player for the whole window (Firestorm Phoenix, paired with a card-targeted
 * [CantPlayCardsFromHandEffect] for "… and can't play it").
 *
 * Unlike a one-shot reveal, the knowledge can't lapse early: the engine otherwise forgets a known
 * card in hand once its owner plays another card with the same name (the copies become
 * indistinguishable), but a card being *played with revealed* is still shown, so it stays known
 * until [duration] ends. The reveal belongs to that object in that hand: when the card leaves the
 * hand it becomes a new object (CR 400.7) and the reveal ends with it.
 *
 * Closest existing types, and why neither takes this: [RevealHandEffect] reveals a *player's whole
 * hand* once, with no duration; [RevealCollectionEffect] reveals a pipeline collection once. Both are
 * instants of knowledge — this is a continuous "plays with … revealed" state on a single card.
 *
 * @param target The card in hand to keep revealed.
 * @param duration How long — [Duration.UntilAffectedOwnersNextTurn] ("until that player's next
 *   turn"), [Duration.UntilYourNextTurn], [Duration.EndOfTurn], [Duration.UntilStepOtherThan] or
 *   [Duration.Permanent].
 */
@SerialName("RevealCardInHand")
@Serializable
data class RevealCardInHandEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.UntilAffectedOwnersNextTurn
) : Effect {
    override val description: String =
        "Its owner plays with ${target.description} revealed in their hand ${duration.description}"
}


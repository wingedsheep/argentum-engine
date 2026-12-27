package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Open-Bid Effects
// =============================================================================

/**
 * The caster opens at [openingBid], or chooses the opening bid if null. Each [participant] may raise in turn order until everyone
 * else passes. The winner loses that much life. [onWin] runs with the winner as "you", either
 * for any winner (Illicit Auction) or only when the original caster wins (Mages' Contest).
 */
@SerialName("OpenLifeBid")
@Serializable
data class OpenLifeBidEffect(
    val onWin: Effect,
    val participant: Player = Player.AnOpponent,
    val openingBid: Int? = 1,
    val anyWinner: Boolean = false
) : Effect {
    override val description: String = buildString {
        append(if (participant == Player.Each) "Each player may bid life." else "You and ${participant.description} bid life.")
        append(" You start the bidding with a bid of ${openingBid ?: "any number"}.")
        append(" In turn order, each player may top the high bid. The bidding ends if the high bid stands.")
        append(" The high bidder loses life equal to the high bid. ")
        append(if (anyWinner) "The high bidder: " else "If you win the bidding, ")
        append(onWin.description.replaceFirstChar(Char::lowercase))
        append(".")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newOnWin = onWin.applyTextReplacement(replacer)
        return if (newOnWin !== onWin) copy(onWin = newOnWin) else this
    }
}

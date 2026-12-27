package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.ReplaceLifeGainWith
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Reads a lock on the opponents' life gain: "your opponents can't gain life" (Archfiend of Despair,
 * Tibalt, Rakish Instigator — [PreventLifeGain]) and "if an opponent would gain life, that player
 * loses that much life instead" (Tainted Remedy — [ReplaceLifeGainWith]). Its payoff is life the
 * opponent never gains, which no board simulation sees.
 *
 * A lock scoped to opponents (or to the player an Aura enchants, Grievous Wound) reads, from its
 * `appliesTo` player, and so does a symmetric one — Sulfuric Vortex's "if a player would gain life,
 * that player gains no life instead", Leyline of Punishment's and Sunspine Lynx's "players can't
 * gain life": it binds us too, as a symmetric draw or search lock does, but it is the aggro deck's
 * hoser, printed on cards that gain their controller nothing. Rain of Gore's lock on what a
 * player's own spells and abilities gain counts too, though combat lifelink still slips past it. One over its controller alone
 * (Lich's "if you would gain life, draw that many cards instead") is the card's price, not a lock.
 */
internal object LifeGainLocks {
    fun reads(replacement: ReplacementEffect): Boolean = when (replacement) {
        is ReplaceLifeGainWith -> locksAnOpponent(replacement.appliesTo.player)
        is PreventLifeGain -> locksAnOpponent((replacement.appliesTo as? EventPattern.LifeGainEvent)?.player)
        else -> false
    }

    /**
     * An opponent, the player an Aura enchants (Grievous Wound — a curse is cast on an opponent),
     * or every player.
     */
    private fun locksAnOpponent(player: Player?): Boolean =
        player in CardIntentAnalyzer.OPPONENT_PLAYERS || player == Player.EnchantedPlayer || player == Player.Each
}

package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * [players] may spend [fromColor] mana as though it were [toColor] mana, for any mana payment
 * (CR 609.4b). The permission changes neither the cost nor the actual color or restrictions of the
 * mana: a `{C}` pip still needs colorless mana, and "spend this mana only on X" riders still apply.
 *
 * - [fromColor] `null` is "mana" of every type — each color **and colorless** (Mycosynth Lattice's
 *   ruling: "players [may] spend even colorless mana as though it had a color").
 * - [toColor] `null` is "mana of any color" — every colored requirement accepts it.
 * - [players] is who holds the permission, read relative to this permanent's controller:
 *   [Player.You] (Sunglasses of Urza, the default), [Player.Each] ("Players may spend …",
 *   Mycosynth Lattice) or [Player.EachOpponent].
 */
@SerialName("SpendManaAsColor")
@Serializable
data class SpendManaAsColor(
    val fromColor: Color?,
    val toColor: Color?,
    val players: Player = Player.You,
    /** Only [fromColor] may be spent as colored mana. The rest may pay generic or {C}. */
    val otherManaOnlyAsColorless: Boolean = false,
    /** Only to cast a spell the payer doesn't own or activate a permanent they control but don't own. */
    val unownedOnly: Boolean = false
) : StaticAbility {
    init {
        require(!otherManaOnlyAsColorless || fromColor != null)
        require(players == Player.You || players == Player.Each || players == Player.EachOpponent) {
            "SpendManaAsColor.players must be You, Each or EachOpponent, was $players"
        }
    }

    override val description: String = buildString {
        append(
            when (players) {
                Player.Each -> "Players may"
                Player.EachOpponent -> "Your opponents may"
                else -> "You may"
            }
        )
        append(" spend ")
        append(fromColor?.let { "${it.name.lowercase()} mana" } ?: "mana")
        append(" as though it were ")
        append(toColor?.let { "${it.name.lowercase()} mana" } ?: "mana of any color")
        if (unownedOnly) append(" to cast spells you don't own or to activate abilities of permanents you control but don't own")
        append(".")
        if (otherManaOnlyAsColorless) append(" You may spend other mana only as though it were colorless mana.")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFrom = fromColor?.let(replacer::replaceColor)
        val newTo = toColor?.let(replacer::replaceColor)
        return if (newFrom == fromColor && newTo == toColor) this else copy(fromColor = newFrom, toColor = newTo)
    }
}

/**
 * Spells and abilities you control add [color] mana in place of colored mana, even for
 * another recipient. [ReplaceLandManaColor] matches a permanent tapped for mana, while
 * [SpendManaAsColor] changes only payment permissions after mana has been produced.
 */
@Serializable
@SerialName("ReplaceColoredMana")
data class ReplaceColoredMana(val color: Color) : ProjectedStaticAbility {
    override val description: String =
        "Spells and abilities you control that would add colored mana instead add that much ${color.name.lowercase()} mana."

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility =
        copy(color = replacer.replaceColor(color))
}

package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Control Change Effects
// =============================================================================

/**
 * Gain control of target permanent.
 * "Gain control of target permanent."
 *
 * Used by Blatant Thievery and similar control-stealing effects. Aimed at a spell on the stack
 * (Invert Polarity) it takes the spell until it leaves the stack; [duration] is then ignored.
 */
@SerialName("GainControl")
@Serializable
data class GainControlEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.Permanent
) : Effect {
    override val description: String = buildString {
        append("gain control of ${target.description}")
        if (duration != Duration.Permanent && duration.description.isNotEmpty()) {
            append(" ${duration.description}")
        }
    }
}

/**
 * Gain control of target permanent for the active player (whoever's turn it is).
 * Unlike GainControlEffect which gives control to the ability's controller,
 * this gives control to the current active player.
 *
 * Used by Risky Move: "At the beginning of each player's upkeep, that player
 * gains control of Risky Move."
 */
@SerialName("GainControlByActivePlayer")
@Serializable
data class GainControlByActivePlayerEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = "that player gains control of ${target.description}"
}

/**
 * A per-player quantity used to rank players for "the player with the most X gains
 * control" effects. Which end of the rank wins, and what a tie means, are separate axes — see
 * [PlayerRankDirection] and [RankTieBreak]. Add a variant here when a new card ranks players by a
 * different quantity (cards in hand, poison counters, etc.).
 */
@Serializable
sealed interface PlayerRankMetric : TextReplaceable<PlayerRankMetric> {
    /** Each player's life total. (Ghazbán Ogre.) */
    @SerialName("LifeTotal")
    @Serializable
    data object LifeTotal : PlayerRankMetric

    /** How many creatures of [subtype] each player controls. (Thoughtbound Primoc.) */
    @SerialName("CreaturesOfSubtype")
    @Serializable
    data class CreaturesOfSubtype(val subtype: Subtype) : PlayerRankMetric {
        override fun applyTextReplacement(replacer: TextReplacer): PlayerRankMetric {
            val newSubtype = replacer.replaceSubtype(subtype)
            return if (newSubtype != subtype) copy(subtype = newSubtype) else this
        }
    }
}

/**
 * Which end of a [PlayerRankMetric] wins the permanent.
 *
 * A separate axis from the metric, because the same quantity is ranked both ways by different
 * cards: life total decides Ghazbán Ogre ([MOST]) and Loxodon Peacekeeper ([LEAST]).
 */
@Serializable
enum class PlayerRankDirection {
    /** The player with the highest value takes it (Ghazbán Ogre, Thoughtbound Primoc). */
    MOST,

    /** The player with the lowest value takes it (Loxodon Peacekeeper). */
    LEAST
}

/**
 * What happens when two or more players tie at the winning end of the rank.
 *
 * A field rather than a fixed policy because the printed cards genuinely differ — and because a
 * tie is the *common* case, not an exotic one, when two players rank by life total.
 */
@Serializable
enum class RankTieBreak {
    /**
     * Nothing happens. This is the "more than each other player" wording: Ghazbán Ogre and
     * Thoughtbound Primoc carry an intervening-if clause that a tie simply fails.
     */
    NONE,

    /**
     * The ability's controller picks one of the tied players, and that player gains control
     * (Loxodon Peacekeeper: "If two or more players are tied for lowest life total, you choose one
     * of them"). Not targeting — the choice is made on resolution, over the set the rank produced.
     */
    CONTROLLER_CHOOSES
}

/**
 * Gain control of a permanent based on which player sits at one end of a [PlayerRankMetric].
 *
 * Three independent axes: *what* is ranked ([metric]), *which end* wins ([direction]), and what a
 * tie means ([tieBreak]). Every printed card in this family is one point in that product, so a new
 * one usually needs no new effect — Ghazbán Ogre is `LifeTotal` + `MOST` + `NONE`, Thoughtbound
 * Primoc is `CreaturesOfSubtype(Wizard)` + `MOST` + `NONE`, Loxodon Peacekeeper is `LifeTotal` +
 * `LEAST` + `CONTROLLER_CHOOSES`.
 *
 * Used by Thoughtbound Primoc: "At the beginning of your upkeep, if a player controls more Wizards
 * than each other player, that player gains control of Thoughtbound Primoc."; Ghazbán Ogre: "At the
 * beginning of your upkeep, if a player has more life than each other player, the player with the
 * most life gains control of this creature."; and Loxodon Peacekeeper: "At the beginning of your
 * upkeep, the player with the lowest life total gains control of this creature."
 */
@SerialName("GainControlByRank")
@Serializable
data class GainControlByRankEffect(
    val metric: PlayerRankMetric,
    val target: EffectTarget = EffectTarget.Self,
    val direction: PlayerRankDirection = PlayerRankDirection.MOST,
    val tieBreak: RankTieBreak = RankTieBreak.NONE
) : Effect {
    override val description: String = buildString {
        append(
            when (metric) {
                is PlayerRankMetric.LifeTotal -> when (direction) {
                    PlayerRankDirection.MOST -> "the player with the most life"
                    PlayerRankDirection.LEAST -> "the player with the lowest life total"
                }
                is PlayerRankMetric.CreaturesOfSubtype -> when (direction) {
                    PlayerRankDirection.MOST ->
                        "the player who controls the most ${metric.subtype.value}s"
                    PlayerRankDirection.LEAST ->
                        "the player who controls the fewest ${metric.subtype.value}s"
                }
            }
        )
        append(" gains control of ${target.description}")
        if (tieBreak == RankTieBreak.CONTROLLER_CHOOSES) {
            append(". If two or more players are tied, you choose one of them")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newMetric = metric.applyTextReplacement(replacer)
        return if (newMetric !== metric) copy(metric = newMetric) else this
    }
}

/**
 * Give control of a permanent to a targeted player.
 * Unlike GainControlEffect (which always gives control to the ability's controller),
 * this effect gives control to a player resolved from a target.
 *
 * Used by Custody Battle: "target opponent gains control of this creature unless you sacrifice a land."
 *
 * @property permanent Which permanent changes control (default: enchanted creature)
 * @property newController Which player gains control (default: first target, expected to be a player)
 */
@SerialName("GiveControlToTargetPlayer")
@Serializable
data class GiveControlToTargetPlayerEffect(
    val permanent: EffectTarget = EffectTarget.EnchantedCreature,
    val newController: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.Permanent
) : Effect {
    override val description: String = "target opponent gains control of ${permanent.description}"
}

/**
 * Exchange control of two objects — each a permanent on the battlefield or a spell on the stack
 * (CR 701.12b's permanent rule, applied to a spell side as well).
 * "You may exchange control of target creature you control and target creature an opponent controls."
 * "You may exchange control of this creature and that spell." (Perplexing Chimera)
 *
 * A permanent changes hands through an indefinite Layer.CONTROL floating effect; a spell through a
 * rewrite of its stack object's controller (it lasts while the spell is on the stack, and a permanent
 * spell enters under the new controller). If either side has left its zone, or both already share a
 * controller, nothing happens (CR 701.12a) — no ControlChangedEvent, so an `IfYouDo` gated on
 * `SuccessCriterion.ControlChanged` skips its follow-up.
 *
 * @property target1 The first side (becomes the second side's controller's)
 * @property target2 The second side (becomes the first side's controller's)
 * @property exchangeCollections Exchange all permanents in the two pipeline collections together
 * (Cultural Exchange). Each collection must have the same size and a single controller.
 */
@SerialName("ExchangeControl")
@Serializable
data class ExchangeControlEffect(
    val target1: EffectTarget = EffectTarget.ContextTarget(0),
    val target2: EffectTarget = EffectTarget.ContextTarget(1),
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val exchangeCollections: Boolean = false
) : Effect {
    init {
        require(!exchangeCollections || (target1 is EffectTarget.PipelineTarget && target2 is EffectTarget.PipelineTarget)) {
            "A group exchange requires two pipeline collections"
        }
    }

    override val description: String = if (exchangeCollections) {
        "Exchange control of the two groups of chosen permanents"
    } else {
        "Exchange control of ${target1.description} and ${target2.description}"
    }
}

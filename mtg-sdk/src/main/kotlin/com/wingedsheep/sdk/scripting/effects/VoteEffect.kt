package com.wingedsheep.sdk.scripting.effects

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Vote (CR 701.38): "Starting with you, each player votes for [choices]". On resolution each player
 * still in the game, starting with the controller and proceeding in turn order (CR 701.38a), picks
 * exactly one of [choices] — nobody may abstain — and every vote is announced as it is cast, so a
 * later voter knows the earlier votes. [voteCounts] maps pipeline number names to the choice they
 * tally: once everyone has voted, each name holds how many votes that choice received (0 when
 * nobody picked it), for later steps to read through `DynamicAmount.VariableReference`.
 *
 * [from] instead takes the options from a public collection. [storeWinnersAs] receives the IDs of
 * all objects tied for most votes, even when several objects have the same name (Custodi Squire).
 *
 * In a word vote, choices are "words with no rules meaning that are each connected to
 * a different effect" (CR 701.38b). Council's dilemma spends every tally (Selvala's Stampede: one
 * creature per *wild* vote, one permanent per *free* vote); will of the council compares them with
 * `Conditions.CompareAmounts`.
 * [secret] defers the announcement until all votes are in. [storeBallotsAs] records every
 * candidate voted for (including duplicates), [storeVoters] records the voters for named choices.
 */
@Serializable
@SerialName("Vote")
data class VoteEffect(
    val choices: List<String>,
    val voteCounts: Map<String, String> = emptyMap(),
    val from: String? = null,
    val storeWinnersAs: String? = null,
    val secret: Boolean = false,
    val storeBallotsAs: String? = null,
    val storeVoters: Map<String, String> = emptyMap(),
    val excludeVoter: Boolean = false,
    val choiceOnly: Boolean = false,
    val participants: com.wingedsheep.sdk.scripting.references.Player = com.wingedsheep.sdk.scripting.references.Player.Each,
) : Effect {
    init {
        require((from == null) == (storeWinnersAs == null && storeBallotsAs == null))
        require(storeVoters.values.all { it in choices })
        require(if (from == null) choices.size >= 2 else choices.isEmpty()) {
            "Vote for at least two words or for the objects in a collection"
        }
        require(choices.none { it.isBlank() } && choices.toSet().size == choices.size) { "Vote choices must be distinct words" }
        require(voteCounts.values.all { it in choices }) { "A vote count must name one of the choices" }
    }

    override val description: String = (if (choiceOnly) "Each opponent secretly chooses " else if (secret) "Each player secretly votes for " else "Starting with you, each player votes for ") + when (choices.size) {
        0 -> "one of the gathered objects"
        2 -> "${choices[0]} or ${choices[1]}"
        else -> choices.dropLast(1).joinToString(", ") + ", or " + choices.last()
    }
}

package com.wingedsheep.sdk.scripting.effects

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Operations on the supplementary decks. They never move cards through a player's library. */
@Serializable
@SerialName("VariantDeckEffect")
data class VariantDeckEffect(
    val operation: Operation,
    /** An answer stored on a face-up variant for the player resolving this effect. */
    val modeId: String? = null,
) : Effect {
    init {
        require((operation == Operation.RECORD_MODE) == (modeId != null))
    }

    override val description: String get() = modeId?.let { "Choose $it" } ?: operation.text

    @Serializable
    enum class Operation(val text: String) {
        OPEN_ATTRACTION("Open an Attraction"),
        CLAIM_PRIZE("Claim the prize"),
        RECORD_MODE("Record the player's choice"),
        ROLL("Roll the planar die"),
        PLANESWALK("Planeswalk"),
        CHAOS("Chaos ensues"),
        NEXT_CHAOS("Chaos ensues on the next plane in the planar deck"),
        ADD_PLANE("Planeswalk to an additional plane"),
        MERGE("Planeswalk to two planes simultaneously"),
        BLANKS_CHAOS("Blank rolls count as chaos until a player planeswalks away from a plane"),
        WALK_CHAOS("Until your next turn, chaos ensues instead of planeswalking from a die roll"),
        ABANDON("Abandon this scheme"),
        REPEAT("Set that scheme in motion again"),
        TRIPLE("The next time you would set a scheme in motion, set three in motion instead"),
    }
}

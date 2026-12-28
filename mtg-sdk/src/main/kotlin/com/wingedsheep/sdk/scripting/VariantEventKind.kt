package com.wingedsheep.sdk.scripting

import kotlinx.serialization.Serializable

/** Events specific to face-up cards in supplementary command-zone decks. */
@Serializable
enum class VariantEventKind(val description: String) {
    OPEN("you open an Attraction"),
    VISIT("you visit an Attraction"),
    PRIZE("you claim the prize of an Attraction"),
    ARRIVE("you planeswalk to this plane"),
    DEPART("you planeswalk away from this plane"),
    ENCOUNTER("you encounter this phenomenon"),
    CHAOS("chaos ensues"),
    ROLL("you roll the planar die"),
    BLANK("you roll a blank on the planar die"),
    PLANESWALK_SYMBOL("you roll the Planeswalker symbol"),
    MOTION("you set this scheme in motion"),
    NON_ONGOING_MOTION("you set a non-ongoing scheme in motion"),
    COMPLETE("this non-ongoing scheme returns to the bottom of the scheme deck"),
    ABANDON("you abandon this scheme"),
}

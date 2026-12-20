package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Hivestone
 * {2}
 * Artifact
 * Creatures you control are Slivers in addition to their other creature types.
 */
val Hivestone = card("Hivestone") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Creatures you control are Slivers in addition to their other creature types."

    staticAbility {
        ability = GrantSubtype(Subtype.SLIVER.value, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "256"
        artist = "Dave Allsop"
        flavorText = "Rath's evincars used hivestones to control the slivers, but the overlay put their power " +
            "into unwitting hands. Now the stones make not masters, but slaves."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/685fc2f8-4cad-46a1-b9d7-d94c13990994.jpg?1783943198"
        ruling(
            "2021-03-19",
            "Hivestone doesn't affect creature spells or creature cards anywhere other than the battlefield."
        )
        ruling(
            "2021-03-19",
            "Slivers are unaffected by Hivestone; a creature can't have the same creature type twice."
        )
    }
}

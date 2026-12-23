package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Maro = card("Maro") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    oracleText = "Maro's power and toughness are each equal to the number of cards in your hand."

    dynamicStats(DynamicAmounts.cardsInYourHand())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "228"
        artist = "Stuart Griffin"
        flavorText = "No two see the same Maro."
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcfec2de-cff3-4015-9a43-a58be525a2da.jpg?1783947064"
        ruling("2004-10-04", "Creatures are only put into a graveyard for having 0 toughness when state-based actions are checked. If Maro’s toughness goes to 0 during the announcement or resolution of a spell or ability and then goes back up above 0 before the end of that announcement or resolution, it won’t be put into your graveyard when state-based actions are checked.")
    }
}

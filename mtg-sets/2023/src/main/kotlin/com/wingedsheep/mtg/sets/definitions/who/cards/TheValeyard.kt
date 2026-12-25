package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TheValeyard = card("The Valeyard") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Time Lord Noble"
    power = 4
    toughness = 5
    oracleText = "If an opponent would face a villainous choice, they face that choice an additional time. (They " +
        "can make the same or different choices.)\n" +
        "While voting, you may vote an additional time."

    flags(AbilityFlag.ADDITIONAL_VILLAINOUS_CHOICE, AbilityFlag.MAY_VOTE_AGAIN)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "165"
        artist = "Tyukina Tatiana"
        flavorText = "\"The most damning is still to come. And when I have finished, this court will demand your life!\""
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d63218a4-afaf-4ad8-9ca4-4f9af87877b9.jpg?1783914619"
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
    }
}

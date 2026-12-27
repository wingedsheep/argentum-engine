package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BragosRepresentative = card("Brago's Representative") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 4
    oracleText = "While voting, you get an additional vote. (The votes can be for different choices or for the same choice.)"

    flags(AbilityFlag.ADDITIONAL_VOTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "14"
        artist = "Anthony Palumbo"
        flavorText = "On Fiora, no matter is settled until King Brago offers an opinion."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfa2b59c-eaeb-4946-80e0-f937a206aa0c.jpg?1783939378"
        ruling("2014-05-29", "You make all your votes at the same time. Players who vote after you will know all of your votes when making their own.")
        ruling("2014-05-29", "The ability is cumulative. For example, if you control two Brago’s Representatives, you’ll vote three times per vote.")
        ruling("2014-05-29", "The ability only affects spells and abilities that use the word “vote.” Other cards that involve choices, such as Archangel of Strife, are unaffected.")
    }
}

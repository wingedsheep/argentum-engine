package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BallotBroker = card("Ballot Broker") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Advisor"
    power = 2
    toughness = 3
    oracleText = "While voting, you may vote an additional time. (The votes can be for different choices or for the same choice.)"

    flags(AbilityFlag.MAY_VOTE_AGAIN)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Magali Villeneuve"
        flavorText = "\"Merchants and politicians differ only in name.\"\n—Queen Marchesa"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/591e124d-3317-455e-9189-5d76089c1c03.jpg?1783937366"
        ruling("2016-08-23", "You must make your initial vote, even if you decline to vote an additional time.")
        ruling("2016-08-23", "Ballot Broker’s ability is cumulative. If you control two of them, you can vote up to three times.")
        ruling("2016-08-23", "You make all your votes at the same time. Players who vote after you will know all of your votes when making their own.")
        ruling("2016-08-23", "The ability only affects spells and abilities that use the word “vote.” Other cards that involve choices, such as Archangel of Strife, are unaffected.")
    }
}

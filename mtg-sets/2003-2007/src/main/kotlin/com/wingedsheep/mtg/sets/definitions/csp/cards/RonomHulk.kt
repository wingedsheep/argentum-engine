package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val RonomHulk = card("Ronom Hulk") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 6
    oracleText = "Protection from snow\n" +
        "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    keywordAbility(KeywordAbility.protectionFromSupertype("Snow"))
    cumulativeUpkeep(ManaCost.parse("{1}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "119"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5b4b14c-e6fa-4cd2-9be7-fa2a2df05de1.jpg?1783943326"
        ruling("2006-07-15", "Ronom Hulk can’t be targeted by snow spells (though there are no snow instants or sorceries) or abilities of snow sources, it can’t be enchanted by snow Auras, it can’t be equipped by snow Equipment (though there are none), it can’t be blocked by snow creatures, and all damage that would be dealt to it by snow sources is prevented.")
    }
}

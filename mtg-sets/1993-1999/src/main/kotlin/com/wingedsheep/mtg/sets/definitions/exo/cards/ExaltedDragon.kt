package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ExaltedDragon = card("Exalted Dragon") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "This creature can't attack unless you sacrifice a land. (This cost is paid as attackers are " +
        "declared.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantAttackUnlessPermanentCost(GameObjectFilter.Land)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Matthew D. Wilson"
        flavorText = "If dragons excel at anything more than vanity, it is greed."
        imageUri = "https://cards.scryfall.io/normal/front/7/5/7537bab3-4bac-4b83-9ad3-dfcb4ff19d6d.jpg?1783946531"
        ruling("2004-10-04", "You have to sacrifice a land at the time you declare this creature as an attacker if you want it to attack. This is additive with any other attack costs.")
    }
}

package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ZardaThePowerPrincess = card("Zarda, the Power Princess") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Other Heroes you control have exalted. (Whenever a creature you control attacks alone, it gets " +
        "+1/+1 until end of turn for each instance of exalted among permanents you control.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantKeyword(Keyword.EXALTED, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Hero"), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "615"
        artist = "Darius Zablockis"
        flavorText = "\"We Utopians don't just dream of a better world, we make the world better.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f99b7504-a743-4923-becf-37b5759487b8.jpg?1783903079"
    }
}

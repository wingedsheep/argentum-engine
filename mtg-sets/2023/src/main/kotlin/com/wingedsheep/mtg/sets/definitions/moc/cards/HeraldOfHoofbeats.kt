package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val HeraldOfHoofbeats = card("Herald of Hoofbeats") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 3
    oracleText = "Horsemanship (This creature can't be blocked except by creatures with horsemanship.)\n" +
        "Other Knights you control have horsemanship."

    keywords(Keyword.HORSEMANSHIP)

    staticAbility {
        ability = GrantKeyword(Keyword.HORSEMANSHIP, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Knight"), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Randy Vargas"
        flavorText = "Most dismissed her love of horses as a passing childhood fancy. Years later it saved their lives."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7beebc99-b027-49e2-95ad-e51ce302457f.jpg?1783917288"
    }
}

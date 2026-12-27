package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AangAirNomad = card("Aang, Air Nomad") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Avatar Ally"
    power = 5
    toughness = 4
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "Other creatures you control have vigilance."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter(GameObjectFilter.Creature.youControl(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "210"
        artist = "Jinho Bae"
        flavorText = "Monk Gyatso taught Aang many things, most importantly to live with joy."
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f369827d-e4cd-4bc7-8c5e-72882eff0908.jpg?1783904788"
    }
}

package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GnatAlleyCreeper = card("Gnat Alley Creeper") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Rogue"
    power = 3
    toughness = 1
    oracleText = "This creature can't be blocked by creatures with flying."

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Pete Venters"
        flavorText = "Despite its diminutive name, Gnat Alley is the longest street in Ravnica. Mile after twisting mile, it threads its way among the broader, safer thoroughfares like a parasite."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0ccf9c8b-8a03-4ef8-8267-af57ac35fe02.jpg?1783943420"
        ruling("2007-05-01", "Creatures with the Reach ability (such as Giant Spider) can block this because they don’t actually have Flying.")
    }
}

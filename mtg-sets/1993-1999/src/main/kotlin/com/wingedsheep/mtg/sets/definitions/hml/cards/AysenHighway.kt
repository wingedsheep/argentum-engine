package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AysenHighway = card("Aysen Highway") {
    manaCost = "{3}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "White creatures have plainswalk. (They can't be blocked as long as defending player controls a " +
        "Plains.)"

    staticAbility {
        ability = GrantKeyword(Keyword.PLAINSWALK, GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "NéNé Thomas"
        flavorText = "\"Tread the roads of righteousness, Murat, lest you lose your way and be consumed.\"\n—Baris, Serra Inquisitor"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adfa87eb-9a11-459c-bff8-87bb09b61b87.jpg?1783947304"
    }
}

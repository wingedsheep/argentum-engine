package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MagnigothTreefolk = card("Magnigoth Treefolk") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 2
    toughness = 6
    oracleText = "Domain — For each basic land type among lands you control, this creature has landwalk of that " +
        "type. (It can't be blocked as long as defending player controls a land of that type.)"

    listOf(
        "Plains" to Keyword.PLAINSWALK,
        "Island" to Keyword.ISLANDWALK,
        "Swamp" to Keyword.SWAMPWALK,
        "Mountain" to Keyword.MOUNTAINWALK,
        "Forest" to Keyword.FORESTWALK
    ).forEach { (landType, walk) ->
        staticAbility {
            ability = ConditionalStaticAbility(
                ability = GrantKeyword(walk, GroupFilter.source(), fixedWord = true),
                condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype(landType, fixedWord = true))
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Peter Bollinger"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90c2869b-43cf-4d5e-8a54-9ae200f5bff9.jpg?1783945612"
        ruling("2021-06-18", "Domain abilities count the number of basic land types among lands you control, not how many lands you control or how many of any type.")
        ruling("2021-06-18", "The basic land types are Plains, Island, Swamp, Mountain, and Forest. Land types other than basic land types (such as Desert) don't contribute to domain abilities.")
    }
}

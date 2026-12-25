package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

val Helbrute = card("Helbrute") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Artifact Creature — Astartes Dreadnought"
    power = 5
    toughness = 4
    oracleText = "Haste\n" +
        "Sarcophagus — You may cast this card from your graveyard by exiling another creature card from " +
        "your graveyard in addition to paying its other costs."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.ExileOtherCards(1, GameObjectFilter.Creature)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Anton Solovianchyk"
        flavorText = "\"No. No! Not the sarcophagus . . . Khorne damn you, you disloyal curs. JUST KILL ME!\"\n—Kalos the Ravager"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27cc91c9-39dc-455c-aed0-6334bb6e1270.jpg?1783920848"
        ruling("2022-10-07", "You still need to follow all normal timing restrictions when casting Helbrute from your graveyard using the permission granted by its last ability. Usually, this means you may only cast it during one of your own main phases while the stack is empty.")
    }
}

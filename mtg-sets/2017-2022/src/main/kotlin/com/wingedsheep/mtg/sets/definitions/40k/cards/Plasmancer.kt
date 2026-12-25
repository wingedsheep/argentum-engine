package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val Plasmancer = card("Plasmancer") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron Wizard"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Dynastic Advisor — When this creature enters, search your library for a basic Swamp card, reveal " +
        "it, put it into your hand, then shuffle."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand.withSubtype("Swamp"),
            destination = SearchDestination.HAND
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Bartek Fedyczak"
        flavorText = "Masters of dimensional dissonance, singularity manipulation, and countless other technologies, plasmancers are terrifying to behold."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8deb5d3a-0762-4c4f-afef-fd86728914b4.jpg?1783920916"
    }
}

package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Frontier Guide
 * {1}{G}
 * Creature — Elf Scout
 * 1/1
 *
 * {3}{G}, {T}: Search your library for a basic land card, put it onto the battlefield tapped, then shuffle.
 */
val FrontierGuide = card("Frontier Guide") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Scout"
    power = 1
    toughness = 1
    oracleText = "{3}{G}, {T}: Search your library for a basic land card, put it onto the battlefield tapped, then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{G}"), Costs.Tap)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "161"
        artist = "Wayne Reynolds"
        flavorText = "\"The elders say Zendikar has no safe, peaceful places. How would they know? They've never looked.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b99a418a-2386-49b9-b48d-67a52448e65c.jpg?1783942136"
    }
}

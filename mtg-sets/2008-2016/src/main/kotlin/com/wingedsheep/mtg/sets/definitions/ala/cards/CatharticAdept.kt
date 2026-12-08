package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Cathartic Adept
 * {U}
 * Creature — Human Wizard
 * 1/1
 * {T}: Target player mills a card.
 */
val CatharticAdept = card("Cathartic Adept") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}: Target player mills a card."

    activatedAbility {
        cost = Costs.Tap
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(1, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "34"
        artist = "Carl Critchlow"
        flavorText = "\"Forget. Only then will there be space for hope between the pain and fear.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e63626d-f55c-4155-9712-511f591c0614.jpg?1783942576"
    }
}

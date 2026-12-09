package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Swirling Spriggan
 * {2}{G}{G}
 * Creature — Goblin Shaman
 * 3/3
 * {G/U}{G/U}: Target creature you control becomes the color or colors of your choice until end of turn.
 */
val SwirlingSpriggan = card("Swirling Spriggan") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "GU"
    typeLine = "Creature — Goblin Shaman"
    power = 3
    toughness = 3
    oracleText = "{G/U}{G/U}: Target creature you control becomes the color or colors of your choice until end of turn."

    activatedAbility {
        cost = Costs.Mana("{G/U}{G/U}")
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseColorsThen(Effects.ChangeColorToChosen(creature))
        description = "{G/U}{G/U}: Target creature you control becomes the color or colors of your choice until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Thomas M. Baxa"
        flavorText = "After its encounter with the spriggan, the patrol was red with anger, green with envy, white with fear, and painfully black and blue."
        imageUri = "https://cards.scryfall.io/normal/front/3/0/303d057c-c51c-46bb-b8fe-aabe7f3b07b6.jpg?1783942678"
        ruling("2008-08-01", "You can choose any color or combination of colors. You can't choose colorless.")
    }
}

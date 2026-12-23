package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val SeasonedTactician = card("Seasoned Tactician") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 3
    oracleText = "{3}, Exile the top four cards of your library: The next time a source of your choice would deal " +
        "damage to you this turn, prevent that damage."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.ExileTopOfLibrary(4))
        effect = Effects.PreventDamage(sources = PreventionSourceFilter.Chosen(), nextInstanceOnly = true)
        description = "{3}, Exile the top four cards of your library: The next time a source of your " +
            "choice would deal damage to you this turn, prevent that damage."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Dan Frazier"
        flavorText = "\"The benefits of peace far outweigh the pride of Generals.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8be4b6b-23a2-42d2-911d-fa14f7f5a95b.jpg?1783947199"
    }
}

package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GovernTheGuildless = card("Govern the Guildless") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Gain control of target monocolored creature.\n" +
        "Forecast — {1}{U}, Reveal this card from your hand: Target creature becomes the color or colors of " +
        "your choice until end of turn. (Activate only during your upkeep and only once each turn.)"

    spell {
        effect = Effects.GainControl(target(TargetFilter.Creature.monocolored()))
    }

    forecast("{1}{U}") {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ChooseColorsThen(Effects.ChangeColorToChosen(creature))
        description = "Forecast — {1}{U}, Reveal this card from your hand: Target creature becomes the color or " +
            "colors of your choice until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23106341-9200-4eee-93d0-d6173b0b39c4.jpg?1783943438"
    }
}

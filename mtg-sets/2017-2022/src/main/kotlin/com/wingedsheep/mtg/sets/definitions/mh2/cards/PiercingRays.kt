package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PiercingRays = card("Piercing Rays") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile target tapped creature.\n" +
        "Forecast — {2}{W}, Reveal this card from your hand: Tap target untapped creature. (Activate this ability only during your upkeep and only once each turn.)"

    spell {
        val x = target(TargetFilter.TappedCreature)
        effect = Effects.Exile(x)
    }

    forecast("{2}{W}") {
        effect = Effects.Tap(target(TargetFilter.UntappedCreature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Bryan Sola"
        flavorText = "The forecast calls for pain."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eaeb9fd0-c46a-4246-838f-a5b7a8ea8eef.jpg?1783926888"
    }
}

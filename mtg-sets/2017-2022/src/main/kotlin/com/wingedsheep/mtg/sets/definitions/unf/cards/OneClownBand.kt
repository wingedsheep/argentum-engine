package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OneClownBand = card("One-Clown Band") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Clown Robot Bard"
    power = 1
    toughness = 3
    oracleText = "{2}{R}: Target Robot gets +2/+0 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{2}{R}")
        val robot = target(TargetFilter.Permanent.withSubtype("Robot"))
        effect = Effects.ModifyStats(2, 0, robot)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Ralph Horsley"
        flavorText = "Programmed to play more than seventy instruments and only one song."
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b96e3f29-bb0d-49d0-9649-19c3c9b9f40d.jpg?1783920563"
    }
}

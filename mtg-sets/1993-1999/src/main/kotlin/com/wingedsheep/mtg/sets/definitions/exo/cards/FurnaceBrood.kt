package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FurnaceBrood = card("Furnace Brood") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 3
    oracleText = "{R}: Target creature can't be regenerated this turn."

    activatedAbility {
        cost = Costs.Mana("{R}")
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBeRegenerated(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Jeff Miracola"
        flavorText = "Furnace air crackles with magmatic cackles."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a79c6d9-96f1-434a-89b8-d773aa77ac5e.jpg?1783946512"
    }
}

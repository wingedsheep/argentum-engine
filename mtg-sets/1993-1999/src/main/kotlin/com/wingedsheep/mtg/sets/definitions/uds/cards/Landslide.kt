package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Landslide = card("Landslide") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Sacrifice any number of Mountains. Landslide deals that much damage to target player or " +
        "planeswalker."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.SacrificeAnyNumber(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN)) then
            Effects.DealDamage(DynamicAmounts.permanentsSacrificedThisWay(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Jeff Laubenstein"
        flavorText = "Sometimes the mountain takes.\n—Keldon saying"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0ddc0dc-8783-4659-bbbd-db6698843b47.jpg?1783946066"
        ruling("2004-10-04", "You can sacrifice zero mountains to deal zero damage.")
        ruling("2004-10-04", "You sacrifice the mountains during resolution.")
    }
}

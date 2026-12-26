package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FanaticalDevotion = card("Fanatical Devotion") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Sacrifice a creature: Regenerate target creature."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature)
        val t = target(TargetFilter.Creature)
        effect = Effects.Regenerate(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Massimiliano Frezzato"
        flavorText = "The Oracle told Eladamri he would save his people by abandoning them. His followers adopted that ideal."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be0ed1fb-d380-4e3e-a43f-c39660a996e9.jpg?1783945844"
    }
}

package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TelJiladLifebreather = card("Tel-Jilad Lifebreather") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Troll Shaman"
    power = 3
    toughness = 2
    oracleText = "{G}, {T}, Sacrifice a Forest: Regenerate target creature."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{G}"),
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Land.withSubtype(Subtype.FOREST))
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.Regenerate(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Jim Nelson"
        flavorText = "\"The Tangle loans you life. Spend it well.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee58a5ef-68ec-48cf-bb7e-73bcbe86cc3c.jpg?1783944388"
    }
}

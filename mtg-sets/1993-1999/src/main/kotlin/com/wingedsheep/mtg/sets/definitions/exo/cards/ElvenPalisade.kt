package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ElvenPalisade = card("Elven Palisade") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Sacrifice a Forest: Target attacking creature gets -3/-0 until end of turn."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Land.withSubtype("Forest"))
        val t = target(TargetFilter.Creature.attacking())
        effect = Effects.ModifyStats(-3, 0, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Mark Zug"
        flavorText = "\"Volrath is not the only one who can shape this world to serve him.\"\n—Eladamri, Lord of Leaves"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b990ffe5-fd2a-4646-bac3-8e52cdc328aa.jpg?1783946506"
    }
}

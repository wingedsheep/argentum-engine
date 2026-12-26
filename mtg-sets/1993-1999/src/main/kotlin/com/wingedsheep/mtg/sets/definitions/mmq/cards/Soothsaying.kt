package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Soothsaying = card("Soothsaying") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{3}{U}{U}: Shuffle your library.\n" +
        "{X}: Look at the top X cards of your library, then put them back in any order."

    activatedAbility {
        cost = Costs.Mana("{3}{U}{U}")
        effect = Effects.ShuffleLibrary()
    }

    activatedAbility {
        cost = Costs.Mana("{X}")
        effect = Patterns.Library.lookAtTopAndReorder(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Pat Lewis"
        flavorText = "The vizier's wisdom proved invaluable in untangling the Mercadian knot of lies."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/def384ff-1b6f-4c4f-8151-3c72c29b63ce.jpg?1783945960"
    }
}

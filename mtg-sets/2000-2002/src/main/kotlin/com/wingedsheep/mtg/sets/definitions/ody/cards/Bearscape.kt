package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Bearscape = card("Bearscape") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{1}{G}, Exile two cards from your graveyard: Create a 2/2 green Bear creature token."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.ExileFromGraveyard(2))
        effect = Effects.CreateToken(power = 2, toughness = 2, colors = setOf(Color.GREEN), creatureTypes = setOf("Bear"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "229"
        artist = "Heather Hudson"
        flavorText = "\"Nature is the endless dance between life and death.\"\n—Seton, centaur druid"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/3284b61a-bd95-4846-ad3f-903cd1158867.jpg?1783945221"
    }
}

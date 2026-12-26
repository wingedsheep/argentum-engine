package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Excavation = card("Excavation") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{1}, Sacrifice a land: Draw a card. Any player may activate this ability."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Land))
        effect = Effects.DrawCards(1)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Terese Nielsen"
        flavorText = "\"There are secrets out there begging to be rediscovered. We just need to look in the right places.\"\n—Teferi, planeswalker"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a4b87ff-42a9-4ea0-a79e-1208ca35ffb2.jpg?1783945791"
    }
}

package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary

val IntoThePit = card("Into the Pit") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "You may look at the top card of your library any time.\n" +
        "You may cast spells from the top of your library by sacrificing a nonland permanent in addition " +
        "to paying their other costs."

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    staticAbility {
        ability = CastSpellTypesFromTopOfLibrary(
            filter = GameObjectFilter.Any,
            additionalCost = Costs.additional.SacrificePermanent(filter = GameObjectFilter.NonlandPermanent)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Greg Staples"
        flavorText = "Duskmourn never yields its secrets without exacting a brutal price."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf2fe1f5-0df5-4126-b760-8f3fef9c2ccc.jpg?1783909658"
        ruling("2024-09-20", "While you control Into the Pit, you can look at the top card of your library whenever you want (with one restriction; see below), even if you don't have priority. This action doesn't use the stack. Knowing what that card is becomes part of the information you have access to, just like you can look at the cards in your hand.")
        ruling("2024-09-20", "While you control Into the Pit, if the top card of your library has disguise or morph, you may cast it face down from the top of your library by paying {3} and sacrificing a nonland permanent.")
        ruling("2024-09-20", "You pay all costs and follow all timing rules for spells cast from the top of your library this way.")
        ruling("2024-09-20", "If the top card of your library changes while you're casting a spell, playing a land, activating an ability, or taking a special action, you can't look at the new top card until you finish doing so. This means that if you cast a spell from the top of your library, you can't look at the next one until you're done paying for that spell.")
    }
}

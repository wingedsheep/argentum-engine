package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DreamHalls = card("Dream Halls") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Rather than pay the mana cost for a spell, its controller may discard a card that shares a color " +
        "with that spell."

    staticAbility {
        ability = GrantAlternativeCastingCost(
            cost = "{0}",
            additionalCosts = listOf(Costs.additional.DiscardCards(
                filter = GameObjectFilter.Any.sharingColorWith(EffectTarget.Self)
            )),
            controllerOnly = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Matthew D. Wilson"
        flavorText = "Within without."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff4a22d9-007b-4eb7-af9e-b5c2cae36238.jpg?1783946570"
        ruling("2004-10-04", "This only replaces the mana cost (the mana in the upper right hand corner of the card). It will not pay additional costs from the card text (such as Buyback) or from other effects. It does not prevent you from paying those additional costs if you want or need to.")
    }
}

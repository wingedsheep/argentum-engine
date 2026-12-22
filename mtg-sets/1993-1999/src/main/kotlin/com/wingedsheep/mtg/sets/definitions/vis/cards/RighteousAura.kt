package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val RighteousAura = card("Righteous Aura") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{W}, Pay 2 life: The next time a source of your choice would deal damage to you this turn, " +
        "prevent that damage."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.PayLife(2))
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(),
            nextInstanceOnly = true
        )
        description = "{W}, Pay 2 life: Prevent the next damage to you this turn from a source of your choice."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Jeff Miracola"
        flavorText = "\"Good is not a 'thing.' You can neither touch nor own it. No, Good is a vision we all share and strive to make real.\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fed82843-2853-42d3-bcf6-b831032b7a69.jpg?1783947004"
    }
}

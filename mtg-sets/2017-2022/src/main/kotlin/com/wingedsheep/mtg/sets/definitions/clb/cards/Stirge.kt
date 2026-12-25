package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Stirge = card("Stirge") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect Bat"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "This creature can't block.\n" +
        "Blood Drain — {1}{B}, Pay 1 life, Sacrifice this creature: Draw a card."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantBlock(GroupFilter.source())
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.PayLife(1), Costs.SacrificeSelf)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "150"
        artist = "Jamroz Gary"
        flavorText = "\"I will never complain about mosquitos again.\"\n—Imoen"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b1d59fb-c3ff-4995-a695-51f2a4dae404.jpg?1783922751"
    }
}

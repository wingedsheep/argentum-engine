package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SeleniaDarkAngel = card("Selenia, Dark Angel") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Phyrexian Angel"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Pay 2 life: Return Selenia to its owner's hand."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.PayLife(2)
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "270"
        artist = "Matthew D. Wilson"
        flavorText = "\"I am light. I am dark. I must give my life to serve; not even death can release me.\"\n—Selenia, dark angel"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c1624f7-8275-46d3-ab7e-7b162e27593f.jpg?1783946609"
    }
}

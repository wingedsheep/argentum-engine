package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FurnaceSpirit = card("Furnace Spirit") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Haste\n" +
        "{R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Jeff Miracola"
        flavorText = "If it can survive the Furnace, you don't want it near you."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6a79dc7-ce46-41f7-9375-8d12afe6355a.jpg?1783946555"
    }
}

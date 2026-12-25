package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.Gate

val HeapGate = card("Heap Gate") {
    colorIdentity = ""
    typeLine = "Land — Gate"
    oracleText = "{T}: Add {C}.\n" +
        "{1}, {T}: Add one mana of any color.\n" +
        "{1}, {T}, Tap an untapped Gate you control: Create a Treasure token. (It's an artifact with \"{T}, " +
        "Sacrifice this token: Add one mana of any color.\")"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.TapPermanents(1, GameObjectFilter.Land.withSubtype("Gate")))
        effect = Effects.CreateTreasure()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "354"
        artist = "Andreas Rocha"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68489d65-1978-48b1-a903-2ef38c583239.jpg?1783922657"
    }
}

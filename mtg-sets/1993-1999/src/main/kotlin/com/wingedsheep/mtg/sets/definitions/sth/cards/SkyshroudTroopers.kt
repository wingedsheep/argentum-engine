package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val SkyshroudTroopers = card("Skyshroud Troopers") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid Warrior"
    power = 3
    toughness = 3
    oracleText = "{T}: Add {G}."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "DiTerlizzi"
        flavorText = "\"We were not made for war. Like flowstone, Volrath shaped us to it.\"\n—Eladamri, Lord of Leaves"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5197937-023c-412c-bf2c-b8e811ca04e1.jpg?1783946549"
    }
}

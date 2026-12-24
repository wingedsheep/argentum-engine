package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.LandControllerScope

val QuirionExplorer = card("Quirion Explorer") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid Scout"
    power = 1
    toughness = 1
    oracleText = "{T}: Add one mana of any color that a land an opponent controls could produce."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.OPPONENTS)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Ron Spears"
        flavorText = "Fight with a friend at your back, steel in your hands, and magic in your veins.\n—Quirion creed"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/141a031d-f899-497b-adf7-4af142078085.jpg?1783945610"
        ruling("2008-08-01", "If the opponent only has lands that produce colorless or no mana, this card’s ability can still be activated; it just won’t produce any mana.")
    }
}

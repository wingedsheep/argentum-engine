package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OminousCemetery = card("Ominous Cemetery") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{5}, {T}, Exile this land: Target creature's owner shuffles it into their library."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap, Costs.ExileSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.ShuffleIntoLibrary(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "189"
        artist = "Anato Finnstark"
        flavorText = "\"They are fast. Faster than you can believe. Don't turn your back, don't look away, and don't blink.\"\n—The Tenth Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e843c57-fae3-4127-94e7-cad8c8bb9486.jpg?1783914610"
    }
}

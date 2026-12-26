package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val YavimayaHollow = card("Yavimaya Hollow") {
    colorIdentity = "G"
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {C}.\n" +
        "{G}, {T}: Regenerate target creature."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Regenerate(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Douglas Shuler"
        flavorText = "For all its traps and defenses, Yavimaya has its havens, too."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47dd5c4b-5972-43e1-ae2a-ebf275006458.jpg?1783946053"
    }
}

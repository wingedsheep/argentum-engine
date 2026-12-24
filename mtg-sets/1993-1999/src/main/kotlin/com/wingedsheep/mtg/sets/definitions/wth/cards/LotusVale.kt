package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersOnlyIfPaid
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val LotusVale = card("Lotus Vale") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "If this land would enter, sacrifice two untapped lands instead. If you do, put this land onto the " +
        "battlefield. If you don't, put it into its owner's graveyard.\n" +
        "{T}: Add three mana of any one color."

    replacementEffect(EntersOnlyIfPaid(
        cost = Costs.pay.Sacrifice(GameObjectFilter.Land.untapped(), count = 2),
        paymentOptional = false
    ))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(3)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "165"
        artist = "John Avon"
        flavorText = "At what price beauty?"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e5cd12a-2a07-44a8-8eac-de00d26fe9e3.jpg?1783946708"
        ruling("2008-04-01", "If you don't sacrifice the lands, Lotus Vale never enters — it goes directly to your graveyard.")
    }
}

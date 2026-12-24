package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersOnlyIfPaid
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val ScorchedRuins = card("Scorched Ruins") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "If this land would enter, sacrifice two untapped lands instead. If you do, put this land onto the " +
        "battlefield. If you don't, put it into its owner's graveyard.\n" +
        "{T}: Add {C}{C}{C}{C}."

    replacementEffect(EntersOnlyIfPaid(
        cost = Costs.pay.Sacrifice(GameObjectFilter.Land.untapped(), count = 2),
        paymentOptional = false
    ))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(4)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75a4e843-937c-47fb-8768-0f42c5cb4e4f.jpg?1783946708"
        ruling("2008-04-01", "If you don't sacrifice the lands, Scorched Ruins never enters — it goes directly to your graveyard.")
    }
}

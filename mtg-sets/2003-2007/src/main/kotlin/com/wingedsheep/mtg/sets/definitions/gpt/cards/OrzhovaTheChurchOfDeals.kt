package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val OrzhovaTheChurchOfDeals = card("Orzhova, the Church of Deals") {
    colorIdentity = "WB"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{3}{W}{B}, {T}: Target player loses 1 life and you gain 1 life."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{W}{B}"), Costs.Tap)
        val player = target(Targets.Player)
        effect = Effects.LoseLife(1, player) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "162"
        artist = "Martina Pilcerova"
        flavorText = "Unlike most churches, at Orzhova it's best to pray before you arrive."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/9015cc09-56c9-4d8f-b241-a0cfaec7e1f1.jpg"
    }
}

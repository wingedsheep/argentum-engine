package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val VolrathSGardens = card("Volrath's Gardens") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{2}, Tap an untapped creature you control: You gain 2 life. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.TapPermanents(1))
        effect = Effects.GainLife(2)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Rob Alexander"
        flavorText = "\"Watch yourself,\" warned Starke. \"These plants aren't nice when they're hungry.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d74f7d8-10eb-4082-9b07-41de13359b8c.jpg?1783946546"
    }
}

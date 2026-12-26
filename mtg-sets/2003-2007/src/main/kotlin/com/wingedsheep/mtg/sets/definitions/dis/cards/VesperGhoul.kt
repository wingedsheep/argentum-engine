package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val VesperGhoul = card("Vesper Ghoul") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Druid"
    power = 1
    toughness = 1
    oracleText = "{T}, Pay 1 life: Add one mana of any color."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Thomas M. Baxa"
        flavorText = "\"Nature's exceptions remind us not to think in absolutes. Just as the orchid blossoms on blackened stone, so does the gift of mana occasionally manifest in the undead.\"\n—Bougrat, druid of the Cult of Yore"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/669efa40-be9a-4475-9bcb-3325518403b5.jpg?1783943424"
    }
}

package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Wooded Bastion
 * Land
 * {T}: Add {C}.
 * {G/W}, {T}: Add {G}{G}, {G}{W}, or {W}{W}.
 */
val WoodedBastion = card("Wooded Bastion") {
    manaCost = ""
    colorIdentity = "GW"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n{G/W}, {T}: Add {G}{G}, {G}{W}, or {W}{W}."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G/W}"), Costs.Tap)
        effect = Effects.AddMana(Color.GREEN, 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G/W}"), Costs.Tap)
        effect = Effects.AddMana(Color.GREEN) then Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G/W}"), Costs.Tap)
        effect = Effects.AddMana(Color.WHITE, 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "281"
        artist = "Christopher Moeller"
        flavorText = "The elves of Wilt-Leaf Wood continually expand the palisade surrounding the sanctuary. They hope to one day enclose the entire forest within its walls."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e088fe6-e47a-4e27-b07e-ec35db045359.jpg"
    }
}

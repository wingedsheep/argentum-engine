package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val KoskunKeep = card("Koskun Keep") {
    colorIdentity = "BRG"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}, {T}: Add {R}.\n" +
        "{2}, {T}: Add {B} or {G}."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.AddManaOfChoice(ManaColorSet.Specific(setOf(Color.BLACK, Color.GREEN)))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Pat Lewis"
        flavorText = "Treachery and anarchy make poor partners."
        imageUri = "https://cards.scryfall.io/normal/front/3/9/395fe900-ed19-438e-a658-ed7cf85818e5.jpg?1783947273"
    }
}

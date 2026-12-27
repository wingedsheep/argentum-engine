package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GemstoneArray = card("Gemstone Array") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}: Put a charge counter on this artifact.\n" +
        "Remove a charge counter from this artifact: Add one mana of any color."

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE, 1)
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Ittoku"
        flavorText = "Outside, it reflects the suns' light. Inside, it harvests the suns' power."
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19ef37a3-4538-47b2-8f88-3fa0a4e32329.jpg?1783944380"
    }
}

package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FleetCaptainChristopherPike = card("Fleet Captain Christopher Pike") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Officer"
    power = 0
    toughness = 6
    oracleText = "Yes — {1}, {T}: Untap two other target creatures.\n" +
        "No — {2}, {T}: Tap two other target creatures."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.ForEachTargetOf(targets(TargetFilter.Creature.other(), count = 2, minCount = 2),
            Effects.Untap(EffectTarget.IterationEntity))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.ForEachTargetOf(targets(TargetFilter.Creature.other(), count = 2, minCount = 2),
            Effects.Tap(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Romana Kendelic"
        flavorText = "A massive dose of radiation locked Pike inside his own body, sealing his tactical genius behind Starfleet's meager assistive technology."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/5991e424-e91f-4b6d-b6bb-17dbc1cec67e.jpg?1793281193"
        ruling("2026-10-07", "Although you must choose two target creatures for either ability, those targets can be tapped or untapped.")
    }
}

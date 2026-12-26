package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeepwoodElder = card("Deepwood Elder") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad Spellshaper"
    power = 2
    toughness = 2
    oracleText = "{X}{G}{G}, {T}, Discard a card: X target lands become Forests until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{G}{G}"), Costs.Tap, Costs.DiscardCard)
        val lands = targets(TargetFilter.Land, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTargetOf(lands, Effects.SetLandType("Forest", EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "240"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "They'd guarded the Henge so long that they were as attuned to the powerstones as they were to the trees."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2a1ed74-027e-4c8e-ac7e-e58c5fccff14.jpg?1783945927"
    }
}

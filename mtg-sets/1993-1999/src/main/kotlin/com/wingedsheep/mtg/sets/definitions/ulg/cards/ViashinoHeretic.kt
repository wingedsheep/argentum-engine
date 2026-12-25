package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ViashinoHeretic = card("Viashino Heretic") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 1
    toughness = 3
    oracleText = "{1}{R}, {T}: Destroy target artifact. This creature deals damage to that artifact's controller " +
        "equal to the artifact's mana value."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t) then
            Effects.DealDamage(DynamicAmounts.manaValueOf(t), EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "95"
        artist = "Douglas Shuler"
        flavorText = "\"The past is buried for good reason.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/4/143e435e-e3a1-45b0-81c3-bd47916df8ac.jpg?1783946232"
    }
}

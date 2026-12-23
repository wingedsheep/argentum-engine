package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RecklessEmbermage = card("Reckless Embermage") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "{1}{R}: This creature deals 1 damage to any target and 1 damage to itself."

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(1, recipient) then Effects.DealDamage(1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "189"
        artist = "Tom Kyffin"
        flavorText = "Many mages have been consumed by their work."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e41febe-6fad-451e-afe8-20d3ca3c88a4.jpg?1783947074"
    }
}

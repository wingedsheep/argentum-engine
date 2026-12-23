package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RevekaWizardSavant = card("Reveka, Wizard Savant") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Dwarf Wizard"
    power = 0
    toughness = 1
    oracleText = "{T}: Reveka deals 2 damage to any target and doesn't untap during your next untap step."

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t) then Effects.SkipUntap(
            EffectTarget.Controller,
            GameObjectFilter.Any.sourceItself(),
            lockedAtResolution = true
        )
        description = "{T}: Reveka deals 2 damage to any target and doesn't untap during your next untap step."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Susan Van Camp"
        flavorText = "\"It's nice to see a sister Dwarf in a position of such power, but why'd it have to be one of those seafaring muleheads?\"\n—Halina, Dwarven Trader"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a952236e-3085-4e6e-8639-355976b7c8f5.jpg?1783947294"
        ruling("2009-10-01", "Reveka's effect causes it not to untap during _your_ next untap step. If another player gains control of it, it will untap during that player's next untap step.")
    }
}

package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AbyssalHunter = card("Abyssal Hunter") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 1
    toughness = 1
    oracleText = "{B}, {T}: Tap target creature. This creature deals damage equal to its power to that creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t) then Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.Self), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Steve Luke"
        flavorText = "Some smiles show cheer; some merely show teeth."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08798c53-46f3-4a51-9284-491730605b2b.jpg?1783947100"
        ruling("2004-10-04", "The ability can target an already tapped creature.")
    }
}

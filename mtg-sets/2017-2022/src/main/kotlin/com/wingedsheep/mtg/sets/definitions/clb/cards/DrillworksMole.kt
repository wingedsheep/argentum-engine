package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DrillworksMole = card("Drillworks Mole") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Mole"
    power = 1
    toughness = 1
    oracleText = "{2}, {T}: Put a +1/+1 counter on this creature and a +1/+1 counter on up to one target commander " +
        "creature you control."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Creature.commander().youControl()), optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "311"
        artist = "José Parodi"
        flavorText = "The Flaming Fist soldiers prepared to face a bulette, or worse, but the cause of the rumblings turned out to be much more benign and bizarre."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/9803002e-08f8-4533-b645-7e54d18bbc54.jpg?1783922678"
        ruling("2022-06-10", "If you target a commander creature with Drillworks Mole's activated ability and that creature is no longer a legal target as the ability resolves, you will not put a +1/+1 counter on Drillworks Mole. Conversely, if the target is still legal, you will put a counter on the commander creature you control, even if Drillworks Mole is no longer on the battlefield as the ability resolves.")
    }
}

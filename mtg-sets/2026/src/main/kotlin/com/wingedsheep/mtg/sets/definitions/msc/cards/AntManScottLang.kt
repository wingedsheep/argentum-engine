package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AntManScottLang = card("Ant-Man, Scott Lang") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Hero"
    power = 2
    toughness = 2
    oracleText = "{4}: Put a +1/+1 counter on Ant-Man."

    activatedAbility {
        cost = Costs.Mana("{4}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "834"
        artist = "Michael MacRae"
        flavorText = "\"Most times, they don't look down until it's too late.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c468103-dc1c-4798-bd13-8661ff53f7c4.jpg?1783902999"
    }
}

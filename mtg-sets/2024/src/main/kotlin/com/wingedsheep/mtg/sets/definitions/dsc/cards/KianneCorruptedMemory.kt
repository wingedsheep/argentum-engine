package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KianneCorruptedMemory = card("Kianne, Corrupted Memory") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Illusion"
    power = 2
    toughness = 2
    oracleText = "As long as Kianne's power is even, you may cast noncreature spells as though they had flash.\n" +
        "As long as Kianne's power is odd, you may cast creature spells as though they had flash.\n" +
        "Whenever you draw a card, put a +1/+1 counter on Kianne."

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Noncreature, controllerOnly = true)
        condition = Conditions.AmountIsEven(DynamicAmounts.sourcePower())
    }

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Creature, controllerOnly = true)
        condition = Conditions.AmountIsOdd(DynamicAmounts.sourcePower())
    }

    triggeredAbility {
        trigger = Triggers.you.draws()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d970c966-9a89-4c4c-ac73-8cf8fffe7721.jpg?1783909664"
    }
}

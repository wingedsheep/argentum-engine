package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnlessCoAttacker
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PipsqueakRebelStrongarm = card("Pipsqueak, Rebel Strongarm") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Rebel Ally"
    power = 4
    toughness = 4
    oracleText = "Pipsqueak can't attack alone unless he has a +1/+1 counter on him."

    staticAbility {
        ability = CantAttackUnlessCoAttacker(GameObjectFilter.Creature)
        condition = Conditions.Not(Conditions.SourceHasCounter(CounterType.PLUS_ONE_PLUS_ONE))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Rafater"
        flavorText = "\"You think my name is funny?\""
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6ee743f6-0c8b-4fbc-a0ef-0b9933b77617.jpg?1783904833"
    }
}

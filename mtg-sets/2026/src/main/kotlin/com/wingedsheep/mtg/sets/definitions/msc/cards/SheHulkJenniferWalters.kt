package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SheHulkJenniferWalters = card("She-Hulk, Jennifer Walters") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Gamma Berserker Hero"
    power = 4
    toughness = 4
    oracleText = "Trample (This creature can deal excess combat damage to the player she's attacking.)\n" +
        "{2}{R}, Sacrifice a land: Draw a card and put a +1/+1 counter on She-Hulk."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Sacrifice(GameObjectFilter.Land))
        effect = Effects.DrawCards(1) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "554"
        artist = "Leroy Steinmann"
        flavorText = "\"Consider yourselves served.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b5f334a-ff12-493c-b710-0ee3c0ea43bd.jpg?1783903097"
    }
}

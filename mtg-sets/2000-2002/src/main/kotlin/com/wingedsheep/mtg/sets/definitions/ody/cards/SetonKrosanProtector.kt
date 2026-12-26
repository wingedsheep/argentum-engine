package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val SetonKrosanProtector = card("Seton, Krosan Protector") {
    manaCost = "{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Centaur Druid"
    power = 2
    toughness = 2
    oracleText = "Tap an untapped Druid you control: Add {G}."

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Permanent.withSubtype("Druid"))
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "267"
        artist = "Greg Staples"
        flavorText = "\"Survival of the fittest is not only the law of the pits, it is the law of nature. That is why I fight.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/4/641a3bae-9146-4e70-862a-86a56f7c3816.jpg?1783945212"
    }
}

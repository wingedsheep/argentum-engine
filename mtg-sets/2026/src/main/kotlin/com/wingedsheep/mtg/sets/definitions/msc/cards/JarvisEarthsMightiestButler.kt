package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val JarvisEarthsMightiestButler = card("Jarvis, Earth's Mightiest Butler") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Advisor"
    power = 1
    toughness = 4
    oracleText = "Whenever you cast a Hero spell, draw a card."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Hero"))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Gintas Galvanauskas"
        flavorText = "\"My association with the Avengers is far more than a job. It's more a duty of friendship and loyalty. A calling I cherish deeply.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62c31cd8-0c30-4cfb-89d6-2e4dac19f6ea.jpg?1783903292"
    }
}

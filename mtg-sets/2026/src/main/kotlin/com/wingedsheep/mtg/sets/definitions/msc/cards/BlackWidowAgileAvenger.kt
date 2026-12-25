package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlackWidowAgileAvenger = card("Black Widow, Agile Avenger") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Spy Hero"
    power = 2
    toughness = 2
    oracleText = "Menace\n" +
        "Whenever an opponent draws their second card each turn, put a +1/+1 counter on Black Widow and " +
        "you draw a card."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.anOpponent.drawsNth(2)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Junggeun Yoon"
        flavorText = "\"Hello there. Expecting someone else?\""
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c2bf77c-9acf-4e2c-9cad-e74546f26070.jpg?1783903270"
    }
}

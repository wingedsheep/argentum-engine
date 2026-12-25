package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShangChiAndTheTenRings = card("Shang-Chi and the Ten Rings") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "Whenever you draw a card, put a +1/+1 counter on Shang-Chi.\n" +
        "When the tenth +1/+1 counter is put on Shang-Chi, you draw five cards and gain 5 life."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.you.draws()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.getsCounters(CounterType.PLUS_ONE_PLUS_ONE, nth = 10)
        effect = Effects.DrawCards(5) then Effects.GainLife(5)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "94"
        artist = "Carissa Susilo"
        flavorText = "\"The rings are heavy with responsibility, but I don't mind. I can handle the weight.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d6288b7-c959-437b-9a3f-eb85c306c9f2.jpg?1783903264"
    }
}

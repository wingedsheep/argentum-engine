package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChiraAllIn = card("Chira, All In") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 3
    oracleText = "Whenever you discard one or more cards at random, select one or more targets at random, choose " +
        "one or more modes at random, flip one or more coins, or roll one or more dice, put a +1/+1 " +
        "counter on Chira and create a tapped Treasure token."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.flipsCoin(),
            Triggers.you.rollsDice(),
            Triggers.you.makesRandomChoice()
        )
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.CreateTreasure(tapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Rudy Siswanto"
        flavorText = "\"No risk, no reward!\""
        imageUri = "https://cards.scryfall.io/normal/front/9/1/9128e3f8-12c7-412f-be94-0c6cbcbd1ee0.jpg?1792739888"
    }
}

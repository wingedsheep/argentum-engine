package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val KateStewart = card("Kate Stewart") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Scientist"
    power = 3
    toughness = 3
    oracleText = "Whenever you put one or more time counters on a permanent you control, create a 1/1 white Soldier " +
        "creature token.\n" +
        "Whenever Kate Stewart attacks, you may pay {8}. If you do, attacking creatures get +X/+X until " +
        "end of turn, where X is the number of time counters among permanents you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.youControl()).getsCounters(CounterType.TIME, by = Player.You)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/2/9/29c10957-0b04-4a7b-879f-76d70f023818.jpg?1783914707"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.MayPay(ManaCost.parse("{8}"), Patterns.Group.modifyStatsForAll(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent).totalCounters(CounterType.TIME), DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent).totalCounters(CounterType.TIME), GroupFilter(GameObjectFilter.Creature.attacking())))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Thanh Tuấn"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d1c2b4d-5627-4264-943f-9be029c0ee92.jpg?1783914630"
        ruling("2023-10-13", "Similarly, its last ability counts only time counters on permanents, not on cards you own in exile.")
        ruling("2023-10-13", "Kate Stewart's first ability triggers only when you put time counters on permanents. It does not trigger when you put time counters on cards in exile.")
    }
}

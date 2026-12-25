package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LegolasGreenleaf = card("Legolas Greenleaf") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Elf Archer"
    power = 2
    toughness = 2
    oracleText = "Reach\n" +
        "Legolas can't be blocked by creatures with power 2 or less.\n" +
        "Whenever another legendary creature you control enters, put a +1/+1 counter on Legolas.\n" +
        "Whenever Legolas deals combat damage to a player, draw a card."

    keywords(Keyword.REACH)

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtMost(2))
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.legendary().youControl()).enters()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Anna Steinbauer"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/130237e7-6f45-4b92-b49d-12f10db29bb8.jpg?1783916026"
        ruling("2023-06-16", "Reducing a creature's power after it has blocked Legolas Greenleaf will not remove that blocking creature from combat or make Legolas Greenleaf unblocked.")
        ruling("2023-06-16", "If Legolas Greenleaf enters the battlefield at the same time as another legendary creature you control, Legolas's Greenleaf's third ability will trigger and put a +1/+1 counter on it.")
    }
}

package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LynaVeilOfVengeance = card("Lyna, Veil of Vengeance") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Soltari Cleric"
    power = 2
    toughness = 3
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Whenever a creature you control with shadow deals combat damage to a player, draw a card.\n" +
        "{3}: Put a shadow counter on another target creature. Activate only as a sorcery."

    keywords(Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withKeyword(Keyword.SHADOW)).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        val t = target(TargetFilter.OtherCreature)
        effect = Effects.AddCounters(CounterType.SHADOW, 1, t)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Adam Rex"
        flavorText = "\"Phyrexia has much to answer for.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2b98671-737d-4d83-9287-60c51d145821.jpg?1796744297"
    }
}

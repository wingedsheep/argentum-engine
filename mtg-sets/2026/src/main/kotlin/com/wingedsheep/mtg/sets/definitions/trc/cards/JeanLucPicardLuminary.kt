package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JeanLucPicardLuminary = card("Jean-Luc Picard, Luminary") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Officer"
    power = 2
    toughness = 4
    oracleText = "Whenever another historic permanent you control with mana value 3 or greater enters, draw a card. " +
        "(Artifacts, legendaries, and Sagas are historic.)\n" +
        "Seek out — Whenever you draw your second card each turn, put a +1/+1 counter on up to one other " +
        "target creature and two charge counters on up to one target Spacecraft."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl().manaValueAtLeast(3) and GameObjectFilter.Historic).enters()
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        val creature = target(TargetFilter.Creature.other(), optional = true)
        val ship = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Spacecraft")), optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature) then
            Effects.AddCounters(CounterType.CHARGE, 2, ship)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Jason Pastrana"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/901eaed9-dbea-4a31-87b0-e17e9bcabfed.jpg?1792507924"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
        ruling("2026-10-07", "A card, spell, or permanent is historic if it has the legendary supertype, the artifact card type, or the Saga subtype. Having two of those qualities doesn't make an object more historic than another or provide an additional bonus—an object either is historic or it isn't.")
        ruling("2026-10-07", "If a permanent has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
    }
}

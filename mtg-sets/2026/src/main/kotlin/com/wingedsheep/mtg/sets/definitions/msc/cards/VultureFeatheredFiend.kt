package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VultureFeatheredFiend = card("Vulture, Feathered Fiend") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer Villain"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever one or more creatures you control with flying deal combat damage to a player, put a " +
        "+1/+1 counter on each of those creatures and draw a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)).dealCombatDamageToAPlayer()
        effect = Effects.ForEachInCollection(
            CollectionSlot.TriggerCaptured, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "645"
        artist = "Rimas Valeikis"
        flavorText = "\"A simple plan. If you can fly.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af3951cc-c3af-4064-9354-af14c3273613.jpg?1783903065"
    }
}

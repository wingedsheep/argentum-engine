package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VenomDeadlyDevourer = card("Venom, Deadly Devourer") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Symbiote Villain"
    power = 4
    toughness = 4
    oracleText = "Vigilance, menace\n" +
        "{3}: Exile target creature card from a graveyard. When you do, put X +1/+1 counters on target Symbiote, where X is the exiled card's toughness."

    keywords(Keyword.VIGILANCE, Keyword.MENACE)

    activatedAbility {
        cost = Costs.Mana("{3}")
        val creature = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.StoreNumber("toughness", DynamicAmounts.toughnessOf(creature)) then
            Effects.ReflexiveTrigger(
                action = Effects.Move(creature, Zone.EXILE, fromZone = Zone.GRAVEYARD),
                optional = false
            ) {
                val symbiote = target(TargetFilter(GameObjectFilter.Any.withSubtype("Symbiote")))
                effect = Effects.AddDynamicCounters(
                    CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.storedNumber("toughness"), symbiote
                )
            }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Dan Dos Santos"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d2cb243-08a7-47c9-9d71-7748c499ac30.jpg?1783905368"
    }
}

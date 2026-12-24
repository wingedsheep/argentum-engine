package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val BoneyardMycodrax = card("Boneyard Mycodrax") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Fungus"
    oracleText = "Boneyard Mycodrax's power and toughness are each equal to the number of other creature cards in " +
        "your graveyard.\n" +
        "Scavenge {4}{B} ({4}{B}, Exile this card from your graveyard: Put a number of +1/+1 counters " +
        "equal to this card's power on target creature. Scavenge only as a sorcery.)"

    dynamicStats(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature.notSourceItself()))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}{B}"), Costs.ExileSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.sourcePower(), t)
        activateFromZone = Zone.GRAVEYARD
        timing = TimingRule.SorcerySpeed
        description = "Scavenge {4}{B}"
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6ac1131-8e96-46be-85e0-55844d0d2935.jpg?1783931218"
        ruling("2020-04-17", "The ability that defines Boneyard Mycodrax’s power and toughness works in all zones, not just on the battlefield.")
        ruling("2020-04-17", "The number of counters given by Boneyard Mycodrax’s scavenge ability is its power as it last existed in your graveyard before exiling it. Players can’t change how many counters it gives out after you’ve activated the ability by changing what’s in your graveyard.")
    }
}

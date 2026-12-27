package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BriarknitKami = card("Briarknit Kami") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a Spirit or Arcane spell, put a +1/+1 counter on target creature."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Brian Despain"
        flavorText = "One thorn to warn, ten thorns to defend, a hundred thorns to destroy."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c042f8b-df20-48c1-a291-4d7e1bc5b384.jpg?1783944140"
    }
}

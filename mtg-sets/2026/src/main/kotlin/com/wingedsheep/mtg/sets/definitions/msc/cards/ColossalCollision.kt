package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ColossalCollision = card("Colossal Collision") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put a +1/+1 counter on target creature you control. Then that creature deals damage equal to its " +
        "power to target creature an opponent controls.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        val source = target(TargetFilter.CreatureYouControl)
        val victim = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, source) then
            Effects.DealDamage(DynamicAmounts.powerOf(source), victim, damageSource = source)
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "558"
        artist = "Tyler Walpole"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a58da0c-6853-4d82-8388-668758e2bf16.jpg?1783903097"
    }
}

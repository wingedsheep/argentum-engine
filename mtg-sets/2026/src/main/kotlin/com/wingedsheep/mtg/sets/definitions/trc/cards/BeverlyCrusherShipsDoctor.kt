package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BeverlyCrusherShipsDoctor = card("Beverly Crusher, Ship's Doctor") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Doctor"
    power = 2
    toughness = 2
    oracleText = "Seek out — Whenever you draw your second card each turn, put a +1/+1 counter on each of up to " +
        "three target creatures."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.ForEachTargetOf(targets(TargetFilter.Creature, count = 3, optional = true),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Alex Negrea"
        flavorText = "\"The parasite appears to stimulate the victim's adrenal glands, generating great strength.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35a289b9-18da-437a-ad0a-450accb99100.jpg?1793111677"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}

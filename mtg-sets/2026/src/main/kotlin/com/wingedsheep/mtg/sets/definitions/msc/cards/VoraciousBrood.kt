package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VoraciousBrood = card("Voracious Brood") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Alien Insect"
    power = 1
    toughness = 1
    oracleText = "This creature enters with a +1/+1 counter on it for each creature card in your graveyard.\n" +
        "Whenever one or more creature cards are put into your graveyard from anywhere, put that many " +
        "+1/+1 counters on this creature."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.creatureCardsInYourGraveyard()))

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).putIntoYourGraveyard()
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.distinctEntitiesIn(CollectionSlot.TriggerCaptured), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "735"
        artist = "Eugene Maslovski"
        flavorText = "\"We are Brood. And soon you will be too.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c441ade4-8a3a-4758-b891-22fd37c97267.jpg?1783903033"
    }
}

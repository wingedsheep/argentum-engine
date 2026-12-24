package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PicardSteadfastCaptain = card("Picard, Steadfast Captain") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Officer"
    power = 4
    toughness = 4
    oracleText = "Whenever Picard enters or attacks, put two +1/+1 counters on another target creature you control."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "193"
        artist = "Mark Spears"
        flavorText = "\"That is what it is to be human: to make yourself more than you are.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddfbfc4f-eeea-4b49-92c2-3060e2cef830.jpg?1784036694"
    }
}

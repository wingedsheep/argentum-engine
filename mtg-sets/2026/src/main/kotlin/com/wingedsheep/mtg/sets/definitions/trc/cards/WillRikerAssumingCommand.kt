package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WillRikerAssumingCommand = card("Will Riker, Assuming Command") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Officer"
    power = 4
    toughness = 5
    oracleText = "When Will Riker enters, put a +1/+1 counter on another target creature you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "Grant Griffin"
        flavorText = "A good officer brings their best. A great officer brings out the best in their team."
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b1c20ba-df95-4a22-9646-df907c5700f8.jpg?1785981006"
    }
}

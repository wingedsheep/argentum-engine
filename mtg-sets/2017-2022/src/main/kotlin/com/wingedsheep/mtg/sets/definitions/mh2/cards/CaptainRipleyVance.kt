package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaptainRipleyVance = card("Captain Ripley Vance") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Pirate"
    power = 3
    toughness = 2
    oracleText = "Whenever you cast your third spell each turn, put a +1/+1 counter on Captain Ripley Vance, then " +
        "it deals damage equal to its power to any target."

    triggeredAbility {
        trigger = Triggers.you.castsNth(3)
        val t = target(Targets.Any)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.Self), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Mathias Kollros"
        flavorText = "The Spitfire Bastion bristles with cannons claimed from every ship she's conquered."
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71052204-d35c-4603-9af6-a1691f438d48.jpg?1783926849"
        ruling("2021-06-18", "Believe it or not, Ripley counts spells that were cast even if they didn't resolve. This means it still counts spells that were countered.")
        ruling("2021-06-18", "Copying a spell is not the same as casting a spell.")
        ruling("2021-06-18", "Captain Ripley Vance need not be on the battlefield to witness the first two spells being cast. As long as it's already on the battlefield when you cast the third spell of a turn, its ability triggers.")
    }
}

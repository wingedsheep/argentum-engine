package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GatewatchBeacon = card("Gatewatch Beacon") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "This artifact enters with three loyalty counters on it.\n" +
        "{T}: Add {W}.\n" +
        "Whenever a planeswalker you control enters, if this artifact has loyalty counters on it, you may " +
        "move a loyalty counter from this artifact onto that planeswalker."

    replacementEffect(EntersWithCounters(counterType = CounterType.LOYALTY, count = 3))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Planeswalker.youControl()).enters()
        interveningIf = Conditions.SourceHasCounter(CounterType.LOYALTY)
        optional = true
        effect = Effects.MoveCounters(CounterType.LOYALTY, DynamicAmounts.fixed(1), EffectTarget.Self, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "721"
        artist = "Deruchenko Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08b3a1bb-1191-4484-80b0-71cf9f8e510b.jpg?1783915484"
    }
}

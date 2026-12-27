package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Karstoderm = card("Karstoderm") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 0
    toughness = 0
    oracleText = "This creature enters with five +1/+1 counters on it.\n" +
        "Whenever an artifact enters, remove a +1/+1 counter from this creature."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, count = 5, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact).enters()
        effect = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/028c52f2-c45b-42da-89bd-cdd5cd7850f3.jpg?1783944435"
    }
}

package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val QuagmireLamprey = card("Quagmire Lamprey") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Fish"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes blocked by a creature, put a -1/-1 counter on that creature."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "154"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c91c44e-6bfc-4595-9cdb-17d73f912c09.jpg?1783945946"
    }
}

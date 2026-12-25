package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MindMaggots = card("Mind Maggots") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, discard any number of creature cards. For each card discarded this " +
        "way, put two +1/+1 counters on this creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val creatures = gather(Zone.HAND, Player.You, GameObjectFilter.Creature)
            val selected = chooseAnyNumber(creatures)
            discard(selected)
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, selected.count * 2, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3c92a7f-a250-4497-aa7a-0394e94ef13d.jpg?1783946516"
        ruling("2004-10-04", "You can choose to discard zero creature cards.")
    }
}

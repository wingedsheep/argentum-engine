package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Algae Gharial
 * {3}{G}
 * Creature — Crocodile
 * 1/1
 * Shroud
 * Whenever another creature dies, you may put a +1/+1 counter on this creature.
 */
val AlgaeGharial = card("Algae Gharial") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Crocodile"
    power = 1
    toughness = 1
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "Whenever another creature dies, you may put a +1/+1 counter on this creature."

    keywords(Keyword.SHROUD)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Michael Ryan"
        flavorText = "It lurks just under the surface, using the algae-choked tar pits of Jund as both home and hunting blind."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/946e08b5-1c99-467c-abba-07ddede07a6c.jpg?1783942556"
    }
}

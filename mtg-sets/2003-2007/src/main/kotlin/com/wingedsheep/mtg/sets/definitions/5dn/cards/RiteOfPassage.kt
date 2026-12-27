package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RiteOfPassage = card("Rite of Passage") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control is dealt damage, put a +1/+1 counter on it. (It must survive the " +
        "damage to get the counter.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).isDealtDamage()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Kev Walker"
        flavorText = "Every scar is a lesson, every battle a test of what you have learned."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bea92a0c-f73f-4e85-9d87-6401aa1b052e.jpg?1783944389"
        ruling("2004-12-01", "If the creature is dealt damage by more than one source at the same time, it gets only one counter.")
        ruling("2004-12-01", "The creature doesn’t get a counter if all the damage that would be dealt to it is prevented.")
    }
}

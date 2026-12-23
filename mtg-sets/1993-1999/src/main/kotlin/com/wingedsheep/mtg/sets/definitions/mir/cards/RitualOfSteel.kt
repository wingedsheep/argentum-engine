package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val RitualOfSteel = card("Ritual of Steel") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, draw a card at the beginning of the next turn's upkeep.\n" +
        "Enchanted creature gets +0/+2."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    staticAbility {
        ability = ModifyStats(0, 2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Mark Poole"
        flavorText = "\"Our soldiers are blessed with lizard scales as hard and cold as steel.\"\n—Sidar Jabari"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21205189-0d00-44d5-9772-820e607dba25.jpg?1783947117"
    }
}

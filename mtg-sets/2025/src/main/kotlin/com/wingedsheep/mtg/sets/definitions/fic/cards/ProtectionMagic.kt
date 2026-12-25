package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ProtectionMagic = card("Protection Magic") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put a shield counter on each of up to three target creatures. (If a creature with a shield " +
        "counter would be dealt damage or destroyed, remove a shield counter from it instead.)"

    spell {
        target = TargetObject(filter = TargetFilter.Creature, count = 3, minCount = 0)
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.SHIELD, 1, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Mikio Masuda"
        flavorText = "\"Armor of light, halt physical might!\""
        imageUri = "https://cards.scryfall.io/normal/front/9/1/917e9267-010d-450c-ab98-6f861250c437.jpg?1783906366"
        ruling("2025-06-06", "\"Shield\" is not an ability that creatures have and shield counters are not keyword counters. If a creature with a shield counter loses its abilities, the shield counter will still protect it as normal.")
        ruling("2025-06-06", "Removing a shield counter when a permanent would be dealt damage or destroyed isn't the same as regenerating that permanent.")
        ruling("2025-06-06", "If a permanent with a shield counter is dealt unpreventable damage, that damage will be dealt and a shield counter will still be removed.")
        ruling("2025-06-06", "Shield counters don't prevent players from sacrificing creatures.")
        ruling("2025-06-06", "A creature with a shield counter on it may still be destroyed by state-based actions if it has damage marked on it equal to its toughness or has been dealt unpreventable damage by a source with deathtouch.")
        ruling("2025-06-06", "If a permanent that would be dealt damage has more than one shield counter on it, that damage is prevented and only one shield counter is removed.")
    }
}

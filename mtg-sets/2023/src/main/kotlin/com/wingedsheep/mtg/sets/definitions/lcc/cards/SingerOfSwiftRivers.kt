package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SingerOfSwiftRivers = card("Singer of Swift Rivers") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Merfolk Shaman"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters, put a shield counter on another target creature you control. (If it " +
        "would be dealt damage or destroyed, remove a shield counter from it instead.)\n" +
        "You may cast Merfolk spells as though they had flash."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.AddCounters(CounterType.SHIELD, 1, t)
    }

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Any.withSubtype("Merfolk"), controllerOnly = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6af83b0a-89c0-45d9-ab13-d702e7b3ad40.jpg?1783913916"
        ruling("2023-11-10", "If a permanent with a shield counter is dealt unpreventable damage, that damage will be dealt and a shield counter will still be removed.")
        ruling("2023-11-10", "If a permanent that would be dealt damage has more than one shield counter on it, that damage is prevented and only one shield counter is removed.")
        ruling("2023-11-10", "\"Shield\" is not an ability that creatures have and shield counters are not keyword counters. If a creature with a shield counter loses its abilities, the shield counter will still protect it as normal.")
        ruling("2023-11-10", "Removing a shield counter in this way isn't the same as regenerating a creature.")
        ruling("2023-11-10", "Shield counters don't prevent players from sacrificing creatures.")
        ruling("2023-11-10", "A creature with a shield counter on it may still be destroyed by state-based actions if it has damage marked on it equal to its toughness or has been dealt unpreventable damage by a source with deathtouch.")
    }
}

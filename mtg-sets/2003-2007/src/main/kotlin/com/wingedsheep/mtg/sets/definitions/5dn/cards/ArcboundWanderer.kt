package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArcboundWanderer = card("Arcbound Wanderer") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 0
    toughness = 0
    oracleText = "Modular—Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to " +
        "cast it. When it dies, you may put its +1/+1 counters on target artifact creature.)"

    keywords(Keyword.MODULAR, Keyword.SUNBURST)

    triggeredAbility {
        trigger = Triggers.self.dies()
        val heir = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        optional = true
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.lastKnownPlusOneCounters(),
            heir
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4242f34-33c0-4e16-a6d9-18499dc8f2eb.jpg?1783944386"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
        ruling("2004-12-01", "This card has modular—sunburst, a combination of two keyword abilities. The sunburst ability sets the number for the modular ability. Basically, the number of +1/+1 counters the Wanderer gets as it enters is equal to the number of colors of mana used to pay its cost.")
        ruling("2004-12-01", "For the leaves-the-battlefield ability, the number of counters on Arcbound Wanderer at the time it left the battlefield is what's relevant; the number of colors of mana used to pay its cost doesn't matter anymore.")
        ruling("2004-12-01", "When the Wanderer leaves the battlefield, you may put the counters onto a single target artifact creature. You can't split them among two or more artifact creatures.")
    }
}

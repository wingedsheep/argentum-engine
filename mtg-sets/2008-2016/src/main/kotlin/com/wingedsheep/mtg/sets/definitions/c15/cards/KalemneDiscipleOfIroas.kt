package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KalemneDiscipleOfIroas = card("Kalemne, Disciple of Iroas") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Giant Soldier"
    power = 3
    toughness = 3
    oracleText = "Double strike, vigilance\n" +
        "Whenever you cast a creature spell with mana value 5 or greater, you get an experience counter.\n" +
        "Kalemne gets +1/+1 for each experience counter you have."

    keywords(Keyword.DOUBLE_STRIKE, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.manaValueAtLeast(5))
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    staticAbility {
        val experience = DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE)
        ability = GrantDynamicStats(GroupFilter.source(), experience, experience)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "45"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c049d734-cb1c-4c38-b276-7e5ac9c81254.jpg?1783938106"
        ruling("2015-11-04", "Experience counters are the second kind of counters a player can have, joining poison.")
        ruling("2015-11-04", "All experience counters are identical, no matter how you got them. For example, the last ability will count experience counters that you got from the first ability, from another ability, from proliferating, and so on.")
        ruling("2015-11-04", "Each game pack includes a card labeled \"Experience\" with the suggestion \"Place your experience counters here.\" This card isn't required for play. It's simply a convenient spot to put your experience counters, which can be represented with dice, glass beads, or other small items.")
    }
}

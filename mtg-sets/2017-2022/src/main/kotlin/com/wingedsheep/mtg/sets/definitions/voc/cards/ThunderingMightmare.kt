package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulbond
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThunderingMightmare = card("Thundering Mightmare") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Horse Spirit"
    power = 3
    toughness = 3
    oracleText = "Soulbond (You may pair this creature with another unpaired creature when either enters. They " +
        "remain paired for as long as you control both of them.)\n" +
        "As long as Thundering Mightmare is paired with another creature, each of those creatures has " +
        "\"Whenever an opponent casts a spell, put a +1/+1 counter on this creature.\""

    soulbond()

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.anOpponent.casts(),
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
            ),
            filter = GroupFilter.soulbondPair()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Lorenzo Mastroianni"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a37fbffb-4ed0-4c61-9cef-2cd55ad67f9c.jpg?1783924995"
    }
}

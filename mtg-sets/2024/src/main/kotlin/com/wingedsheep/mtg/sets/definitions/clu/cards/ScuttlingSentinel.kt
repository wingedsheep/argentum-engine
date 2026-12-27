package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ScuttlingSentinel = card("Scuttling Sentinel") {
    manaCost = "{1}{G/U}{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Crab Elf"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "Vigilance\n" +
        "When this creature enters, put a +1/+1 counter on another target creature you control. Until end of turn, that creature becomes a blue Crab in addition to its other types and gains hexproof. (It can't be the target of spells or abilities your opponents control.)"

    keywords(Keyword.FLASH, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then
            Effects.ChangeColor(t, setOf(Color.BLUE), Duration.EndOfTurn) then
            Effects.AddCreatureType("Crab", t, Duration.EndOfTurn) then
            Effects.GrantKeyword(Keyword.HEXPROOF, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Betty Jiang"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3ef6061-9b3f-49cb-a09c-3567fca857d4.jpg?1783912571"
        ruling("2024-02-02", "The target creature will not retain its previous colors; it will just be blue until end of turn.")
        ruling("2024-02-02", "The target creature retains any types, subtypes, or supertypes it has.")
        ruling("2024-02-02", "The target creature will become a blue Crab in addition to its other types and will gain hexproof even if counters can't be placed on it for some reason.")
    }
}

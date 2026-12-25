package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NevThePracticalDean = card("Nev, the Practical Dean") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "Creatures you control with counters on them have trample.\n" +
        "Whenever you cast your first spell with {X} in its mana cost each turn, put X +1/+1 counters on Nev."

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(GameObjectFilter.Creature.youControl().withAnyCounter()))
    }

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Any.hasXInManaCost())
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.xValueOfTriggeringSpell(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Lie Setiawan"
        flavorText = "\"Adrix and I have always debated for the betterment of our students. That won't change now we're both deans.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94cf1461-5e4f-4980-8ef9-293421af621f.jpg?1783903852"
        ruling("2026-03-20", "If you cast your first spell with {X} in its mana cost during a turn before Nev is on the battlefield, casting another spell with {X} in its mana cost later in the turn won't cause his last ability to trigger.")
    }
}

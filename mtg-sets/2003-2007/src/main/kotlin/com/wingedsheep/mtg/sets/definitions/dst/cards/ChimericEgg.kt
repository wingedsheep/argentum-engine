package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChimericEgg = card("Chimeric Egg") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever an opponent casts a nonartifact spell, put a charge counter on this artifact.\n" +
        "Remove three charge counters from this artifact: This artifact becomes a 6/6 Construct artifact " +
        "creature with trample until end of turn."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Nonartifact)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE, 3)
        effect = Effects.BecomeCreature(
            power = 6,
            toughness = 6,
            creatureTypes = setOf("Construct"),
            keywords = setOf(Keyword.TRAMPLE),
            addTypes = setOf(CardType.ARTIFACT.name)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d516f267-e72b-453c-bceb-4766582568d2.jpg?1783944428"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}

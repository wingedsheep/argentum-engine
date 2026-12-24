package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArixmethesSlumberingIsle = card("Arixmethes, Slumbering Isle") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Kraken"
    power = 12
    toughness = 12
    oracleText = "Arixmethes enters tapped with five slumber counters on it.\n" +
        "As long as Arixmethes has a slumber counter on it, it's a land. (It's not a creature.)\n" +
        "Whenever you cast a spell, you may remove a slumber counter from Arixmethes.\n" +
        "{T}: Add {G}{U}."

    replacementEffect(EntersTapped())
    replacementEffect(EntersWithCounters(counterType = CounterType.SLUMBER, count = 5, selfOnly = true))

    staticAbility {
        ability = TransformPermanent(setCardTypes = setOf("LAND"), clearSubtypes = true, filter = GroupFilter.source())
        condition = Conditions.SourceHasCounter(CounterType.SLUMBER)
    }

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.May(Effects.RemoveCounters(CounterType.SLUMBER, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN) then Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Dimitar Marinski"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c723c7dc-a452-49ec-a4e5-9e516fe530e9.jpg?1783934331"
        ruling("2020-08-07", "Arixmethes can tap for mana the turn it enters the battlefield as long as it has slumber counters on it. If you can figure out how to untap it, that is.")
        ruling("2020-08-07", "Arixmethes isn't a land until after it has entered the battlefield. Effects such as that of Blood Moon won't affect its enters-the-battlefield ability. Similarly, replacement effects that modify how creatures you control enter the battlefield will see Arixmethes entering as a creature rather than a land. However, triggered abilities (such as landfall abilities) will see that a land has entered the battlefield and not a creature.")
        ruling("2020-08-07", "Arixmethes can't be played as a land.")
        ruling("2020-08-07", "While Arixmethes is a land, it's still green and blue, it's still legendary, and its mana value is still 4.")
        ruling("2020-08-07", "Once Arixmethes is a creature again, it can attack on the same turn as long as you've controlled it since your most recent turn began.")
        ruling("2020-08-07", "Arixmethes's effect causing it to be a land overwrites any earlier effects that gave it additional types. For example, a Phyrexian Metamorph that copies Arixmethes will be a land, not an artifact land, until its slumber counters are removed.")
        ruling("2020-08-07", "Arixmethes's triggered ability resolves before the spell that caused it to trigger, but after targets have been chosen for that spell. It resolves even if that spell is countered.")
    }
}

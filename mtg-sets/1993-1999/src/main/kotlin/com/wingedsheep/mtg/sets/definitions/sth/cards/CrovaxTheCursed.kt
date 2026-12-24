package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CrovaxTheCursed = card("Crovax the Cursed") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Vampire Noble"
    power = 0
    toughness = 0
    oracleText = "Crovax enters with four +1/+1 counters on it.\n" +
        "At the beginning of your upkeep, you may sacrifice a creature. If you do, put a +1/+1 counter on " +
        "Crovax. If you don't, remove a +1/+1 counter from Crovax.\n" +
        "{B}: Crovax gains flying until end of turn."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = Effects.SacrificeOwn(GameObjectFilter.Creature),
            then = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            otherwise = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88a9b76d-6ce1-40d4-bc04-7ae6237f5eaf.jpg?1783946563"
        ruling("2004-10-04", "Crovax can sacrifice itself to its upkeep triggered ability.")
        ruling("2004-10-04", "You can only sacrifice one creature to it each turn.")
        ruling("2004-10-04", "If you choose not to sacrifice a creature and he has no +1/+1 counters, then nothing bad happens. Note that some other effect must be keeping him alive if he has no counters.")
    }
}

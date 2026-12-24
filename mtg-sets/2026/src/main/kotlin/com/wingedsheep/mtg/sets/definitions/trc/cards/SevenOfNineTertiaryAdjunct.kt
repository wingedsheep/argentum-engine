package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SevenOfNineTertiaryAdjunct = card("Seven of Nine, Tertiary Adjunct") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Borg"
    power = 1
    toughness = 4
    oracleText = "That Is Irrelevant — {T}: Draw a card, then discard a card. When you discard a nonland card this " +
        "way, put two charge counters on up to one target artifact."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            run(Effects.DrawCards(1))
            run(Patterns.Hand.discardCards(1))
            val nonland = filter(Patterns.Hand.discarded, GameObjectFilter.Nonland)
            ifNotEmpty(nonland) {
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    val artifact = target(TargetFilter.Artifact, optional = true)
                    effect = Effects.AddCounters(CounterType.CHARGE, 2, artifact)
                })
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Bastien L. Deharme"
        flavorText = "\"I speak for the Borg.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa3e71b7-c8f1-4fc2-ab75-36f120763f4a.jpg?1793020929"
        ruling("2026-10-07", "You don't choose a target for Seven of Nine's ability at the time you activate it. Rather, a second \"reflexive\" ability triggers when you discard a nonland card this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
    }
}

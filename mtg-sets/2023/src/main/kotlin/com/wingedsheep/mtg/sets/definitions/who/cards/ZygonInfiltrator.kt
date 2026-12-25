package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZygonInfiltrator = card("Zygon Infiltrator") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Alien Shapeshifter Soldier"
    power = 3
    toughness = 2
    oracleText = "Body-print — {2}{U}: Tap another target creature and put a stun counter on it. This creature " +
        "becomes a copy of that creature for as long as that creature remains tapped. Activate only as a " +
        "sorcery. (If a permanent with a stun counter would become untapped, remove one from it instead.)"

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        val t = target(TargetFilter.Creature.other())
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 1, t) then
            Effects.EachPermanentBecomesCopyOfTarget(
                t, affected = EffectTarget.Self,
                duration = Duration.WhileSourceTapped("that creature")
            )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71b5538b-4561-4929-8e1c-9763e75cad0e.jpg?1783914664"
        ruling("2023-10-13", "When Zygon Infiltrator becomes a copy of a creature, it's neither entering nor leaving the battlefield. Any enters-the-battlefield or leaves-the-battlefield abilities won't trigger.")
        ruling("2023-10-13", "If it becomes a copy of a token creature, it copies the original characteristics of that token as defined by the effect that created the token. It won't become a token creature.")
        ruling("2023-10-13", "Zygon Infiltrator copies the printed values of the creature plus any copy effects that have been applied to it. It won't copy any other effects that have changed that creature's power, toughness, color, and so on. Zygon Infiltrator won't copy any counters on the creature, but it will retain any counters it already had on it.")
        ruling("2023-10-13", "If another creature becomes a copy of Zygon Infiltrator, it will become a copy of whatever Zygon Infiltrator is currently copying (if anything).")
    }
}

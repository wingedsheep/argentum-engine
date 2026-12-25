package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BarrinsCodex = card("Barrin's Codex") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "At the beginning of your upkeep, you may put a page counter on this artifact.\n" +
        "{4}, {T}, Sacrifice this artifact: Draw X cards, where X is the number of page counters on this " +
        "artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.PAGE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.DrawCards(DynamicAmounts.lastKnownSourceCounters(CounterType.PAGE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "286"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9951b225-f11e-41bd-ab6e-e1fda957dff3.jpg?1783946308"
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}

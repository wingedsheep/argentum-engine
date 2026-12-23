package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BaronSengir = card("Baron Sengir") {
    manaCost = "{5}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Vampire Noble"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever a creature dealt damage by Baron Sengir this turn dies, put a +2/+2 counter on Baron " +
        "Sengir.\n" +
        "{T}: Regenerate another target Vampire."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.damagedCreatureDies()
        effect = Effects.AddCounters(CounterType.PLUS_TWO_PLUS_TWO, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        val vampire = target(TargetFilter.Creature.withSubtype(Subtype.VAMPIRE).other())
        effect = Effects.Regenerate(vampire)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Pete Venters"
        flavorText = "\"Beast. Defiler. The source of all my pain.\"\n—Ihsan's Shade"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51bdddac-02fc-493a-a0ea-689273252d7e.jpg?1783947293"
        ruling("2007-09-16", "Although Baron Sengir is now a Vampire, it still can’t regenerate itself.")
        ruling("2004-10-04", "The Baron’s ability will only regenerate creatures with type “Vampire,” regardless of whether the creature has “Vampire” in its name.")
    }
}

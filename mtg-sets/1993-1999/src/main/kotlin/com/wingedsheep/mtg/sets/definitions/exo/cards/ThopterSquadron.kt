package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThopterSquadron = card("Thopter Squadron") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Thopter"
    power = 0
    toughness = 0
    oracleText = "Flying\n" +
        "This creature enters with three +1/+1 counters on it.\n" +
        "{1}, Remove a +1/+1 counter from this creature: Create a 1/1 colorless Thopter artifact creature " +
        "token with flying. Activate only as a sorcery.\n" +
        "{1}, Sacrifice another Thopter: Put a +1/+1 counter on this creature. Activate only as a sorcery."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.CreateToken(
            1, 1, emptySet(), setOf("Thopter"), keywords = setOf(Keyword.FLYING), artifactToken = true
        )
        timing = TimingRule.SorcerySpeed
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeAnother(GameObjectFilter.Permanent.withSubtype("Thopter")))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Doug Chaffee"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3ac2d30-7c9a-40b3-812e-e77e49229f48.jpg?1783946498"
    }
}

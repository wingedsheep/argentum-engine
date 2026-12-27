package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KataraSReversal = card("Katara's Reversal") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter up to four target spells and/or abilities.\n" +
        "Untap up to four target artifacts and/or creatures."

    spell {
        val spells = targets(TargetFilter.SpellOrAbilityOnStack, count = 4, optional = true)
        val permanents = targets(TargetFilter.CreatureOrArtifact, count = 4, optional = true)
        effect = Effects.ForEachTargetOf(spells, Effects.CounterSpellOrAbility()) then
            Effects.ForEachTargetOf(permanents, Effects.Untap(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Fahmi Fauzi"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8ba06a79-d3b7-4705-9c5e-becaea1dd9e3.jpg?1783904839"
    }
}

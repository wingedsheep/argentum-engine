package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MoxiteRefinery = card("Moxite Refinery") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Remove X counters from an artifact or creature you control: Choose one. Activate only " +
        "as a sorcery.\n" +
        "• Put X charge counters on target artifact.\n" +
        "• Put X +1/+1 counters on target creature."

    activatedAbility {
        timing = TimingRule.SorcerySpeed
        cost = Costs.Composite(
            Costs.Mana("{2}"), Costs.Tap,
            Costs.RemoveXCounters(filter = GameObjectFilter.CreatureOrArtifact, singleObject = true)
        )
        effect = ModalEffect.chooseOne(
            mode("Put X charge counters on target artifact") {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.AddDynamicCounters(CounterType.CHARGE, DynamicAmounts.xValue(), artifact)
            },
            mode("Put X +1/+1 counters on target creature") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.xValue(), creature)
            },
            countsAsModalSpell = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Nadia Hurianova"
        flavorText = "Within moxite lies the ability for a ship's drive to pierce the Chaos Wall. Without it, the Edge becomes much smaller."
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad617991-21c0-47c6-bc84-6e7c33edf7ee.jpg?1783906062"
    }
}

package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Shrine of Boundless Growth
 * {3}
 * Artifact
 * At the beginning of your upkeep and whenever you cast a green spell, put a charge counter on this
 * artifact.
 * {T}, Sacrifice this artifact: Add {C} for each charge counter on this artifact.
 */
val ShrineOfBoundlessGrowth = card("Shrine of Boundless Growth") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep and whenever you cast a green spell, put a charge counter on this artifact.\n" +
        "{T}, Sacrifice this artifact: Add {C} for each charge counter on this artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        // The sacrifice cost moves the Shrine first; the self counter count reads its last-known
        // counters, as Glittering Stockpile's cash-out does.
        effect = Effects.AddColorlessMana(DynamicAmounts.countersOnSelf(CounterType.CHARGE))
        manaAbility = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2ec7b95-667f-43ed-b310-b657befd55a2.jpg?1783941292"
    }
}

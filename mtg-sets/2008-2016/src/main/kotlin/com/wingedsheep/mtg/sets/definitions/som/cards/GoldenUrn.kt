package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Golden Urn
 * {1}
 * Artifact
 * At the beginning of your upkeep, you may put a charge counter on this artifact.
 * {T}, Sacrifice this artifact: You gain life equal to the number of charge counters on this artifact.
 *
 * The counter count reads the Urn as it last existed on the battlefield — the sacrifice is a cost,
 * so it's already in the graveyard when the ability resolves.
 */
val GoldenUrn = card("Golden Urn") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, you may put a charge counter on this artifact.\n" +
        "{T}, Sacrifice this artifact: You gain life equal to the number of charge counters on this artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.GainLife(DynamicAmounts.countersOnSelf(CounterType.CHARGE))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "158"
        artist = "Charles Urbach"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec7abeca-da01-4962-b107-dd7a77469753.jpg?1783941708"
    }
}

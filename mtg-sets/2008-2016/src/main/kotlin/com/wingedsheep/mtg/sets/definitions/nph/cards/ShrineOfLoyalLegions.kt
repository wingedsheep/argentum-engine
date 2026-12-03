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
 * Shrine of Loyal Legions
 * {2}
 * Artifact
 * At the beginning of your upkeep and whenever you cast a white spell, put a charge counter on this
 * artifact.
 * {3}, {T}, Sacrifice this artifact: Create a 1/1 colorless Phyrexian Myr artifact creature token for
 * each charge counter on this artifact.
 *
 * The token carries explicit art because New Phyrexia's token was printed as "Myr", before the
 * Phyrexian type, as on Parasitic Implant.
 */
val ShrineOfLoyalLegions = card("Shrine of Loyal Legions") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep and whenever you cast a white spell, put a charge counter on this artifact.\n" +
        "{3}, {T}, Sacrifice this artifact: Create a 1/1 colorless Phyrexian Myr artifact creature token for each charge counter on this artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap, Costs.SacrificeSelf)
        // The sacrifice cost moves the Shrine first; the token count reads its last-known charge
        // counters, as Shrine of Burning Rage's damage does.
        effect = Effects.CreateToken(
            count = DynamicAmounts.countersOnSelf(CounterType.CHARGE),
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Phyrexian", "Myr"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/5/c/5c087beb-99c0-403e-bb44-33cfc549a831.jpg?1783941286"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "155"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d13563c7-abe0-4760-9b4c-841de47dbc46.jpg?1783941291"
    }
}

package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Culling Dais
 * {2}
 * Artifact
 * {T}, Sacrifice a creature: Put a charge counter on this artifact.
 * {1}, Sacrifice this artifact: Draw a card for each charge counter on this artifact.
 *
 * The draw count reads the Dais as it last existed on the battlefield — the sacrifice is a cost,
 * so it's already in the graveyard when the ability resolves (as Golden Urn).
 */
val CullingDais = card("Culling Dais") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice a creature: Put a charge counter on this artifact.\n" +
        "{1}, Sacrifice this artifact: Draw a card for each charge counter on this artifact."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf)
        effect = Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.CHARGE))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "148"
        artist = "Anthony Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba7665c7-c211-45d7-bde1-f7952548025f.jpg?1783941711"
    }
}

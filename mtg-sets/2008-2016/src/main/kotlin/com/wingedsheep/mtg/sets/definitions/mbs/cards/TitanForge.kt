package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Titan Forge
 * {3}
 * Artifact
 * {3}, {T}: Put a charge counter on this artifact.
 * {T}, Remove three charge counters from this artifact: Create a 9/9 colorless Golem artifact creature token.
 */
val TitanForge = card("Titan Forge") {
    manaCost = "{3}"
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Put a charge counter on this artifact.\n" +
        "{T}, Remove three charge counters from this artifact: Create a 9/9 colorless Golem artifact creature token."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.CHARGE, 3))
        effect = Effects.CreateToken(
            power = 9,
            toughness = 9,
            creatureTypes = setOf("Golem"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/2/d/2d84926d-5892-4c62-a943-fac9f0ddc569.jpg?1783941355"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a3bb4ab-6fe7-4926-a929-3e37691f287a.jpg?1783941362"
    }
}

package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

/**
 * Magus of the Mirror — Time Spiral #116
 * {4}{B}{B} · Creature — Human Wizard · 4/2 · Rare
 *
 * {T}, Sacrifice this creature: Exchange life totals with target opponent. Activate only during
 * your upkeep.
 *
 * Mirror Universe on a creature. The exchange is one life gain and one life loss computed from the
 * totals at resolution, and it does not happen at all if either player can't make their half.
 */
val MagusOfTheMirror = card("Magus of the Mirror") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 4
    toughness = 2
    oracleText = "{T}, Sacrifice this creature: Exchange life totals with target opponent. " +
        "Activate only during your upkeep."

    activatedAbility {
        val opponent = target(Targets.Opponent)
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.ExchangeLifeTotals(opponent)
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
        description = "Exchange life totals with target opponent"
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Christopher Moeller"
        flavorText = "\"Behold! The image of the enemy and all that she has. Trust your envy, and take it.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a6e8ff6-323d-4cc3-b7b6-8607bf89597e.jpg?1783943231"
        ruling("2011-01-01", "If an effect says that a player can't lose life, that player can't exchange life totals with a player who has a lower life total; in that case, the exchange won't happen.")
        ruling("2006-09-25", "When the life totals are exchanged, each player gains or loses the amount of life necessary to equal the other player's previous life total. For example, if player A has 5 life and player B has 3 life before the exchange, player A will lose 2 life and player B will gain 2 life. Replacement effects may modify these gains and losses, and triggered abilities may trigger on them.")
    }
}

package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Boggart Arsonists
 * {2}{R}
 * Creature — Goblin Rogue
 * 2 / 1
 *
 * Plainswalk (This creature can't be blocked as long as defending player controls a Plains.)
 * {2}{R}, Sacrifice this creature: Destroy target Scarecrow or Plains.
 *
 * - "Scarecrow or Plains" is one permanent filter matching either subtype — a Scarecrow
 *   artifact creature or any land with the Plains subtype (basic or nonbasic).
 * - No {T} in the cost, so the ability can be activated the turn the Arsonists enters.
 */
val BoggartArsonists = card("Boggart Arsonists") {
    manaCost = "{2}{R}"
    typeLine = "Creature — Goblin Rogue"
    power = 2
    toughness = 1
    oracleText = "Plainswalk (This creature can't be blocked as long as defending player controls a Plains.)\n" +
        "{2}{R}, Sacrifice this creature: Destroy target Scarecrow or Plains."

    keywords(Keyword.PLAINSWALK)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.SacrificeSelf)
        val t = target(TargetFilter(GameObjectFilter.Permanent.withAnySubtype("Scarecrow", "Plains")))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "85"
        artist = "Jesper Ejsing"
        flavorText = "The Aurora transformed Nibb and Gyik from mischief-makers into feral marauders. They still don't know much about tool safety."
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6a837b6-c8b0-4971-ae95-0b49d38bc830.jpg?1783942750"
    }
}

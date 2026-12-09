package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Fiery Bombardment
 * {1}{R}
 * Enchantment
 *
 * Chroma — {2}, Sacrifice a creature: This enchantment deals damage to any target equal to the
 * number of red mana symbols in the sacrificed creature's mana cost.
 *
 * The sacrifice cost binds the creature to [EffectTarget.SacrificedAsCost]; the damage counts red
 * pips (hybrid included) in the mana cost it had as it last existed on the battlefield.
 */
val FieryBombardment = card("Fiery Bombardment") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Chroma — {2}, Sacrifice a creature: This enchantment deals damage to any target " +
        "equal to the number of red mana symbols in the sacrificed creature's mana cost."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Sacrifice(GameObjectFilter.Creature))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(
            DynamicAmounts.coloredManaSymbolsOf(EffectTarget.SacrificedAsCost(0), Color.RED),
            t
        )
        description = "Chroma — {2}, Sacrifice a creature: This enchantment deals damage to any target " +
            "equal to the number of red mana symbols in the sacrificed creature's mana cost."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Nils Hamm"
        flavorText = "It kills two beasts with one thrown."
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c348d137-4774-41d7-8b4d-d383c816ae2a.jpg?1783942683"

        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
    }
}

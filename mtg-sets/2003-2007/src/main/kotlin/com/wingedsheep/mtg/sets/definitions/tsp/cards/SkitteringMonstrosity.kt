package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Skittering Monstrosity
 * {3}{B}{B}
 * Creature — Horror
 * 5/5
 * When you cast a creature spell, sacrifice this creature.
 */
val SkitteringMonstrosity = card("Skittering Monstrosity") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    oracleText = "When you cast a creature spell, sacrifice this creature."
    power = 5
    toughness = 5
    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature)
        effect = SacrificeSelfEffect
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "rk post"
        flavorText = "Most living things were weakened and stunted in the ruinous aftermath of the Phyrexian invasion, but a few grew more horrid than ever."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0d21e39-b1dd-476d-86dc-4317858e4f8e.jpg?1783943228"
        ruling(
            "2021-03-19",
            "An ability that triggers when a player casts a spell resolves before the spell that caused it to trigger. It resolves even if that spell is countered."
        )
    }
}

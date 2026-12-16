package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Scourge of Kher Ridges
 * {6}{R}{R}
 * Creature — Dragon
 * 6/6
 *
 * Flying
 * {1}{R}: This creature deals 2 damage to each creature without flying.
 * {5}{R}: This creature deals 6 damage to each other creature with flying.
 *
 * The two sweeps are asymmetric on purpose: the first has no "other", so a Scourge that has lost
 * flying damages itself (see ruling); the second excludes the source (`excludeSelf = true`). Both
 * read flying from projected state at resolution, and the Scourge is the damage source.
 */
val ScourgeOfKherRidges = card("Scourge of Kher Ridges") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "{1}{R}: This creature deals 2 damage to each creature without flying.\n" +
        "{5}{R}: This creature deals 6 damage to each other creature with flying."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING)),
            Effects.DealDamage(2, EffectTarget.IterationEntity)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{5}{R}")
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING), excludeSelf = true),
            Effects.DealDamage(6, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Daren Bader"
        flavorText = "Doom casts its own flickering shadow."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bede410a-8b5c-48c0-8f5d-d8bd17e0b86b.jpg?1783943104"
        ruling("2007-05-01", "If Scourge of Kher Ridges has lost flying, the first activated ability will cause it to deal damage to itself.")
    }
}

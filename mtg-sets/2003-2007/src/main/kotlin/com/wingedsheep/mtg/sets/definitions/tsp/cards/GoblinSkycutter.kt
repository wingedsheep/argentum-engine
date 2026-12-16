package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Goblin Skycutter
 * {1}{R}
 * Creature — Goblin Warrior
 * 2/1
 * Sacrifice this creature: It deals 2 damage to target creature with flying. That creature loses
 * flying until end of turn.
 */
val GoblinSkycutter = card("Goblin Skycutter") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 1
    oracleText = "Sacrifice this creature: It deals 2 damage to target creature with flying. That creature loses flying until end of turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val flier = target(TargetFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)))
        effect = Effects.DealDamage(2, flier) then Effects.RemoveKeyword(Keyword.FLYING, target = flier)
        description = "Sacrifice this creature: It deals 2 damage to target creature with flying. That creature loses flying until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "159"
        artist = "Clint Langley"
        flavorText = "He takes out his fear of heights on anything above his head."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c45406cd-a036-45d5-a0fb-3c195d40d746.jpg"
    }
}

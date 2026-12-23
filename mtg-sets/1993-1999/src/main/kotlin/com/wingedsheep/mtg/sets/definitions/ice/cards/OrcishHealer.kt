package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OrcishHealer = card("Orcish Healer") {
    manaCost = "{R}{R}"
    colorIdentity = "BRG"
    typeLine = "Creature — Orc Cleric"
    power = 1
    toughness = 1
    oracleText = "{R}{R}, {T}: Target creature can't be regenerated this turn.\n" +
        "{B}{B}{R}, {T}: Regenerate target black or green creature.\n" +
        "{R}{G}{G}, {T}: Regenerate target black or green creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}{R}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.CantBeRegenerated(creature)
    }

    val blackOrGreen = TargetFilter(
        GameObjectFilter.Creature.withColor(Color.BLACK) or GameObjectFilter.Creature.withColor(Color.GREEN)
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}{B}{R}"), Costs.Tap)
        val creature = target(blackOrGreen)
        effect = Effects.Regenerate(creature)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}{G}{G}"), Costs.Tap)
        val creature = target(blackOrGreen)
        effect = Effects.Regenerate(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "208"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7ff511f3-416e-4919-acd6-fd8183bf5c60.jpg?1783947484"
    }
}

package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Gloomwidow's Feast
 * {3}{G}
 * Instant
 *
 * Destroy target creature with flying. If that creature was blue or black, create a 1/2 green
 * Spider creature token with reach.
 *
 * "Was blue or black" reads the creature as it last existed on the battlefield, so the colour
 * check is stored before the destroy — and still counts if the creature survives (indestructible,
 * regeneration). Same shape as Filigree Fracture.
 */
val GloomwidowsFeast = card("Gloomwidow's Feast") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Destroy target creature with flying. If that creature was blue or black, create a 1/2 green " +
        "Spider creature token with reach. (It can block creatures with flying.)"

    spell {
        val creature = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.Pipeline {
            val spiders = storeNumber(
                DynamicAmounts.conditional(
                    Conditions.TargetMatchesFilter(GameObjectFilter.Creature.withAnyColor(Color.BLUE, Color.BLACK), creature),
                    DynamicAmounts.fixed(1),
                    DynamicAmounts.fixed(0)
                )
            )
            run(Effects.Destroy(creature))
            run(
                Effects.CreateToken(
                    count = spiders.amount,
                    power = 1,
                    toughness = 2,
                    colors = setOf(Color.GREEN),
                    creatureTypes = setOf("Spider"),
                    keywords = setOf(Keyword.REACH),
                    imageUri = "https://cards.scryfall.io/normal/front/7/d/7df0de51-8d05-475a-832e-de8a0f60849e.jpg?1783942699"
                )
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Thomas M. Baxa"
        flavorText = "Each night, gloomwidows cull fresh prey for their ravenous hatchlings."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59b989b4-692c-4ccb-a290-0ff00abacba9.jpg?1783942743"
    }
}

package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Toil to Renown
 * {1}{G}
 * Sorcery
 *
 * You gain 1 life for each tapped artifact, creature, and land you control.
 *
 * One count over the union of the three types, so a tapped artifact creature (or artifact land)
 * counts once, not twice.
 */
val ToilToRenown = card("Toil to Renown") {
    manaCost = "{1}{G}"
    typeLine = "Sorcery"
    oracleText = "You gain 1 life for each tapped artifact, creature, and land you control."

    spell {
        effect = Effects.GainLife(
            DynamicAmounts.battlefield(
                Player.You,
                (GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land).tapped()
            ).count()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Larry MacDougall"
        flavorText = "The last survivor of her patrol, the warrior returned expecting disappointment and scorn. " +
            "Instead she found gratitude. \"You are alive. That is reason to celebrate.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d54fd436-35eb-4207-9439-de652234dd50.jpg?1783942740"
    }
}

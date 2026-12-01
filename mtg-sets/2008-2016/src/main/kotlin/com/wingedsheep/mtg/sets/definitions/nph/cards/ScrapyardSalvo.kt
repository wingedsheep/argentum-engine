package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Scrapyard Salvo
 * {1}{R}{R}
 * Sorcery
 * Scrapyard Salvo deals damage to target player or planeswalker equal to the number of artifact
 * cards in your graveyard.
 */
val ScrapyardSalvo = card("Scrapyard Salvo") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Scrapyard Salvo deals damage to target player or planeswalker equal to the number of artifact cards in your graveyard."

    spell {
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(
            DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Artifact),
            victim
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Austin Hsu"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a4874eb-635b-47f0-bbee-6bd8b26e2f10.jpg?1783941306"
    }
}

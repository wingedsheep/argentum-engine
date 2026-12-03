package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Fresh Meat
 * {3}{G}
 * Instant
 *
 * Create a 3/3 green Beast creature token for each creature put into your graveyard from the
 * battlefield this turn.
 *
 * A card goes to its owner's graveyard, so the count is every death this turn of a creature you
 * own — tokens included, whoever controlled it (2011-06-01 rulings).
 */
val FreshMeat = card("Fresh Meat") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Create a 3/3 green Beast creature token for each creature put into your graveyard from the battlefield this turn."

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.creaturesDiedThisTurnMatching(GameObjectFilter.Creature.ownedByYou()),
            power = 3,
            toughness = 3,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Beast"),
            imageUri = "https://cards.scryfall.io/normal/front/7/b/7b226475-c85c-4b78-9d6a-70cc9545bc31.jpg?1783941288"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Dave Allsop"
        flavorText = "A scavenger's favorite appetizer is death."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/000ce65b-5347-4a88-81af-be9053e4d3f3.jpg?1783941302"
    }
}

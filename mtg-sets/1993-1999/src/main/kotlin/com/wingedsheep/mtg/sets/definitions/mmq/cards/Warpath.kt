package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Warpath = card("Warpath") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Warpath deals 3 damage to each blocking creature and each blocked creature."

    spell {
        effect = Patterns.Group.dealDamageToAll(
            3, GroupFilter(GameObjectFilter.Creature.blocking() or GameObjectFilter.Creature.blocked())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "226"
        artist = "Paolo Parente"
        flavorText = "Cho-Manno had never seen Mercadia City's forces fight so well. The magistrate must have hired a new hero."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e031c819-1237-4911-8a1d-87d6095a5faa.jpg?1783945930"
    }
}

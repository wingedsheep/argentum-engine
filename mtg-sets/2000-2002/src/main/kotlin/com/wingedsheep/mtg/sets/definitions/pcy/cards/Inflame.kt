package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Inflame = card("Inflame") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Inflame deals 2 damage to each creature dealt damage this turn."

    spell {
        effect = Patterns.Group.dealDamageToAll(
            2, GroupFilter(GameObjectFilter.Creature.wasDealtDamageThisTurn())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Eric Peterson"
        flavorText = "Wound, maim, kill: it's all the same to a Keldon."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd7bc4c0-9bfd-444b-b22c-f1b7e1426807.jpg?1783945777"
    }
}

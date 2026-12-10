package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kinsbaile Cavalier — Morningtide #15
 * {3}{W} · Creature — Kithkin Knight · 2/2
 *
 * Knight creatures you control have double strike.
 *
 * The Cavalier is a Knight itself, so it grants double strike to itself too.
 */
val KinsbaileCavalier = card("Kinsbaile Cavalier") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Knight"
    power = 2
    toughness = 2
    oracleText = "Knight creatures you control have double strike."

    staticAbility {
        ability = GrantKeyword(
            keyword = Keyword.DOUBLE_STRIKE,
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.KNIGHT).youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Wayne Reynolds"
        flavorText = "Ambidexterity is common among kithkin. The thoughtweft links the minds of the " +
            "left- and right-handed, giving each the knack of the other."
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebe3d840-95af-4664-ace0-625f89f06a41.jpg"
    }
}

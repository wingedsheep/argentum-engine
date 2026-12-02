package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Ruthless Invasion
 * {3}{R/P}
 * Sorcery
 * ({R/P} can be paid with either {R} or 2 life.)
 * Nonartifact creatures can't block this turn.
 */
val RuthlessInvasion = card("Ruthless Invasion") {
    manaCost = "{3}{R/P}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "({R/P} can be paid with either {R} or 2 life.)\nNonartifact creatures can't block this turn."

    spell {
        effect = Effects.CantBlockGroup(GroupFilter(GameObjectFilter.Creature.nonartifact()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Svetlin Velinov"
        flavorText = "\"For the survival of our people, every conflict must now end in retreat.\"\n—Pythor, Mirran resistance"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc2bbff9-af57-4858-9351-d148b8c4bc3a.jpg?1783941306"
        ruling(
            "2011-06-01",
            "A card with Phyrexian mana symbols in its mana cost is each color that appears in that mana cost, " +
                "regardless of how that cost may have been paid.",
        )
        ruling("2011-06-01", "To calculate the mana value of a card with Phyrexian mana symbols in its cost, count each Phyrexian mana symbol as 1.")
        ruling("2011-06-01", "If you're at 1 life or less, you can't pay 2 life.")
    }
}

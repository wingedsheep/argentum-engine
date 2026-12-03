package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Corrosive Gale
 * {X}{G/P}
 * Sorcery
 * ({G/P} can be paid with either {G} or 2 life.)
 * Corrosive Gale deals X damage to each creature with flying.
 */
val CorrosiveGale = card("Corrosive Gale") {
    manaCost = "{X}{G/P}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "({G/P} can be paid with either {G} or 2 life.)\n" +
        "Corrosive Gale deals X damage to each creature with flying."

    spell {
        effect = Patterns.Group.dealDamageToAll(
            DynamicAmounts.xValue(),
            GroupFilter.AllCreatures.withKeyword(Keyword.FLYING)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "107"
        artist = "Dan Murayama Scott"
        flavorText = "\"Wipe Sheoldred's spies from the sky. She'll see the result of our vision soon enough.\"\n—Glissa"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04a13825-ab9b-4ffd-9b59-6198181891b9.jpg?1783941303"
    }
}

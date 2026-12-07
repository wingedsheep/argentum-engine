package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.NoMaximumHandSize

/**
 * Spellbook
 * {0}
 * Artifact — Book
 *
 * You have no maximum hand size.
 */
val Spellbook = card("Spellbook") {
    manaCost = "{0}"
    typeLine = "Artifact — Book"
    oracleText = "You have no maximum hand size."

    staticAbility { ability = NoMaximumHandSize() }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Ciruelo"
        flavorText = "\"Everything the wise woman learned she wrote in a book, and when the pages were black with ink, she took white ink and began again.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33fb104c-f8ca-4da2-8f1f-8fe6f291407e.jpg?1783946498"
        ruling("2009-10-01", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you put Null Profusion (an enchantment that says your maximum hand size is two) onto the battlefield and then put Spellbook onto the battlefield, you'll have no maximum hand size. However, if those permanents entered in the opposite order, your maximum hand size would be two.")
    }
}

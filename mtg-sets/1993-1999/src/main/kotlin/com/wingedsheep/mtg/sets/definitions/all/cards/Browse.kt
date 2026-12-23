package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val Browse = card("Browse") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{2}{U}{U}: Look at the top five cards of your library, put one of them into your hand, and exile " +
        "the rest."

    activatedAbility {
        cost = Costs.Mana("{2}{U}{U}")
        effect = Effects.Pipeline {
            val looked = gather(CardSource.TopOfLibrary(5))
            val (kept, rest) = chooseExactlySplit(
                1, looked,
                prompt = "Choose one card to put into your hand",
                selectedLabel = "Put into hand",
                remainderLabel = "Exile",
            )
            toHand(kept)
            exile(rest)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "Phil Foglio"
        flavorText = "\"Once great literature—now great litter.\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/578549f0-5643-4891-b467-2d1cb49fe4ea.jpg?1783947195"
    }
}

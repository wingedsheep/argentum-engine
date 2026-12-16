package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Mystic Speculation — Future Sight #41 (canonical printing)
 * {U} · Sorcery
 *
 * Buyback {2}
 * Scry 3.
 */
val MysticSpeculation = card("Mystic Speculation") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Buyback {2} (You may pay an additional {2} as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Scry 3. (Look at the top three cards of your library, then put any number of them on the bottom and the rest on top in any order.)"

    keywordAbility(KeywordAbility.buyback("{2}"))

    spell {
        effect = Effects.Scry(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Trevor Hairsine"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92adfcb4-6a0a-46f9-a171-bfa9fade2156.jpg?1783943120"
    }
}
